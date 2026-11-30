import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * The central store of every student, module, faculty member, department and
 * programme.
 *
 * Everything is created through the create methods (createStudent,
 * createModule, createFaculty, createDepartment, createProgramme), which
 * register the new object here as they build it. Create things this way
 * (not with "new Student" / "new Module" ...) so the system can never miss one.
 */
public class RecordSystem {

    // fields
    private HashMap<Integer, Student> students;
    private HashMap<String, Module> modules;
    private HashMap<String, Faculty> faculty;
    private HashMap<Integer, Department> departments;
    private HashMap<Integer, Programme> programmes;


    /** Creates an empty record system with nothing registered. */
    public RecordSystem() {
        this.students = new HashMap<>();
        this.modules = new HashMap<>();
        this.faculty = new HashMap<>();
        this.departments = new HashMap<>();
        this.programmes = new HashMap<>();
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
     * Creates a faculty member and registers it with the system.
     *
     * @param facultyID the faculty member's ID, e.g. "F001"
     * @param name      the faculty member's name
     * @return the new, registered faculty member
     * @throws IllegalArgumentException if the details are invalid or the
     *                                  faculty ID is already registered
     */
    public Faculty createFaculty(String facultyID, String name) {
        Faculty member = new Faculty(facultyID, name);
        if (faculty.containsKey(facultyID)) {
            throw new IllegalArgumentException("Faculty ID already exists");
        }
        faculty.put(facultyID, member);
        return member;
    }


    /**
     * Creates a department and registers it with the system.
     *
     * @param departmentID the department's ID
     * @param name         the department's name
     * @return the new, registered department
     * @throws IllegalArgumentException if the details are invalid or the
     *                                  department ID is already registered
     */
    public Department createDepartment(int departmentID, String name) {
        Department department = new Department(departmentID, name);
        if (departments.containsKey(departmentID)) {
            throw new IllegalArgumentException("Department ID already exists");
        }
        departments.put(departmentID, department);
        return department;
    }


    /**
     * Creates a programme, adds it to its department and registers it with
     * the system.
     *
     * @param programmeID    the programme's ID
     * @param name           the programme's name
     * @param type           TAUGHT or RESEARCH
     * @param level          UNDERGRADUATE or POSTGRADUATE
     * @param departmentID   the ID of a department already in the system
     * @return the new, registered programme
     * @throws IllegalArgumentException if the details are invalid, the
     *                                  department does not exist, or the
     *                                  programme ID is already used
     */
    public Programme createProgramme(int programmeID, String name, ProgrammeType type,
                                     ProgrammeLevel level, int departmentID) {
        Department department = departments.get(departmentID);
        if (department == null) {
            throw new IllegalArgumentException("Department not found");
        }

        Programme programme = new Programme(programmeID, name, type, level, department);
        department.addProgramme(programme);
        programmes.put(programmeID, programme);
        return programme;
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


    /**
     * Finds a faculty member by ID.
     *
     * @param facultyID the faculty member's ID, e.g. "F001"
     * @return the faculty member, or null if there is none with that ID
     */
    public Faculty findFaculty(String facultyID) {
        return faculty.get(facultyID);
    }


    /**
     * Finds a department by ID.
     *
     * @param departmentID the department's ID
     * @return the department, or null if there is none with that ID
     */
    public Department findDepartment(int departmentID) {
        return departments.get(departmentID);
    }


    /**
     * Finds a programme by ID.
     *
     * @param programmeID the programme's ID
     * @return the programme, or null if there is none with that ID
     */
    public Programme findProgramme(int programmeID) {
        return programmes.get(programmeID);
    }


    /**
     * Lists every student, in order of student ID.
     *
     * @return a new list of all students
     */
    public List<Student> getStudents() {
        List<Student> list = new ArrayList<>(students.values());
        list.sort(Comparator.comparingInt(Student::getStudentID));
        return list;
    }


    /**
     * Lists every module, in order of course ID.
     *
     * @return a new list of all modules
     */
    public List<Module> getModules() {
        List<Module> list = new ArrayList<>(modules.values());
        list.sort(Comparator.comparing(Module::getCourseID));
        return list;
    }


    /**
     * Lists every faculty member, in order of faculty ID.
     *
     * @return a new list of all faculty members
     */
    public List<Faculty> getFaculty() {
        List<Faculty> list = new ArrayList<>(faculty.values());
        list.sort(Comparator.comparing(Faculty::getFacultyID));
        return list;
    }


    /**
     * Lists every department, in order of department ID.
     *
     * @return a new list of all departments
     */
    public List<Department> getDepartments() {
        List<Department> list = new ArrayList<>(departments.values());
        list.sort(Comparator.comparingInt(Department::getDepartmentID));
        return list;
    }


    /**
     * Lists every programme, in order of programme ID.
     *
     * @return a new list of all programmes
     */
    public List<Programme> getProgrammes() {
        List<Programme> list = new ArrayList<>(programmes.values());
        list.sort(Comparator.comparingInt(Programme::getProgrammeID));
        return list;
    }

}
