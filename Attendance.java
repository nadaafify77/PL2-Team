/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;

public class Attendance {
    
    private String studentId;
    private String courseCode;
    private int totalLectures;
    private int attendedLectures;

    // Constructor
    public Attendance(String studentId, String courseCode, int totalLectures) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.totalLectures = totalLectures;
        this.attendedLectures = 0;   
    }

   
    public void markPresent() {
        if (attendedLectures < totalLectures) {
            attendedLectures++;
        }
    }

   
    public double getPercentage() {
        if (totalLectures == 0) {
            return 0;
        }
        return (attendedLectures * 100.0) / totalLectures;
    }

    
    public boolean isEligible() {
        return getPercentage() >= 75;
    }

    // Getters
    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public int getTotalLectures() {
        return totalLectures;
    }

    public int getAttendedLectures() {
        return attendedLectures;
    }
}
