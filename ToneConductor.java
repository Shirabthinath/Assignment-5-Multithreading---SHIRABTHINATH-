import java.io.File;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.function.Consumer;

/**
 * Plays a song with two threads that take turns.
 *
 * <p>Thread 1 may only play do, mi, sol, si and do-octave. Thread 2 may only
 * play re, fa, la and do-octave. Both threads walk through the same list of
 * notes. A thread plays the next note only when that note is one of its own;
 * otherwise it waits on the shared lock until the other thread has played its
 * note and calls notifyAll.
 *
 * <p>do-octave belongs to both threads. Each thread arrives at a
 * CyclicBarrier first, so the two of them are released together and start the
 * tone at the same moment.
 */
public class ToneConductor {

    private final List<Note> song;
    private final String soundsFolder;
    private final Consumer<String> player;
    private final long beatMillis;
    private final long tailMillis;

    /** Guards "next" and "aborted"; the threads wait and notify on it. */
    private final Object lock = new Object();
    /** Index of the note that must be played next. */
    private int next = 0;
    private boolean aborted = false;
    /** Makes both threads start do-octave together. */
    private final CyclicBarrier together = new CyclicBarrier(2);
    private long startNanos;

    /**
     * @param song         the notes to play, in order
     * @param soundsFolder folder that holds do.wav, re.wav, ...
     * @param player       plays one sound file, for example new FilePlayer()::play
     * @param beatMillis   length of one beat in milliseconds
     * @param tailMillis   time to let the last note ring before returning
     */
    public ToneConductor(List<Note> song, String soundsFolder, Consumer<String> player,
            long beatMillis, long tailMillis) {
        this.song = song;
        this.soundsFolder = soundsFolder;
        this.player = player;
        this.beatMillis = beatMillis;
        this.tailMillis = tailMillis;
    }

    /** Starts both threads, waits until the song is finished, then returns. */
    public void perform() throws InterruptedException {
        startNanos = System.nanoTime();
        Thread one = new Thread(new Player(Voice.ONE), "Thread 1");
        Thread two = new Thread(new Player(Voice.TWO), "Thread 2");
        one.start();
        two.start();
        one.join();
        two.join();
        // Clips play on background threads; give the last tone time to finish.
        Thread.sleep(tailMillis);
    }

    /** The code that each of the two threads runs. */
    private class Player implements Runnable {
        private final Voice voice;

        Player(Voice voice) {
            this.voice = voice;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    int index;
                    synchronized (lock) {
                        // Wait until the next note is one of mine (or the song is over).
                        while (!aborted && next < song.size()
                                && !song.get(next).tone().canBePlayedBy(voice)) {
                            lock.wait();
                        }
                        if (aborted || next >= song.size()) {
                            return;
                        }
                        index = next;
                    }

                    Note note = song.get(index);
                    if (note.tone().owner() == Voice.BOTH) {
                        together.await(); // returns for both threads at the same moment
                    }
                    play(note);
                    Thread.sleep(note.beats() * beatMillis); // hold the note

                    synchronized (lock) {
                        if (next == index) { // with do-octave only the first thread gets here
                            next++;
                            lock.notifyAll();
                        }
                    }
                }
            } catch (InterruptedException | BrokenBarrierException e) {
                abort();
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                abort(); // do not leave the other thread waiting forever
                throw e;
            }
        }

        private void play(Note note) {
            Tone tone = note.tone();
            double seconds = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            String suffix = tone.owner() == Voice.BOTH ? "   <-- both threads, same time" : "";
            // One println call keeps each line whole when both threads print.
            System.out.println(String.format("%6.2fs  %-9s plays %s%s",
                    seconds, Thread.currentThread().getName(), tone.label(), suffix));
            player.accept(new File(soundsFolder, tone.fileName()).getPath());
        }
    }

    /** Wakes every waiting thread so that nobody is left waiting after an error. */
    private void abort() {
        synchronized (lock) {
            aborted = true;
            lock.notifyAll();
        }
        together.reset();
    }
}
