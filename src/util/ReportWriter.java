package util;

// Imports file and text-reading classes.
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
// Imports classes for creating and formatting the current date and time.
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
// Imports a list for receiving tasks to export.
import java.util.ArrayList;
// Imports the task model.
import model.Task;

// Creates and reads text reports for task lists.
// It uses only Java file-reading and writing classes.
public class ReportWriter {
    // Exports a list of tasks using the given report title.
    public static String exportTasks(String title, ArrayList<Task> tasks) throws IOException {
        // Creates the reports folder when it does not exist.
        File reportsFolder = new File("reports");
        if (!reportsFolder.exists()) {
            reportsFolder.mkdirs();
        }

        // Gets the current date and time for the file name and report heading.
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fileNameFormat =
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String dateTime = now.format(fileNameFormat);
        String filePath = "reports/report_" + dateTime + ".txt";

        // Writes the report using a buffered text writer.
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(filePath))) {
            writer.write(title);
            writer.newLine();
            writer.write("Date and Time: " + dateTime);
            writer.newLine();
            writer.write("--------------------");
            writer.newLine();

            // Writes one readable line for each task.
            for (Task task : tasks) {
                writer.write(task.toReportLine());
                writer.newLine();
            }

            writer.write("--------------------");
            writer.newLine();
            writer.write("Total tasks: " + tasks.size());
        }

        return filePath;
    }

    // Exports tasks with the default report title.
    public static String exportTasks(ArrayList<Task> tasks) throws IOException {
        return exportTasks("Task Report", tasks);
    }

    // Reads all text from a report file and returns it as one String.
    public static String readReport(String filePath) throws IOException {
        StringBuilder reportText = new StringBuilder();

        // Reads the file one line at a time.
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                reportText.append(line);
                reportText.append(System.lineSeparator());
            }
        }

        return reportText.toString();
    }
}
