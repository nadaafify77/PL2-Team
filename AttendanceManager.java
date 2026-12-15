package javaproject;

import java.util.ArrayList;

public class AttendanceManager {
    
    private ArrayList<Attendance> records = new ArrayList<>();

    
    public void addAttendance(Attendance attendance) {
        records.add(attendance);
    }

    
    public Attendance findAttendance(String studentId, String courseCode) {
        for (Attendance a : records) {
            if (a.getStudentId().equals(studentId) && 
                a.getCourseCode().equals(courseCode)) {
                return a;
            }
        }
        return null;
    }

    
    public ArrayList<Attendance> getAttendanceByStudent(String studentId) {
        ArrayList<Attendance> result = new ArrayList<>();
        
        for (Attendance a : records) {
            if (a.getStudentId().equals(studentId)) {
                result.add(a);
            }
        }
        return result;
    }

    
    public void markPresent(String studentId, String courseCode) {
        Attendance a = findAttendance(studentId, courseCode);
        if (a != null) {
            a.markPresent();
        }
    }

    
    public int getCount() {
        return records.size();
    }
    
public void saveToFile() {
    try {
        java.io.PrintWriter writer = new java.io.PrintWriter("attendance.txt");
        
        for (Attendance a : records) {
            writer.println(a.getStudentId() + "," + 
                           a.getCourseCode() + "," + 
                           a.getTotalLectures() + "," + 
                           a.getAttendedLectures());
        }
        
        writer.close();
    } catch (Exception e) {
        System.out.println("Error saving attendance");
    }
}

public void loadFromFile() {
    try {
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("attendance.txt"));
        String line;
        records.clear();
        
        while ((line = reader.readLine()) != null) {
            String[] data = line.split(",");
            
            String studentId = data[0];
            String courseCode = data[1];
            int totalLectures = Integer.parseInt(data[2]);
            int attended = Integer.parseInt(data[3]);
            
            Attendance a = new Attendance(studentId, courseCode, totalLectures);
            
            
            for (int i = 0; i < attended; i++) {
                a.markPresent();
            }
            
            records.add(a);
        }
        
        reader.close();
    } catch (Exception e) {
        System.out.println("Error loading attendance");
    }
}
}
