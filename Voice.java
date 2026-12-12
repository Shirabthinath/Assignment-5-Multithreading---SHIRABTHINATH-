/**
 * Identifies which of the two threads may play a tone.
 */
public enum Voice {
    /** Thread 1: do, mi, sol, si */
    ONE,
    /** Thread 2: re, fa, la */
    TWO,
    /** do-octave: both threads play it at the same moment */
    BOTH
}
