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

public class StudentReportPanel extends JPanel {
    private ArrayList<Student> students;
    private ReportService service;

    private JComboBox<String> levelBox = new JComboBox<>();
    private JComboBox<String> departmentBox = new JComboBox<>();
    private JComboBox<String> programBox = new JComboBox<>();

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Student ID", "Name", "Level", "Department", "Program"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(tableModel);
    private JLabel countLabel = new JLabel();

    public StudentReportPanel(ArrayList<Student> students, ReportService service) {
        this.students = students;
        this.service = service;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        fillFilters();
        generateReport();
    }

    private JPanel buildTop() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("Student Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel hint = new JLabel("Generate a student list by level, department or program.");
        titlePanel.add(title);
        titlePanel.add(hint);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        levelBox.setPreferredSize(new Dimension(100, 26));
        departmentBox.setPreferredSize(new Dimension(170, 26));
        programBox.setPreferredSize(new Dimension(190, 26));

        filters.add(new JLabel("Level:"));
        filters.add(levelBox);
        filters.add(new JLabel("Department:"));
        filters.add(departmentBox);
        filters.add(new JLabel("Program:"));
        filters.add(programBox);

        JButton generateButton = new JButton("Generate");
        generateButton.addActionListener(e -> generateReport());
        filters.add(generateButton);

        JButton clearButton = new JButton("Clear Filters");
        clearButton.addActionListener(e -> clearFilters());
        filters.add(clearButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(filters, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);

        return new JScrollPane(table);
    }

    private JPanel buildBottom() {
        JPanel panel = new JPanel(new BorderLayout());
        countLabel.setFont(countLabel.getFont().deriveFont(Font.BOLD));

        JButton saveButton = new JButton("Save Report...");
        saveButton.addActionListener(e -> saveReport());

        panel.add(countLabel, BorderLayout.WEST);
        panel.add(saveButton, BorderLayout.EAST);
        return panel;
    }

    private void fillFilters() {
        levelBox.addItem("All");
        for (String level : service.getLevels(students)) {
            levelBox.addItem(level);
        }

        departmentBox.addItem("All");
        for (String department : service.getDepartments(students)) {
            departmentBox.addItem(department);
        }

        programBox.addItem("All");
        for (String program : service.getPrograms(students)) {
            programBox.addItem(program);
        }
    }

    private void clearFilters() {
        levelBox.setSelectedIndex(0);
        departmentBox.setSelectedIndex(0);
        programBox.setSelectedIndex(0);
        generateReport();
    }

    private void generateReport() {
        String level = (String) levelBox.getSelectedItem();
        String department = (String) departmentBox.getSelectedItem();
        String program = (String) programBox.getSelectedItem();

        ArrayList<Student> result = service.filterStudents(students, level, department, program);

        tableModel.setRowCount(0);
        for (Student student : result) {
            tableModel.addRow(new Object[]{
                    student.getId(),
                    student.getName(),
                    student.getLevel(),
                    student.getDepartment(),
                    student.getProgram()
            });
        }

        countLabel.setText("Students found: " + result.size());
    }

    private void saveReport() {
        String level = (String) levelBox.getSelectedItem();
        String department = (String) departmentBox.getSelectedItem();
        String program = (String) programBox.getSelectedItem();

        String details = "Level: " + level + "    Department: " + department
                + "    Program: " + program;

        ReportExporter.saveTable(SwingUtilities.getWindowAncestor(this),
                "student_report.txt", "STUDENT REPORT", details, table,
                countLabel.getText());
    }
}
