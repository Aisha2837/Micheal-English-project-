import java.util.HashMap;
import java.util.ArrayList;

/**
 * Represents an academic programme in the Student Records System.
 * Manages programme information, duration, department
 * and modules associated with each semester.
 */
public class Programme {

    // Attributes

    // Encapsulation: private attributes prevent other classes
    // from directly modifying programme information.
    private final int programmeID;
    private String programmeName;

    // Final attributes cannot be reassigned after initialisation.
    private final ProgrammeType programmeType;
    private final ProgrammeLevel programmeLevel;
    private final int duration;

    // Association: a Programme is associated with a Department.
    private Department department;

    // Aggregation: a Programme contains a collection of Module
    // objects that can exist independently of the Programme.
    private final HashMap<Integer, ArrayList<Module>> modules;

    // Static attribute shared between all Programme objects.
    // Stores programme IDs and their associated levels.
    private static final HashMap<Integer, ProgrammeLevel> levels = new HashMap<>();

    // Constructor

    /**
     * Creates a programme with its associated type, level,
     * department and semester structure.
     *
     * @param programmeID the unique programme ID
     * @param programmeName the name of the programme
     * @param programmeType the type of programme
     * @param programmeLevel the academic level of the programme
     * @param department the associated department
     * @throws IllegalArgumentException if programme details are invalid
     * or the programme ID already exists
     */
    public Programme(int programmeID, String programmeName,
                     ProgrammeType programmeType,
                     ProgrammeLevel programmeLevel,
                     Department department) {

        // Encapsulation: validation protects the object
        // from being created with invalid information.

        if (programmeID <= 0) {
            throw new IllegalArgumentException("Invalid programme ID");
        }

        if (programmeName == null || programmeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid programme name");
        }

        if (programmeType == null) {
            throw new IllegalArgumentException("Invalid programme type");
        }

        if (programmeLevel == null) {
            throw new IllegalArgumentException("Invalid programme level");
        }

        if (department == null) {
            throw new IllegalArgumentException("Invalid department");
        }

        if (levels.containsKey(programmeID)) {
            throw new IllegalArgumentException("Programme ID already exists");
        }

        this.programmeID = programmeID;
        this.programmeName = programmeName;
        this.programmeType = programmeType;
        this.programmeLevel = programmeLevel;
        this.department = department;

        this.modules = new HashMap<>();

        // Collaboration: Programme retrieves its duration
        // from the ProgrammeLevel enumeration.
        this.duration = programmeLevel.getDuration();

        // Creates an empty module list for every semester.
        for (int semester = 1; semester <= duration * 2; semester++) {
            modules.put(semester, new ArrayList<>());
        }

        // Store programme ID and level.
        levels.put(programmeID, programmeLevel);
    }

    // Getters

    // Encapsulation: getters provide controlled access
    // to private programme attributes.

    /**
     * Returns the unique programme ID.
     *
     * @return programme ID
     */
    public int getProgrammeID() {
        return programmeID;
    }

    /**
     * Returns the programme name.
     *
     * @return programme name
     */
    public String getProgrammeName() {
        return programmeName;
    }

    /**
     * Returns the programme type.
     *
     * @return programme type
     */
    public ProgrammeType getProgrammeType() {
        return programmeType;
    }

    /**
     * Returns the academic level of the programme.
     *
     * @return programme level
     */
    public ProgrammeLevel getProgrammeLevel() {
        return programmeLevel;
    }

    /**
     * Returns the duration of the programme in years.
     *
     * @return programme duration
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Returns the department associated with the programme.
     *
     * @return associated department
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Returns the total number of semesters in the programme.
     *
     * @return total number of semesters
     */
    public int getTotalSemester() {
        return duration * 2;
    }

    /**
     * Checks whether a semester number is valid.
     *
     * @param semester the semester number
     * @return true if the semester is valid, otherwise false
     */
    public boolean isValidSemester(int semester) {

        // Reusability: getTotalSemester is reused rather
        // than repeating the duration calculation.
        return semester >= 1 && semester <= getTotalSemester();
    }

