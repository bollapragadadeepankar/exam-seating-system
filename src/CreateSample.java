import java.io.*;

public class CreateSample {
    // Sample dataset with 15 students across 5 courses (for graph coloring demo)
    static void createSampleData(String filename) {
        String[] sampleData = {
                "Kiran,101,Computer Science",
                "Priya,102,Mathematics",
                "Arjun,103,Mathematics",
                "Ravi,104,Physics",
                "Sneha,105,Computer Science",
                "Mohan,106,Chemistry",
                "Kavya,107,Mathematics",
                "Vikram,108,Physics",
                "Anita,109,Chemistry",
                "Abhinav,110,Computer Science",
                "Sita,111,Computer Science",
                "Amit,112,Mathematics",
                "Neha,113,Physics",
                "Deepankar,114,Computer Science",
                "Rohit,115,Chemistry"
        };

        // Write sample data to CSV file
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (String line : sampleData) {
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("Cannot create sample data!");
        }
    }
}
