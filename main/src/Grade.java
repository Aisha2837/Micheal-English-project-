/**
 * Represents the supported academic grades in the
 * Student Records System.
 *
 * Each grade has an associated quality point value
 * and indicates whether it contributes towards QCA.
 */
public enum Grade {

    // Abstraction: an enumeration restricts grades
    // to predefined academic values.

    /** Grade A1. */
    A1(4.00, true),

    /** Grade A2. */
    A2(3.60, true),

    /** Grade B1. */
    B1(3.20, true),

    /** Grade B2. */
    B2(3.00, true),

    /** Grade B3. */
    B3(2.80, true),

    /** Grade C1. */
    C1(2.60, true),

    /** Grade C2. */
    C2(2.40, true),

    /** Grade C3. */
    C3(2.00, true),

    /** Grade D1. */
    D1(1.60, true),

    /** Failing grade. */
    F(0.00, true),

    /** No grade awarded. */
    NG(0.00, true),

    /** Pass grade excluded from QCA. */
    P(0.00, false),

    /** Non-pass grade excluded from QCA. */
    N(0.00, false);

    // Attributes

    // Encapsulation: private attributes prevent direct
    // access and modification from other classes.

    // Final ensures that grade properties cannot be
    // changed after initialisation.
    private final double qualityPoints;
    private final boolean countsTowardsQCA;

    // Constructor

    /**
     * Initialises a grade with its quality points
     * and QCA inclusion status.
     *
     * @param qualityPoints the quality points of the grade
     * @param countsTowardsQCA whether the grade contributes to QCA
     */
    Grade(double qualityPoints, boolean countsTowardsQCA) {
        this.qualityPoints = qualityPoints;
        this.countsTowardsQCA = countsTowardsQCA;
    }

    // Getters

    /**
     * Returns the quality points associated with the grade.
     *
     * @return grade quality points
     */
    public double getQualityPoints() {

        // Encapsulation: provides controlled access
        // to the private qualityPoints attribute.
        return qualityPoints;
    }

    /**
     * Determines whether the grade contributes towards QCA.
     *
     * @return true if included in QCA, otherwise false
     */
    public boolean countsTowardsQCA() {

        // Abstraction: other classes can check QCA inclusion
        // without implementing their own grade rules.
        return countsTowardsQCA;
    }
}