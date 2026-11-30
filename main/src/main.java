import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test driver for the student records system.
 *
 * Reads a CSV test-data file (default: main/testdata.csv), builds the departments,
 * programmes, modules, students and faculty it describes, runs every row and
 * compares the outcome with the expected result written in the file.
 * Transcripts are printed and exported to the output folder.
 *
 * Usage: java main [path/to/testdata.csv]
 */
public class main {

    private main() {
    }

    private static final String DEFAULT_DATA = "main/testdata.csv";
    private static final String OUTPUT_DIR = "output";

    private static int passed = 0;
    private static int failed = 0;

    // Everything built from the CSV file
    private static final RecordSystem system = new RecordSystem();
    private static final Map<Integer, Department> departments = new LinkedHashMap<>();
    private static final Map<Integer, Programme> programmes = new LinkedHashMap<>();
    private static final Map<String, Faculty> faculty = new LinkedHashMap<>();
    private static final Map<String, Student> students = new LinkedHashMap<>();

    /**
     * Loads the CSV test data, runs every row, prints the transcripts and
     * exits with 0 if every check passed (1 if any failed, 2 if the file
     * could not be read).
     *
     * @param args optional path to a CSV data file (default main/testdata.csv)
     * @throws IOException if a transcript CSV cannot be written
     */
    public static void main(String[] args) throws IOException {
        String path = args.length > 0 ? args[0] : DEFAULT_DATA;
        if (!new File(path).exists() && new File("testdata.csv").exists()) {
            path = "testdata.csv";
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(path));
        } catch (IOException e) {
            System.out.println("Cannot read test data file: " + path);
            System.out.println("Run from the project root, or pass the path as an argument.");
            System.exit(2);
            return;
        }

