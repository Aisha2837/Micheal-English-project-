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

    private final List<Module> modules;
    private final Map<Module, String> grades;
    private final Map<Module, List<GradeAttempt>> attemptedGrades;

    private Transcript transcript;

    //Constructor
    public Student(String name, Programme programme, int yearOfStudy, int semester) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid student name");
        }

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

    public List<GradeAttempt> getSemesterGrades(int year, int semester) {

        if (year < 1) {
            throw new IllegalArgumentException("Invalid year");
        }

        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }

        List<GradeAttempt> semesterGrades = new ArrayList<>();

        for (GradeAttempt attempt : getAllGradeAttempts()) {

            if (attempt.getYearOfStudy() == year
                    && attempt.getSemester() == semester) {

                semesterGrades.add(attempt);
            }
        }

        return semesterGrades;
    }

    public List<GradeAttempt> getYearlyGrades(int year) {

        if (year < 1) {
            throw new IllegalArgumentException("Invalid year");
        }

        List<GradeAttempt> yearlyGrades = new ArrayList<>();

        for (GradeAttempt attempt : getAllGradeAttempts()) {

            if (attempt.getYearOfStudy() == year) {
                yearlyGrades.add(attempt);
            }
        }

        return yearlyGrades;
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

    public void setTranscript(Transcript transcript) {

        if (transcript == null) {
            throw new IllegalArgumentException("Invalid transcript");
        }

        this.transcript = transcript;
    }

    public void changeProgramme(Programme newProgramme, int newYear, int newSemester) {

        if (newProgramme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        if (newYear < 1 || newYear > newProgramme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }

        if (newSemester < 1 || newSemester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (this.programme == newProgramme
                && this.yearOfStudy == newYear
                && this.semester == newSemester) {
            return;
        }

        this.programme = newProgramme;
        this.yearOfStudy = newYear;
        this.semester = newSemester;

        modules.clear();
        enrolModules();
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

        GradeAttempt attempt = new GradeAttempt(
                module, grade, yearOfStudy, semester
        );

        grades.put(module, attempt.getGrade());

        attemptedGrades.computeIfAbsent(module, key -> new ArrayList<>())
                .add(attempt);
    }

    private double getQualityPoints(String grade) {
        return Grade.valueOf(grade).getQualityPoints();
    }

    //QCA Calculations
    private double calculateQCA(List<GradeAttempt> attempts) {

        double totalQualityPoints = 0.0;
        int totalCredits = 0;

        for (GradeAttempt attempt : attempts) {

            int credits = attempt.getModule().getCredits();

            double qualityPoints = getQualityPoints(attempt.getGrade());

            totalQualityPoints += qualityPoints * credits;

            totalCredits += credits;
        }

        if (totalCredits == 0) {
            return 0.0;
        }

        return totalQualityPoints / totalCredits;
    }

    public double calculateSemesterQCA(int year, int semester) {

        return calculateQCA(getSemesterGrades(year, semester));
    }

    public double calculateYearlyQCA(int year) {

        return calculateQCA(getYearlyGrades(year));
    }
}


