import java.util.HashMap;

public class RecordSystem {

    // fields
    private HashMap<Integer, Student> students;
    private HashMap<String, Module> modules;


    // constructor
    public RecordSystem() {
        this.students = new HashMap<>();
        this.modules = new HashMap<>();
    }


    // store student
    public void storeStudent(Student student) {
        if (students.containsKey(student.getStudentID())) {
            System.out.println("Student ID already exists");
            return;
        }
        students.put(student.getStudentID(), student);
    }


    // store module
    public void storeModule(Module module) {
        if (modules.containsKey(module.getCourseID())) {
            System.out.println("Module code already exists");
            return;
        }
        modules.put(module.getCourseID(), module);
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
