package javaproject;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {

    private GradeManager gradeManager = new GradeManager();
    private AttendanceManager attendanceManager = new AttendanceManager();

    public MainMenu() {
        setTitle("Student System");
        setSize(300, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(7, 1, 8, 8));

        JButton btnAddGrade = new JButton("1. Add Grade");
        JButton btnAddAttendance = new JButton("2. Add Attendance");
        JButton btnMarkAttendance = new JButton("3. Mark Attendance");
        JButton btnViewReport = new JButton("4. View Report");
        JButton btnSave = new JButton("5. Save Data");
        JButton btnLoad = new JButton("6. Load Data");
        JButton btnExit = new JButton("Exit");

        
        Font smallFont = new Font("Arial", Font.PLAIN, 13);
        btnAddGrade.setFont(smallFont);
        btnAddAttendance.setFont(smallFont);
        btnMarkAttendance.setFont(smallFont);
        btnViewReport.setFont(smallFont);
        btnSave.setFont(smallFont);
        btnLoad.setFont(smallFont);
        btnExit.setFont(smallFont);

        add(btnAddGrade);
        add(btnAddAttendance);
        add(btnMarkAttendance);
        add(btnViewReport);
        add(btnSave);
        add(btnLoad);
        add(btnExit);

        // Actions
        btnAddGrade.addActionListener(e -> new AddGradeFrame(gradeManager));
        btnAddAttendance.addActionListener(e -> new AddAttendanceFrame(attendanceManager));
        btnMarkAttendance.addActionListener(e -> new MarkAttendanceFrame(attendanceManager));
        btnViewReport.addActionListener(e -> new ViewReportFrame(gradeManager, attendanceManager));

        btnSave.addActionListener(e -> {
            gradeManager.saveToFile();
            attendanceManager.saveToFile();
            JOptionPane.showMessageDialog(this, "Data Saved");
        });

        btnLoad.addActionListener(e -> {
            gradeManager.loadFromFile();
            attendanceManager.loadFromFile();
            JOptionPane.showMessageDialog(this, "Data Loaded");
        });

        btnExit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    public static void main(String[] args) {
        new MainMenu();
    }
}
