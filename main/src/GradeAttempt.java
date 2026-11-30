/**
 * Represents an individual academic grade attempt.
 *
 * Stores the module, grade, year, semester, programme
 * and assessment attempt type.
 */
public class GradeAttempt {

    // Attributes

    // Encapsulation: private attributes protect
    // historical grade information from direct modification.

    // Immutability: final attributes cannot be reassigned
    // after the GradeAttempt object is created.

    // Association: GradeAttempt is associated with a Module.
    private final Module module;

    private final String grade;
    private final int yearOfStudy;
    private final int semester;

    // Association: records the programme associated
    // with the grade attempt.
    private final Programme programme;

    private final AttemptType attemptType;

    // Constructor

    /**
     * Creates an individual grade attempt with its
     * associated academic information.
     *
     * @param module the module being assessed
     * @param grade the grade achieved
     * @param yearOfStudy the year of study
     * @param semester the semester of the attempt
     * @param programme the associated programme
     * @param attemptType the type of assessment attempt
     * @throws IllegalArgumentException if any supplied details are invalid
     */
    public GradeAttempt(Module module, String grade,
                        int yearOfStudy, int semester,
                        Programme programme,
                        AttemptType attemptType) {

        // Validation ensures that the object cannot
        // be created with invalid academic information.

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid grade");
        }

        // Converts the grade into a consistent format.
        grade = grade.trim().toUpperCase(java.util.Locale.ROOT);

        // Reusability: uses the Grade enumeration to validate
        // the grade instead of defining grade values again.
        Grade.valueOf(grade);

        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        // Collaboration: retrieves the programme duration
        // to validate the year of study.
        if (yearOfStudy < 1 ||
                yearOfStudy > programme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }

        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (attemptType == null) {
            throw new IllegalArgumentException("Invalid attempt type");
        }

        this.module = module;
        this.grade = grade;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.programme = programme;
        this.attemptType = attemptType;
    }

    // Getters

    // Encapsulation: getters provide controlled access
    // to private grade attempt attributes.

    /**
     * Returns the module associated with the grade attempt.
     *
     * @return associated module
     */
    public Module getModule() {
        return module;
    }

    /**
     * Returns the original grade achieved in the attempt.
     *
     * @return recorded grade
     */
    public String getGrade() {
        return grade;
    }

    /**
     * Returns the year in which the attempt occurred.
     *
     * @return year of study
     */
    public int getYearOfStudy() {
        return yearOfStudy;
    }

    /**
     * Returns the semester in which the attempt occurred.
     *
     * @return semester
     */
    public int getSemester() {
        return semester;
    }

    /**
     * Returns the programme associated with the attempt.
     *
     * @return associated programme
     */
    public Programme getProgramme() {
        return programme;
    }

    /**
     * Returns the type of assessment attempt.
     *
     * @return assessment attempt type
     */
    public AttemptType getAttemptType() {
        return attemptType;
    }
}