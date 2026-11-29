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

    private int yearOfStudy;
    private int semester;

    private List<Module> modules;
    private Map<Module, String> grades;
    private Map<Module, List<GradeAttempt>> attemptedGrades;

    private Transcript transcript;

    //Constructor
    public Student(String name, Programme programme, Transcript transcript, int yearOfStudy, int semester) {

        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        if (yearOfStudy < 1 || yearOfStudy > programme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }

        if (semester < 1 || semester > 2){
            throw new IllegalArgumentException("Invalid semester");
        }

        this.name = name;
        this.studentID = nextID++;
        this.programme = programme;

        this.yearOfStudy = yearOfStudy;
        this.semester = semester;

        this.transcript = transcript;

        this.modules = new ArrayList<>();
        this.grades = new HashMap<>();
        this.attemptedGrades = new HashMap<>();

        enrolModules();


    }

    //Getters
    public String getName() {
        return name;
    }

    public int getStudentID(){
        return studentID;
    }

    public Programme getProgramme(){
        return programme;
    }

    public int getProgrammeID(){
        return programme.getProgrammeID();
    }

    public List<Module> getModules() {
        return new ArrayList<>(modules);
    }

    public String getGrade(Module module){
        return grades.get(module);
    }

    public List<GradeAttempt> getAttemptedGrades(Module module) {

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        return new ArrayList<>(
                attemptedGrades.getOrDefault(module, new ArrayList<>())
        );
    }

    public List<GradeAttempt> getAllGradeAttempts() {

        List<GradeAttempt> allAttempts = new ArrayList<>();

        for (List<GradeAttempt> attempts : attemptedGrades.values()) {
            allAttempts.addAll(attempts);
        }

        return allAttempts;
    }

    public Transcript getTranscript() {
        return transcript;
    }

    public int getYearOfStudy(){
        return yearOfStudy;
    }

    public int getSemester(){
        return semester;
    }

    //Setters
    public void setName(String name){
        if (name == null || name.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid student name");
        }

        this.name = name;
    }

    public void changeProgramme(Programme newProgramme){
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

    public void enrolModules(){
        for (Module module : programme.getModules(yearOfStudy, semester)){
            addModule(module);
        }
    }

    public void removeModule(Module module) {
         if (module == null) {
            throw new IllegalArgumentException("Invalid module");
         }

         modules.remove(module);
    }

    public void progressSemester(){

        if (yearOfStudy == programme.getDuration() && semester == 2){
            throw new IllegalStateException("Final semester reached");
        }

        if (semester == 1){
            semester = 2;
        } else {
            yearOfStudy++;
            semester = 1;
        }

        modules.clear();
        enrolModules();
    }

    //Grade Management
    public void submitGrade(Module module, String grade) {

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (!modules.contains(module)) {
            throw new IllegalArgumentException("Student not enrolled in module");
        }

        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid grade");
        }

        grade = grade.trim().toUpperCase(java.util.Locale.ROOT);

        Grade.valueOf(grade);

        GradeAttempt attempt = new GradeAttempt(
                module, grade, yearOfStudy, semester
        );

        grades.put(module, grade);

        attemptedGrades.computeIfAbsent(module, key -> new ArrayList<>())
                .add(attempt);
    }

    private double getQualityPoints(String grade) {
        return Grade.valueOf(grade).getQualityPoints();
    }
}


