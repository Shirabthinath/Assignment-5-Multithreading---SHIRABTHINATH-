# Assignment 5 - Multithreading and Synchronization

**Name:** Shirabthinath Shivaji  **NUID:** 003106986
**Course:** INFO5100 Application Engineering and Development, Northeastern University

Two threads play the tones **do, re, mi, fa, sol, la, si, do-octave** in the right order.
Thread 1 can only play do, mi, sol, si, do-octave. Thread 2 can only play re, fa, la, do-octave.
do-octave is played by both threads at the same moment. The bonus plays
**Twinkle Twinkle Little Star** with the same two threads.

## How to run

Run these commands from this folder (the one that contains the `Sounds` folder):

```
javac *.java
java Main            (menu: 1 = scale, 2 = Twinkle Twinkle, 3 = quit)
java Main scale
java Main twinkle
java Main twinkle 700        (700 ms per beat; the default is 500)
java Main scale --mute       (prints the order without sound)
```

In Eclipse: make a Java project, copy the `.java` files into `src` (default package) and put the
`Sounds` folder at the project root, next to `src`. Run `Main`.

## Files

| File | What it does |
|---|---|
| `FilePlayer.java` | Given by the instructor. Plays one sound file. Not changed. |
| `Voice.java` | `ONE`, `TWO` or `BOTH`: which thread may play a tone. |
| `Tone.java` | The eight tones, their file names, and which thread owns each one. |
| `Note.java` | A tone plus how many beats it is held. |
| `Song.java` | The two pieces as text: the scale, and Twinkle Twinkle (bonus). |
| `ToneConductor.java` | The two threads and all of the synchronization. |
| `Main.java` | Menu and command-line options. |
| `sample-output/` | Console logs of a run of the scale and of Twinkle Twinkle. |

## How the synchronization works

Both threads walk through the same list of notes. The list has one shared position, `next`,
guarded by one lock.

1. A thread takes the lock and looks at `next`. If that note is **not** one of its own, it calls
   `lock.wait()` and sleeps. Thread 1 sleeps through re, fa and la; Thread 2 sleeps through
   do, mi, sol and si.
2. If the note is its own, the thread leaves the lock, plays the tone, and holds it for the
   length of the note.
3. It then takes the lock again, moves `next` forward and calls `lock.notifyAll()`. This wakes
   the other thread, which checks whether the new note is its turn.

The thread only changes `next` inside `synchronized`, so the two threads never play at the same
time and never play out of order. A thread that owns two notes in a row (`do do`, `la la`) simply
sees its own note again and goes on.

**do-octave together:** this tone belongs to both threads. When `next` points to it, each thread
calls `await()` on a `CyclicBarrier(2)`. The barrier releases both threads at the same instant,
so both start the tone together. Afterwards only the first thread to finish moves `next` forward.

**Safety:** if a thread is interrupted or throws an error, an `abort` flag is set and every
waiting thread is woken up, so the program cannot hang. After both threads finish, the main
thread waits 1.8 seconds so the last tone can ring out before the program exits (Java Sound
plays clips on background threads).

## Bonus: Twinkle Twinkle Little Star

```
do do sol sol la la sol   fa fa mi mi re re do
sol sol fa fa mi mi re    sol sol fa fa mi mi re
do do sol sol la la sol   fa fa mi mi re re do
```

The assignment writes sol as `so|`; I played it as sol. The last note of each line is held for two
beats, like in the real song. No code changed for this: the same two threads and the same rule
("play only your own tones, wait otherwise") play any song. For example, `sol sol` is played by
Thread 1 twice in a row, then Thread 2 takes over for `la la`, then Thread 1 plays `sol`.

## Sample run (scale)

```
  0.00s  Thread 1  plays do
  0.51s  Thread 2  plays re
  1.01s  Thread 1  plays mi
  1.52s  Thread 2  plays fa
  2.02s  Thread 1  plays sol
  2.52s  Thread 2  plays la
  3.02s  Thread 1  plays si
  3.52s  Thread 2  plays do-octave   <-- both threads, same time
  3.52s  Thread 1  plays do-octave   <-- both threads, same time
```

The full logs are in `sample-output/`. They were made with `--mute` so the file holds only the
log; the real run prints the same lines and also plays the sounds.

## Screenshots

Both screenshots are in the `screenshots/` folder as separate image files.

| File | Shows |
|---|---|
| `1_scale_output.png` | `java Main scale`: do, re, mi, fa, sol, la, si, then do-octave from both threads at the same time |
| `2_twinkle_output.png` | `java Main twinkle`: Twinkle Twinkle Little Star (bonus), ending with "Done." |

## How I checked it

* Ran the scale and the whole song 300 times each with a very short beat, using a stand-in
  player that records every call. Every run had the right order, every tone was played by the
  right thread, and the two do-octave starts were at most 5 ms apart.
* Checked that all eight `.wav` files open with `AudioSystem`.
* Compiled with `javac --release 8`, so it works on Java 8 and newer.