    /**
     * Checks whether a semester is the final programme semester.
     *
     * @param semester the semester number
     * @return true if it is the final semester, otherwise false
     * @throws IllegalArgumentException if the semester is invalid
     */
    public boolean isFinalSemester(int semester) {

        // Reusability: existing semester validation is reused.
        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        return semester == getTotalSemester();
    }

    // Setters

    // Encapsulation: setters allow controlled modification
    // of programme attributes while maintaining valid data.

    /**
     * Updates the programme name.
     *
     * @param programmeName the new programme name
     * @throws IllegalArgumentException if the name is invalid
     */
    public void setProgrammeName(String programmeName) {

        if (programmeName == null || programmeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid programme name");
        }

        this.programmeName = programmeName;
    }

    /**
     * Updates the department associated with the programme.
     *
     * @param department the new department
     * @throws IllegalArgumentException if the department is null
     */
    public void setDepartment(Department department) {

        if (department == null) {
            throw new IllegalArgumentException("Invalid department");
        }

        this.department = department;
    }

    // HashMap

    /**
     * Retrieves the academic level associated with a programme ID.
     *
     * @param programmeID the programme ID
     * @return programme level, or null if the ID does not exist
     */
    public static ProgrammeLevel getLevel(int programmeID) {
        return levels.get(programmeID);
    }

    /**
     * Returns a copy of all programme IDs and their levels.
     *
     * @return HashMap containing programme IDs and levels
     */
    public static HashMap<Integer, ProgrammeLevel> getLevels() {

        // Encapsulation: a defensive copy prevents other classes
        // from directly modifying the original HashMap.
        return new HashMap<>(levels);
    }

    // Module Management

    /**
     * Adds a module to a specified programme semester.
     *
     * @param semester the programme semester number
     * @param module the module to add
     * @throws IllegalArgumentException if the semester or module
     * is invalid, or the module already exists in that semester
     */
    public void addModule(int semester, Module module) {

        // Reusability: semester validation is shared
        // between different module management methods.
        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (modules.get(semester).contains(module)) {
            throw new IllegalArgumentException("Module already exists");
        }

        // Aggregation: an existing Module object is added
        // to the programme's module collection.
        modules.get(semester).add(module);
    }

    /**
     * Removes a module from a specified programme semester.
     *
     * @param semester the programme semester number
     * @param module the module to remove
     * @throws IllegalArgumentException if the semester or module is invalid
     */
    public void removeModule(int semester, Module module) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        modules.get(semester).remove(module);
    }

    /**
     * Returns the modules associated with a programme semester.
     *
     * @param semester the programme semester number
     * @return list of modules for the specified semester
     * @throws IllegalArgumentException if the semester is invalid
     */
    public ArrayList<Module> getModules(int semester) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        // Encapsulation: returning a defensive copy protects
        // the original module list from external modification.
        return new ArrayList<>(modules.get(semester));
    }

    /**
     * Returns the modules associated with a specific year
     * and semester of the programme.
     *
     * @param year the year of study
     * @param semester the semester within the year
     * @return list of modules for the specified year and semester
     * @throws IllegalArgumentException if the year or semester is invalid
     */
    public ArrayList<Module> getModules(int year, int semester) {

        // Compile-time polymorphism: method overloading allows
        // getModules to accept either one or two parameters.

        if (year < 1 || year > duration ||
                semester < 1 || semester > 2) {

            throw new IllegalArgumentException("Invalid year or semester");
        }

        // Abstraction: hides the conversion from year and semester
        // into an overall programme semester number.
        int semesterNumber = (year - 1) * 2 + semester;

        // Reusability: calls the existing getModules method
        // instead of repeating the module retrieval logic.
        return getModules(semesterNumber);
    }

}