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


    // constructor
    public RecordSystem() {
        this.students = new HashMap<>();
        this.modules = new HashMap<>();
    }


    /**
     * Creates a student and registers it with the system.
     *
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


    /** Creates a standard 6-credit module and registers it with the system. */
    public Module createModule(String courseID, String name, int semester) {
        return createModule(courseID, name, 6, semester);
    }


    // find student by ID, null if not found
    public Student findStudent(int studentID) {
        return students.get(studentID);
    }


    // find module by course ID, null if not found
    public Module findModule(String courseID) {
        return modules.get(courseID);
    }

}
