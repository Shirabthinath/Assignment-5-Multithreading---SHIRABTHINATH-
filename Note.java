/**
 * One step of a song: a tone and how many beats it is held for.
 */
public class Note {
    private final Tone tone;
    private final int beats;

    public Note(Tone tone, int beats) {
        if (beats < 1) {
            throw new IllegalArgumentException("A note lasts at least one beat");
        }
        this.tone = tone;
        this.beats = beats;
    }

    public Tone tone() {
        return tone;
    }

    public int beats() {
        return beats;
    }
}
