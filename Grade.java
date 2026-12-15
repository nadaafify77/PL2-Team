/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;


public class Grade {
    
    private String studentId;
    private String courseCode;
    private double midterm;
    private double finalExam;
    private double assignments;
    private double quizzes;

    // Constructor
    public Grade(String studentId, String courseCode, 
                 double midterm, double finalExam, 
                 double assignments, double quizzes) {
        
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.midterm = midterm;
        this.finalExam = finalExam;
        this.assignments = assignments;
        this.quizzes = quizzes;
    }

    
    public double calculateTotal() {
        return midterm + finalExam + assignments + quizzes;
    }

    
    public String getLetterGrade() {
        double total = calculateTotal();
        
        if (total >= 90) return "A+";
        if (total >= 85) return "A";
        if (total >= 80) return "B+";
        if (total >= 75) return "B";
        if (total >= 70) return "C+";
        if (total >= 65) return "C";
        if (total >= 60) return "D+";
        if (total >= 50) return "D";
        return "F";
    }

    // Getters
    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public double getMidterm() {
        return midterm;
    }

    public double getFinalExam() {
        return finalExam;
    }

    public double getAssignments() {
        return assignments;
    }

    public double getQuizzes() {
        return quizzes;
    }
}
