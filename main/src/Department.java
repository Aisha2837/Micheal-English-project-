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
     * @throws IllegalArgumentException if the ID is 0 or less, or the name is null or blank
     */
    public Department(int departmentID, String name) {
        if (departmentID <= 0) {
            throw new IllegalArgumentException("Invalid department ID");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid department name");
        }

        this.departmentID = departmentID;
        this.name = name;
        this.programmes = new HashMap<>();
    }

    /**
     * Returns the department's ID.
     *
     * @return the department ID
     */
    public int getDepartmentID() {
        return departmentID;
    }

    /**
     * Returns the department's name.
     *
     * @return the name, e.g. "Computer Science"
     */
    public String getName() {
        return name;
    }

    /**
     * Lists the programmes in this department, in order of programme ID.
     *
     * @return a new list of the department's programmes
     */
    public ArrayList<Programme> getProgrammes() {
        ArrayList<Programme> list = new ArrayList<>(programmes.values());
        list.sort(java.util.Comparator.comparingInt(Programme::getProgrammeID));
        return list;
    }

    /**
     * Adds a programme to this department. If a programme with the same ID is
     * already in the department, a message is printed and nothing is added.
     *
     * @param programme the programme to add
     * @throws IllegalArgumentException if the programme is null
     */
    public void addProgramme(Programme programme) {
        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }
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
     * @throws IllegalArgumentException if the student collection is null
     */
    public ArrayList<Student> reviewProgression(int programmeID, Collection<Student> allStudents) {
        if (allStudents == null) {
            throw new IllegalArgumentException("Invalid student collection");
        }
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
