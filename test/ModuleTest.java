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
