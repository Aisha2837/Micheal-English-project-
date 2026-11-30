import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    private Module m1;
    private Module m2;
    private Programme programme;
    private Student student;

    @BeforeEach
    void setUp() {
        m1 = Fixtures.module();
        m2 = Fixtures.module();
        programme = Fixtures.undergraduateWith(m1, m2);
        student = new Student("Ann Murphy", programme, 1, 1);
    }

    // Construction and validation

    @Test
    void newStudentIsEnrolledInTheSemestersModules() {
        assertEquals(2, student.getModules().size());
        assertTrue(student.getModules().contains(m1));
        assertTrue(student.getModules().contains(m2));
    }

    @Test
    void studentIdsAreUnique() {
        Student other = new Student("Bob Kelly", programme, 1, 1);

        assertNotEquals(student.getStudentID(), other.getStudentID());
    }

    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Student(null, programme, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Student("  ", programme, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Student("X", null, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Student("X", programme, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Student("X", programme, 5, 1));
        assertThrows(IllegalArgumentException.class, () -> new Student("X", programme, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Student("X", programme, 1, 3));
    }

    @Test
    void postgraduateCannotBeInYearTwo() {
        Programme pg = Fixtures.postgraduate();

        assertThrows(IllegalArgumentException.class, () -> new Student("X", pg, 2, 1));
    }

    // Grades

    @Test
    void originalGradeIsRecorded() {
        student.submitGrade(m1, "B2");

        assertEquals("B2", student.getGrade(m1));
        assertNull(student.getGrade(m2));
    }

    @Test
    void gradeIsCaseInsensitive() {
        student.submitGrade(m1, "b2");

        assertEquals("B2", student.getGrade(m1));
    }

    @Test
    void secondOriginalGradeIsRejected() {
        student.submitGrade(m1, "B2");

        assertThrows(IllegalArgumentException.class, () -> student.submitGrade(m1, "A1"));
        assertEquals(1, student.getAttemptedGrades(m1).size());
    }

    @Test
    void gradeForModuleStudentIsNotEnrolledInIsRejected() {
        Module other = Fixtures.module();

        assertThrows(IllegalArgumentException.class, () -> student.submitGrade(other, "B2"));
    }

    @Test
    void invalidGradeIsRejectedAndNotStored() {
        assertThrows(IllegalArgumentException.class, () -> student.submitGrade(m1, "Z9"));
        assertTrue(student.getAttemptedGrades(m1).isEmpty());
    }

    @Test
    void nullModuleAndNullAttemptTypeAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> student.submitGrade(null, "B2"));
        assertThrows(IllegalArgumentException.class, () -> student.submitGrade(m1, "B2", null));
    }

    @Test
    void repeatWithoutAnOriginalIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> student.submitGrade(m1, "B2", AttemptType.LINK_IN_REPEAT));
        assertThrows(IllegalArgumentException.class,
                () -> student.submitGrade(m1, "B2", AttemptType.ANNUAL_REPEAT));
    }

    @Test
    void annualRepeatIsOnlyAllowedAfterF_NG_orD1() {
        for (String failing : new String[]{"F", "NG", "D1"}) {
            Module module = Fixtures.module();
            Programme p = Fixtures.undergraduateWith(module);
            Student s = new Student("Repeater " + failing, p, 1, 1);

            s.submitGrade(module, failing);

            assertDoesNotThrow(() -> s.submitGrade(module, "B1", AttemptType.ANNUAL_REPEAT),
                    "annual repeat should be allowed after " + failing);
        }
    }

    @Test
    void annualRepeatAfterAPassingGradeIsRejected() {
        student.submitGrade(m1, "C3");

        assertThrows(IllegalArgumentException.class,
                () -> student.submitGrade(m1, "A1", AttemptType.ANNUAL_REPEAT));
    }

    @Test
    void annualRepeatGradeIsCappedAtC3() {
        student.submitGrade(m1, "F");
        student.submitGrade(m1, "A1", AttemptType.ANNUAL_REPEAT);

        assertEquals("C3", student.getGrade(m1));
    }

    @Test
    void countedGradeCapsOnlyAnnualRepeats() {
        student.submitGrade(m1, "F");
        student.submitGrade(m1, "A1", AttemptType.ANNUAL_REPEAT);
        student.submitGrade(m1, "A2", AttemptType.LINK_IN_REPEAT);

        java.util.List<GradeAttempt> attempts = student.getAttemptedGrades(m1);

        assertEquals("F", student.getCountedGrade(attempts.get(0)));
        assertEquals("C3", student.getCountedGrade(attempts.get(1)));
        assertEquals("A2", student.getCountedGrade(attempts.get(2)));
    }

    @Test
    void annualRepeatBelowC3IsNotRaised() {
        student.submitGrade(m1, "F");
        student.submitGrade(m1, "D1", AttemptType.ANNUAL_REPEAT);

        assertEquals("D1", student.getGrade(m1));
    }

    @Test
    void linkInRepeatKeepsTheBetterGrade() {
        student.submitGrade(m1, "B2");
        student.submitGrade(m1, "A1", AttemptType.LINK_IN_REPEAT);
        assertEquals("A1", student.getGrade(m1));

        student.submitGrade(m2, "B2");
        student.submitGrade(m2, "C1", AttemptType.LINK_IN_REPEAT);
        assertEquals("B2", student.getGrade(m2));
    }

    @Test
    void everyAttemptIsKeptInTheHistory() {
        student.submitGrade(m1, "F");
        student.submitGrade(m1, "A1", AttemptType.ANNUAL_REPEAT);

        assertEquals(2, student.getAttemptedGrades(m1).size());
        assertEquals(2, student.getAllGradeAttempts().size());
    }

    // QCA

    @Test
    void semesterQcaIsCreditWeighted() {
        student.submitGrade(m1, "A1");  // 4.0
        student.submitGrade(m2, "C3");  // 2.0

        assertEquals(3.0, student.calculateSemesterQCA(1, 1), 0.001);
    }

    @Test
    void qcaUsesTheEffectiveGradeAfterARepeat() {
        student.submitGrade(m1, "F");
        student.submitGrade(m1, "A1", AttemptType.ANNUAL_REPEAT);  // capped to C3 = 2.0
        student.submitGrade(m2, "B2");                              // 3.0

        assertEquals(2.5, student.calculateSemesterQCA(1, 1), 0.001);
    }

    @Test
    void passAndNotPassedAreLeftOutOfQca() {
        student.submitGrade(m1, "P");
        student.submitGrade(m2, "B3");

        assertEquals(2.8, student.calculateSemesterQCA(1, 1), 0.001);
    }

    @Test
    void qcaIsZeroWhenNothingCounts() {
        assertEquals(0.0, student.calculateSemesterQCA(1, 1));
        assertEquals(0.0, student.calculateYearlyQCA(1));
        assertEquals(0.0, student.calculateCumulativeQCA());
    }

    @Test
    void qcaWithDifferentCreditsIsWeightedByCredits() {
        Module big = new Module("BIG" + Fixtures.uniqueId(), "Big", 12, 1);
        Module small = new Module("SML" + Fixtures.uniqueId(), "Small", 6, 1);
        Programme p = Fixtures.undergraduateWith(big, small);
        Student s = new Student("Weighted", p, 1, 1);

        s.submitGrade(big, "A1");    // 4.0 * 12
        s.submitGrade(small, "F");   // 0.0 * 6

        assertEquals(48.0 / 18.0, s.calculateSemesterQCA(1, 1), 0.001);
    }

    @Test
    void yearlyAndCumulativeQcaCombineSemesters() {
        Module sem2Module = Fixtures.module();
        programme.addModule(2, sem2Module);

        student.submitGrade(m1, "A1");
        student.submitGrade(m2, "A1");
        student.progressSemester();
        student.submitGrade(sem2Module, "C3");

        // (4.0*6 + 4.0*6 + 2.0*6) / 18
        double expected = 60.0 / 18.0;
        assertEquals(expected, student.calculateYearlyQCA(1), 0.001);
        assertEquals(expected, student.calculateCumulativeQCA(), 0.001);
    }

    @Test
    void semesterGradesAreFilteredByYearAndSemester() {
        student.submitGrade(m1, "B2");

        assertEquals(1, student.getSemesterGrades(1, 1).size());
        assertEquals(0, student.getSemesterGrades(1, 2).size());
        assertEquals(1, student.getYearlyGrades(1).size());
        assertThrows(IllegalArgumentException.class, () -> student.getSemesterGrades(9, 1));
        assertThrows(IllegalArgumentException.class, () -> student.getSemesterGrades(1, 3));
    }

    // Progression and programme changes

    @Test
    void progressingMovesFromSemesterOneToTwoThenToNextYear() {
        Module sem2Module = Fixtures.module();
        Module year2Module = Fixtures.module();
        programme.addModule(2, sem2Module);
        programme.addModule(3, year2Module);

        student.progressSemester();
        assertEquals(1, student.getYearOfStudy());
        assertEquals(2, student.getSemester());
        assertEquals(java.util.List.of(sem2Module), student.getModules());

        student.progressSemester();
        assertEquals(2, student.getYearOfStudy());
        assertEquals(1, student.getSemester());
        assertEquals(java.util.List.of(year2Module), student.getModules());
    }

    @Test
    void progressingPastTheFinalSemesterIsRejected() {
        Programme pg = Fixtures.postgraduate();
        Student s = new Student("Dan Walsh", pg, 1, 2);

        assertThrows(IllegalStateException.class, s::progressSemester);
        assertEquals(1, s.getYearOfStudy());
        assertEquals(2, s.getSemester());
    }

    @Test
    void changingProgrammeReEnrolsModules() {
        Module other = Fixtures.module();
        Programme second = Fixtures.undergraduateWith(other);

        student.changeProgramme(second, 1, 1);

        assertSame(second, student.getProgramme());
        assertEquals(java.util.List.of(other), student.getModules());
    }

    @Test
    void changingToAnInvalidProgrammeLeavesStudentUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> student.changeProgramme(null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> student.changeProgramme(Fixtures.postgraduate(), 2, 1));

        assertSame(programme, student.getProgramme());
        assertEquals(2, student.getModules().size());
    }

    @Test
    void gradesFromAnotherProgrammeAreIgnored() {
        student.submitGrade(m1, "B2");
        Programme second = Fixtures.undergraduateWith(m1);

        student.changeProgramme(second, 1, 1);

        assertNull(student.getGrade(m1));
        assertEquals(0.0, student.calculateCumulativeQCA());
    }

    // Module management

    @Test
    void addAndRemoveModule() {
        Module extra = Fixtures.module();

        student.addModule(extra);
        student.addModule(extra);   // second add is ignored
        assertEquals(3, student.getModules().size());

        student.removeModule(extra);
        assertEquals(2, student.getModules().size());

        assertThrows(IllegalArgumentException.class, () -> student.addModule(null));
        assertThrows(IllegalArgumentException.class, () -> student.removeModule(null));
    }

    @Test
    void settersValidateInput() {
        student.setName("New Name");
        assertEquals("New Name", student.getName());

        assertThrows(IllegalArgumentException.class, () -> student.setName(" "));
    }
}
