import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a student in the Student Records System.
 * Manages programme registration, module enrolment,
 * academic results, grade history and QCA calculations.
 */
public class Student {

    // Attributes

    // Encapsulation: private attributes protect student data
    // from being directly modified by other classes.
    private String name;

    // Static attribute shared between all Student objects.
    private static int nextID = 1;

    // Final prevents the student ID from being changed.
    private final int studentID;

    // Association: a Student is associated with a Programme.
    private Programme programme;

    private int yearOfStudy;
    private int semester;

    // Abstraction: List and Map interfaces are used instead
    // of depending directly on their implementations.
    private final List<Module> modules = new ArrayList<>();
    private final Map<Module, List<GradeAttempt>> attemptedGrades = new HashMap<>();

    // Association: a Student can have an associated Transcript.
    private Transcript transcript;

    // Constructor

    /**
     * Creates a student and automatically enrols them
     * in the modules for their current year and semester.
     *
     * @param name the student's name
     * @param programme the student's programme
     * @param yearOfStudy the current year of study
     * @param semester the current semester
     */
    public Student(String name, Programme programme, int yearOfStudy, int semester) {
        validateName(name);
        validateProgramme(programme, yearOfStudy, semester);

        this.name = name;
        this.studentID = nextID++;
        this.programme = programme;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;

        enrolModules();
    }

    // Validation

    // Abstraction: private validation methods hide internal
    // validation logic from other classes.

