import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Locale;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Drives the menu with typed input and checks what it prints and what changes.
 */
class MenuTest {

    private RecordSystem system;
    private Department department;
    private Programme programme;
    private Module module1;
    private Module module2;
    private Student ann;
    private Faculty lecturer;

    @BeforeAll
    static void useEnglishNumberFormat() {
        Locale.setDefault(Locale.ENGLISH);
    }

    @BeforeEach
    void setUp() {
        system = new RecordSystem();
        department = system.createDepartment(Fixtures.uniqueId(), "Computer Science");
        programme = system.createProgramme(Fixtures.uniqueId(), "BSc Computer Science",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, department.getDepartmentID());

        module1 = system.createModule("MNA" + Fixtures.uniqueId(), "Intro to Programming", 1);
        module2 = system.createModule("MNB" + Fixtures.uniqueId(), "Databases", 2);
        programme.addModule(1, module1);
        programme.addModule(2, module2);

        ann = system.createStudent("Ann Murphy", programme, 1, 1);
        lecturer = system.createFaculty("F" + Fixtures.uniqueId(), "Dr Lee");
        lecturer.addModule(module1);
    }

    /** Runs the menu with the given lines typed in, and returns everything it printed. */
    private String run(String... typed) {
        Scanner in = new Scanner(String.join("\n", typed) + "\n");
        return Fixtures.captureOutput(() -> new Menu(system, in).run());
    }

    // Main menu

    @Test
    void exitEndsTheProgram() {
        String output = run("0");

        assertTrue(output.contains("MAIN MENU"));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void runningOutOfInputEndsTheProgramInsteadOfHanging() {
        String output = Fixtures.captureOutput(() -> new Menu(system, new Scanner("")).run());

        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void invalidMainMenuChoiceIsRejectedAndTheMenuContinues() {
        String output = run("9", "abc", "", "0");

        assertTrue(output.contains("Please enter 0, 1, 2 or 3."));
        assertTrue(output.contains("Goodbye."));
    }

    // Student

    @Test
    void studentLoginListsStudentsAndWelcomesTheStudent() {
        String output = run("1", String.valueOf(ann.getStudentID()), "0", "0");

        assertTrue(output.contains("Ann Murphy"));
        assertTrue(output.contains("Welcome, Ann Murphy."));
        assertTrue(output.contains("STUDENT MENU"));
    }

    @Test
    void studentLoginRejectsUnknownAndNonNumericIds() {
        String output = run("1", "99999", "1", "abc", "0");

        assertEquals(2, output.split("No student with that ID.", -1).length - 1);
        assertFalse(output.contains("STUDENT MENU"));
    }

    @Test
    void blankStudentIdGoesBack() {
        String output = run("1", "", "0");

        assertFalse(output.contains("Welcome"));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void studentCanViewTheirTranscript() {
        String output = run("1", String.valueOf(ann.getStudentID()), "1", "0", "0");

        assertTrue(output.contains("STUDENT TRANSCRIPT"));
        assertTrue(output.contains("Name:       Ann Murphy"));
        assertTrue(output.contains("CUMULATIVE QCA"));
    }

    @Test
    void studentSeesTheirModulesAndWhetherTheyAreGraded() {
        ann.submitGrade(module1, "B2");

        String output = run("1", String.valueOf(ann.getStudentID()), "2", "0", "0");

        assertTrue(output.contains(module1.getCourseID()));
        assertTrue(output.contains("grade B2"));
    }

    @Test
    void studentWithNoGradesSeesNotGradedYet() {
        String output = run("1", String.valueOf(ann.getStudentID()), "2", "0", "0");

        assertTrue(output.contains("not graded yet"));
    }

    @Test
    void studentCanViewTheirQca() {
        ann.submitGrade(module1, "A1");

        String output = run("1", String.valueOf(ann.getStudentID()), "3", "0", "0");

        assertTrue(output.contains("Semester QCA (Year 1, Semester 1): 4.00"));
        assertTrue(output.contains("Year 1 QCA: 4.00"));
        assertTrue(output.contains("Cumulative QCA: 4.00"));
    }

    @Test
    void studentCanExportTheirTranscript() {
        String path = "output/transcript_" + ann.getStudentID() + ".csv";
        File file = new File(path);
        try {
            String output = run("1", String.valueOf(ann.getStudentID()), "4", "0", "0");

            assertTrue(output.contains("Transcript saved to " + path));
            assertTrue(file.exists());
        } finally {
            file.delete();
        }
    }

    @Test
    void invalidStudentMenuChoiceIsRejected() {
        String output = run("1", String.valueOf(ann.getStudentID()), "9", "0", "0");

        assertTrue(output.contains("Please enter 0, 1, 2, 3 or 4."));
    }

    // Faculty

    @Test
    void facultyLoginRejectsAnUnknownId() {
        String output = run("2", "NOPE", "0");

        assertTrue(output.contains("No faculty member with that ID."));
        assertFalse(output.contains("FACULTY MENU"));
    }

    @Test
    void facultyLoginWelcomesTheLecturer() {
        String output = run("2", lecturer.getFacultyID(), "0", "0");

        assertTrue(output.contains("Welcome, Dr Lee."));
        assertTrue(output.contains("FACULTY MENU"));
    }

    @Test
    void facultyCanListTheirModules() {
        String output = run("2", lecturer.getFacultyID(), "1", "0", "0");

        assertTrue(output.contains(module1.getCourseID()));
        assertTrue(output.contains("Intro to Programming"));
    }

    @Test
    void facultyCanLookUpAStudentsTranscript() {
        String output = run("2", lecturer.getFacultyID(), "2",
                String.valueOf(ann.getStudentID()), "0", "0");

        assertTrue(output.contains("STUDENT TRANSCRIPT"));
        assertTrue(output.contains("Ann Murphy"));
    }

    @Test
    void lookingUpAnUnknownStudentSaysSo() {
        String output = run("2", lecturer.getFacultyID(), "2", "99999", "0", "0");

        assertTrue(output.contains("Student not found"));
    }

    @Test
    void facultyCanSubmitAGrade() {
        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID(), "B2", "1", "0", "0");

        assertTrue(output.contains("Grade submitted"));
        assertEquals("B2", ann.getGrade(module1));
    }

    @Test
    void facultyCanSubmitARepeatGrade() {
        ann.submitGrade(module1, "F");

        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID(), "A1", "2", "0", "0");

        assertTrue(output.contains("Grade submitted"));
        assertEquals("C3", ann.getGrade(module1));
    }

    @Test
    void submittingABrokenRuleShowsTheReason() {
        ann.submitGrade(module1, "B2");

        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID(), "A1", "1", "0", "0");

        assertTrue(output.contains("Grade not submitted: Original grade already exists"));
        assertEquals("B2", ann.getGrade(module1));
    }

