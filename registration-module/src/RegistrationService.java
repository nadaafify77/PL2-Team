import java.util.ArrayList;

public class RegistrationService {
    private static final double PASS_MARK = 50;

    private ArrayList<Grade> grades;
    private ArrayList<CourseRule> rules;
    private ArrayList<Registration> registrations;

    public RegistrationService(ArrayList<Grade> grades, ArrayList<CourseRule> rules,
                               ArrayList<Registration> registrations) {
        this.grades = grades;
        this.rules = rules;
        this.registrations = registrations;
    }

    public CourseRule findRule(String courseCode) {
        for (CourseRule rule : rules) {
            if (rule.getCourseCode().equals(courseCode)) {
                return rule;
            }
        }
        return null;
    }

    public int countRegistered(String courseCode) {
        int count = 0;

        for (Registration registration : registrations) {
            if (registration.getCourseCode().equals(courseCode)) {
                count++;
            }
        }

        return count;
    }

    public boolean isRegistered(String studentId, String courseCode) {
        for (Registration registration : registrations) {
            if (registration.getStudentId().equals(studentId)
                    && registration.getCourseCode().equals(courseCode)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPassed(String studentId, String courseCode) {
        for (Grade grade : grades) {
            if (grade.getStudentId().equals(studentId)
                    && grade.getCourseCode().equals(courseCode)
                    && grade.getMark() >= PASS_MARK) {
                return true;
            }
        }
        return false;
    }

    public String checkRegistration(String studentId, String courseCode) {
        if (isRegistered(studentId, courseCode)) {
            return "The student is already registered in " + courseCode + ".";
        }

        CourseRule rule = findRule(courseCode);
        if (rule == null) {
            return "";
        }

        if (!rule.getPrerequisite().isEmpty() && !hasPassed(studentId, rule.getPrerequisite())) {
            return "The student has not passed the prerequisite course "
                    + rule.getPrerequisite() + ".";
        }

        if (countRegistered(courseCode) >= rule.getCapacity()) {
            return "The course " + courseCode + " is full ("
                    + rule.getCapacity() + " students).";
        }

        return "";
    }

    public String register(String studentId, String courseCode) {
        String error = checkRegistration(studentId, courseCode);
        if (!error.isEmpty()) {
            return error;
        }

        registrations.add(new Registration(studentId, courseCode));
        return "";
    }

    public boolean drop(String studentId, String courseCode) {
        for (int i = 0; i < registrations.size(); i++) {
            Registration registration = registrations.get(i);
            if (registration.getStudentId().equals(studentId)
                    && registration.getCourseCode().equals(courseCode)) {
                registrations.remove(i);
                return true;
            }
        }
        return false;
    }

    public String getPrerequisiteText(String courseCode) {
        CourseRule rule = findRule(courseCode);
        if (rule == null || rule.getPrerequisite().isEmpty()) {
            return "None";
        }
        return rule.getPrerequisite();
    }

    public String getSeatsText(String courseCode) {
        CourseRule rule = findRule(courseCode);
        if (rule == null) {
            return "-";
        }
        return countRegistered(courseCode) + " / " + rule.getCapacity();
    }
}