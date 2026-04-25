import java.util.*;

public class SeatGridArranger {
    //Main arrangement method for a room into rows x cols grid
    static ExamSeatingSystem.Student[][] arrange(List<ExamSeatingSystem.Student> roomStudents, int rows, int cols) {
        ExamSeatingSystem.Student[][] grid = new ExamSeatingSystem.Student[rows][cols];

        // Group students by normalized course name
        Map<String, List<ExamSeatingSystem.Student>> byCourse = new LinkedHashMap<>();
        for (ExamSeatingSystem.Student s : roomStudents) {
            byCourse.computeIfAbsent(normalize(s.course), k -> new ArrayList<>()).add(s);
        }

        /*
            1. List of unique subjects
            2. Sorted by descending group size
         */
        List<String> subjects = new ArrayList<>(byCourse.keySet());
        subjects.sort((a, b) -> Integer.compare(byCourse.get(b).size(), byCourse.get(a).size()));
        List<int[]> seatOrder = buildSeatOrder(rows, cols);

        // To fill grid using backtracking
        return backtrack(0, seatOrder, grid, byCourse, subjects) ? grid : null;
    }

    // Recursive backtracking to place students seat by seat
    static boolean backtrack(int idx, List<int[]> seatOrder, ExamSeatingSystem.Student[][] grid,
                             Map<String, List<ExamSeatingSystem.Student>> byCourse, List<String> subjects) {
        if (allPlaced(byCourse)) return true;
        if (idx >= seatOrder.size()) return false;

        int r = seatOrder.get(idx)[0];
        int c = seatOrder.get(idx)[1];

        // Prioritizing largest remaining group
        List<String> orderedSubjects = new ArrayList<>(subjects);
        orderedSubjects.sort((a, b) -> Integer.compare(byCourse.get(b).size(), byCourse.get(a).size()));

        for (String subject : orderedSubjects) {
            List<ExamSeatingSystem.Student> list = byCourse.get(subject);
            if (list == null || list.isEmpty()) continue;

            // Trying next student from group
            ExamSeatingSystem.Student student = list.remove(0);
            if (canPlace(grid, r, c, student)) {
                grid[r][c] = student;
                if (backtrack(idx + 1, seatOrder, grid, byCourse, subjects)) return true;
                grid[r][c] = null;
            }
            list.add(0, student);
        }

        return backtrack(idx + 1, seatOrder, grid, byCourse, subjects);
    }

    // Checks all 8 adjacent seats for same course conflict
    static boolean canPlace(ExamSeatingSystem.Student[][] grid, int r, int c, ExamSeatingSystem.Student student) {
        int[] dr = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dc = {-1, 0, 1, -1, 1, -1, 0, 1};
        for (int k = 0; k < 8; k++) {
            int nr = r + dr[k], nc = c + dc[k];
            if (nr >= 0 && nr < grid.length && nc >= 0 && nc < grid[0].length) {
                if (grid[nr][nc] != null && normalize(grid[nr][nc].course).equals(normalize(student.course))) {
                    return false;
                }
            }
        }
        return true;
    }

    // Checks if every course students are placed or not
    static boolean allPlaced(Map<String, List<ExamSeatingSystem.Student>> byCourse) {
        for (List<ExamSeatingSystem.Student> list : byCourse.values()) if (!list.isEmpty()) return false;
        return true;
    }

    static List<int[]> buildSeatOrder(int rows, int cols) {
        List<int[]> even = new ArrayList<>();
        List<int[]> odd = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if ((r + c) % 2 == 0) even.add(new int[]{r, c});
                else odd.add(new int[]{r, c});
            }
        }
        even.addAll(odd);
        return even;
    }

    // Normalizes course names fo comparison
    static String normalize(String s) {
        String x = s.trim().toLowerCase();
        if (x.equals("cse")) return "computer science";
        return x;
    }
}
