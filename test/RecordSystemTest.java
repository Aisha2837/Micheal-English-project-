import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecordSystemTest {

    @Test
    void createdStudentCanBeFoundById() {
        RecordSystem system = new RecordSystem();

        Student student = system.createStudent("Ann", Fixtures.undergraduate(), 1, 1);

        assertSame(student, system.findStudent(student.getStudentID()));
        assertEquals("Ann", student.getName());
    }

    @Test
    void createdModuleCanBeFoundByCourseId() {
        RecordSystem system = new RecordSystem();

        Module module = system.createModule("CS4013", "Software Dev", 9, 2);

        assertSame(module, system.findModule("CS4013"));
        assertEquals("Software Dev", module.getName());
        assertEquals(9, module.getCredits());
        assertEquals(2, module.getSemester());
    }

    @Test
    void moduleWithoutCreditsDefaultsToSix() {
        RecordSystem system = new RecordSystem();

        assertEquals(6, system.createModule("CS1000", "Default", 1).getCredits());
    }

    @Test
    void creatingTheSameCourseIdTwiceReturnsTheExistingModule() {
        RecordSystem system = new RecordSystem();
        Module first = system.createModule("DUP100", "First", 6, 1);

        Module[] second = new Module[1];
        String output = Fixtures.captureOutput(() ->
                second[0] = system.createModule("DUP100", "Second", 12, 2));

        assertSame(first, second[0]);
        assertTrue(output.contains("Module code already exists: DUP100"));
        assertEquals("First", second[0].getName());
        assertSame(first, system.findModule("DUP100"));
    }

    @Test
    void invalidModuleIsNotRegistered() {
        RecordSystem system = new RecordSystem();

        assertThrows(IllegalArgumentException.class, () -> system.createModule(null, "Name", 1));
        assertThrows(IllegalArgumentException.class, () -> system.createModule("", "Name", 1));
        assertThrows(IllegalArgumentException.class, () -> system.createModule("CS1", "Name", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> system.createModule("CS1", "Name", 6, 3));
        assertNull(system.findModule("CS1"));
        assertNull(system.findModule(null));
    }

    @Test
    void invalidStudentIsNotRegistered() {
        RecordSystem system = new RecordSystem();

        assertThrows(IllegalArgumentException.class,
                () -> system.createStudent(" ", Fixtures.undergraduate(), 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> system.createStudent("Ann", Fixtures.undergraduate(), 9, 1));
    }

    @Test
    void invalidStudentDoesNotUseUpAStudentId() {
        RecordSystem system = new RecordSystem();
        Student first = system.createStudent("Ann", Fixtures.undergraduate(), 1, 1);
        assertThrows(IllegalArgumentException.class,
                () -> system.createStudent("", Fixtures.undergraduate(), 1, 1));

        Student second = system.createStudent("Bob", Fixtures.undergraduate(), 1, 1);

        assertEquals(first.getStudentID() + 1, second.getStudentID());
    }

    @Test
    void studentsHaveDifferentIds() {
        RecordSystem system = new RecordSystem();
        Programme programme = Fixtures.undergraduate();

        Student a = system.createStudent("Ann", programme, 1, 1);
        Student b = system.createStudent("Bob", programme, 1, 1);

        assertNotEquals(a.getStudentID(), b.getStudentID());
        assertSame(a, system.findStudent(a.getStudentID()));
        assertSame(b, system.findStudent(b.getStudentID()));
    }

    @Test
    void unknownIdsReturnNull() {
        RecordSystem system = new RecordSystem();

        assertNull(system.findStudent(123456));
        assertNull(system.findModule("NOPE"));
    }

    @Test
    void separateSystemsDoNotShareRecords() {
        RecordSystem one = new RecordSystem();
        RecordSystem two = new RecordSystem();

        one.createModule("CS4013", "Software Dev", 1);

        assertNull(two.findModule("CS4013"));
    }
}
