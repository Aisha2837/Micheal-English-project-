import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * The terminal menu for the student records system.
 *
 * The user picks a role (student, faculty member or department), logs in with
 * an ID, and then chooses actions from a numbered menu. All input comes from
 * the Scanner and all output goes to System.out. The menu ends when the user
 * chooses "Exit" or when the input runs out.
 */
public class Menu {

    private static final String OUTPUT_DIR = "output";

    private final RecordSystem system;
    private final Scanner in;

    /**
     * Creates a menu for a record system.
     *
     * @param system the record system holding all the data
     * @param in     where the user's typed input comes from
     */
    public Menu(RecordSystem system, Scanner in) {
        this.system = system;
        this.in = in;
    }

    /** Runs the main menu until the user exits or the input ends. */
    public void run() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("   UNIVERSITY OF LIMERICK - STUDENT RECORDS");
        System.out.println("==============================================");

        while (true) {
            System.out.println();
            System.out.println("MAIN MENU");
            System.out.println("  1. Student");
            System.out.println("  2. Faculty member");
            System.out.println("  3. Department");
            System.out.println("  0. Exit");

            String choice = ask("Choose an option: ");
            if (choice == null || choice.equals("0")) {
                break;
            }

            switch (choice) {
                case "1": studentLogin(); break;
                case "2": facultyLogin(); break;
                case "3": departmentMenu(); break;
                default:  System.out.println("Please enter 0, 1, 2 or 3."); break;
            }
        }

