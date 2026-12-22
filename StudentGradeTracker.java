import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StudentGradeTracker  extends JFrame {

    // One student record
    static class Student {
        String roll, name;
        double marks;

        Student(String roll, String name, double marks) {
            this.roll = roll;
            this.name = name;
            this.marks = marks;
        }

        String grade() {
            if (marks >= 90) return "A+";
            if (marks >= 80) return "A";
            if (marks >= 70) return "B";
            if (marks >= 60) return "C";
            if (marks >= 45) return "D";
            return "F";
        }
    }

    private final ArrayList<Student> students = new ArrayList<>();

    private final JTextField rollField = new JTextField(8);
    private final JTextField nameField = new JTextField(14);
    private final JTextField marksField = new JTextField(5);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Roll No", "Name", "Marks", "Grade"}, 0) {
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel stats = new JLabel();

    public StudentGradeTracker() {
        super("StudentGradeTracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Input area
        JPanel inputs = new JPanel();
        inputs.add(new JLabel("Roll No:"));
        inputs.add(rollField);
        inputs.add(new JLabel("Name:"));
        inputs.add(nameField);
        inputs.add(new JLabel("Marks (0-100):"));
        inputs.add(marksField);
        add(inputs, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons and statistics
        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton reportBtn = new JButton("Summary Report");
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(reportBtn);

        stats.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(stats);
        bottom.add(buttons);
        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        reportBtn.addActionListener(e -> showReport());

        // Clicking a row copies it into the text fields
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Student s = students.get(row);
                rollField.setText(s.roll);
                nameField.setText(s.name);
                marksField.setText(String.valueOf(s.marks));
            }
        });

        refresh();
        setSize(650, 420);
        setLocationRelativeTo(null);
    }

    // Reads and validates the fields. skipRow is the row being updated (-1 when adding).
    private Student readInput(int skipRow) {
        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();
        if (roll.isEmpty() || name.isEmpty()) {
            error("Please enter both roll number and name.");
            return null;
        }
        for (int i = 0; i < students.size(); i++) {
            if (i != skipRow && students.get(i).roll.equalsIgnoreCase(roll)) {
                error("This roll number already exists.");
                return null;
            }
        }
        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (!(marks >= 0 && marks <= 100)) {
                error("Marks must be between 0 and 100.");
                return null;
            }
            return new Student(roll, name, marks);
        } catch (NumberFormatException ex) {
            error("Marks must be a number.");
            return null;
        }
    }

    private void addStudent() {
        Student s = readInput(-1);
        if (s == null) return;
        students.add(s);
        refresh();
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a student to update.");
            return;
        }
        Student s = readInput(row);
        if (s == null) return;
        students.set(row, s);
        refresh();
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a student to delete.");
            return;
        }
        students.remove(row);
        refresh();
    }

    // Redraws the table, clears the fields and updates the statistics
    private void refresh() {
        model.setRowCount(0);
        for (Student s : students) {
            model.addRow(new Object[]{s.roll, s.name, s.marks, s.grade()});
        }
        rollField.setText("");
        nameField.setText("");
        marksField.setText("");

        if (students.isEmpty()) {
            stats.setText("No students added yet.");
        } else {
            stats.setText(String.format("Total: %d    Average: %.2f    Highest: %.2f    Lowest: %.2f",
                    students.size(), average(), highest().marks, lowest().marks));
        }
    }

    private double average() {
        double sum = 0;
        for (Student s : students) sum += s.marks;
        return sum / students.size();
    }

    private Student highest() {
        Student best = students.get(0);
        for (Student s : students) if (s.marks > best.marks) best = s;
        return best;
    }

    private Student lowest() {
        Student worst = students.get(0);
        for (Student s : students) if (s.marks < worst.marks) worst = s;
        return worst;
    }

    private void showReport() {
        if (students.isEmpty()) {
            error("Add at least one student first.");
            return;
        }
        StringBuilder r = new StringBuilder("STUDENT SUMMARY REPORT\n\n");
        int passed = 0;
        for (Student s : students) {
            r.append(String.format("%-10s %-20s %6.2f  %s%n", s.roll, s.name, s.marks, s.grade()));
            if (s.marks >= 45) passed++;
        }
        r.append(String.format("%nTotal students : %d%n", students.size()));
        r.append(String.format("Average marks  : %.2f%n", average()));
        r.append(String.format("Highest        : %.2f (%s)%n", highest().marks, highest().name));
        r.append(String.format("Lowest         : %.2f (%s)%n", lowest().marks, lowest().name));
        r.append(String.format("Passed: %d   Failed: %d%n", passed, students.size() - passed));

        JTextArea area = new JTextArea(r.toString(), 18, 50);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Summary Report", JOptionPane.PLAIN_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGradeTracker().setVisible(true));
    }
}