import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

/**
 * A university department, for example Computer Science.
 * A department owns a set of programmes and can review how the students
 * on those programmes are progressing.
 */
public class Department {

    // fields
    private int departmentID;
    private String name;
    private HashMap<Integer, Programme> programmes;


    /**
     * Creates a department with no programmes.
     *
     * @param departmentID the department's ID
     * @param name         the department's name
     */
    public Department(int departmentID, String name) {
        this.departmentID = departmentID;
        this.name = name;
        this.programmes = new HashMap<>();
    }

    /**
     * Adds a programme to this department. If a programme with the same ID is
     * already in the department, a message is printed and nothing is added.
     *
     * @param programme the programme to add
     */
    public void addProgramme(Programme programme) {
        if (programmes.containsKey(programme.getProgrammeID())) {
            System.out.println("Programme ID already exists");
            return;
        }
        programmes.put(programme.getProgrammeID(), programme);
    }


    /**
     * Finds the students on one of this department's programmes so their
     * progression can be reviewed. If the programme is not in this department,
     * a message is printed and an empty list is returned.
     *
     * @param programmeID the ID of the programme to review
     * @param allStudents every student to search through
     * @return the students on that programme (empty if there are none)
     */
    public ArrayList<Student> reviewProgression(int programmeID, Collection<Student> allStudents) {
        ArrayList<Student> programmeStudents = new ArrayList<>();
        if (!programmes.containsKey(programmeID)) {
            System.out.println("Programme ID does not exist");
            return programmeStudents;
        }
        for (Student student : allStudents) {
            if (student.getProgrammeID() == programmeID) {
                programmeStudents.add(student);
            }
        }
        return programmeStudents;
    }

}
