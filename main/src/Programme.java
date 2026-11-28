import java.util.HashMap;
import java.util.ArrayList;

public class Programme {

    //Attributes
    private final int programID;
    private String programName;
    private final ProgrammeType programType;
    private final ProgrammeLevel programLevel;
    private final int duration;

    private Department department;

    private final ArrayList<Module> modules;

    private static final HashMap<Integer, ProgrammeLevel> levels = new HashMap<>();

public Programme(int programID, String programName, ProgrammeType programType, ProgrammeLevel programLevel, Department department){
    this.programID = programID;
    this.programName = programName;
    this.programType = programType;
    this.programLevel = programLevel;
    this.department = department;

    this.modules = new ArrayList<>();

    this.duration = programLevel.getDuration();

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

    public ProgrammeType getProgramType(){
    return programType;
    }

    public ProgrammeLevel getProgramLevel(){
    return programLevel;
    }

    public int getDuration(){
    return duration;
    }

    public Department getDepartment(){
    return department;
    }

}
