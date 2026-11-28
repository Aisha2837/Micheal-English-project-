import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Student {

    //Attributes
    private String name;
    private static int nextID = 1;
    private final int studentID;
    private Programme programme;

    private List<Module> modules;
    private Map<Module, String> grades;
    private Map<Module, List<String>> attemptedGrades;

    private Transcript transcript;

    //Constructor
    public Student(String name, Programme programme, Transcript transcript) {
        this.name = name;
        this.studentID = nextID++;
        this.programme = programme;

        this.transcript = transcript;

        this.modules = new ArrayList<>();
        this.grades = new HashMap<>();
        this.attemptedGrades = new HashMap<>();

    }

    //Getters

    public String getName() {
        return name;
    }

    public int getStudentID(){
        return studentID;
    }

    public Programme getProgram(){
        return programme;
    }

    public int getProgramID(){
        return programme.getProgramID();
    }

    public List<Module> getModules() {
        return new ArrayList<>(modules);
    }
    public String getGrade(Module module){
        return grades.get(module);
    }
    public Transcript getTranscript() {
        return transcript;
    }

    //Setters
    public void setName(String name){
        if (name == null || name.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid student name");
        }

        this.name = name;
    }

    public void changeProgram(Programme newProgramme){
        if (newProgramme == null) {
            throw new IllegalArgumentException("Invalid program");
        }
        if (this.programme == newProgramme){
            return;
        }

        this.programme = newProgramme;
    }
    //Module Management
    public void addModule(Module module){
        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }
        if (!modules.contains(module)) {
            modules.add(module);
        }
    }
}


