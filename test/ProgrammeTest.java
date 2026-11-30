import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProgrammeTest {

    @Test
    void undergraduateLastsFourYears() {
        Programme programme = Fixtures.undergraduate();

        assertEquals(4, programme.getDuration());
        assertEquals(8, programme.getTotalSemester());
    }

    @Test
    void postgraduateLastsOneYear() {
        Programme programme = Fixtures.postgraduate();

        assertEquals(1, programme.getDuration());
        assertEquals(2, programme.getTotalSemester());
    }

    @Test
    void programmeLevelIsLookedUpById() {
        Programme programme = Fixtures.undergraduate();

        assertEquals(ProgrammeLevel.UNDERGRADUATE, Programme.getLevel(programme.getProgrammeID()));
    }

    @Test
    void duplicateProgrammeIdIsRejected() {
        Programme existing = Fixtures.undergraduate();

        assertThrows(IllegalArgumentException.class, () -> new Programme(existing.getProgrammeID(),
                "Other", ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, Fixtures.department()));
    }

    @Test
    void invalidConstructorArgumentsAreRejected() {
        Department dept = Fixtures.department();

        assertThrows(IllegalArgumentException.class, () -> new Programme(0, "X",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, dept));
        assertThrows(IllegalArgumentException.class, () -> new Programme(Fixtures.uniqueId(), " ",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, dept));
        assertThrows(IllegalArgumentException.class, () -> new Programme(Fixtures.uniqueId(), "X",
                null, ProgrammeLevel.UNDERGRADUATE, dept));
        assertThrows(IllegalArgumentException.class, () -> new Programme(Fixtures.uniqueId(), "X",
                ProgrammeType.TAUGHT, null, dept));
        assertThrows(IllegalArgumentException.class, () -> new Programme(Fixtures.uniqueId(), "X",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, null));
    }

    @Test
    void modulesAreFoundByYearAndSemester() {
        Programme programme = Fixtures.undergraduate();
        Module year1Sem2 = Fixtures.module();
        Module year2Sem1 = Fixtures.module();
        programme.addModule(2, year1Sem2);
        programme.addModule(3, year2Sem1);

        assertEquals(1, programme.getModules(1, 2).size());
        assertSame(year1Sem2, programme.getModules(1, 2).get(0));
        assertSame(year2Sem1, programme.getModules(2, 1).get(0));
        assertTrue(programme.getModules(1, 1).isEmpty());
    }

    @Test
    void duplicateModuleInSameSemesterIsRejected() {
        Programme programme = Fixtures.undergraduate();
        Module module = Fixtures.module();
        programme.addModule(1, module);

        assertThrows(IllegalArgumentException.class, () -> programme.addModule(1, module));
    }

    @Test
    void invalidSemestersAndModulesAreRejected() {
        Programme programme = Fixtures.undergraduate();

        assertThrows(IllegalArgumentException.class, () -> programme.addModule(0, Fixtures.module()));
        assertThrows(IllegalArgumentException.class, () -> programme.addModule(9, Fixtures.module()));
        assertThrows(IllegalArgumentException.class, () -> programme.addModule(1, null));
        assertThrows(IllegalArgumentException.class, () -> programme.getModules(1, 3));
        assertThrows(IllegalArgumentException.class, () -> programme.getModules(5, 1));
    }

    @Test
    void removedModuleIsNoLongerListed() {
        Module module = Fixtures.module();
        Programme programme = Fixtures.undergraduateWith(module);

        programme.removeModule(1, module);

        assertTrue(programme.getModules(1).isEmpty());
    }

    @Test
    void returnedModuleListIsACopy() {
        Module module = Fixtures.module();
        Programme programme = Fixtures.undergraduateWith(module);

        programme.getModules(1).clear();

        assertEquals(1, programme.getModules(1).size());
    }

    @Test
    void finalSemesterIsDetected() {
        Programme programme = Fixtures.undergraduate();

        assertTrue(programme.isFinalSemester(8));
        assertFalse(programme.isFinalSemester(7));
        assertThrows(IllegalArgumentException.class, () -> programme.isFinalSemester(9));
    }
}
