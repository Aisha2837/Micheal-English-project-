import java.util.ArrayList;

/**
 * A faculty member (lecturer) at UL.
 * A faculty member can look up any student's transcript
 * and submit grades for the modules they teach.
 */
public class Faculty {

    /** The faculty member's ID, e.g. "F001". */
    private final String facultyID;

    /** The faculty member's name. */
    private String name;

    /** The modules this faculty member teaches. */
    private ArrayList<Module> modules;

    /**
     * Creates a faculty member who does not teach any modules yet.
     *
     * @param facultyID the faculty member's ID, e.g. "F001"
     * @param name      the faculty member's name
     * @throws IllegalArgumentException if the ID or name is null or blank
     */
    public Faculty(String facultyID, String name) {
        if (facultyID == null || facultyID.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid faculty ID");
        }
        validateName(name);

        this.facultyID = facultyID;
        this.name = name;
        this.modules = new ArrayList<>();
    }

    /**
     * Returns the faculty member's ID.
     *
     * @return the faculty ID, e.g. "F001"
     */
    public String getFacultyID() {
        return facultyID;
    }

    /**
     * Returns the faculty member's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the modules this faculty member teaches.
     *
     * @return the list of modules
     */
    public ArrayList<Module> getModules() {
        return modules;
    }

    /**
     * Changes the faculty member's name.
     *
     * @param name the new name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid faculty name");
        }
    }

    /**
     * Adds a module to the list this faculty member teaches.
     * A module already in the list is not added twice.
     *
     * @param module the module to add
     * @throws IllegalArgumentException if the module is null
     */
    public void addModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }
        if (!modules.contains(module)) {
            modules.add(module);
        }
    }

    /**
     * Checks if this faculty member teaches a module.
     *
     * @param courseID the module's course ID, e.g. "CS4013"
     * @return true if they teach it, false if not (or if the course ID is null)
     */
    public boolean teaches(String courseID) {
        if (courseID == null) {
            return false;
        }
        for (Module m : modules) {
            if (m.getCourseID().equals(courseID)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Looks up a student and prints their transcript.
     * Prints "Student not found" if the ID does not exist.
     *
     * @param system    the record system holding all students
     * @param studentID the ID of the student to look up
     */
    public void lookUpTranscript(RecordSystem system, int studentID) {
        Student student = system.findStudent(studentID);

        if (student == null) {
            System.out.println("Student not found");
            return;
        }

        Transcript transcript = new Transcript(student);
        transcript.print();
    }

    /**
     * Submits a grade for a student in one of this lecturer's modules.
     * The Student class checks the rest (enrolled in the module,
     * no duplicate original grade, allowed to repeat). If a rule is broken,
     * a "Grade not submitted" message with the reason is printed.
     *
     * @param system      the record system holding students and modules
     * @param studentID   the student the grade is for
     * @param courseID    the module, e.g. "CS4013"
     * @param grade       the grade, e.g. "B2"
     * @param attemptType ORIGINAL, ANNUAL_REPEAT or LINK_IN_REPEAT
     */
    public void submitResult(RecordSystem system, int studentID, String courseID,
                             String grade, AttemptType attemptType) {

        // 1. Faculty can only submit grades for their own modules
        if (!teaches(courseID)) {
            System.out.println("You don't teach this module");
            return;
        }

        // 2. Find the module and the student
        Module module = system.findModule(courseID);
        Student student = system.findStudent(studentID);

        if (module == null || student == null) {
            System.out.println("Module or student not found");
            return;
        }

        // 3. Give the grade to the student
        // The Student class rejects anything that breaks the grade rules,
        // so report the reason instead of letting the exception escape
        try {
            student.submitGrade(module, grade, attemptType);
            System.out.println("Grade submitted");
        } catch (IllegalArgumentException e) {
            System.out.println("Grade not submitted: " + e.getMessage());
        }
    }

    /**
     * Returns the faculty member as text for printing.
     *
     * @return e.g. "F001 Dr Murphy"
     */
    public String toString() {
        return facultyID + " " + name;
    }
}