    @Test
    void facultyCannotGradeAModuleTheyDoNotTeach() {
        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module2.getCourseID(), "B2", "1", "0", "0");

        assertTrue(output.contains("You don't teach this module"));
        assertTrue(ann.getAllGradeAttempts().isEmpty());
    }

    @Test
    void submittingWithANonNumericStudentIdDoesNothing() {
        String output = run("2", lecturer.getFacultyID(), "3", "abc", "0", "0");

        assertTrue(output.contains("\"abc\" is not a whole number."));
        assertTrue(ann.getAllGradeAttempts().isEmpty());
    }

    @Test
    void submittingWithAnInvalidAttemptTypeDoesNothing() {
        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID(), "B2", "7", "0", "0");

        assertTrue(output.contains("Not a valid attempt type"));
        assertTrue(ann.getAllGradeAttempts().isEmpty());
    }

    @Test
    void submittingAnInvalidGradeShowsAMessageAndStoresNothing() {
        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID(), "Z9", "1", "0", "0");

        assertTrue(output.contains("Grade not submitted"));
        assertTrue(ann.getAllGradeAttempts().isEmpty());
    }

    @Test
    void inputEndingInTheMiddleOfAFormIsHandled() {
        // The input stops after the module code is typed
        String output = run("2", lecturer.getFacultyID(), "3",
                String.valueOf(ann.getStudentID()), module1.getCourseID());

        assertTrue(output.contains("Goodbye."));
        assertTrue(ann.getAllGradeAttempts().isEmpty());
    }

    // Department

    @Test
    void departmentMenuListsProgrammesWithStudentCounts() {
        String output = run("3", "1", "0", "0");

        assertTrue(output.contains("DEPARTMENT MENU - Computer Science"));
        assertTrue(output.contains("BSc Computer Science"));
        assertTrue(output.contains("1 student(s)"));
    }

    @Test
    void departmentCanReviewAProgrammesStudents() {
        String output = run("3", "2", String.valueOf(programme.getProgrammeID()), "0", "0");

        assertTrue(output.contains("Ann Murphy"));
        assertTrue(output.contains("Year 1, Sem 1"));
    }

    @Test
    void reviewingAProgrammeWithNoStudentsSaysSo() {
        Programme empty = system.createProgramme(Fixtures.uniqueId(), "Empty Programme",
                ProgrammeType.TAUGHT, ProgrammeLevel.POSTGRADUATE, department.getDepartmentID());

        String output = run("3", "2", String.valueOf(empty.getProgrammeID()), "0", "0");

        assertTrue(output.contains("No students to show for that programme."));
    }

    @Test
    void departmentCanListAllStudents() {
        String output = run("3", "3", "0", "0");

        assertTrue(output.contains("Ann Murphy"));
        assertTrue(output.contains("QCA 0.00"));
    }

    @Test
    void departmentCanMoveAStudentToTheNextSemester() {
        String output = run("3", "4", String.valueOf(ann.getStudentID()), "0", "0");

        assertTrue(output.contains("Ann Murphy is now in Year 1, Semester 2."));
        assertEquals(2, ann.getSemester());
    }

    @Test
    void movingAStudentPastTheirFinalSemesterIsRefused() {
        Programme pg = system.createProgramme(Fixtures.uniqueId(), "MSc Data Science",
                ProgrammeType.TAUGHT, ProgrammeLevel.POSTGRADUATE, department.getDepartmentID());
        Student dan = system.createStudent("Dan Walsh", pg, 1, 2);

        String output = run("3", "4", String.valueOf(dan.getStudentID()), "0", "0");

        assertTrue(output.contains("Cannot progress Dan Walsh: Final semester reached"));
        assertEquals(2, dan.getSemester());
    }

    @Test
    void movingAnUnknownStudentIsRefused() {
        String output = run("3", "4", "99999", "0", "0");

        assertTrue(output.contains("No student with that ID."));
    }

    @Test
    void departmentCannotMoveAStudentFromAnotherDepartment() {
        Department other = system.createDepartment(Fixtures.uniqueId(), "Physics");
        Programme otherProgramme = system.createProgramme(Fixtures.uniqueId(), "BSc Physics",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, other.getDepartmentID());
        Student physicist = system.createStudent("Pat Physics", otherProgramme, 1, 1);

        String output = run("3", String.valueOf(department.getDepartmentID()), "4",
                String.valueOf(physicist.getStudentID()), "0", "0");

        assertTrue(output.contains("That student is not in this department."));
        assertEquals(1, physicist.getSemester());
    }

    @Test
    void departmentCanAddANewStudent() {
        String output = run("3", "5", "Zoe Test", String.valueOf(programme.getProgrammeID()),
                "1", "1", "0", "0");

        assertTrue(output.contains("Student created: Zoe Test"));
        assertEquals(2, system.getStudents().size());
    }

    @Test
    void addingAStudentWithBadDetailsShowsTheReason() {
        String output = run("3", "5", "Zoe Test", String.valueOf(programme.getProgrammeID()),
                "9", "1", "0", "0");

        assertTrue(output.contains("Student not created: Invalid year of study"));
        assertEquals(1, system.getStudents().size());
    }

    @Test
    void addingAStudentToAnUnknownProgrammeIsRefused() {
        String output = run("3", "5", "Zoe Test", "99999", "0", "0");

        assertTrue(output.contains("That programme is not in this department."));
        assertEquals(1, system.getStudents().size());
    }

    @Test
    void addingAStudentWithABlankNameShowsTheReason() {
        String output = run("3", "5", "", String.valueOf(programme.getProgrammeID()),
                "1", "1", "0", "0");

        assertTrue(output.contains("Student not created: Invalid student name"));
    }

    @Test
    void departmentMenuWithNoDepartmentsSaysSo() {
        system = new RecordSystem();

        String output = run("3", "0");

        assertTrue(output.contains("There are no departments loaded."));
    }

    @Test
    void severalDepartmentsAskWhichOne() {
        Department other = system.createDepartment(Fixtures.uniqueId(), "Physics");

        String output = run("3", String.valueOf(other.getDepartmentID()), "0", "0");

        assertTrue(output.contains("Departments:"));
        assertTrue(output.contains("DEPARTMENT MENU - Physics"));
    }

    @Test
    void anUnknownDepartmentIdIsRefused() {
        system.createDepartment(Fixtures.uniqueId(), "Physics");

        String output = run("3", "99999", "0");

        assertTrue(output.contains("No department with that ID."));
        assertFalse(output.contains("DEPARTMENT MENU"));
    }

    @Test
    void invalidDepartmentMenuChoiceIsRejected() {
        String output = run("3", "9", "0", "0");

        assertTrue(output.contains("Please enter 0, 1, 2, 3, 4 or 5."));
    }
}