        System.out.println("Reading test data from " + path + "\n");

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            List<String> f = parseCsvLine(line);
            try {
                runRow(f);
            } catch (RuntimeException e) {
                fail("line " + lineNumber + " (" + f.get(0) + ") could not be run: " + e);
            }
        }

        printTranscripts();

        System.out.println("\n==============================");
        System.out.println(passed + " passed, " + failed + " failed");
        System.out.println("==============================");
        System.exit(failed == 0 ? 0 : 1);
    }

    // Row handling

    private static void runRow(List<String> f) {
        switch (f.get(0).toUpperCase()) {
            case "DEPARTMENT": addDepartment(f); break;
            case "PROGRAMME":  addProgramme(f);  break;
            case "MODULE":     addModule(f);     break;
            case "FACULTY":    addFaculty(f);    break;
            case "STUDENT":    addStudent(f);    break;
            case "GRADE":      submitGrade(f);   break;
            case "QCA":        checkQca(f);      break;
            case "PROGRESS":   progress(f);      break;
            case "REVIEW":     review(f);        break;
            default:
                fail("unknown row type: " + f.get(0));
        }
    }

    private static void addDepartment(List<String> f) {
        int id = Integer.parseInt(f.get(1));
        departments.put(id, new Department(id, f.get(2)));
    }

    private static void addProgramme(List<String> f) {
        int id = Integer.parseInt(f.get(1));
        Department dept = departments.get(Integer.parseInt(f.get(5)));
        Programme programme = new Programme(id, f.get(2),
                ProgrammeType.valueOf(f.get(3)), ProgrammeLevel.valueOf(f.get(4)), dept);
        dept.addProgramme(programme);
        programmes.put(id, programme);
    }

    private static void addModule(List<String> f) {
        Programme programme = programmes.get(Integer.parseInt(f.get(1)));
        int year = Integer.parseInt(f.get(2));
        int semester = Integer.parseInt(f.get(3));
        String courseID = f.get(4);

        // The record system creates and registers the module (or returns the existing one)
        Module module = system.createModule(courseID, f.get(5), Integer.parseInt(f.get(6)), semester);
        programme.addModule((year - 1) * 2 + semester, module);
    }

    private static void addFaculty(List<String> f) {
        Faculty member = new Faculty(f.get(1), f.get(2));
        for (String courseID : f.get(3).split(";")) {
            member.addModule(system.findModule(courseID.trim()));
        }
        faculty.put(member.getFacultyID(), member);
    }

    private static void addStudent(List<String> f) {
        String name = f.get(1);
        Programme programme = programmes.get(Integer.parseInt(f.get(2)));
        boolean expectOk = expectOk(f.get(5));

        String error = null;
        try {
            Student student = system.createStudent(name, programme,
                    Integer.parseInt(f.get(3)), Integer.parseInt(f.get(4)));
            students.put(name, student);
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }

        verify("STUDENT [" + name + "] prog " + f.get(2) + " year " + f.get(3)
                + " sem " + f.get(4), error == null, expectOk, error);
    }

    private static void submitGrade(List<String> f) {
        String name = f.get(1);
        String courseID = f.get(2);
        String grade = f.get(3);
        AttemptType type = AttemptType.valueOf(f.get(4));
        Faculty lecturer = faculty.get(f.get(5));
        boolean expectOk = expectOk(f.get(6));

        Student student = students.get(name);
        int studentID = student == null ? 99999 : student.getStudentID();
        int before = student == null ? 0 : student.getAllGradeAttempts().size();

        String error = null;
        try {
            lecturer.submitResult(system, studentID, courseID, grade, type);
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }

        // Faculty prints and returns for some problems (not their module, unknown student),
        // so compare the student's attempts before and after instead of relying on exceptions.
        int after = student == null ? 0 : student.getAllGradeAttempts().size();
        boolean accepted = after > before;

        verify("GRADE " + name + " " + courseID + " " + grade + " " + type
                + " by " + f.get(5), accepted, expectOk, error);
    }

    private static void checkQca(List<String> f) {
        Student student = students.get(f.get(1));
        int year = Integer.parseInt(f.get(2));
        int semester = Integer.parseInt(f.get(3));
        double expected = Double.parseDouble(f.get(4));

        double actual = year == 0
                ? student.calculateCumulativeQCA()
                : student.calculateSemesterQCA(year, semester);

        String what = year == 0 ? "cumulative" : "year " + year + " sem " + semester;
        boolean ok = Math.abs(actual - expected) < 0.001;
        report(ok, "QCA " + f.get(1) + " " + what + ": expected " + expected + ", got "
                + String.format("%.3f", actual));
    }

    private static void progress(List<String> f) {
        Student student = students.get(f.get(1));
        boolean expectOk = expectOk(f.get(2));
        String error = null;
        try {
            student.progressSemester();
        } catch (IllegalStateException | IllegalArgumentException e) {
            error = e.getMessage();
        }
        verify("PROGRESS " + f.get(1) + " now year " + student.getYearOfStudy()
                + " sem " + student.getSemester(), error == null, expectOk, error);
    }

    private static void review(List<String> f) {
        int programmeID = Integer.parseInt(f.get(1));
        int expected = Integer.parseInt(f.get(2));

        // Any department can answer; use the programme's own if it exists
        Programme programme = programmes.get(programmeID);
        Department dept = programme != null
                ? programme.getDepartment()
                : departments.values().iterator().next();

        int actual = dept.reviewProgression(programmeID, students.values()).size();
        report(actual == expected, "REVIEW programme " + programmeID
                + ": expected " + expected + " students, got " + actual);
    }

    // Output

    private static void printTranscripts() throws IOException {
        System.out.println("\n\n########## TRANSCRIPTS ##########");
        new File(OUTPUT_DIR).mkdirs();

        for (Student student : students.values()) {
            Transcript transcript = new Transcript(student);
            transcript.print();

            String file = OUTPUT_DIR + "/transcript_" + student.getStudentID() + ".csv";
            transcript.saveToCsv(file);
            System.out.println("Saved " + file);
        }
    }

    // Helpers

    private static boolean expectOk(String value) {
        return value.equalsIgnoreCase("OK");
    }

    /** Passes when what happened matches what the CSV expected. */
    private static void verify(String label, boolean accepted, boolean expectOk, String reason) {
        String outcome = accepted ? "accepted" : "rejected" + (reason != null ? " (" + reason + ")" : "");
        report(accepted == expectOk, label + " -> " + outcome + ", expected "
                + (expectOk ? "OK" : "REJECT"));
    }

    private static void report(boolean ok, String message) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + message);
        } else {
            fail(message);
        }
    }

    private static void fail(String message) {
        failed++;
        System.out.println("FAIL  " + message);
    }

    /** Splits one CSV line, honouring "quoted, fields" and "" escaped quotes. */
    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }
}
