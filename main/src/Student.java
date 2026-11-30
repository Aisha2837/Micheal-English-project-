
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Student {

    // Attributes
    private String name;
    private static int nextID = 1;
    private final int studentID;
    private Programme programme;
    private int yearOfStudy;
    private int semester;

    private final List<Module> modules = new ArrayList<>();
    private final Map<Module, List<GradeAttempt>> attemptedGrades = new HashMap<>();

    private Transcript transcript;

    // Constructor
    public Student(String name, Programme programme, int yearOfStudy, int semester) {
        validateName(name);
        validateProgramme(programme, yearOfStudy, semester);

        this.name = name;
        this.studentID = nextID++;
        this.programme = programme;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;

        enrolModules();
    }

    // Validation
    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid student name");
        }
    }

    private void validateProgramme(Programme programme, int year, int semester) {
        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        validateYear(programme, year);
        validateSemester(semester);
    }

    private void validateYear(Programme programme, int year) {
        if (year < 1 || year > programme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }
    }

    private void validateSemester(int semester) {
        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }
    }

    private void validateModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }
    }

    // Getters
    public String getName() { return name; }

    public int getStudentID() { return studentID; }

    public Programme getProgramme() { return programme; }

    public int getProgrammeID() { return programme.getProgrammeID(); }

    public int getYearOfStudy() { return yearOfStudy; }

    public int getSemester() { return semester; }

    public Transcript getTranscript() { return transcript; }

    public List<Module> getModules() {
        return new ArrayList<>(modules);
    }

    // Setters
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public void setTranscript(Transcript transcript) {
        if (transcript == null) {
            throw new IllegalArgumentException("Invalid transcript");
        }

        this.transcript = transcript;
    }

    // Programme Management
    public void changeProgramme(Programme newProgramme, int newYear, int newSemester) {
        validateProgramme(newProgramme, newYear, newSemester);

        if (programme == newProgramme && yearOfStudy == newYear
                && semester == newSemester) {
            return;
        }

        programme = newProgramme;
        yearOfStudy = newYear;
        semester = newSemester;

        modules.clear();
        enrolModules();
    }

    // Module Management
    public void addModule(Module module) {
        validateModule(module);

        if (!modules.contains(module)) {
            modules.add(module);
        }
    }

    public void removeModule(Module module) {
        validateModule(module);
        modules.remove(module);
    }

    public void enrolModules() {
        for (Module module : programme.getModules(yearOfStudy, semester)) {
            addModule(module);
        }
    }

    public void progressSemester() {
        if (yearOfStudy == programme.getDuration() && semester == 2) {
            throw new IllegalStateException("Final semester reached");
        }

        if (semester == 1) {
            semester = 2;
        } else {
            yearOfStudy++;
            semester = 1;
        }

        modules.clear();
        enrolModules();
    }

    // Grade Management
    public String getGrade(Module module) {
        String effectiveGrade = null;

        for (GradeAttempt attempt : getAttemptedGrades(module)) {
            if (attempt.getProgramme() == programme) {
                effectiveGrade = selectEffectiveGrade(effectiveGrade, attempt);
            }
        }

        return effectiveGrade;
    }

    /**
     * The grade an attempt actually counts as. An annual repeat is capped at C3,
     * so a repeat result better than C3 counts (and is shown) as C3.
     * Every other attempt counts as the grade that was awarded.
     */
    public String getCountedGrade(GradeAttempt attempt) {
        Grade grade = Grade.valueOf(attempt.getGrade());

        if (attempt.getAttemptType() == AttemptType.ANNUAL_REPEAT
                && grade.countsTowardsQCA()
                && grade.getQualityPoints() > 2.00) {
            return Grade.C3.name();
        }

        return grade.name();
    }

    private String selectEffectiveGrade(String previousGrade, GradeAttempt attempt) {
        Grade newGrade = Grade.valueOf(getCountedGrade(attempt));

        if (previousGrade == null || attempt.getAttemptType() == AttemptType.ORIGINAL) {
            return newGrade.name();
        }

        Grade oldGrade = Grade.valueOf(previousGrade);

        if (!oldGrade.countsTowardsQCA() || !newGrade.countsTowardsQCA()
                || newGrade.getQualityPoints() > oldGrade.getQualityPoints()) {
            return newGrade.name();
        }

        return oldGrade.name();
    }

    public void submitGrade(Module module, String grade) {
        submitGrade(module, grade, AttemptType.ORIGINAL);
    }

    public void submitGrade(Module module, String grade, AttemptType attemptType) {
        validateModule(module);

        if (!modules.contains(module)) {
            throw new IllegalArgumentException("Student not enrolled in module");
        }

        if (attemptType == null) {
            throw new IllegalArgumentException("Invalid attempt type");
        }

        String previousGrade = getGrade(module);

        if (attemptType == AttemptType.ORIGINAL && previousGrade != null) {
            throw new IllegalArgumentException("Original grade already exists");
        }

        if (attemptType != AttemptType.ORIGINAL && previousGrade == null) {
            throw new IllegalArgumentException("No original grade recorded");
        }

        if (attemptType == AttemptType.ANNUAL_REPEAT
                && !previousGrade.equals("F")
                && !previousGrade.equals("NG")
                && !previousGrade.equals("D1")) {
            throw new IllegalArgumentException("Student not eligible for annual repeat");
        }

        GradeAttempt attempt = new GradeAttempt(
                module, grade, yearOfStudy, semester, programme, attemptType);

        attemptedGrades.computeIfAbsent(module, key -> new ArrayList<>()).add(attempt);
    }

    // Grade History
    public List<GradeAttempt> getAttemptedGrades(Module module) {
        validateModule(module);
        return new ArrayList<>(attemptedGrades.getOrDefault(module, new ArrayList<>()));
    }

    public List<GradeAttempt> getAllGradeAttempts() {
        List<GradeAttempt> allAttempts = new ArrayList<>();

        for (List<GradeAttempt> attempts : attemptedGrades.values()) {
            allAttempts.addAll(attempts);
        }

        return allAttempts;
    }

    private List<GradeAttempt> filterGrades(int year, int semester) {
        List<GradeAttempt> results = new ArrayList<>();

        for (GradeAttempt attempt : getAllGradeAttempts()) {
            if (attempt.getProgramme() == programme
                    && (year == 0 || attempt.getYearOfStudy() == year)
                    && (semester == 0 || attempt.getSemester() == semester)) {
                results.add(attempt);
            }
        }

        return results;
    }

    public List<GradeAttempt> getSemesterGrades(int year, int semester) {
        validateYear(programme, year);
        validateSemester(semester);
        return filterGrades(year, semester);
    }

    public List<GradeAttempt> getYearlyGrades(int year) {
        validateYear(programme, year);
        return filterGrades(year, 0);
    }

    // QCA Calculations
    private double calculateQCA(List<GradeAttempt> attempts) {
        Map<Module, String> effectiveGrades = new HashMap<>();

        for (GradeAttempt attempt : attempts) {
            Module module = attempt.getModule();

            effectiveGrades.put(module,
                    selectEffectiveGrade(effectiveGrades.get(module), attempt));
        }

        double totalQualityPoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<Module, String> entry : effectiveGrades.entrySet()) {
            Grade grade = Grade.valueOf(entry.getValue());

            if (!grade.countsTowardsQCA()) {
                continue;
            }

            int credits = entry.getKey().getCredits();

            totalQualityPoints += grade.getQualityPoints() * credits;
            totalCredits += credits;
        }

        return totalCredits == 0 ? 0.0 : totalQualityPoints / totalCredits;
    }

    public double calculateSemesterQCA(int year, int semester) {
        return calculateQCA(getSemesterGrades(year, semester));
    }

    public double calculateYearlyQCA(int year) {
        return calculateQCA(getYearlyGrades(year));
    }

    public double calculateCumulativeQCA() {
        return calculateQCA(filterGrades(0, 0));
    }
}
