import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentTest {

    @Test
    void reviewProgressionReturnsOnlyStudentsOnThatProgramme() {
        Department dept = Fixtures.department();
        Programme bsc = new Programme(Fixtures.uniqueId(), "BSc", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        Programme msc = new Programme(Fixtures.uniqueId(), "MSc", ProgrammeType.TAUGHT,
                ProgrammeLevel.POSTGRADUATE, dept);
        dept.addProgramme(bsc);
        dept.addProgramme(msc);

        Student ann = new Student("Ann", bsc, 1, 1);
        Student bob = new Student("Bob", bsc, 2, 1);
        Student dan = new Student("Dan", msc, 1, 1);

        List<Student> result = dept.reviewProgression(bsc.getProgrammeID(), List.of(ann, bob, dan));

        assertEquals(2, result.size());
        assertTrue(result.contains(ann));
        assertTrue(result.contains(bob));
        assertFalse(result.contains(dan));
    }

    @Test
    void reviewProgressionOfAnUnknownProgrammeIsEmpty() {
        Department dept = Fixtures.department();

        String output = Fixtures.captureOutput(() -> assertTrue(
                dept.reviewProgression(999999, List.of()).isEmpty()));

        assertTrue(output.contains("Programme ID does not exist"));
    }

    @Test
    void reviewProgressionWithNoStudentsIsEmpty() {
        Department dept = Fixtures.department();
        Programme programme = new Programme(Fixtures.uniqueId(), "BSc", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        dept.addProgramme(programme);

        assertTrue(dept.reviewProgression(programme.getProgrammeID(), List.of()).isEmpty());
    }

    @Test
    void invalidDepartmentDetailsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Department(0, "CS"));
        assertThrows(IllegalArgumentException.class, () -> new Department(-1, "CS"));
        assertThrows(IllegalArgumentException.class, () -> new Department(1, null));
        assertThrows(IllegalArgumentException.class, () -> new Department(1, "  "));
    }

    @Test
    void gettersReturnTheDetailsAndProgrammesInIdOrder() {
        Department dept = new Department(5, "Computer Science");
        Programme lowerId = new Programme(Fixtures.uniqueId(), "Lower", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        Programme higherId = new Programme(Fixtures.uniqueId(), "Higher", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        dept.addProgramme(higherId);   // added out of order on purpose
        dept.addProgramme(lowerId);

        assertEquals(5, dept.getDepartmentID());
        assertEquals("Computer Science", dept.getName());
        assertEquals(List.of(lowerId, higherId), dept.getProgrammes());
    }

    @Test
    void nullProgrammeCannotBeAdded() {
        Department dept = Fixtures.department();

        assertThrows(IllegalArgumentException.class, () -> dept.addProgramme(null));
    }

    @Test
    void reviewProgressionRejectsANullStudentCollection() {
        Department dept = Fixtures.department();
        Programme programme = new Programme(Fixtures.uniqueId(), "BSc", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        dept.addProgramme(programme);

        assertThrows(IllegalArgumentException.class,
                () -> dept.reviewProgression(programme.getProgrammeID(), null));
    }

    @Test
    void addingTheSameProgrammeTwiceIsReported() {
        Department dept = Fixtures.department();
        Programme programme = new Programme(Fixtures.uniqueId(), "BSc", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept);
        dept.addProgramme(programme);

        String output = Fixtures.captureOutput(() -> dept.addProgramme(programme));

        assertTrue(output.contains("Programme ID already exists"));
    }
}
