import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads a CSV data file into a {@link RecordSystem}.
 *
 * The file uses the same format as main/testdata.csv. The DEPARTMENT,
 * PROGRAMME, MODULE, FACULTY, STUDENT and GRADE rows are loaded. The QCA,
 * PROGRESS and REVIEW rows are checks for the test driver ({@link main}) and
 * are ignored here. Rows the file marks as REJECT (they exist to test that bad
 * data is refused) are skipped silently; any other row that cannot be loaded
 * prints a warning and is skipped.
 */
public final class DataLoader {

    private DataLoader() {
    }

    /**
     * Reads a CSV file and loads it into the record system.
     *
     * @param path   path of the CSV file
     * @param system the record system to fill
     * @throws IOException if the file cannot be read
     */
    public static void load(String path, RecordSystem system) throws IOException {
        loadLines(Files.readAllLines(Paths.get(path)), system);
    }

    /**
     * Loads CSV lines into the record system.
     *
     * @param lines  the lines of a CSV data file
     * @param system the record system to fill
     */
    public static void loadLines(List<String> lines, RecordSystem system) {
        Map<String, Student> studentsByName = new HashMap<>();

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }

            List<String> f = parseCsvLine(line);
            boolean expectedToFail = expectsReject(f);
            try {
                loadRow(f, system, studentsByName);
            } catch (RuntimeException e) {
                if (!expectedToFail) {
                    System.out.println("Skipped line " + lineNumber + " (" + f.get(0) + "): "
                            + e.getMessage());
                }
            }
        }
    }

    private static void loadRow(List<String> f, RecordSystem system,
                                Map<String, Student> studentsByName) {
        switch (f.get(0).toUpperCase()) {
            case "DEPARTMENT":
                system.createDepartment(Integer.parseInt(f.get(1)), f.get(2));
                break;

            case "PROGRAMME":
                system.createProgramme(Integer.parseInt(f.get(1)), f.get(2),
                        ProgrammeType.valueOf(f.get(3)), ProgrammeLevel.valueOf(f.get(4)),
                        Integer.parseInt(f.get(5)));
                break;

            case "MODULE":
                addModule(f, system);
                break;

            case "FACULTY":
                addFaculty(f, system);
                break;

            case "STUDENT":
                Student student = system.createStudent(f.get(1),
                        system.findProgramme(Integer.parseInt(f.get(2))),
                        Integer.parseInt(f.get(3)), Integer.parseInt(f.get(4)));
                studentsByName.put(f.get(1), student);
                break;

            case "GRADE":
                addGrade(f, system, studentsByName);
                break;

            default:
                // QCA, PROGRESS and REVIEW rows are checks for the test driver
                break;
        }
    }

    private static void addModule(List<String> f, RecordSystem system) {
        Programme programme = system.findProgramme(Integer.parseInt(f.get(1)));
        if (programme == null) {
            throw new IllegalArgumentException("Programme not found");
        }
        int year = Integer.parseInt(f.get(2));
        int semester = Integer.parseInt(f.get(3));

        Module module = system.createModule(f.get(4), f.get(5), Integer.parseInt(f.get(6)), semester);
        programme.addModule((year - 1) * 2 + semester, module);
    }

    private static void addFaculty(List<String> f, RecordSystem system) {
        Faculty member = system.createFaculty(f.get(1), f.get(2));
        for (String courseID : f.get(3).split(";")) {
            Module module = system.findModule(courseID.trim());
            if (module == null) {
                throw new IllegalArgumentException("Module not found: " + courseID.trim());
            }
            member.addModule(module);
        }
    }

    private static void addGrade(List<String> f, RecordSystem system,
                                 Map<String, Student> studentsByName) {
        Student student = studentsByName.get(f.get(1));
        Module module = system.findModule(f.get(2));
        Faculty lecturer = system.findFaculty(f.get(5));

        if (student == null || module == null || lecturer == null) {
            throw new IllegalArgumentException("Student, module or faculty not found");
        }
        if (!lecturer.teaches(f.get(2))) {
            throw new IllegalArgumentException(lecturer.getName() + " does not teach " + f.get(2));
        }
        student.submitGrade(module, f.get(3), AttemptType.valueOf(f.get(4)));
    }

    /** A STUDENT row has its expected result in column 5, a GRADE row in column 6. */
    private static boolean expectsReject(List<String> f) {
        String type = f.get(0).toUpperCase();
        int column = type.equals("STUDENT") ? 5 : type.equals("GRADE") ? 6 : -1;
        return column >= 0 && f.size() > column && f.get(column).equalsIgnoreCase("REJECT");
    }

    /**
     * Splits one CSV line into fields, honouring "quoted, fields" and "" as an
     * escaped quote. Fields are trimmed.
     *
     * @param line one line of a CSV file
     * @return the fields on that line
     */
    public static List<String> parseCsvLine(String line) {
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
