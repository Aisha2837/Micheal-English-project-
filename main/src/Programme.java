import java.util.HashMap;
import java.util.ArrayList;

public class Programme {

    //Attributes
    private final int programID;
    private String programName;
    private final String programType;
    private final String programLevel;
    private final int duration;

    private Department department;

    private final ArrayList<Module> modules;

    private static final HashMap<Integer, String> levels = new HashMap<>();

public Programme(int programID, String programName, String programType, String programLevel, Department department){
    this.programID = programID;
    this.programName = programName;
    this.programType = programType;
    this.programLevel = programLevel;
    this.department = department;

    this.modules = new ArrayList<>();

    if ("Undergraduate".equals(programLevel)){
        this.duration = 4;
    } else if ("Postgraduate".equals(programLevel)){
        this.duration = 1;
    } else {
        throw new IllegalArgumentException("Invalid programme level");
    }

    //Store programme ID and level
    levels.put(programID, programLevel);

    }

    //Getters
    public int getProgramID(){
    return programID;
    }

    public String getProgramName(){
    return programName;
    }

    public String getProgramType(){
    return programType;
    }

    public String getProgramLevel(){
    return programLevel;
    }

    public int getDuration(){
    return duration;
    }

    public Department getDepartment(){
    return department;
    }

}
