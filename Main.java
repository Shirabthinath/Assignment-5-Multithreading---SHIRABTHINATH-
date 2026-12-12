import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Assignment 5 - Multithreading and Synchronization.
 *
 * <p>Run with no arguments for a menu, or give the piece directly:
 * <pre>
 *   java Main scale
 *   java Main twinkle
 *   java Main scale 700        (700 ms per beat; the default is 500)
 *   java Main twinkle --mute   (print the order without sound)
 * </pre>
 */
public class Main {

    private static final String SOUNDS_FOLDER = "Sounds";
    private static final long DEFAULT_BEAT_MILLIS = 500;
    private static final long TAIL_MILLIS = 1800;

    public static void main(String[] args) throws InterruptedException {
        String piece = null;
        long beatMillis = DEFAULT_BEAT_MILLIS;
        boolean mute = false;
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--mute")) {
                mute = true;
            } else if (arg.matches("\\d+")) {
                beatMillis = Long.parseLong(arg);
            } else {
                piece = arg.toLowerCase(Locale.ROOT);
            }
        }

        if (!mute && !new File(SOUNDS_FOLDER, "do.wav").isFile()) {
            System.out.println("Cannot find the " + SOUNDS_FOLDER + " folder in "
                    + new File("").getAbsolutePath());
            System.out.println("Run the program from the folder that contains Sounds.");
            return;
        }

        if (piece != null) {
            play(piece, beatMillis, mute);
            return;
        }

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1) Scale: do re mi fa sol la si do-octave");
            System.out.println("2) Twinkle Twinkle Little Star (bonus)");
            System.out.println("3) Quit");
            System.out.print("Choose: ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            if (choice.equals("1")) {
                play("scale", beatMillis, mute);
            } else if (choice.equals("2")) {
                play("twinkle", beatMillis, mute);
            } else if (choice.equals("3")) {
                return;
            } else {
                System.out.println("Please type 1, 2 or 3.");
            }
        }
    }

    private static void play(String piece, long beatMillis, boolean mute) throws InterruptedException {
        List<Note> song;
        if (piece.equals("scale")) {
            song = Song.scale();
            System.out.println("Playing the scale");
        } else if (piece.equals("twinkle")) {
            song = Song.twinkleTwinkle();
            System.out.println("Playing Twinkle Twinkle Little Star");
        } else {
            System.out.println("Unknown piece \"" + piece + "\". Use scale or twinkle.");
            return;
        }
        System.out.println("Thread 1 plays: do, mi, sol, si, do-octave");
        System.out.println("Thread 2 plays: re, fa, la, do-octave");
        System.out.println();

        Consumer<String> player = mute ? path -> { } : new FilePlayer()::play;
        new ToneConductor(song, SOUNDS_FOLDER, player, beatMillis, mute ? 0 : TAIL_MILLIS).perform();
        System.out.println();
        System.out.println("Done.");
    }
}
