public class GradeAttempt {
//linked to student class
    //Attributes
    private final Module module;
    private final String grade;
    private final int yearOfStudy;
    private final int semester;

    //Constructor
    public GradeAttempt(Module module, String grade,
                        int yearOfStudy, int semester) {

        if (module == null) {
            throw new IllegalArgumentException("Invalid module");
        }

        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid grade");
        }

        if (yearOfStudy < 1) {
            throw new IllegalArgumentException("Invalid year of study");
        }

        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Invalid semester");
        }

        this.module = module;
        this.grade = grade;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
    }

    //Getters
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
}
