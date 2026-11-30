import java.util.HashMap;

/**
 * The central store of every student and module.
 *
 * Students and modules are created through createStudent and createModule,
 * which register them here as they are built. Create them this way
 * (not with "new Student" / "new Module") so the system can never miss one.
 */
public class RecordSystem {

    // fields
    private HashMap<Integer, Student> students;
    private HashMap<String, Module> modules;


    /** Creates an empty record system with no students or modules. */
    public RecordSystem() {
        this.students = new HashMap<>();
        this.modules = new HashMap<>();
    }


    /**
     * Creates a student and registers it with the system.
     *
     * @param name        the student's name
     * @param programme   the programme the student is on
     * @param yearOfStudy the student's current year of study
     * @param semester    the student's current semester (1 or 2)
     * @return the new, registered student
     * @throws IllegalArgumentException if the student's details are invalid
     *                                  (nothing is registered in that case)
     */
    public Student createStudent(String name, Programme programme, int yearOfStudy, int semester) {
        Student student = new Student(name, programme, yearOfStudy, semester);
        students.put(student.getStudentID(), student);
        return student;
    }


    /**
     * Creates a module and registers it with the system.
     * If a module with this course ID already exists, a warning is printed and
     * that existing module is returned instead; the new details are ignored, so
     * a course ID is only ever backed by one Module object.
     *
     * @param courseID the module's course ID, e.g. "CS4013"
     * @param name     the module's name
     * @param credits  the module's credits
     * @param semester the semester the module runs in (1 or 2)
     * @return the new module, or the existing one with this course ID
     */
    public Module createModule(String courseID, String name, int credits, int semester) {
        Module existing = modules.get(courseID);
        if (existing != null) {
            System.out.println("Module code already exists: " + courseID
                    + " (existing module returned)");
            return existing;
        }

        Module module = new Module(courseID, name, credits, semester);
        modules.put(courseID, module);
        return module;
    }


    /**
     * Creates a standard 6-credit module and registers it with the system.
     * Behaves like the four-argument version, including the warning and
     * returning the existing module for a duplicate course ID.
     *
     * @param courseID the module's course ID, e.g. "CS4013"
     * @param name     the module's name
     * @param semester the semester the module runs in (1 or 2)
     * @return the new module, or the existing one with this course ID
     */
    public Module createModule(String courseID, String name, int semester) {
        return createModule(courseID, name, 6, semester);
    }


    /**
     * Finds a student by ID.
     *
     * @param studentID the student's ID
     * @return the student, or null if there is no student with that ID
     */
    public Student findStudent(int studentID) {
        return students.get(studentID);
    }


    /**
     * Finds a module by course ID.
     *
     * @param courseID the module's course ID, e.g. "CS4013"
     * @return the module, or null if there is no module with that course ID
     */
    public Module findModule(String courseID) {
        return modules.get(courseID);
    }

}
