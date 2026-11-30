public class Module {
    //Atributes
    private final String courseID;
    private String name;
    private int credits;
    private int semester; 

    //Constructors 

    /**Creates a standard 6-credit module */
    public Module(String courseID, String name, int semester) {
        this(courseID, name, 6, semester);
    }
    
    public Module(String courseID, String name, int credits, int semester) {
        this.courseID = courseID;
        this.name = name;
        this.credits = credits;
        this.semester = semester;
    }

    //Getters

    public String getCourseID() {
        return courseID;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public int getSemester() {
        return semester;
    }

    //Setters 
    public void setName(String name) {
        this.name = name;
    }

    public void setCredits(int credits) {
        if (credits < 0) {
            throw new IllegalArgumentException("Credits must be above 0");
        }
        this.credits = credits;
    }

    public void setSemester(int semester) {
        if (semester != 1 && semester != 2) {
            throw new IllegalArgumentException("Semester must be either 1 or 2");
        }
        this.semester = semester;
    }

    public String toString() {
        return courseID + " - " + name + " (" + credits + " credits )";
    }
}
