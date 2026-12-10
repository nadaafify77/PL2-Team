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

public class GradeReportPanel extends JPanel {
    private ArrayList<Student> students;
    private ArrayList<Course> courses;
    private ArrayList<Grade> grades;
    private ReportService service;

    private JComboBox<Course> courseBox = new JComboBox<>();
    private JLabel courseLabel = new JLabel(" ");
    private JLabel averageLabel = new JLabel("Average mark: -");

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Student ID", "Student Name", "Mark"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(tableModel);

    public GradeReportPanel(ArrayList<Student> students, ArrayList<Course> courses,
                            ArrayList<Grade> grades, ReportService service) {
        this.students = students;
        this.courses = courses;
        this.grades = grades;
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
        JLabel title = new JLabel("Grade Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel hint = new JLabel("Display the grades recorded for a course and calculate the average mark.");
        titlePanel.add(title);
        titlePanel.add(hint);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        courseBox.setPreferredSize(new Dimension(330, 26));
        filters.add(new JLabel("Course:"));
        filters.add(courseBox);

        JButton generateButton = new JButton("Generate");
        generateButton.addActionListener(e -> generateReport());
        filters.add(generateButton);

        courseLabel.setFont(courseLabel.getFont().deriveFont(Font.PLAIN));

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

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);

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
            averageLabel.setText("Average mark: -");
            return;
        }

        ArrayList<Grade> courseGrades = service.getGradesForCourse(grades, course.getCode());

        for (Grade grade : courseGrades) {
            Student student = service.findStudent(students, grade.getStudentId());
            String name = student == null ? "(unknown student)" : student.getName();
            tableModel.addRow(new Object[]{
                    grade.getStudentId(),
                    name,
                    String.format("%.1f", grade.getMark())
            });
        }

        courseLabel.setText("Course: " + course.getCode() + " - " + course.getTitle()
                + "    Instructor: " + course.getInstructor());

        if (courseGrades.isEmpty()) {
            averageLabel.setText("Average mark: -");
        } else {
            double average = service.averageMark(courseGrades);
            averageLabel.setText(String.format("Average mark: %.2f    Students: %d",
                    average, courseGrades.size()));
        }
    }

    private void saveReport() {
        Course course = (Course) courseBox.getSelectedItem();
        if (course == null) {
            return;
        }

        String details = courseLabel.getText();
        String fileName = course.getCode().toLowerCase() + "_grades.txt";

        ReportExporter.saveTable(SwingUtilities.getWindowAncestor(this), fileName,
                "GRADE REPORT", details, table, averageLabel.getText());
    }
}
