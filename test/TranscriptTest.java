import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class TranscriptTest {

    @BeforeAll
    static void useEnglishNumberFormat() {
        // Transcript uses String.format, which follows the default locale (3.00 vs 3,00)
        Locale.setDefault(Locale.ENGLISH);
    }

    private Student studentWithGrades(Module a, Module b) {
        Programme programme = Fixtures.undergraduateWith(a, b);
        Student student = new Student("Ann Murphy", programme, 1, 1);
        student.submitGrade(a, "A1");
        student.submitGrade(b, "C3");
        return student;
    }

    @Test
    void nullStudentIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Transcript(null));
    }

    @Test
    void transcriptKnowsItsStudent() {
        Student student = new Student("Ann", Fixtures.undergraduate(), 1, 1);

        assertSame(student, new Transcript(student).getStudent());
    }

    @Test
    void generatedTranscriptShowsStudentModulesAndQca() {
        Module a = new Module("AAA" + Fixtures.uniqueId(), "Algorithms", 6, 1);
        Module b = new Module("BBB" + Fixtures.uniqueId(), "Databases", 6, 1);
        Student student = studentWithGrades(a, b);

        String text = new Transcript(student).generate();

        assertTrue(text.contains("Ann Murphy"));
        assertTrue(text.contains(a.getCourseID()));
        assertTrue(text.contains("Databases"));
        assertTrue(text.contains("SEMESTER QCA: 3.00"));
        assertTrue(text.contains("YEAR 1 QCA: 3.00"));
        assertTrue(text.contains("CUMULATIVE QCA: 3.00"));
    }

    @Test
    void semesterWithoutResultsIsMarked() {
        Student student = new Student("Ann", Fixtures.undergraduate(), 1, 1);

        String text = new Transcript(student).generate();

        assertTrue(text.contains("No results recorded."));
        assertTrue(text.contains("CUMULATIVE QCA: 0.00"));
    }

    @Test
    void attemptTypesAreDescribed() {
        Module module = Fixtures.module();
        Programme programme = Fixtures.undergraduateWith(module);
        Student student = new Student("Ann", programme, 1, 1);
        student.submitGrade(module, "F");
        student.submitGrade(module, "B1", AttemptType.ANNUAL_REPEAT);

        String text = new Transcript(student).generate();

        assertTrue(text.contains("Original"));
        assertTrue(text.contains("Annual repeat"));
    }

    @Test
    void annualRepeatIsShownAsTheCappedGrade() {
        Module module = new Module("REP" + Fixtures.uniqueId(), "Repeated Module", 6, 1);
        Programme programme = Fixtures.undergraduateWith(module);
        Student student = new Student("Ann", programme, 1, 1);
        student.submitGrade(module, "F");
        student.submitGrade(module, "A1", AttemptType.ANNUAL_REPEAT);

        String text = new Transcript(student).generate();

        assertTrue(text.contains("Annual repeat"));
        assertFalse(text.contains("A1"), "raw repeat grade should not be shown");
        assertTrue(text.contains("C3"));
        assertTrue(text.contains("SEMESTER QCA: 2.00"));
    }

    @Test
    void linkInRepeatKeepsItsAwardedGrade() {
        Module module = new Module("LNK" + Fixtures.uniqueId(), "Linked Module", 6, 1);
        Programme programme = Fixtures.undergraduateWith(module);
        Student student = new Student("Ann", programme, 1, 1);
        student.submitGrade(module, "B2");
        student.submitGrade(module, "A1", AttemptType.LINK_IN_REPEAT);

        String text = new Transcript(student).generate();

        assertTrue(text.contains("A1"));
    }

    @Test
    void singleSemesterTranscriptRejectsBadInput() {
        Student student = new Student("Ann", Fixtures.undergraduate(), 1, 1);
        Transcript transcript = new Transcript(student);

        assertDoesNotThrow(() -> transcript.generate(1, 1));
        assertThrows(IllegalArgumentException.class, () -> transcript.generate(9, 1));
        assertThrows(IllegalArgumentException.class, () -> transcript.generate(1, 3));
    }

    @Test
    void csvExportHasHeaderAndOneRowPerAttempt(@TempDir Path dir) throws IOException {
        Module a = new Module("AAA" + Fixtures.uniqueId(), "Algorithms", 6, 1);
        Module b = new Module("BBB" + Fixtures.uniqueId(), "Databases", 6, 1);
        Student student = studentWithGrades(a, b);
        Path file = dir.resolve("transcript.csv");

        new Transcript(student).saveToCsv(file.toString());

        List<String> lines = Files.readAllLines(file);
        assertEquals("studentId,year,semester,moduleCode,moduleName,credits,grade,attemptType",
                lines.get(0));
        assertEquals(3, lines.size());
        assertEquals(student.getStudentID() + ",1,1," + a.getCourseID()
                + ",Algorithms,6,A1,ORIGINAL", lines.get(1));
    }

    @Test
    void csvExportUsesTheCappedGradeForAnnualRepeats(@TempDir Path dir) throws IOException {
        Module module = new Module("CAP" + Fixtures.uniqueId(), "Capped", 6, 1);
        Programme programme = Fixtures.undergraduateWith(module);
        Student student = new Student("Ann", programme, 1, 1);
        student.submitGrade(module, "F");
        student.submitGrade(module, "A1", AttemptType.ANNUAL_REPEAT);
        Path file = dir.resolve("transcript.csv");

        new Transcript(student).saveToCsv(file.toString());

        List<String> lines = Files.readAllLines(file);
        assertTrue(lines.get(2).endsWith(",6,C3,ANNUAL_REPEAT"));
    }

    @Test
    void csvExportQuotesModuleNamesContainingCommas(@TempDir Path dir) throws IOException {
        Module module = new Module("MTH" + Fixtures.uniqueId(), "Maths, Part 1", 6, 1);
        Programme programme = Fixtures.undergraduateWith(module);
        Student student = new Student("Ann", programme, 1, 1);
        student.submitGrade(module, "B2");
        Path file = dir.resolve("transcript.csv");

        new Transcript(student).saveToCsv(file.toString());

        assertTrue(Files.readAllLines(file).get(1).contains("\"Maths, Part 1\""));
    }

    @Test
    void csvExportToAnImpossiblePathFails(@TempDir Path dir) {
        Student student = new Student("Ann", Fixtures.undergraduate(), 1, 1);
        String badPath = dir.resolve("missing-folder").resolve("t.csv").toString();

        assertThrows(IOException.class, () -> new Transcript(student).saveToCsv(badPath));
    }
}
