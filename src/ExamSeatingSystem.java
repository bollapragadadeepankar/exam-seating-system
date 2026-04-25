import java.io.*;
import java.util.*;

public class ExamSeatingSystem {
    static class Student {
        String name;
        int rollNo;
        String course;

        //Constructor to initialize details of student
        Student(String name, int rollNo, String course) {
            this.name = name;
            this.rollNo = rollNo;
            this.course = course;
        }
    }

    /*
        1. Reads students data from CSV file
        2. If file is missing, creates a sample file
     */
    static List<Student> readStudentData(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Creating sample " + filename + "...");
            CreateSample.createSampleData(filename);
        }

        List<Student> students = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    students.add(new Student(parts[0].trim(), Integer.parseInt(parts[1].trim()), parts[2].trim()));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error reading " + filename + ": " + e.getMessage());
        }
        return students;
    }

    /*
        1. Splits students into groups(rooms) based on room capacity
        2. Sorts by descending roll number first
     */
    static List<List<Student>> splitStudentsIntoRooms(List<Student> students, int capacityPerRoom) {
        List<List<Student>> rooms = new ArrayList<>();
        List<Student> copy = new ArrayList<>(students);
        // Sorts for organized seating
        copy.sort(Comparator.comparingInt(s -> s.rollNo));
        for (int i = 0; i < copy.size(); i += capacityPerRoom) {
            int end = Math.min(i + capacityPerRoom, copy.size());
            rooms.add(new ArrayList<>(copy.subList(i, end)));
        }
        return rooms;
    }
}
