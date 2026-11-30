/**
 * Represents the academic programme levels supported
 * by the Student Records System.
 *
 * Each programme level has an associated duration in years.
 */
public enum ProgrammeLevel {

    // Abstraction: restricts programme levels to
    // predefined valid values.

    /** Undergraduate programme with a duration of four years. */
    UNDERGRADUATE(4),

    /** Postgraduate programme with a duration of one year. */
    POSTGRADUATE(1);

    // Encapsulation: the private attribute protects
    // the programme duration from direct modification.

    // Immutability: final prevents the duration from
    // being changed after initialisation.
    private final int duration;

    /**
     * Initialises a programme level with its duration.
     *
     * @param duration programme duration in years
     */
    ProgrammeLevel(int duration) {
        this.duration = duration;
    }

    /**
     * Returns the duration associated with the programme level.
     *
     * @return programme duration in years
     */
    public int getDuration() {

        // Reusability: other classes can retrieve the duration
        // without defining their own programme duration values.
        return duration;
    }

}