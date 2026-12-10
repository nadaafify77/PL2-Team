public class Grade {
    private String studentId;
    private String courseCode;
    private double mark;

    public Grade(String studentId, String courseCode, double mark) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.mark = mark;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public double getMark() {
        return mark;
    }
}
