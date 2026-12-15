public class Attendance {
    private String studentId;
    private String courseCode;
    private String date;
    private boolean present;

    public Attendance(String studentId, String courseCode, String date, boolean present) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.date = date;
        this.present = present;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getDate() {
        return date;
    }

    public boolean isPresent() {
        return present;
    }
}
