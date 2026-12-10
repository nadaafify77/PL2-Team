import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

public class AttendanceReportPanel extends JPanel {
    private ArrayList<Student> students;
    private ArrayList<Course> courses;
    private ArrayList<Attendance> attendance;
    private ReportService service;

    private JComboBox<Course> courseBox = new JComboBox<>();
    private JLabel courseLabel = new JLabel(" ");
    private JLabel averageLabel = new JLabel("Average attendance: -");

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Student ID", "Student Name", "Classes Held", "Attended", "Absent", "Attendance %"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(tableModel);

    public AttendanceReportPanel(ArrayList<Student> students, ArrayList<Course> courses,
                                 ArrayList<Attendance> attendance, ReportService service) {
        this.students = students;
        this.courses = courses;
        this.attendance = attendance;
        this.service = service;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        fillCourses();
        generateReport();
    }

    private JPanel buildTop() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("Attendance Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel hint = new JLabel("Generate an attendance summary for a course.");
        titlePanel.add(title);
        titlePanel.add(hint);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        courseBox.setPreferredSize(new Dimension(330, 26));
        filters.add(new JLabel("Course:"));
        filters.add(courseBox);

        JButton generateButton = new JButton("Generate");
        generateButton.addActionListener(e -> generateReport());
        filters.add(generateButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(filters, BorderLayout.CENTER);
        panel.add(courseLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        return new JScrollPane(table);
    }

    private JPanel buildBottom() {
        JPanel panel = new JPanel(new BorderLayout());
        averageLabel.setFont(averageLabel.getFont().deriveFont(Font.BOLD));

        JButton saveButton = new JButton("Save Report...");
        saveButton.addActionListener(e -> saveReport());

        panel.add(averageLabel, BorderLayout.WEST);
        panel.add(saveButton, BorderLayout.EAST);
        return panel;
    }

    private void fillCourses() {
        for (Course course : service.getCourses(courses)) {
            courseBox.addItem(course);
        }

        if (courseBox.getItemCount() == 0) {
            courseBox.setEnabled(false);
        }
    }

    private void generateReport() {
        Course course = (Course) courseBox.getSelectedItem();

        tableModel.setRowCount(0);
        if (course == null) {
            courseLabel.setText("No courses available.");
            averageLabel.setText("Average attendance: -");
            return;
        }

        ArrayList<AttendanceSummary> summaries =
                service.getAttendanceSummary(attendance, students, course.getCode());

        for (AttendanceSummary summary : summaries) {
            tableModel.addRow(new Object[]{
                    summary.getStudent().getId(),
                    summary.getStudent().getName(),
                    summary.getClassesHeld(),
                    summary.getClassesAttended(),
                    summary.getClassesAbsent(),
                    String.format("%.1f", summary.getPercentage())
            });
        }

        int sessionsHeld = summaries.isEmpty() ? 0 : summaries.get(0).getClassesHeld();
        courseLabel.setText("Course: " + course.getCode() + " - " + course.getTitle()
                + "    Sessions held: " + sessionsHeld);

        if (summaries.isEmpty()) {
            averageLabel.setText("Average attendance: -");
        } else {
            double average = service.averageAttendance(summaries);
            averageLabel.setText(String.format("Average attendance: %.1f%%    Students: %d",
                    average, summaries.size()));
        }
    }

    private void saveReport() {
        Course course = (Course) courseBox.getSelectedItem();
        if (course == null) {
            return;
        }

        String details = courseLabel.getText();
        String fileName = course.getCode().toLowerCase() + "_attendance.txt";

        ReportExporter.saveTable(SwingUtilities.getWindowAncestor(this), fileName,
                "ATTENDANCE REPORT", details, table, averageLabel.getText());
    }
}
