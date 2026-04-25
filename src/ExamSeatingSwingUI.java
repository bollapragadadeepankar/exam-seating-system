import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

public class ExamSeatingSwingUI extends JFrame {
    private JTextField fileField;
    private JTextField rowsField;
    private JTextField colsField;
    private JTextField lookupField;
    private JTextArea summaryArea;
    private JLabel lookupResultLabel;
    private DefaultTableModel allocationTableModel;
    private JTabbedPane roomTabbedPane;
    // Map for quick seat lookup using roll number
    private final Map<Integer, SeatInfo> seatLookup = new HashMap<>();

    static class SeatInfo {
        int roomNo;
        String seatLabel;
        ExamSeatingSystem.Student student;

        SeatInfo(int roomNo, String seatLabel, ExamSeatingSystem.Student student) {
            this.roomNo = roomNo;
            this.seatLabel = seatLabel;
            this.student = student;
        }
    }

    public ExamSeatingSwingUI() {
        setTitle("Exam Seating System");
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.add(createTopPanel(), BorderLayout.NORTH);
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);
        add(mainPanel);
    }

    // Input panel left side and Lookup panel right side
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(createInputPanel(), BorderLayout.CENTER);
        panel.add(createLookupPanel(), BorderLayout.EAST);
        return panel;
    }

    // File(Browse), rows, columns, Generate button
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Input Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Student File:"), gbc);
        fileField = new JTextField("student.txt", 24);
        gbc.gridx = 1;
        panel.add(fileField, gbc);
        JButton browseButton = new JButton("Browse");
        browseButton.addActionListener(e -> chooseFile());
        gbc.gridx = 2;
        panel.add(browseButton, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Rows:"), gbc);
        rowsField = new JTextField("8", 8);
        gbc.gridx = 1;
        panel.add(rowsField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Cols:"), gbc);
        colsField = new JTextField("4", 8);
        gbc.gridx = 1;
        panel.add(colsField, gbc);

        JButton generateButton = new JButton("Generate Arrangement");
        generateButton.addActionListener(e -> generateArrangement());
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(generateButton, gbc);

        return panel;
    }

    // Roll numbers search with result label
    private JPanel createLookupPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Student Lookup"));
        panel.setPreferredSize(new Dimension(380, 140));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Roll No:"), gbc);
        lookupField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(lookupField, gbc);

        JButton searchButton = new JButton("Find Seat");
        searchButton.addActionListener(e -> lookupStudent());
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(searchButton, gbc);

        lookupResultLabel = new JLabel("Generate arrangement, then search by roll number.");
        lookupResultLabel.setForeground(new Color(40, 40, 120));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(lookupResultLabel, gbc);

        return panel;
    }

    // Splits Table with tabs(top) and summary(bottom)
    private JSplitPane createCenterPanel() {
        allocationTableModel = new DefaultTableModel(new String[]{"Room", "Seat", "Roll No", "Name", "Course"}, 0);
        JTable allocationTable = new JTable(allocationTableModel);
        JScrollPane tableScroll = new JScrollPane(allocationTable);
        tableScroll.setBorder(new TitledBorder("Seat Allocation Table"));

        roomTabbedPane = new JTabbedPane();
        roomTabbedPane.setBorder(new TitledBorder("Room Layouts"));

        JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, roomTabbedPane);
        topSplit.setDividerLocation(520);

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setBorder(new TitledBorder("Summary"));

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, summaryScroll);
        mainSplit.setDividerLocation(470);
        return mainSplit;
    }

    // Used for clearing the result
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearOutput());
        panel.add(clearButton);
        return panel;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            fileField.setText(selectedFile.getAbsolutePath());
        }
    }

    /*
        1. Reads the file
        2. Splits students into groups(rooms)
        3. Arrangement of grid
     */
    private void generateArrangement() {
        try {
            String fileName = fileField.getText().trim();
            int rows = Integer.parseInt(rowsField.getText().trim());
            int cols = Integer.parseInt(colsField.getText().trim());
            int capacityPerRoom = rows * cols;

            List<ExamSeatingSystem.Student> students = ExamSeatingSystem.readStudentData(fileName);
            List<List<ExamSeatingSystem.Student>> rooms = ExamSeatingSystem.splitStudentsIntoRooms(students, capacityPerRoom);

            seatLookup.clear();
            allocationTableModel.setRowCount(0);
            roomTabbedPane.removeAll();
            summaryArea.setText("");
            lookupResultLabel.setText("Generate arrangement, then search by roll number.");

            summaryArea.append("Total students : " + students.size() + "\n");
            summaryArea.append("Rows x Cols    : " + rows + " x " + cols + "\n");
            summaryArea.append("Room capacity  : " + capacityPerRoom + "\n");
            summaryArea.append("Rooms needed   : " + rooms.size() + "\n\n");

            for (int i = 0; i < rooms.size(); i++) {
                int roomNo = i + 1;
                List<ExamSeatingSystem.Student> roomStudents = rooms.get(i);
                ExamSeatingSystem.Student[][] grid = SeatGridArranger.arrange(roomStudents, rows, cols);
                summaryArea.append("Room " + roomNo + " -> students: " + roomStudents.size() + "\n");

                if (grid == null) {
                    summaryArea.append("  IMPOSSIBLE: No valid arrangement\n");
                    roomTabbedPane.addTab("Room " + roomNo, buildImpossiblePanel(roomNo));
                    continue;
                }

                addRoomToTableAndLookup(roomNo, grid, rows, cols);
                roomTabbedPane.addTab("Room " + roomNo, buildRoomGridPanel(roomNo, grid, rows, cols));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Red Panel for Impossible room arrangement
    private JPanel buildImpossiblePanel(int roomNo) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel label = new JLabel("No valid seating arrangement found for Room " + roomNo);
        label.setForeground(Color.RED.darker());
        panel.add(label);
        return panel;
    }

    private JScrollPane buildRoomGridPanel(int roomNo, ExamSeatingSystem.Student[][] grid, int rows, int cols) {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Room " + roomNo + " Layout", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        wrapper.add(title, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(rows + 1, cols + 1, 6, 6));
        gridPanel.setBackground(new Color(245, 247, 250));

        gridPanel.add(createHeaderCell("Row/Col"));
        for (int c = 0; c < cols; c++) gridPanel.add(createHeaderCell(String.valueOf(c + 1)));

        for (int r = 0; r < rows; r++) {
            gridPanel.add(createHeaderCell(String.valueOf((char) ('A' + r))));
            for (int c = 0; c < cols; c++) {
                gridPanel.add(createSeatCell(grid[r][c], r, c));
            }
        }

        wrapper.add(gridPanel, BorderLayout.CENTER);
        return new JScrollPane(wrapper);
    }

    private JPanel createHeaderCell(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(60, 90, 150));
        panel.setBorder(new LineBorder(Color.WHITE, 1));
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(label);
        return panel;
    }

    private JPanel createSeatCell(ExamSeatingSystem.Student student, int row, int col) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new CompoundBorder(new LineBorder(Color.GRAY, 1), new EmptyBorder(8, 8, 8, 8)));
        panel.setBackground(student == null ? new Color(240, 240, 240) : courseColor(student.course));

        String seatLabel = "" + (char)('A' + row) + (col + 1);
        JLabel seat = new JLabel(seatLabel);
        seat.setAlignmentX(Component.CENTER_ALIGNMENT);
        seat.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel line1;
        JLabel line2;
        JLabel line3;
        if (student == null) {
            line1 = new JLabel("EMPTY");
            line2 = new JLabel("-");
            line3 = new JLabel("-");
        } else {
            line1 = new JLabel("" + student.rollNo);
            line2 = new JLabel(shorten(student.name, 12));
            line3 = new JLabel(shorten(shortCourse(student.course), 12));
        }

        line1.setAlignmentX(Component.CENTER_ALIGNMENT);
        line2.setAlignmentX(Component.CENTER_ALIGNMENT);
        line3.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(seat);
        panel.add(Box.createVerticalStrut(6));
        panel.add(line1);
        panel.add(line2);
        panel.add(line3);
        return panel;
    }

    private void addRoomToTableAndLookup(int roomNo, ExamSeatingSystem.Student[][] grid, int rows, int cols) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] != null) {
                    ExamSeatingSystem.Student s = grid[r][c];
                    String seatLabel = "" + (char) ('A' + r) + (c + 1);
                    allocationTableModel.addRow(new Object[]{roomNo, seatLabel, s.rollNo, s.name, s.course});
                    seatLookup.put(s.rollNo, new SeatInfo(roomNo, seatLabel, s));
                }
            }
        }
    }

    private void lookupStudent() {
        try {
            int rollNo = Integer.parseInt(lookupField.getText().trim());
            SeatInfo info = seatLookup.get(rollNo);
            if (info == null) {
                lookupResultLabel.setText("No seat found for roll number " + rollNo + ". Generate arrangement first.");
                return;
            }
            lookupResultLabel.setText("Student " + info.student.name + " -> Room " + info.roomNo + ", Seat " + info.seatLabel + ", Course: " + info.student.course);
            roomTabbedPane.setSelectedIndex(info.roomNo - 1);
        } catch (NumberFormatException ex) {
            lookupResultLabel.setText("Enter a valid numeric roll number.");
        }
    }

    private Color courseColor(String course) {
        String c = course.toLowerCase();
        if (c.contains("computer") || c.equals("cse")) return new Color(220, 235, 255);
        if (c.contains("math")) return new Color(225, 245, 225);
        if (c.contains("physics")) return new Color(255, 240, 210);
        if (c.contains("chem")) return new Color(255, 225, 235);
        if (c.contains("elect")) return new Color(235, 225, 255);
        if (c.contains("mechan")) return new Color(245, 235, 220);
        return new Color(235, 235, 235);
    }

    private String shortCourse(String course) {
        if (course.equalsIgnoreCase("Computer Science")) return "CSE";
        return course;
    }

    private String shorten(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 1) + "…";
    }

    private void clearOutput() {
        allocationTableModel.setRowCount(0);
        roomTabbedPane.removeAll();
        summaryArea.setText("");
        lookupField.setText("");
        lookupResultLabel.setText("Generate arrangement, then search by roll number.");
        seatLookup.clear();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExamSeatingSwingUI().setVisible(true));
    }
}
