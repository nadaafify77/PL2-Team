package javaproject;

import javax.swing.*;
import java.awt.*;

public class MarkAttendanceFrame extends JFrame {

    private AttendanceManager attendanceManager;

    private JTextField txtStudentId;
    private JTextField txtCourseCode;

    public MarkAttendanceFrame(AttendanceManager attendanceManager) {
        this.attendanceManager = attendanceManager;

        setTitle("Mark Attendance");
        setSize(350, 180);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 5, 5));

        // Student ID
        add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        add(txtStudentId);

        // Course Code
        add(new JLabel("Course Code:"));
        txtCourseCode = new JTextField();
        add(txtCourseCode);

        // Button
        JButton btnMark = new JButton("Mark Present");
        add(btnMark);
        add(new JLabel(""));

        btnMark.addActionListener(e -> markAttendance());

        setVisible(true);
    }

    private void markAttendance() {
        String studentId = txtStudentId.getText();
        String courseCode = txtCourseCode.getText();

        Attendance a = attendanceManager.findAttendance(studentId, courseCode);

        if (a == null) {
            JOptionPane.showMessageDialog(this, "Record not found");
            return;
        }

        a.markPresent();
        JOptionPane.showMessageDialog(this, "Attendance Marked");

        
        txtStudentId.setText("");
        txtCourseCode.setText("");
    }
}
