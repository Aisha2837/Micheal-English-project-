import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GradeTest {

    @Test
    void qualityPointsMatchTheUlScale() {
        assertEquals(4.00, Grade.A1.getQualityPoints());
        assertEquals(3.60, Grade.A2.getQualityPoints());
        assertEquals(3.20, Grade.B1.getQualityPoints());
        assertEquals(3.00, Grade.B2.getQualityPoints());
        assertEquals(2.80, Grade.B3.getQualityPoints());
        assertEquals(2.60, Grade.C1.getQualityPoints());
        assertEquals(2.40, Grade.C2.getQualityPoints());
        assertEquals(2.00, Grade.C3.getQualityPoints());
        assertEquals(1.60, Grade.D1.getQualityPoints());
        assertEquals(0.00, Grade.F.getQualityPoints());
    }

    @Test
    void failAndNoGradeCountTowardsQca() {
        assertTrue(Grade.F.countsTowardsQCA());
        assertTrue(Grade.NG.countsTowardsQCA());
    }

    @Test
    void passAndNotPassedDoNotCountTowardsQca() {
        assertFalse(Grade.P.countsTowardsQCA());
        assertFalse(Grade.N.countsTowardsQCA());
    }

    @Test
    void gradeAttemptNormalisesCase() {
        Module module = Fixtures.module();
        Programme programme = Fixtures.undergraduateWith(module);

        GradeAttempt attempt = new GradeAttempt(module, " b2 ", 1, 1, programme, AttemptType.ORIGINAL);

        assertEquals("B2", attempt.getGrade());
    }

    @Test
    void gradeAttemptRejectsBadInput() {
        Module module = Fixtures.module();
        Programme programme = Fixtures.undergraduateWith(module);

        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(module, "Z9", 1, 1, programme, AttemptType.ORIGINAL));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(module, "", 1, 1, programme, AttemptType.ORIGINAL));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(null, "B2", 1, 1, programme, AttemptType.ORIGINAL));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(module, "B2", 5, 1, programme, AttemptType.ORIGINAL));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(module, "B2", 1, 3, programme, AttemptType.ORIGINAL));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeAttempt(module, "B2", 1, 1, programme, null));
    }
}
