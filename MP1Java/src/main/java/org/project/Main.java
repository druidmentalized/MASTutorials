import org.project.Course;

import java.math.BigDecimal;
import java.util.List;

private static final String EXTENT_FILENAME = "data.ser";

void main() {
    loadData();

    if (Course.getExtent().isEmpty()) firstRun();
    else secondRun();
}

private void loadData() {
    IO.println("\n--- Loading Data ---");

    try {
        Course.loadExtent(EXTENT_FILENAME);
        IO.println("Data loaded from " + EXTENT_FILENAME);
    }
    catch (Exception _) {
        IO.println("No extent was found");
    }
}

private void persistData() {
    IO.println("\n--- Persisting Data ---");

    Course.saveExtent(EXTENT_FILENAME);

    IO.println("Data saved to " + EXTENT_FILENAME);
}

private void firstRun() {
    IO.println("\n--- Creating Data ---");

    var intro = new Course(
        "How to contribute to open-source",
        new BigDecimal("9.99"),
        List.of("Programming", "Architecture")
    );

    Course.createNext(
        "How to contribute to Linux Kernel",
        new BigDecimal("49.99"),
        List.of("C", "Rust", "just don't"),
        intro,
        "https://www.kernel.org/doc/html/v5.0/process/howto.html"
    );

    IO.println("Data created");

    showData();
    persistData();
}

private void secondRun() { showData(); }

private void showData() {
    IO.println("\n--- Showing Data ---");
    Course.getExtent().forEach(IO::println);
}
