/**
 * Represents the different types of assessment attempts
 * supported by the Student Records System.
 */
public enum AttemptType {

    // Abstraction: restricts assessment types to
    // predefined valid values.

    /** The original assessment attempt. */
    ORIGINAL,

    /** An assessment repeated as part of an annual repeat. */
    ANNUAL_REPEAT,

    /** An assessment repeated through a link-in module. */
    LINK_IN_REPEAT

}