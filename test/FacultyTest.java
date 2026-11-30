import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FacultyTest {

    private Module taught;
    private Module notTaught;
    private Student student;
    private RecordSystem system;
    private Faculty lecturer;

    @BeforeEach
    void setUp() {
        system = new RecordSystem();
        taught = system.createModule("TST" + Fixtures.uniqueId(), "Taught Module", 1);
        notTaught = system.createModule("TST" + Fixtures.uniqueId(), "Other Module", 1);
        Programme programme = Fixtures.undergraduateWith(taught, notTaught);
        student = system.createStudent("Ann Murphy", programme, 1, 1);

        lecturer = new Faculty("F001", "Dr Lee");
        lecturer.addModule(taught);
    }

    @Test
    void gettersAndSetter() {
        assertEquals("F001", lecturer.getFacultyID());
        assertEquals("Dr Lee", lecturer.getName());

        lecturer.setName("Dr Chen");

        assertEquals("Dr Chen", lecturer.getName());
        assertEquals("F001 Dr Chen", lecturer.toString());
    }

    @Test
    void invalidFacultyDetailsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Faculty(null, "Dr Lee"));
        assertThrows(IllegalArgumentException.class, () -> new Faculty(" ", "Dr Lee"));
        assertThrows(IllegalArgumentException.class, () -> new Faculty("F1", null));
        assertThrows(IllegalArgumentException.class, () -> new Faculty("F1", ""));
        assertThrows(IllegalArgumentException.class, () -> lecturer.setName(" "));
        assertEquals("Dr Lee", lecturer.getName());
    }

    @Test
    void nullModuleCannotBeAdded() {
        assertThrows(IllegalArgumentException.class, () -> lecturer.addModule(null));
        assertEquals(1, lecturer.getModules().size());
    }

    @Test
    void teachesNullCourseIdIsFalse() {
        assertFalse(lecturer.teaches(null));
    }

    @Test
    void duplicateModuleObjectWithSameCourseIdIsNotAddedTwice() {
        lecturer.addModule(new Module(taught.getCourseID(), "Same code, new object", 6, 1));

        assertEquals(1, lecturer.getModules().size());
    }

    @Test
    void teachesOnlyTheModulesAdded() {
        assertTrue(lecturer.teaches(taught.getCourseID()));
        assertFalse(lecturer.teaches(notTaught.getCourseID()));
        assertFalse(lecturer.teaches("NOPE"));
    }

    @Test
    void addingTheSameModuleTwiceKeepsOneEntry() {
        lecturer.addModule(taught);

        assertEquals(1, lecturer.getModules().size());
    }

    @Test
    void submitResultStoresTheGradeForATaughtModule() {
        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                        "A2", AttemptType.ORIGINAL));

        assertEquals("A2", student.getGrade(taught));
        assertTrue(output.contains("Grade submitted"));
    }

    @Test
    void submitResultIsBlockedForAModuleTheyDoNotTeach() {
        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), notTaught.getCourseID(),
                        "A2", AttemptType.ORIGINAL));

        assertNull(student.getGrade(notTaught));
        assertTrue(output.contains("You don't teach this module"));
    }

    @Test
    void submitResultReportsAnUnknownStudent() {
        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, 999999, taught.getCourseID(),
                        "A2", AttemptType.ORIGINAL));

        assertTrue(output.contains("Module or student not found"));
        assertTrue(student.getAllGradeAttempts().isEmpty());
    }

    @Test
    void submitResultReportsAModuleNotInTheSystem() {
        Module unregistered = Fixtures.module();
        lecturer.addModule(unregistered);

        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), unregistered.getCourseID(),
                        "A2", AttemptType.ORIGINAL));

        assertTrue(output.contains("Module or student not found"));
    }

    @Test
    void submitResultPrintsTheReasonWhenARuleIsBroken() {
        lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                "B2", AttemptType.ORIGINAL);

        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                        "A1", AttemptType.ORIGINAL));

        assertTrue(output.contains("Grade not submitted: Original grade already exists"));
        assertFalse(output.contains("Grade submitted"));
        assertEquals("B2", student.getGrade(taught));
        assertEquals(1, student.getAttemptedGrades(taught).size());
    }

    @Test
    void submitResultPrintsTheReasonForAnInvalidGrade() {
        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                        "Z9", AttemptType.ORIGINAL));

        assertTrue(output.contains("Grade not submitted"));
        assertTrue(student.getAllGradeAttempts().isEmpty());
    }

    @Test
    void submitResultPrintsTheReasonForAnIneligibleRepeat() {
        lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                "B2", AttemptType.ORIGINAL);

        String output = Fixtures.captureOutput(() ->
                lecturer.submitResult(system, student.getStudentID(), taught.getCourseID(),
                        "A1", AttemptType.ANNUAL_REPEAT));

        assertTrue(output.contains("Grade not submitted: Student not eligible for annual repeat"));
    }

    @Test
    void lookUpTranscriptPrintsTheStudentsTranscript() {
        String output = Fixtures.captureOutput(() ->
                lecturer.lookUpTranscript(system, student.getStudentID()));

        assertTrue(output.contains("Ann Murphy"));
        assertTrue(output.contains("CUMULATIVE QCA"));
    }

    @Test
    void lookUpTranscriptReportsAnUnknownStudent() {
        String output = Fixtures.captureOutput(() -> lecturer.lookUpTranscript(system, 999999));

        assertTrue(output.contains("Student not found"));
    }
}
