/**
 * The eight tones that come with the assignment, and which thread is allowed
 * to play each one.
 */
public enum Tone {
    DO("do", Voice.ONE),
    RE("re", Voice.TWO),
    MI("mi", Voice.ONE),
    FA("fa", Voice.TWO),
    SOL("sol", Voice.ONE),
    LA("la", Voice.TWO),
    SI("si", Voice.ONE),
    DO_OCTAVE("do-octave", Voice.BOTH);

    private final String label;
    private final Voice owner;

    Tone(String label, Voice owner) {
        this.label = label;
        this.owner = owner;
    }

    /** The name as written in the assignment, for example "do-octave". */
    public String label() {
        return label;
    }

    /** The thread that owns this tone (BOTH for do-octave). */
    public Voice owner() {
        return owner;
    }

    /** The sound file for this tone, for example "do-octave.wav". */
    public String fileName() {
        return label + ".wav";
    }

    /** True when the given thread is allowed to play this tone. */
    public boolean canBePlayedBy(Voice voice) {
        return owner == Voice.BOTH || owner == voice;
    }

    /** Looks a tone up by its written name. */
    public static Tone fromLabel(String text) {
        for (Tone tone : values()) {
            if (tone.label.equalsIgnoreCase(text)) {
                return tone;
            }
        }
        throw new IllegalArgumentException("Unknown tone: " + text);
    }
}