        System.out.println("Goodbye.");
    }

    // Student

    private void studentLogin() {
        System.out.println();
        System.out.println("Students:");
        for (Student s : system.getStudents()) {
            System.out.printf("  %-4d %s%n", s.getStudentID(), s.getName());
        }

        String text = ask("Enter your student ID (blank to go back): ");
        if (text == null || text.isEmpty()) {
            return;
        }

        Student student = parseInt(text) == null ? null : system.findStudent(parseInt(text));
        if (student == null) {
            System.out.println("No student with that ID.");
            return;
        }

        System.out.println("Welcome, " + student.getName() + ".");
        studentMenu(student);
    }

    private void studentMenu(Student student) {
        while (true) {
            System.out.println();
            System.out.println("STUDENT MENU - " + student.getName());
            System.out.println("  1. View my transcript");
            System.out.println("  2. View my modules this semester");
            System.out.println("  3. View my QCA");
            System.out.println("  4. Export my transcript to CSV");
            System.out.println("  0. Log out");

            String choice = ask("Choose an option: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1": new Transcript(student).print(); break;
                case "2": showModules(student); break;
                case "3": showQca(student); break;
                case "4": exportTranscript(student); break;
                default:  System.out.println("Please enter 0, 1, 2, 3 or 4."); break;
            }
        }
    }

    private void showModules(Student student) {
        System.out.println();
        System.out.println("Modules for Year " + student.getYearOfStudy()
                + ", Semester " + student.getSemester() + ":");

        List<Module> modules = student.getModules();
        if (modules.isEmpty()) {
            System.out.println("  (no modules)");
        }
        for (Module module : modules) {
            String grade = student.getGrade(module);
            System.out.printf("  %-8s %-30s %2d credits  %s%n", module.getCourseID(),
                    module.getName(), module.getCredits(),
                    grade == null ? "not graded yet" : "grade " + grade);
        }
    }

    private void showQca(Student student) {
        System.out.println();
        System.out.printf("Semester QCA (Year %d, Semester %d): %.2f%n", student.getYearOfStudy(),
                student.getSemester(),
                student.calculateSemesterQCA(student.getYearOfStudy(), student.getSemester()));
        System.out.printf("Year %d QCA: %.2f%n", student.getYearOfStudy(),
                student.calculateYearlyQCA(student.getYearOfStudy()));
        System.out.printf("Cumulative QCA: %.2f%n", student.calculateCumulativeQCA());
    }

    private void exportTranscript(Student student) {
        new File(OUTPUT_DIR).mkdirs();
        String path = OUTPUT_DIR + "/transcript_" + student.getStudentID() + ".csv";
        try {
            new Transcript(student).saveToCsv(path);
            System.out.println("Transcript saved to " + path);
        } catch (IOException e) {
            System.out.println("Could not save the transcript: " + e.getMessage());
        }
    }

    // Faculty

    private void facultyLogin() {
        System.out.println();
        System.out.println("Faculty members:");
        for (Faculty f : system.getFaculty()) {
            System.out.printf("  %-6s %s%n", f.getFacultyID(), f.getName());
        }

        String id = ask("Enter your faculty ID (blank to go back): ");
        if (id == null || id.isEmpty()) {
            return;
        }

        Faculty lecturer = system.findFaculty(id);
        if (lecturer == null) {
            System.out.println("No faculty member with that ID.");
            return;
        }

        System.out.println("Welcome, " + lecturer.getName() + ".");
        facultyMenu(lecturer);
    }

    private void facultyMenu(Faculty lecturer) {
        while (true) {
            System.out.println();
            System.out.println("FACULTY MENU - " + lecturer.getName());
            System.out.println("  1. List the modules I teach");
            System.out.println("  2. Look up a student's transcript");
            System.out.println("  3. Submit a grade");
            System.out.println("  0. Log out");

            String choice = ask("Choose an option: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1": listTaughtModules(lecturer); break;
                case "2": lookUpTranscript(lecturer); break;
                case "3": submitGrade(lecturer); break;
                default:  System.out.println("Please enter 0, 1, 2 or 3."); break;
            }
        }
    }

    private void listTaughtModules(Faculty lecturer) {
        System.out.println();
        if (lecturer.getModules().isEmpty()) {
            System.out.println("You do not teach any modules.");
        }
        for (Module module : lecturer.getModules()) {
            System.out.printf("  %-8s %s%n", module.getCourseID(), module.getName());
        }
    }

    private void lookUpTranscript(Faculty lecturer) {
        Integer studentID = askInt("Student ID: ");
        if (studentID != null) {
            lecturer.lookUpTranscript(system, studentID);
        }
    }

    private void submitGrade(Faculty lecturer) {
        Integer studentID = askInt("Student ID: ");
        if (studentID == null) {
            return;
        }

        String courseID = ask("Module code (e.g. CS1001): ");
        if (courseID == null) {
            return;
        }

        String grade = ask("Grade (A1, A2, B1, B2, B3, C1, C2, C3, D1, F, NG, P, N): ");
        if (grade == null) {
            return;
        }

        AttemptType type = askAttemptType();
        if (type == null) {
            return;
        }

        lecturer.submitResult(system, studentID, courseID, grade, type);
    }

    private AttemptType askAttemptType() {
        System.out.println("Attempt type:");
        System.out.println("  1. Original");
        System.out.println("  2. Annual repeat");
        System.out.println("  3. Link-in repeat");

        String choice = ask("Choose 1, 2 or 3: ");
        if (choice == null) {
            return null;
        }
        switch (choice) {
            case "1": return AttemptType.ORIGINAL;
            case "2": return AttemptType.ANNUAL_REPEAT;
            case "3": return AttemptType.LINK_IN_REPEAT;
            default:
                System.out.println("Not a valid attempt type; nothing was submitted.");
                return null;
        }
    }

    // Department

    private void departmentMenu() {
        Department department = chooseDepartment();
        if (department == null) {
            return;
        }

        while (true) {
            System.out.println();
            System.out.println("DEPARTMENT MENU - " + department.getName());
            System.out.println("  1. List programmes");
            System.out.println("  2. Review a programme's students");
            System.out.println("  3. List all students");
            System.out.println("  4. Move a student to the next semester");
            System.out.println("  5. Add a new student");
            System.out.println("  0. Back");

            String choice = ask("Choose an option: ");
            if (choice == null || choice.equals("0")) {
                return;
            }

            switch (choice) {
                case "1": listProgrammes(department); break;
                case "2": reviewProgramme(department); break;
                case "3": listStudents(system.getStudents()); break;
                case "4": progressStudent(department); break;
                case "5": addStudent(department); break;
                default:  System.out.println("Please enter 0, 1, 2, 3, 4 or 5."); break;
            }
        }
    }

    private Department chooseDepartment() {
        List<Department> departments = system.getDepartments();
        if (departments.isEmpty()) {
            System.out.println("There are no departments loaded.");
            return null;
        }
        if (departments.size() == 1) {
            return departments.get(0);
        }

        System.out.println();
        System.out.println("Departments:");
        for (Department d : departments) {
            System.out.printf("  %-4d %s%n", d.getDepartmentID(), d.getName());
        }

        Integer id = askInt("Department ID: ");
        if (id == null) {
            return null;
        }
        Department department = system.findDepartment(id);
        if (department == null) {
            System.out.println("No department with that ID.");
        }
        return department;
    }

    private void listProgrammes(Department department) {
        System.out.println();
        for (Programme p : department.getProgrammes()) {
            int count = department.reviewProgression(p.getProgrammeID(), system.getStudents()).size();
            System.out.printf("  %-4d %-26s %-14s %-9s %d student(s)%n", p.getProgrammeID(),
                    p.getProgrammeName(), p.getProgrammeLevel(), p.getProgrammeType(), count);
        }
    }

    private void reviewProgramme(Department department) {
        listProgrammes(department);
        Integer programmeID = askInt("Programme ID to review: ");
        if (programmeID == null) {
            return;
        }

        List<Student> students = department.reviewProgression(programmeID, system.getStudents());
        if (students.isEmpty()) {
            System.out.println("No students to show for that programme.");
        } else {
            listStudents(students);
        }
    }

    private void listStudents(List<Student> students) {
        System.out.println();
        if (students.isEmpty()) {
            System.out.println("  (no students)");
        }
        for (Student s : students) {
            System.out.printf("  %-4d %-20s %-24s Year %d, Sem %d   QCA %.2f%n", s.getStudentID(),
                    s.getName(), s.getProgramme().getProgrammeName(), s.getYearOfStudy(),
                    s.getSemester(), s.calculateCumulativeQCA());
        }
    }

    private void progressStudent(Department department) {
        Integer studentID = askInt("Student ID: ");
        if (studentID == null) {
            return;
        }

        Student student = system.findStudent(studentID);
        if (student == null) {
            System.out.println("No student with that ID.");
            return;
        }
        if (student.getProgramme().getDepartment() != department) {
            System.out.println("That student is not in this department.");
            return;
        }

        try {
            student.progressSemester();
            System.out.println(student.getName() + " is now in Year " + student.getYearOfStudy()
                    + ", Semester " + student.getSemester() + ".");
        } catch (IllegalStateException e) {
            System.out.println("Cannot progress " + student.getName() + ": " + e.getMessage());
        }
    }

    private void addStudent(Department department) {
        listProgrammes(department);

        String name = ask("Student name: ");
        if (name == null) {
            return;
        }
        Integer programmeID = askInt("Programme ID: ");
        if (programmeID == null) {
            return;
        }
        Programme programme = system.findProgramme(programmeID);
        if (programme == null || programme.getDepartment() != department) {
            System.out.println("That programme is not in this department.");
            return;
        }
        Integer year = askInt("Year of study: ");
        if (year == null) {
            return;
        }
        Integer semester = askInt("Semester (1 or 2): ");
        if (semester == null) {
            return;
        }

        try {
            Student student = system.createStudent(name, programme, year, semester);
            System.out.println("Student created: " + student.getName()
                    + " (ID " + student.getStudentID() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Student not created: " + e.getMessage());
        }
    }

    // Input helpers

    /** Prints the prompt and reads one line. Returns null when the input has run out. */
    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            return null;
        }
        return in.nextLine().trim();
    }

    /** Asks for a whole number. Returns null (after saying why) if the answer is not one. */
    private Integer askInt(String prompt) {
        String text = ask(prompt);
        if (text == null) {
            return null;
        }
        Integer value = parseInt(text);
        if (value == null) {
            System.out.println("\"" + text + "\" is not a whole number.");
        }
        return value;
    }

    private Integer parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
