public class CourseRule {
    private String courseCode;
    private int capacity;
    private String prerequisite;

    public CourseRule(String courseCode, int capacity, String prerequisite) {
        this.courseCode = courseCode;
        this.capacity = capacity;
        this.prerequisite = prerequisite;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getPrerequisite() {
        return prerequisite;
    }
}