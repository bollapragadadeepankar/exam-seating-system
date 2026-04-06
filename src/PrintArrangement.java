import java.util.*;

public class PrintArrangement {
    static void printRoomWiseAssignment(List<ExamSeatingSystem.Student> students, int[] color, int capacityPerRoom) {

        // TreeMap automatically sorts rooms by color number
        Map<Integer, List<ExamSeatingSystem.Student>> rooms = new TreeMap<>();

        // Group students by assigned room (color)
        for (int i = 0; i < students.size(); i++) {
            int room = color[i];
            rooms.computeIfAbsent(room, k -> new ArrayList<>()).add(students.get(i));
        }

        System.out.println("\n=== ROOM-WISE SEATING (Capacity: " + capacityPerRoom + " per room) ===");
        for (Map.Entry<Integer, List<ExamSeatingSystem.Student>> entry : rooms.entrySet()) {
            int roomNo = entry.getKey() + 1;
            List<ExamSeatingSystem.Student> roomStudents = entry.getValue();
            System.out.println("\nRoom " + roomNo + " (" + roomStudents.size() + "/" + capacityPerRoom + " seats):");

            if (roomStudents.size() > capacityPerRoom) {
                System.out.println("OVERCAPACITY ALERT!");
            }

            for (int j = 0; j < roomStudents.size(); j++) {
                ExamSeatingSystem.Student s = roomStudents.get(j);
                System.out.printf("  %2d. %s (Roll: %d)%n", j+1, s.name, s.rollNo);
            }
        }
    }
}
