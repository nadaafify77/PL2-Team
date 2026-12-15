package javaproject;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ViewReportFrame extends JFrame {

    private GradeManager gradeManager;
    private AttendanceManager attendanceManager;

    private JTextField txtStudentId;
    private JTextArea txtReport;

    public ViewReportFrame(GradeManager gradeManager, AttendanceManager attendanceManager) {
        this.gradeManager = gradeManager;
        this.attendanceManager = attendanceManager;

        setTitle("View Report");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // الجزء العلوي
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Student ID:"));
        txtStudentId = new JTextField(12);
        topPanel.add(txtStudentId);

        JButton btnShow = new JButton("Show");
        topPanel.add(btnShow);

        add(topPanel, BorderLayout.NORTH);

        
        txtReport = new JTextArea();
        txtReport.setEditable(false);
        add(new JScrollPane(txtReport), BorderLayout.CENTER);

        btnShow.addActionListener(e -> showReport());

        setVisible(true);
    }

    private void showReport() {
        String studentId = txtStudentId.getText().trim();

        if (studentId.equals("")) {
            JOptionPane.showMessageDialog(this, "Enter Student ID");
            return;
        }

        String report = "Student ID: " + studentId + "\n\n";

        
        report += "=== Grades ===\n";
        ArrayList<Grade> grades = gradeManager.getGradesByStudent(studentId);

        if (grades.isEmpty()) {
            report += "No grades found\n";
        } else {
            for (Grade g : grades) {
                report += "Course: " + g.getCourseCode() + "\n";
                report += "Total: " + g.calculateTotal() + "\n";
                report += "Grade: " + g.getLetterGrade() + "\n\n";
            }
        }

        
        report += "=== Attendance ===\n";
        ArrayList<Attendance> attendances = attendanceManager.getAttendanceByStudent(studentId);

        if (attendances.isEmpty()) {
            report += "No attendance found\n";
        } else {
            for (Attendance a : attendances) {
                report += "Course: " + a.getCourseCode() + "\n";
                report += "Attended: " + a.getAttendedLectures() + "/" + a.getTotalLectures() + "\n";
                report += "Percentage: " + a.getPercentage() + "%\n";
                report += "Eligible: " + a.isEligible() + "\n\n";
            }
        }

        txtReport.setText(report);
    }
}

        
