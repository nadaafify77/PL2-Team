public class AttendanceSummary {
    private Student student;
    private int classesHeld;
    private int classesAttended;

    public AttendanceSummary(Student student, int classesHeld, int classesAttended) {
        this.student = student;
        this.classesHeld = classesHeld;
        this.classesAttended = classesAttended;
    }

    public Student getStudent() {
        return student;
    }

    public int getClassesHeld() {
        return classesHeld;
    }

    public int getClassesAttended() {
        return classesAttended;
    }

    public int getClassesAbsent() {
        return classesHeld - classesAttended;
    }

    public double getPercentage() {
        if (classesHeld == 0) {
            return 0;
        }
        return classesAttended * 100.0 / classesHeld;
    }
}
