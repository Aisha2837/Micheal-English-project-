import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;

/**
 * Generates a transcript of a student's academic record.
 *
 * <p>A transcript lists, for the student's current programme, every recorded
 * grade attempt grouped by year and semester, together with the semester QCA,
 * the yearly QCA and the cumulative QCA. It does not store any grades itself:
 * all data is read from the {@link Student}, so the transcript is always
 * up to date.</p>
 *
 * <p>The transcript can be produced as formatted text (for the command line
 * interface) or exported to a CSV file.</p>
 */
public class Transcript {

    private static final String LINE = "=".repeat(78);
    private static final String THIN_LINE = "-".repeat(78);

    private final Student student;

    /**
     * Creates a transcript for the given student.
     *
     * @param student the student the transcript belongs to
     * @throws IllegalArgumentException if the student is null
     */
    public Transcript(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Invalid student");
        }
        this.student = student;
    }

    /**
     * Returns the student this transcript belongs to.
     *
     * @return the student
     */
    public Student getStudent() {
        return student;
    }

    // ------------------------------------------------------------------
    // Text transcript
    // ------------------------------------------------------------------

    /**
     * Builds the full transcript: student details, results for every semester
     * the student has reached, yearly QCA values and the cumulative QCA.
     *
     * @return the formatted transcript
     */
    public String generate() {
        StringBuilder sb = new StringBuilder();
        appendHeader(sb);

        for (int year = 1; year <= student.getYearOfStudy(); year++) {
            int lastSemester = (year == student.getYearOfStudy()) ? student.getSemester() : 2;

            for (int semester = 1; semester <= lastSemester; semester++) {
                appendSemester(sb, year, semester);
            }

            sb.append(String.format("YEAR %d QCA: %.2f%n%n", year, student.calculateYearlyQCA(year)));
        }

        sb.append(LINE).append(System.lineSeparator());
        sb.append(String.format("CUMULATIVE QCA: %.2f%n", student.calculateCumulativeQCA()));
        sb.append(LINE).append(System.lineSeparator());
        return sb.toString();
    }

    /**
     * Builds a transcript for a single semester only.
     *
     * @param year     year of study
     * @param semester semester (1 or 2)
     * @return the formatted semester transcript
     * @throws IllegalArgumentException if the year or semester is invalid
     */
    public String generate(int year, int semester) {
        StringBuilder sb = new StringBuilder();
        appendHeader(sb);
        appendSemester(sb, year, semester);
        sb.append(LINE).append(System.lineSeparator());
        return sb.toString();
    }

    /** Prints the full transcript to the console. */
    public void print() {
        System.out.println(generate());
    }

    private void appendHeader(StringBuilder sb) {
        sb.append(LINE).append(System.lineSeparator());
        sb.append("UNIVERSITY OF LIMERICK - STUDENT TRANSCRIPT").append(System.lineSeparator());
        sb.append(LINE).append(System.lineSeparator());
        sb.append(String.format("Name:       %s%n", student.getName()));
        sb.append(String.format("Student ID: %d%n", student.getStudentID()));
        sb.append(String.format("Programme:  %s (ID %d)%n",
                student.getProgramme().getProgrammeName(), student.getProgrammeID()));
        sb.append(String.format("Current:    Year %d, Semester %d%n",
                student.getYearOfStudy(), student.getSemester()));
        sb.append(LINE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendSemester(StringBuilder sb, int year, int semester) {
        List<GradeAttempt> attempts = sortedAttempts(student.getSemesterGrades(year, semester));

        sb.append(String.format("YEAR %d - SEMESTER %d%n", year, semester));
        sb.append(THIN_LINE).append(System.lineSeparator());

        if (attempts.isEmpty()) {
            sb.append("No results recorded.").append(System.lineSeparator());
        } else {
            sb.append(String.format("%-10s %-30s %7s  %-6s %s%n",
                    "Code", "Module", "Credits", "Grade", "Attempt"));

            for (GradeAttempt attempt : attempts) {
                Module module = attempt.getModule();
                sb.append(String.format("%-10s %-30s %7d  %-6s %s%n",
                        module.getCourseID(),
                        truncate(module.getName(), 30),
                        module.getCredits(),
                        attempt.getGrade(),
                        describe(attempt.getAttemptType())));
            }
        }

        sb.append(String.format("SEMESTER QCA: %.2f%n%n", student.calculateSemesterQCA(year, semester)));
    }

    // ------------------------------------------------------------------
    // CSV export
    // ------------------------------------------------------------------

    /**
     * Exports the transcript to a CSV file with one row per grade attempt.
     * Columns: studentId, year, semester, moduleCode, moduleName, credits,
     * grade, attemptType.
     *
     * @param filePath path of the CSV file to create (overwritten if it exists)
     * @throws IOException if the file cannot be written
     */
    public void saveToCsv(String filePath) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            out.println("studentId,year,semester,moduleCode,moduleName,credits,grade,attemptType");

            for (int year = 1; year <= student.getYearOfStudy(); year++) {
                int lastSemester = (year == student.getYearOfStudy()) ? student.getSemester() : 2;

                for (int semester = 1; semester <= lastSemester; semester++) {
                    for (GradeAttempt attempt : sortedAttempts(student.getSemesterGrades(year, semester))) {
                        Module module = attempt.getModule();
                        out.println(student.getStudentID() + ","
                                + year + ","
                                + semester + ","
                                + csv(module.getCourseID()) + ","
                                + csv(module.getName()) + ","
                                + module.getCredits() + ","
                                + attempt.getGrade() + ","
                                + attempt.getAttemptType());
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private List<GradeAttempt> sortedAttempts(List<GradeAttempt> attempts) {
        attempts.sort(Comparator.comparing((GradeAttempt a) -> a.getModule().getCourseID())
                .thenComparing(a -> a.getAttemptType().ordinal()));
        return attempts;
    }

    private String describe(AttemptType type) {
        switch (type) {
            case ANNUAL_REPEAT:
                return "Annual repeat";
            case LINK_IN_REPEAT:
                return "Link-in repeat";
            default:
                return "Original";
        }
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
