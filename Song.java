import java.util.ArrayList;
import java.util.List;

/**
 * The two pieces of music in this assignment, written as plain text.
 * A tone followed by ":2" is held for two beats, for example "sol:2".
 */
public final class Song {

    private Song() {
    }

    /** do, re, mi, fa, sol, la, si, do-octave */
    public static List<Note> scale() {
        return parse("do re mi fa sol la si do-octave:2");
    }

    /**
     * Twinkle Twinkle Little Star (bonus). The assignment writes sol as
     * "so|"; here it is simply sol. The last note of each line is held for
     * two beats.
     */
    public static List<Note> twinkleTwinkle() {
        return parse(
                "do do sol sol la la sol:2 fa fa mi mi re re do:2 "
              + "sol sol fa fa mi mi re:2 sol sol fa fa mi mi re:2 "
              + "do do sol sol la la sol:2 fa fa mi mi re re do:2");
    }

    /** Turns text such as "do re sol:2" into a list of notes. */
    public static List<Note> parse(String text) {
        List<Note> notes = new ArrayList<Note>();
        for (String word : text.trim().split("\\s+")) {
            String[] parts = word.split(":");
            int beats = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            notes.add(new Note(Tone.fromLabel(parts[0]), beats));
        }
        return notes;
    }
}
