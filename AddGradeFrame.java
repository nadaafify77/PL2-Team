package javaproject;

import javax.swing.*;
import java.awt.*;

public class AddGradeFrame extends JFrame {

    private GradeManager gradeManager;

    private JTextField txtStudentId;
    private JTextField txtCourseCode;
    private JTextField txtMidterm;
    private JTextField txtFinal;
    private JTextField txtAssignments;
    private JTextField txtQuizzes;

    public AddGradeFrame(GradeManager gradeManager) {
        this.gradeManager = gradeManager;

        setTitle("Add Grade");
        setSize(350, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(7, 2, 5, 5));

        // Student ID
        add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        add(txtStudentId);

        // Course Code
        add(new JLabel("Course Code:"));
        txtCourseCode = new JTextField();
        add(txtCourseCode);

        // Midterm
        add(new JLabel("Midterm:"));
        txtMidterm = new JTextField();
        add(txtMidterm);

        // Final
        add(new JLabel("Final:"));
        txtFinal = new JTextField();
        add(txtFinal);

        // Assignments
        add(new JLabel("Assignments:"));
        txtAssignments = new JTextField();
        add(txtAssignments);

        // Quizzes
        add(new JLabel("Quizzes:"));
        txtQuizzes = new JTextField();
        add(txtQuizzes);

        // Button
        JButton btnSave = new JButton("Save");
        add(btnSave);
        add(new JLabel("")); 

        btnSave.addActionListener(e -> saveGrade());

        setVisible(true);
    }

    private void saveGrade() {
        try {
            String studentId = txtStudentId.getText();
            String courseCode = txtCourseCode.getText();
            double midterm = Double.parseDouble(txtMidterm.getText());
            double finalExam = Double.parseDouble(txtFinal.getText());
            double assignments = Double.parseDouble(txtAssignments.getText());
            double quizzes = Double.parseDouble(txtQuizzes.getText());

            Grade grade = new Grade(studentId, courseCode, midterm, finalExam, assignments, quizzes);
            gradeManager.addGrade(grade);

            JOptionPane.showMessageDialog(this, "Grade Added");
            
            
            txtStudentId.setText("");
            txtCourseCode.setText("");
            txtMidterm.setText("");
            txtFinal.setText("");
            txtAssignments.setText("");
            txtQuizzes.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error in data");
        }
    }
}
