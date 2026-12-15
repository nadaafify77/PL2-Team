package javaproject;

import javax.swing.*;
import java.awt.*;

public class AddAttendanceFrame extends JFrame {

    private AttendanceManager attendanceManager;

    private JTextField txtStudentId;
    private JTextField txtCourseCode;
    private JTextField txtTotalLectures;

    public AddAttendanceFrame(AttendanceManager attendanceManager) {
        this.attendanceManager = attendanceManager;

        setTitle("Add Attendance");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 5, 5));

        // Student ID
        add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        add(txtStudentId);

        // Course Code
        add(new JLabel("Course Code:"));
        txtCourseCode = new JTextField();
        add(txtCourseCode);

        // Total Lectures
        add(new JLabel("Total Lectures:"));
        txtTotalLectures = new JTextField();
        add(txtTotalLectures);

        // Button
        JButton btnSave = new JButton("Save");
        add(btnSave);
        add(new JLabel(""));

        btnSave.addActionListener(e -> saveAttendance());

        setVisible(true);
    }

    private void saveAttendance() {
        try {
            String studentId = txtStudentId.getText();
            String courseCode = txtCourseCode.getText();
            int totalLectures = Integer.parseInt(txtTotalLectures.getText());

            Attendance attendance = new Attendance(studentId, courseCode, totalLectures);
            attendanceManager.addAttendance(attendance);

            JOptionPane.showMessageDialog(this, "Attendance Added");

            
            txtStudentId.setText("");
            txtCourseCode.setText("");
            txtTotalLectures.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error in data");
        }
    }
}
