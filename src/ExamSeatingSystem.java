import java.util.*;
import java.io.*;

public class ExamSeatingSystem {
    static class Student {
        String name; // Student's Name
        int rollNo; // University Roll No.
        String course;  // Course or Section

        Student(String name, int rollNo, String course) {
            this.name = name;
            this.rollNo = rollNo;
            this.course = course;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Read student data and build graph
        System.out.print("Enter student data file name: ");
        String studentFile = sc.nextLine();
        List<Student> students = readStudentData(studentFile);
        Graph g = buildConflictGraph(students);

        System.out.print("Enter max rooms: ");
        int maxRooms = sc.nextInt();
        System.out.print("Enter capacity per room (e.g., 25): ");
        int capacityPerRoom = sc.nextInt();

        int numStudents = students.size();
        int[] color = new int[numStudents];

        // Check if the graph can be colored using at most 'maxRooms' colors (rooms)
        if (g.canColorWithM(color, maxRooms)) {
            System.out.println("\nPossible with " + maxRooms + " rooms.");
            PrintArrangement.printRoomWiseAssignment(students, color, capacityPerRoom);
        } else {

            //If not possible gives number of rooms possible using Greedy
            System.out.println("\nNot possible with " + maxRooms + " rooms.");
            System.out.println("Greedy assignment:");
            g.greedyColoring(color);
            int maxUsed = 0;
            for (int c : color) maxUsed = Math.max(maxUsed, c + 1);
            System.out.println("Rooms used by greedy: " + maxUsed);
            PrintArrangement.printRoomWiseAssignment(students, color, capacityPerRoom);
        }
        sc.close();
    }

    static List<Student> readStudentData(String filename) {
        File file = new File(filename);

        // Auto-creating sample data if file doesn't exist
        if (!file.exists()) {
            System.out.println("Creating sample " + filename + "...");
            CreateSample.createSampleData(filename);
        }

        // To store all parsed students from the file
        List<Student> students = new ArrayList<>();

        // Read CSV file line-by-line
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;

            // Processing of each line
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Split by comma(CSV format)
                String[] parts = line.split(",");

                // Validate 3 fields expected
                if (parts.length == 3) {
                    String name = parts[0].trim();
                    int rollNo = Integer.parseInt(parts[1].trim());
                    String course = parts[2].trim();
                    students.add(new Student(name, rollNo, course));
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading " + filename + ": " + e.getMessage());
            System.exit(1);
        }
        return students;
    }

    static Graph buildConflictGraph(List<Student> students) {
        int n = students.size();
        Graph g = new Graph(n); // Creating graph with n vertices

        // Group students by course using Hash Map
        Map<String, List<Integer>> courseStudents = new HashMap<>();
        for (int i = 0; i < students.size(); i++) {
            String course = students.get(i).course;
            courseStudents.computeIfAbsent(course, k -> new ArrayList<>()).add(i);
        }

        // Adding conflicts to all students in same course
        for (List<Integer> courseList : courseStudents.values()) {
            for (int i = 0; i < courseList.size(); i++) {
                for (int j = i + 1; j < courseList.size(); j++) {

                    // Adding unidirected edge between conflicting students
                    g.addConflict(courseList.get(i), courseList.get(j));
                }
            }
        }
        return g;
    }
}
