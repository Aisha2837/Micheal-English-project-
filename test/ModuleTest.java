import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ModuleTest {

    @Test
    void modulesWithTheSameCourseIdAreEqual() {
        Module a = new Module("CS4013", "Software Dev", 6, 1);
        Module b = new Module("CS4013", "A different name", 12, 2);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void modulesWithDifferentCourseIdsAreNotEqual() {
        assertNotEquals(new Module("CS4013", "X", 1), new Module("CS4014", "X", 1));
    }

    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Module(null, "Name", 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("", "Name", 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("  ", "Name", 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", null, 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", " ", 6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", "Name", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", "Name", -6, 1));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", "Name", 6, 0));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", "Name", 6, 3));
        assertThrows(IllegalArgumentException.class, () -> new Module("CS1", "Name", 0));
    }

    @Test
    void validBoundaryValuesAreAccepted() {
        assertDoesNotThrow(() -> new Module("CS1", "Name", 1, 1));
        assertDoesNotThrow(() -> new Module("CS1", "Name", 30, 2));
        assertEquals(6, new Module("CS1", "Name", 2).getCredits());
    }

    @Test
    void settersRejectInvalidValues() {
        Module module = new Module("CS1", "Name", 6, 1);

        assertThrows(IllegalArgumentException.class, () -> module.setCredits(0));
        assertThrows(IllegalArgumentException.class, () -> module.setCredits(-1));
        assertThrows(IllegalArgumentException.class, () -> module.setSemester(0));
        assertThrows(IllegalArgumentException.class, () -> module.setSemester(3));
        assertThrows(IllegalArgumentException.class, () -> module.setName(null));
        assertThrows(IllegalArgumentException.class, () -> module.setName(" "));

        assertEquals(6, module.getCredits());
        assertEquals(1, module.getSemester());
        assertEquals("Name", module.getName());
    }

    @Test
    void settersAcceptValidValues() {
        Module module = new Module("CS1", "Name", 6, 1);

        module.setCredits(12);
        module.setSemester(2);
        module.setName("New name");

        assertEquals(12, module.getCredits());
        assertEquals(2, module.getSemester());
        assertEquals("New name", module.getName());
    }

    @Test
    void moduleIsNotEqualToNullOrOtherTypes() {
        Module module = new Module("CS4013", "X", 1);

        assertNotEquals(null, module);
        assertNotEquals("CS4013", module);
    }

    @Test
    void duplicateModulesCollapseInASet() {
        Set<Module> set = new HashSet<>();
        set.add(new Module("CS4013", "X", 1));
        set.add(new Module("CS4013", "Y", 1));

        assertEquals(1, set.size());
    }

    @Test
    void studentAcceptsAGradeForADuplicateObjectOfAnEnrolledModule() {
        Module enrolled = new Module("DUPMOD", "Enrolled", 6, 1);
        Module duplicate = new Module("DUPMOD", "Duplicate object", 6, 1);
        Programme programme = Fixtures.undergraduateWith(enrolled);
        Student student = new Student("Ann", programme, 1, 1);

        student.submitGrade(duplicate, "B2");

        assertEquals("B2", student.getGrade(enrolled));
        assertEquals("B2", student.getGrade(duplicate));
    }

    @Test
    void programmeRejectsTheSameModuleAddedAsADuplicateObject() {
        Programme programme = Fixtures.undergraduate();
        programme.addModule(1, new Module("DUPMOD2", "First", 1));

        assertThrows(IllegalArgumentException.class,
                () -> programme.addModule(1, new Module("DUPMOD2", "Second", 1)));
    }

    @Test
    void facultyTeachesByCourseIdWithoutDuplicates() {
        Faculty lecturer = new Faculty("F1", "Dr Lee");

        lecturer.addModule(new Module("DUPMOD3", "First", 1));
        lecturer.addModule(new Module("DUPMOD3", "Second", 1));

        assertEquals(1, lecturer.getModules().size());
    }
}
