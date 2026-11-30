import java.util.ArrayList;

/**
 * A faculty member (lecturer) at UL.
 * a membe can look up any student's transcript 
 * and submit grades for the modules they teach.
 */
public class Faculty {
    //Attributes
    private final String facultyID;
    private String name;
    private ArrayList<Module> modules; 
/**
 * creates a faculty member. 
 * 
 * @param facultyID the faculty member's ID
 * @param name the faculty member's name
 */

    public Faculty(String facultyID, String name) {
        this.facultyID = facultyID;
        this.name = name;
        this.modules = new ArrayList<>();
    }

    //Getters
    public String getFacultyID() {
        return facultyID;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Module> getModules() {
        return modules;
    }

    //Setters
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Adds a module to the list this lecturer teaches.
     *
     * @param module the module to add
     */
    public void addModule(Module module) {
        if (!modules.contains(module)) {
            modules.add(module);
        }
    }
}