    // Reusability: validation methods prevent repeated code
    // throughout the Student class.

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid student name");
        }
    }

    private void validateProgramme(Programme programme, int year, int semester) {
        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        validateYear(programme, year);
        validateSemester(semester);
    }

    private void validateYear(Programme programme, int year) {
        if (year < 1 || year > programme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }
    }

    private void validateSemester(int semester) {
        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }
    }

    private void validateModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }
    }

    // Getters

    // Encapsulation: getters provide controlled access
    // to private student attributes.

    /**
     * Returns the student's name.
     *
     * @return student name
     */
    public String getName() { return name; }

    /**
     * Returns the student's unique ID.
     *
     * @return student ID
     */
    public int getStudentID() { return studentID; }

    /**
     * Returns the student's current programme.
     *
     * @return current programme
     */
    public Programme getProgramme() { return programme; }

    /**
     * Returns the ID of the student's programme.
     *
     * @return programme ID
     */
    public int getProgrammeID() { return programme.getProgrammeID(); }

    /**
     * Returns the student's current year of study.
     *
     * @return year of study
     */
    public int getYearOfStudy() { return yearOfStudy; }

    /**
     * Returns the student's current semester.
     *
     * @return semester
     */
    public int getSemester() { return semester; }

    /**
     * Returns the student's associated transcript.
     *
     * @return transcript, or null if not assigned
     */
    public Transcript getTranscript() { return transcript; }

    /**
     * Returns a copy of the student's enrolled modules.
     *
     * @return list of enrolled modules
     */
    public List<Module> getModules() {

        // Encapsulation: returning a defensive copy prevents
        // external modification of the original list.
        return new ArrayList<>(modules);
    }

    // Setters

    // Encapsulation: setters control how private attributes
    // are modified and ensure that new values are valid.

    /**
     * Updates the student's name.
     *
     * @param name the new student name
     */
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    /**
     * Assigns a transcript to the student.
     *
     * @param transcript the student's transcript
     */
    public void setTranscript(Transcript transcript) {
        if (transcript == null) {
            throw new IllegalArgumentException("Invalid transcript");
        }

        this.transcript = transcript;
    }

    // Programme Management

    /**
     * Transfers the student to a new programme, year or semester
     * and updates their module enrolment.
     *
     * @param newProgramme the new programme
     * @param newYear the new year of study
     * @param newSemester the new semester
     */
    public void changeProgramme(Programme newProgramme, int newYear, int newSemester) {
        validateProgramme(newProgramme, newYear, newSemester);

        if (programme == newProgramme && yearOfStudy == newYear
                && semester == newSemester) {
            return;
        }

        programme = newProgramme;
        yearOfStudy = newYear;
        semester = newSemester;

        // Reusability: the existing enrolModules method
        // is reused when a student changes programme.
        modules.clear();
        enrolModules();
    }

    // Module Management

    /**
     * Adds a module to the student's enrolled modules.
     * Duplicate modules are not added.
     *
     * @param module the module to add
     */
    public void addModule(Module module) {
        validateModule(module);

        if (!modules.contains(module)) {
            modules.add(module);
        }
    }

    /**
     * Removes a module from the student's enrolled modules.
     *
     * @param module the module to remove
     */
    public void removeModule(Module module) {
        validateModule(module);
        modules.remove(module);
    }

    /**
     * Automatically enrols the student in the modules
     * associated with their current year and semester.
     */
    public void enrolModules() {

        // Association: Student collaborates with Programme
        // to retrieve the appropriate Module objects.
        for (Module module : programme.getModules(yearOfStudy, semester)) {
            addModule(module);
        }
    }

    /**
     * Progresses the student to the next semester or year
     * and updates their enrolled modules.
     *
     * @throws IllegalStateException if the final semester is reached
     */
    public void progressSemester() {
        if (yearOfStudy == programme.getDuration() && semester == 2) {
            throw new IllegalStateException("Final semester reached");
        }

        if (semester == 1) {
            semester = 2;
        } else {
            yearOfStudy++;
            semester = 1;
        }

        modules.clear();
        enrolModules();
    }

    // Grade Management

    /**
     * Returns the effective grade for a module
     * within the student's current programme.
     *
     * @param module the module to retrieve the grade for
     * @return effective grade, or null if no grade exists
     */
    public String getGrade(Module module) {
        String effectiveGrade = null;

        for (GradeAttempt attempt : getAttemptedGrades(module)) {
            if (attempt.getProgramme() == programme) {
                effectiveGrade = selectEffectiveGrade(effectiveGrade, attempt);
            }
        }

        return effectiveGrade;
    }

    /**
     * The grade an attempt actually counts as. An annual repeat is capped at C3,
     * so a repeat result better than C3 counts (and is shown) as C3.
     * Every other attempt counts as the grade that was awarded.
     *
     * @param attempt the grade attempt to look at
     * @return the grade the attempt counts as, e.g. "C3"
     */
    public String getCountedGrade(GradeAttempt attempt) {
        Grade grade = Grade.valueOf(attempt.getGrade());

        // Annual repeat grades above C3 are capped at C3.
        if (attempt.getAttemptType() == AttemptType.ANNUAL_REPEAT
                && grade.countsTowardsQCA()
                && grade.getQualityPoints() > 2.00) {
            return Grade.C3.name();
        }

        return grade.name();
    }

    // Abstraction: the internal logic for selecting an
    // effective grade is hidden inside a private method.

    private String selectEffectiveGrade(String previousGrade, GradeAttempt attempt) {
        Grade newGrade = Grade.valueOf(getCountedGrade(attempt));

        if (previousGrade == null || attempt.getAttemptType() == AttemptType.ORIGINAL) {
            return newGrade.name();
        }

        Grade oldGrade = Grade.valueOf(previousGrade);

        // Retains the better numerical grade when both
        // grades contribute towards QCA.
        if (!oldGrade.countsTowardsQCA() || !newGrade.countsTowardsQCA()
                || newGrade.getQualityPoints() > oldGrade.getQualityPoints()) {
            return newGrade.name();
        }

        return oldGrade.name();
    }

    /**
     * Submits an original grade for an enrolled module.
     *
     * @param module the module being graded
     * @param grade the grade achieved
     */
    public void submitGrade(Module module, String grade) {

        // Compile-time polymorphism: method overloading
        // allows submitGrade to accept different parameters.
        submitGrade(module, grade, AttemptType.ORIGINAL);
    }

    /**
     * Submits a grade for an original assessment,
     * annual repeat or link-in repeat.
     *
     * @param module the module being graded
     * @param grade the grade achieved
     * @param attemptType the type of assessment attempt
     */
    public void submitGrade(Module module, String grade, AttemptType attemptType) {
        validateModule(module);

        if (!modules.contains(module)) {
            throw new IllegalArgumentException("Student not enrolled in module");
        }

        if (attemptType == null) {
            throw new IllegalArgumentException("Invalid attempt type");
        }

        String previousGrade = getGrade(module);

        if (attemptType == AttemptType.ORIGINAL && previousGrade != null) {
            throw new IllegalArgumentException("Original grade already exists");
        }

        if (attemptType != AttemptType.ORIGINAL && previousGrade == null) {
            throw new IllegalArgumentException("No original grade recorded");
        }

        if (attemptType == AttemptType.ANNUAL_REPEAT
                && !previousGrade.equals("F")
                && !previousGrade.equals("NG")
                && !previousGrade.equals("D1")) {
            throw new IllegalArgumentException("Student not eligible for annual repeat");
        }

        // Composition: Student creates and maintains
        // GradeAttempt objects as part of its grade history.
        GradeAttempt attempt = new GradeAttempt(
                module, grade, yearOfStudy, semester, programme, attemptType);

        attemptedGrades.computeIfAbsent(module, key -> new ArrayList<>()).add(attempt);
    }

    // Grade History

    /**
     * Returns all recorded grade attempts for a module.
     *
     * @param module the module to retrieve attempts for
     * @return list of grade attempts
     */
    public List<GradeAttempt> getAttemptedGrades(Module module) {
        validateModule(module);

        // Encapsulation: returns a defensive copy of the list.
        return new ArrayList<>(attemptedGrades.getOrDefault(module, new ArrayList<>()));
    }

    /**
     * Returns all historical grade attempts for the student.
     *
     * @return list of all grade attempts
     */
    public List<GradeAttempt> getAllGradeAttempts() {
        List<GradeAttempt> allAttempts = new ArrayList<>();

        for (List<GradeAttempt> attempts : attemptedGrades.values()) {
            allAttempts.addAll(attempts);
        }

        return allAttempts;
    }

    // Abstraction and reusability: a single private method
    // handles filtering for semester, yearly and cumulative results.

    private List<GradeAttempt> filterGrades(int year, int semester) {
        List<GradeAttempt> results = new ArrayList<>();

        for (GradeAttempt attempt : getAllGradeAttempts()) {

            // A value of 0 means no restriction on that field.
            if (attempt.getProgramme() == programme
                    && (year == 0 || attempt.getYearOfStudy() == year)
                    && (semester == 0 || attempt.getSemester() == semester)) {
                results.add(attempt);
            }
        }

        return results;
    }

    /**
     * Returns grade attempts for a specific year and semester
     * within the student's current programme.
     *
     * @param year the year of study
     * @param semester the semester
     * @return list of semester grade attempts
     */
    public List<GradeAttempt> getSemesterGrades(int year, int semester) {
        validateYear(programme, year);
        validateSemester(semester);
        return filterGrades(year, semester);
    }

    /**
     * Returns grade attempts for a specific year
     * within the student's current programme.
     *
     * @param year the year of study
     * @return list of yearly grade attempts
     */
    public List<GradeAttempt> getYearlyGrades(int year) {
        validateYear(programme, year);
        return filterGrades(year, 0);
    }

    // QCA Calculations

    // Abstraction: the calculation details are hidden
    // from other classes using a private method.

    // DRY principle: one calculation method is reused
    // for semester, yearly and cumulative QCA.

    private double calculateQCA(List<GradeAttempt> attempts) {
        Map<Module, String> effectiveGrades = new HashMap<>();

        // Determines one effective grade per module
        // within the supplied grade attempts.
        for (GradeAttempt attempt : attempts) {
            Module module = attempt.getModule();

            effectiveGrades.put(module,
                    selectEffectiveGrade(effectiveGrades.get(module), attempt));
        }

        double totalQualityPoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<Module, String> entry : effectiveGrades.entrySet()) {
            Grade grade = Grade.valueOf(entry.getValue());

            // Excludes grades that do not contribute to QCA.
            if (!grade.countsTowardsQCA()) {
                continue;
            }

            // Collaboration: Student retrieves quality points
            // from Grade and credit values from Module.
            int credits = entry.getKey().getCredits();

            totalQualityPoints += grade.getQualityPoints() * credits;
            totalCredits += credits;
        }

        // Prevents division by zero when no QCA credits exist.
        return totalCredits == 0 ? 0.0 : totalQualityPoints / totalCredits;
    }

    /**
     * Calculates the student's QCA for a specific semester.
     *
     * @param year the year of study
     * @param semester the semester
     * @return semester QCA
     */
    public double calculateSemesterQCA(int year, int semester) {
        return calculateQCA(getSemesterGrades(year, semester));
    }

    /**
     * Calculates the student's QCA for a specific year.
     *
     * @param year the year of study
     * @return yearly QCA
     */
    public double calculateYearlyQCA(int year) {
        return calculateQCA(getYearlyGrades(year));
    }

    /**
     * Calculates the student's cumulative QCA
     * across their current programme.
     *
     * @return cumulative QCA
     */
    public double calculateCumulativeQCA() {
        return calculateQCA(filterGrades(0, 0));
    }
}