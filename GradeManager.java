package javaproject;

import java.util.ArrayList;

public class GradeManager {
    
    private ArrayList<Grade> grades = new ArrayList<>();

    
    public void addGrade(Grade grade) {
        grades.add(grade);
    }

    
    public Grade findGrade(String studentId, String courseCode) {
        for (Grade g : grades) {
            if (g.getStudentId().equals(studentId) && 
                g.getCourseCode().equals(courseCode)) {
                return g;
            }
        }
        return null; 
    }

    
    public ArrayList<Grade> getGradesByStudent(String studentId) {
        ArrayList<Grade> result = new ArrayList<>();
        
        for (Grade g : grades) {
            if (g.getStudentId().equals(studentId)) {
                result.add(g);
            }
        }
        return result;
    }

    
    public int getCount() {
        return grades.size();
    }
    
public void saveToFile() {
    try {
        java.io.PrintWriter writer = new java.io.PrintWriter("grades.txt");
        
        for (Grade g : grades) {
            writer.println(g.getStudentId() + "," + 
                           g.getCourseCode() + "," + 
                           g.getMidterm() + "," + 
                           g.getFinalExam() + "," + 
                           g.getAssignments() + "," + 
                           g.getQuizzes());
        }
        
        writer.close();
    } catch (Exception e) {
        System.out.println("Error saving grades");
    }
}


public void loadFromFile() {
    try {
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("grades.txt"));
        String line;
        grades.clear();
        
        while ((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            
            String studentId = data[0];
            String courseCode = data[1];
            double midterm = Double.parseDouble(data[2]);
            double finalExam = Double.parseDouble(data[3]);
            double assignments = Double.parseDouble(data[4]);
            double quizzes = Double.parseDouble(data[5]);
            
            grades.add(new Grade(studentId, courseCode, midterm, finalExam, assignments, quizzes));
        }
        
        reader.close();
    } catch (Exception e) {
        System.out.println("Error loading grades");
    }
}
}
