import java.util.HashMap;
import java.util.ArrayList;

public class Programme {

    //Attributes
    private final int programmeID;
    private String programmeName;
    private final ProgrammeType programmeType;
    private final ProgrammeLevel programmeLevel;
    private final int duration;

    private Department department;

    private final HashMap<Integer, ArrayList<Module>> modules;

    private static final HashMap<Integer, ProgrammeLevel> levels = new HashMap<>();

public Programme(int programmeID, String programmeName, ProgrammeType programmeType, ProgrammeLevel programmeLevel, Department department){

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

    this.duration = programmeLevel.getDuration();
    for (int semester = 1; semester <= duration * 2; semester++) {
        modules.put(semester, new ArrayList<>());
    }

    //Store programme ID and level
    levels.put(programmeID, programmeLevel);

    }

    //Getters
    public int getProgrammeID(){
    return programmeID;
    }

    public String getProgrammeName(){
    return programmeName;
    }

    public ProgrammeType getProgrammeType(){
    return programmeType;
    }

    public ProgrammeLevel getProgrammeLevel(){
    return programmeLevel;
    }

    public int getDuration(){
    return duration;
    }

    public Department getDepartment(){
    return department;
    }

    public int getTotalSemester(){
    return duration * 2;
    }

    public boolean isValidSemester(int semester){
    return semester >= 1 && semester <= getTotalSemester();
    }

    public boolean isFinalSemester(int semester) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        return semester == getTotalSemester();
    }

    //Setters
    public void setProgrammeName(String programmeName) {

        if (programmeName == null || programmeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid programme name");
        }

        this.programmeName = programmeName;
    }

    public void setDepartment(Department department) {
    
        if (department == null) {
            throw new IllegalArgumentException("Invalid department");
        }

        this.department = department;
    }

    //Hashmap
    public static ProgrammeLevel getLevel(int programmeID) {
        return levels.get(programmeID);
    }

    public static HashMap<Integer, ProgrammeLevel> getLevels() {
        return new HashMap<>(levels);
    }

    public void addModule(int semester, Module module) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (modules.get(semester).contains(module)) {
            throw new IllegalArgumentException("Module already exists");
        }

        modules.get(semester).add(module);
    }

    public void removeModule(int semester, Module module) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        modules.get(semester).remove(module);
    }

    public ArrayList<Module> getModules(int semester) {

        if (!isValidSemester(semester)) {
            throw new IllegalArgumentException("Invalid semester");
        }

        return new ArrayList<>(modules.get(semester));
    }

    public ArrayList<Module> getModules(int year, int semester) {

        if (year < 1 || year > duration ||
                semester < 1 || semester > 2) {

            throw new IllegalArgumentException("Invalid year or semester");
        }

        int semesterNumber = (year - 1) * 2 + semester;

        return getModules(semesterNumber);
    }

}
