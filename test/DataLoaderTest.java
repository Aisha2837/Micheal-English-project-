import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataLoaderTest {

    private final int deptId = Fixtures.uniqueId();
    private final int progId = Fixtures.uniqueId();
    private final String course1 = "DL" + Fixtures.uniqueId();
    private final String course2 = "DL" + Fixtures.uniqueId();
    private final String facultyId = "F" + Fixtures.uniqueId();

    /** A small, valid data set using IDs that are unique to this test. */
    private List<String> baseData(String... extraLines) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>(List.of(
                "# a comment, ignored",
                "",
                "DEPARTMENT," + deptId + ",Computer Science",
                "PROGRAMME," + progId + ",BSc CS,TAUGHT,UNDERGRADUATE," + deptId,
                "MODULE," + progId + ",1,1," + course1 + ",\"Maths, Part 1\",6",
                "MODULE," + progId + ",1,1," + course2 + ",Databases,9",
                "FACULTY," + facultyId + ",Dr Lee," + course1 + ";" + course2,
                "STUDENT,Ann Murphy," + progId + ",1,1,OK"));
        lines.addAll(List.of(extraLines));
        return lines;
    }

    private RecordSystem load(List<String> lines) {
        RecordSystem system = new RecordSystem();
        DataLoader.loadLines(lines, system);
        return system;
    }

    @Test
    void loadsEveryKindOfRecord() {
        RecordSystem system = load(baseData());

        assertNotNull(system.findDepartment(deptId));
        assertNotNull(system.findProgramme(progId));
        assertNotNull(system.findModule(course1));
        assertNotNull(system.findFaculty(facultyId));
        assertEquals(1, system.getStudents().size());
        assertEquals("Ann Murphy", system.getStudents().get(0).getName());
    }

    @Test
    void modulesAreAttachedToTheirProgrammeAndSemester() {
        RecordSystem system = load(baseData());

        Programme programme = system.findProgramme(progId);
        assertEquals(2, programme.getModules(1, 1).size());
        assertEquals(2, system.getStudents().get(0).getModules().size());
    }

    @Test
    void quotedFieldsWithCommasAreKeptTogether() {
        RecordSystem system = load(baseData());

        assertEquals("Maths, Part 1", system.findModule(course1).getName());
        assertEquals(9, system.findModule(course2).getCredits());
    }

    @Test
    void facultyIsGivenTheirModules() {
        RecordSystem system = load(baseData());

        Faculty lecturer = system.findFaculty(facultyId);
        assertTrue(lecturer.teaches(course1));
        assertTrue(lecturer.teaches(course2));
    }

    @Test
    void gradesAreAppliedToTheStudent() {
        RecordSystem system = load(baseData(
                "GRADE,Ann Murphy," + course1 + ",B2,ORIGINAL," + facultyId + ",OK",
                "GRADE,Ann Murphy," + course1 + ",A1,LINK_IN_REPEAT," + facultyId + ",OK"));

        Student ann = system.getStudents().get(0);
        assertEquals("A1", ann.getGrade(system.findModule(course1)));
        assertEquals(2, ann.getAllGradeAttempts().size());
    }

    @Test
    void rowsMarkedRejectAreSkippedWithoutAWarning() {
        String output = Fixtures.captureOutput(() -> {
            RecordSystem system = load(baseData(
                    "STUDENT,,"+ progId + ",1,1,REJECT",
                    "STUDENT,Eve Year5," + progId + ",5,1,REJECT",
                    "GRADE,Nobody," + course1 + ",A1,ORIGINAL," + facultyId + ",REJECT"));
            assertEquals(1, system.getStudents().size());
        });

        assertFalse(output.contains("Skipped"));
    }

    @Test
    void aBadRowThatShouldHaveWorkedPrintsAWarningAndLoadingContinues() {
        RecordSystem[] holder = new RecordSystem[1];
        String output = Fixtures.captureOutput(() -> holder[0] = load(baseData(
                "STUDENT,Bad Student," + progId + ",9,1,OK",
                "STUDENT,Bob Kelly," + progId + ",1,1,OK")));

        assertTrue(output.contains("Skipped line"));
        assertTrue(output.contains("STUDENT"));
        assertEquals(2, holder[0].getStudents().size());
    }

    @Test
    void aGradeFromALecturerWhoDoesNotTeachTheModuleIsSkipped() {
        String otherFaculty = "F" + Fixtures.uniqueId();
        String output = Fixtures.captureOutput(() -> {
            RecordSystem system = load(baseData(
                    "MODULE," + progId + ",1,2," + "DL" + Fixtures.uniqueId() + ",Other,6",
                    "FACULTY," + otherFaculty + ",Dr Chen,",
                    "GRADE,Ann Murphy," + course1 + ",B2,ORIGINAL," + otherFaculty + ",OK"));
            assertTrue(system.getStudents().get(0).getAllGradeAttempts().isEmpty());
        });

        assertTrue(output.contains("does not teach"));
    }

    @Test
    void aFacultyRowNamingAnUnknownModuleIsReported() {
        String output = Fixtures.captureOutput(() -> load(baseData(
                "FACULTY,F" + Fixtures.uniqueId() + ",Dr Who,NOPE999")));

        assertTrue(output.contains("Skipped line"));
        assertTrue(output.contains("Module not found: NOPE999"));
    }

    @Test
    void aProgrammeInAnUnknownDepartmentIsReported() {
        String output = Fixtures.captureOutput(() -> load(List.of(
                "PROGRAMME," + Fixtures.uniqueId() + ",Lonely,TAUGHT,UNDERGRADUATE,424242")));

        assertTrue(output.contains("Department not found"));
    }

    @Test
    void testDriverCheckRowsAreIgnored() {
        RecordSystem system = load(baseData(
                "QCA,Ann Murphy,1,1,3.0",
                "PROGRESS,Ann Murphy,OK",
                "REVIEW," + progId + ",1"));

        Student ann = system.getStudents().get(0);
        assertEquals(1, ann.getYearOfStudy());
        assertEquals(1, ann.getSemester());
    }

    @Test
    void anEmptyListLoadsNothing() {
        RecordSystem system = load(List.of());

        assertTrue(system.getStudents().isEmpty());
        assertTrue(system.getDepartments().isEmpty());
    }

    @Test
    void aMissingFileIsAnIoException() {
        assertThrows(IOException.class,
                () -> DataLoader.load("no/such/file.csv", new RecordSystem()));
    }

    @Test
    void theRealTestDataFileLoadsCompletely() throws IOException {
        // Loaded only once in this test run: its programme IDs (100, 200) are fixed
        RecordSystem system = new RecordSystem();
        String output = Fixtures.captureOutput(() -> {
            try {
                DataLoader.load("main/testdata.csv", system);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        assertFalse(output.contains("Skipped"), output);
        assertEquals(4, system.getStudents().size());
        assertEquals(3, system.getFaculty().size());
        assertEquals(9, system.getModules().size());
        assertEquals(2, system.getProgrammes().size());
        assertEquals(1, system.getDepartments().size());

        Student ann = system.getStudents().get(0);
        assertEquals("Ann Murphy", ann.getName());
        assertEquals(3.0, ann.calculateCumulativeQCA(), 0.001);
    }

    // parseCsvLine

    @Test
    void parseSplitsOnCommasAndTrims() {
        assertEquals(List.of("a", "b", "c"), DataLoader.parseCsvLine(" a , b,c "));
    }

    @Test
    void parseKeepsCommasInsideQuotes() {
        assertEquals(List.of("x", "Maths, Part 1", "6"),
                DataLoader.parseCsvLine("x,\"Maths, Part 1\",6"));
    }

    @Test
    void parseHandlesEscapedQuotes() {
        assertEquals(List.of("say \"hi\""), DataLoader.parseCsvLine("\"say \"\"hi\"\"\""));
    }

    @Test
    void parseKeepsEmptyFields() {
        assertEquals(List.of("a", "", "c", ""), DataLoader.parseCsvLine("a,,c,"));
        assertEquals(List.of(""), DataLoader.parseCsvLine(""));
    }
}
