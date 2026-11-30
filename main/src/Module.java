
/**
 * A module offered at UL, for example CS4013 Software Development.
 * A module's credits are used to weight it when a student's QCA is calculated.
 */
public class Module {
    //Atributes
    private final String courseID;
    private String name;
    private int credits;
    private int semester; 
    
    //Constructors 

    /**
     * Creates a standard 6-credit module.
     *
     * @param courseID the module's course ID, e.g. "CS4013"
     * @param name     the module's name, e.g. "Software Development"
     * @param semester the semester it runs in: 1 or 2
     */
    public Module(String courseID, String name, int semester) {
        this(courseID, name, 6, semester);
    }

    /**
     * Creates a module with a different credit value, e.g. a 12-credit project.
     *
     * @param courseID the module's course ID, e.g. "CS4617"
     * @param name     the module's name, e.g. "Final Year Project"
     * @param credits  the module's credits (must be above 0)
     * @param semester the semester it runs in: 1 or 2
     * @throws IllegalArgumentException if the course ID or name is null or blank,
     *                                  the credits are 0 or less, or the semester
     *                                  is not 1 or 2
     */
    
    public Module(String courseID, String name, int credits, int semester) {
        if (courseID == null || courseID.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid course ID");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid module name");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be above 0");
        }
        if (semester != 1 && semester != 2) {
            throw new IllegalArgumentException("Semester must be either 1 or 2");
        }

        this.courseID = courseID;
        this.name = name;
        this.credits = credits;
        this.semester = semester;
    }

    //Getters

    /**
     * Returns the module's course ID.
     *
     * @return the course ID, e.g. "CS4013"
     */


    public String getCourseID() {
        return courseID;
    }

    /**
     * Returns the module's name.
     *
     * @return the name, e.g. "Software Development"
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the module's credits, used to weight it in QCA.
     *
     * @return the credits
     */

    public int getCredits() {
        return credits;
    }

    /**
     * Returns the semester the module runs in.
     *
     * @return 1 or 2
     */

    public int getSemester() {
        return semester;
    }

    //Setters 
     /**
     * Changes the module's name.
     *
     * @param name the new name
     * @throws IllegalArgumentException if the name is null or blank
     */

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid module name");
        }
        this.name = name;
    }

    
    /**
     * Sets the module's credits.
     *
     * @param credits the credits (must be above 0)
     * @throws IllegalArgumentException if credits is 0 or less
     */
    
    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be above 0");
        }
        this.credits = credits;
    }

    /**
     * Sets the semester the module runs in.
     *
     * @param semester 1 or 2
     * @throws IllegalArgumentException if the semester is not 1 or 2
     */

    public void setSemester(int semester) {
        if (semester != 1 && semester != 2) {
            throw new IllegalArgumentException("Semester must be either 1 or 2");
        }
        this.semester = semester;
    }

    /** Two modules are the same module if they have the same course ID. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Module)) {
            return false;
        }
        return java.util.Objects.equals(courseID, ((Module) other).courseID);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hashCode(courseID);
    }

    /**
     * Returns the module as text for printing.
     *
     * @return e.g. "CS4013 Software Development (6 credits)"
     */
    public String toString() {
        return courseID + " - " + name + " (" + credits + " credits )";
    }
}
