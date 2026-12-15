import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;

public class RegistrationPanel extends JPanel {
    private ArrayList<Student> students;
    private ArrayList<Course> courses;
    private RegistrationService service;
    private RegistrationStore store;

    private JComboBox<String> studentBox = new JComboBox<>();

    private DefaultTableModel availableModel = new DefaultTableModel(
            new String[]{"Code", "Title", "Instructor", "Prerequisite", "Seats"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private DefaultTableModel registeredModel = new DefaultTableModel(
            new String[]{"Code", "Title", "Instructor"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable availableTable = new JTable(availableModel);
    private JTable registeredTable = new JTable(registeredModel);
    private JLabel countLabel = new JLabel();

    public RegistrationPanel(ArrayList<Student> students, ArrayList<Course> courses,
                             RegistrationService service, RegistrationStore store) {
        this.students = students;
        this.courses = courses;
        this.service = service;
        this.store = store;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTables(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        fillStudents();
        refreshTables();
    }

    private JPanel buildTop() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("Course Registration");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel hint = new JLabel("Register a student in a course or remove a course from the registration.");
        titlePanel.add(title);
        titlePanel.add(hint);

        JPanel chooser = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        studentBox.setPreferredSize(new Dimension(260, 26));
        studentBox.addActionListener(e -> refreshTables());

        chooser.add(new JLabel("Student:"));
        chooser.add(studentBox);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(chooser, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTables() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 8));

        availableTable.setRowHeight(24);
        availableTable.setFillsViewportHeight(true);
        availableTable.getTableHeader().setReorderingAllowed(false);
        availableTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        availableTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        availableTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        availableTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        availableTable.getColumnModel().getColumn(4).setPreferredWidth(70);

        registeredTable.setRowHeight(24);
        registeredTable.setFillsViewportHeight(true);
        registeredTable.getTableHeader().setReorderingAllowed(false);
        registeredTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        registeredTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        registeredTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        JScrollPane availablePane = new JScrollPane(availableTable);
        availablePane.setBorder(BorderFactory.createTitledBorder("Available Courses"));

        JScrollPane registeredPane = new JScrollPane(registeredTable);
        registeredPane.setBorder(BorderFactory.createTitledBorder("Registered Courses"));

        panel.add(availablePane);
        panel.add(registeredPane);
        return panel;
    }

    private JPanel buildBottom() {
        JPanel panel = new JPanel(new BorderLayout());
        countLabel.setFont(countLabel.getFont().deriveFont(Font.BOLD));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JButton registerButton = new JButton("Register Selected Course");
        registerButton.addActionListener(e -> registerCourse());

        JButton removeButton = new JButton("Remove Selected Course");
        removeButton.addActionListener(e -> removeCourse());

        buttons.add(registerButton);
        buttons.add(removeButton);

        panel.add(countLabel, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private void fillStudents() {
        for (Student student : students) {
            studentBox.addItem(student.getId() + " - " + student.getName());
        }
    }

    private String getSelectedStudentId() {
        String text = (String) studentBox.getSelectedItem();
        if (text == null) {
            return null;
        }
        return text.substring(0, text.indexOf(" - "));
    }

    private void refreshTables() {
        String studentId = getSelectedStudentId();

        availableModel.setRowCount(0);
        registeredModel.setRowCount(0);

        if (studentId == null) {
            countLabel.setText("Registered courses: 0");
            return;
        }

        int registeredCount = 0;

        for (Course course : courses) {
            if (service.isRegistered(studentId, course.getCode())) {
                registeredModel.addRow(new Object[]{
                        course.getCode(),
                        course.getTitle(),
                        course.getInstructor()
                });
                registeredCount++;
            } else {
                availableModel.addRow(new Object[]{
                        course.getCode(),
                        course.getTitle(),
                        course.getInstructor(),
                        service.getPrerequisiteText(course.getCode()),
                        service.getSeatsText(course.getCode())
                });
            }
        }

        countLabel.setText("Registered courses: " + registeredCount);
    }

    private void registerCourse() {
        String studentId = getSelectedStudentId();
        int row = availableTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a course from the available courses table.",
                    "No Course Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String courseCode = (String) availableModel.getValueAt(row, 0);
        String error = service.register(studentId, courseCode);

        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error,
                    "Registration Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        saveRegistrations();
        refreshTables();
    }

    private void removeCourse() {
        String studentId = getSelectedStudentId();
        int row = registeredTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a course from the registered courses table.",
                    "No Course Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String courseCode = (String) registeredModel.getValueAt(row, 0);
        service.drop(studentId, courseCode);

        saveRegistrations();
        refreshTables();
    }

    private void saveRegistrations() {
        try {
            store.saveRegistrations();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "The registration could not be saved:\n" + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}