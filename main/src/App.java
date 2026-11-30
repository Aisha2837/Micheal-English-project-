import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * Starts the interactive terminal menu.
 *
 * Loads the starting records from a CSV file (default: main/testdata.csv)
 * and then hands over to the {@link Menu}.
 *
 * Usage: java App [path/to/data.csv]
 */
public class App {

    private static final String DEFAULT_DATA = "main/testdata.csv";

    private App() {
    }

    /**
     * Loads the data file and runs the menu.
     *
     * @param args optional path to a CSV data file (default main/testdata.csv)
     */
    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : DEFAULT_DATA;
        if (!new File(path).exists() && new File("testdata.csv").exists()) {
            path = "testdata.csv";
        }

        RecordSystem system = new RecordSystem();
        try {
            DataLoader.load(path, system);
        } catch (IOException e) {
            System.out.println("Cannot read the data file: " + path);
            System.out.println("Run from the project root, or pass the path as an argument.");
            System.exit(2);
            return;
        }

        System.out.println("Loaded " + system.getStudents().size() + " students, "
                + system.getFaculty().size() + " faculty members and "
                + system.getModules().size() + " modules from " + path);

        new Menu(system, new Scanner(System.in)).run();
    }
}
