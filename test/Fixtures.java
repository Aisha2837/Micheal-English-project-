import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Helpers shared by the tests.
 * Programme IDs are static and must be unique across the whole JVM, so every
 * programme built here gets a fresh ID. Student IDs are never assumed.
 */
final class Fixtures {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1000);

    private Fixtures() {}

    static int uniqueId() {
        return NEXT_ID.incrementAndGet();
    }

    static Department department() {
        return new Department(uniqueId(), "Computer Science");
    }

    static Programme undergraduate() {
        return new Programme(uniqueId(), "BSc Computer Science", ProgrammeType.TAUGHT,
                ProgrammeLevel.UNDERGRADUATE, department());
    }

    static Programme postgraduate() {
        return new Programme(uniqueId(), "MSc Data Science", ProgrammeType.TAUGHT,
                ProgrammeLevel.POSTGRADUATE, department());
    }

    /** A new 6-credit module with a unique course ID. */
    static Module module() {
        return new Module("TST" + uniqueId(), "Test Module", 6, 1);
    }

    /** Undergraduate programme with the given modules in year 1, semester 1. */
    static Programme undergraduateWith(Module... year1Sem1) {
        Programme programme = undergraduate();
        for (Module module : year1Sem1) {
            programme.addModule(1, module);
        }
        return programme;
    }

    /** Runs code while capturing everything it prints to System.out. */
    static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
