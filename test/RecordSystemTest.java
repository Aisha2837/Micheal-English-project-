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
    void createdFacultyCanBeFoundById() {
        RecordSystem system = new RecordSystem();

        Faculty lecturer = system.createFaculty("F900", "Dr Lee");

        assertSame(lecturer, system.findFaculty("F900"));
    }

    @Test
    void duplicateOrInvalidFacultyIsRejected() {
        RecordSystem system = new RecordSystem();
        system.createFaculty("F900", "Dr Lee");

        assertThrows(IllegalArgumentException.class, () -> system.createFaculty("F900", "Dr Chen"));
        assertThrows(IllegalArgumentException.class, () -> system.createFaculty(" ", "Dr Chen"));
        assertEquals("Dr Lee", system.findFaculty("F900").getName());
        assertEquals(1, system.getFaculty().size());
    }

    @Test
    void createdDepartmentCanBeFoundById() {
        RecordSystem system = new RecordSystem();

        Department dept = system.createDepartment(7, "Physics");

        assertSame(dept, system.findDepartment(7));
        assertEquals("Physics", dept.getName());
        assertEquals(7, dept.getDepartmentID());
    }

    @Test
    void duplicateOrInvalidDepartmentIsRejected() {
        RecordSystem system = new RecordSystem();
        system.createDepartment(7, "Physics");

        assertThrows(IllegalArgumentException.class, () -> system.createDepartment(7, "Chemistry"));
        assertThrows(IllegalArgumentException.class, () -> system.createDepartment(0, "Chemistry"));
        assertThrows(IllegalArgumentException.class, () -> system.createDepartment(8, " "));
        assertEquals(1, system.getDepartments().size());
    }

    @Test
    void createdProgrammeIsRegisteredAndAddedToItsDepartment() {
        RecordSystem system = new RecordSystem();
        Department dept = system.createDepartment(Fixtures.uniqueId(), "Physics");
        int id = Fixtures.uniqueId();

        Programme programme = system.createProgramme(id, "BSc Physics", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept.getDepartmentID());

        assertSame(programme, system.findProgramme(id));
        assertSame(dept, programme.getDepartment());
        assertEquals(java.util.List.of(programme), dept.getProgrammes());
    }

    @Test
    void programmeInAnUnknownDepartmentIsRejectedAndNotRegistered() {
        RecordSystem system = new RecordSystem();
        int id = Fixtures.uniqueId();

        assertThrows(IllegalArgumentException.class, () -> system.createProgramme(id, "Lonely",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, 424242));

        assertNull(system.findProgramme(id));
        assertTrue(system.getProgrammes().isEmpty());
    }

    @Test
    void duplicateProgrammeIdIsRejected() {
        RecordSystem system = new RecordSystem();
        Department dept = system.createDepartment(Fixtures.uniqueId(), "Physics");
        int id = Fixtures.uniqueId();
        system.createProgramme(id, "BSc Physics", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, dept.getDepartmentID());

        assertThrows(IllegalArgumentException.class, () -> system.createProgramme(id, "Again",
                ProgrammeType.TAUGHT, ProgrammeLevel.UNDERGRADUATE, dept.getDepartmentID()));
        assertEquals(1, system.getProgrammes().size());
    }

    @Test
    void listsAreSortedAndAreCopies() {
        RecordSystem system = new RecordSystem();
        system.createModule("CS3", "Three", 1);
        system.createModule("CS1", "One", 1);
        system.createModule("CS2", "Two", 1);
        system.createFaculty("F2", "B");
        system.createFaculty("F1", "A");
        system.createDepartment(9, "Nine");
        system.createDepartment(3, "Three");
        Programme programme = Fixtures.undergraduate();
        Student first = system.createStudent("Ann", programme, 1, 1);
        Student second = system.createStudent("Bob", programme, 1, 1);

        assertEquals("CS1", system.getModules().get(0).getCourseID());
        assertEquals("CS3", system.getModules().get(2).getCourseID());
        assertEquals("F1", system.getFaculty().get(0).getFacultyID());
        assertEquals(3, system.getDepartments().get(0).getDepartmentID());
        assertEquals(java.util.List.of(first, second), system.getStudents());

        system.getStudents().clear();
        assertEquals(2, system.getStudents().size());
    }

    @Test
    void unknownIdsReturnNull() {
        RecordSystem system = new RecordSystem();

        assertNull(system.findStudent(123456));
        assertNull(system.findModule("NOPE"));
        assertNull(system.findFaculty("NOPE"));
        assertNull(system.findDepartment(123456));
        assertNull(system.findProgramme(123456));
    }

    @Test
    void separateSystemsDoNotShareRecords() {
        RecordSystem one = new RecordSystem();
        RecordSystem two = new RecordSystem();

        one.createModule("CS4013", "Software Dev", 1);

        assertNull(two.findModule("CS4013"));
    }
}
