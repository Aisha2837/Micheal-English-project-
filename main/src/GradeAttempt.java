public class GradeAttempt {

    private final Module module;
    private final String grade;
    private final int yearOfStudy;
    private final int semester;
    private final Programme programme;
    private final AttemptType attemptType;

    //constructor
    public GradeAttempt(Module module, String grade,
                        int yearOfStudy, int semester,
                        Programme programme,
                        AttemptType attemptType) {

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid grade");
        }

        grade = grade.trim().toUpperCase(java.util.Locale.ROOT);

        Grade.valueOf(grade);

        if (programme == null) {
            throw new IllegalArgumentException("Invalid programme");
        }

        if (yearOfStudy < 1 ||
                yearOfStudy > programme.getDuration()) {
            throw new IllegalArgumentException("Invalid year of study");
        }

        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }

        if (attemptType == null) {
            throw new IllegalArgumentException("Invalid attempt type");
        }

        this.module = module;
        this.grade = grade;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.programme = programme;
        this.attemptType = attemptType;
    }

    //getters
    public Module getModule() {
        return module;
    }

    public String getGrade() {
        return grade;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public int getSemester() {
        return semester;
    }

    public Programme getProgramme() {
        return programme;
    }

    public AttemptType getAttemptType() {
        return attemptType;
    }
}