import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.TreeSet;

public class ReportService {

    public ArrayList<Student> filterStudents(ArrayList<Student> students, String level,
                                             String department, String program) {
        ArrayList<Student> result = new ArrayList<>();

        for (Student student : students) {
            if (!level.equals("All") && student.getLevel() != Integer.parseInt(level)) {
                continue;
            }
            if (!department.equals("All") && !student.getDepartment().equals(department)) {
                continue;
            }
            if (!program.equals("All") && !student.getProgram().equals(program)) {
                continue;
            }
            result.add(student);
        }

        return result;
    }

    public ArrayList<String> getLevels(ArrayList<Student> students) {
        TreeSet<Integer> levels = new TreeSet<>();

        for (Student student : students) {
            levels.add(student.getLevel());
        }

        ArrayList<String> result = new ArrayList<>();
        for (int level : levels) {
            result.add(String.valueOf(level));
        }
        return result;
    }

    public ArrayList<String> getDepartments(ArrayList<Student> students) {
        TreeSet<String> departments = new TreeSet<>();

        for (Student student : students) {
            departments.add(student.getDepartment());
        }

        return new ArrayList<>(departments);
    }

    public ArrayList<String> getPrograms(ArrayList<Student> students) {
        TreeSet<String> programs = new TreeSet<>();

        for (Student student : students) {
            programs.add(student.getProgram());
        }

        return new ArrayList<>(programs);
    }

    public ArrayList<Course> getCourses(ArrayList<Course> courses) {
        ArrayList<Course> result = new ArrayList<>(courses);
        result.sort(Comparator.comparing(Course::getCode));
        return result;
    }

    public Student findStudent(ArrayList<Student> students, String studentId) {
        for (Student student : students) {
            if (student.getId().equals(studentId)) {
                return student;
            }
        }
        return null;
    }

    public ArrayList<Grade> getGradesForCourse(ArrayList<Grade> grades, String courseCode) {
        ArrayList<Grade> result = new ArrayList<>();

        for (Grade grade : grades) {
            if (grade.getCourseCode().equals(courseCode)) {
                result.add(grade);
            }
        }

        return result;
    }

    public double averageMark(ArrayList<Grade> grades) {
        if (grades.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (Grade grade : grades) {
            total += grade.getMark();
        }

        return total / grades.size();
    }

    public ArrayList<AttendanceSummary> getAttendanceSummary(ArrayList<Attendance> attendance,
                                                             ArrayList<Student> students,
                                                             String courseCode) {
        Set<String> dates = new HashSet<>();
        LinkedHashMap<String, Integer> presentCounts = new LinkedHashMap<>();

        for (Attendance record : attendance) {
            if (!record.getCourseCode().equals(courseCode)) {
                continue;
            }

            dates.add(record.getDate());

            if (!presentCounts.containsKey(record.getStudentId())) {
                presentCounts.put(record.getStudentId(), 0);
            }

            if (record.isPresent()) {
                presentCounts.put(record.getStudentId(),
                        presentCounts.get(record.getStudentId()) + 1);
            }
        }

        ArrayList<AttendanceSummary> result = new ArrayList<>();
        int classesHeld = dates.size();

        for (String studentId : presentCounts.keySet()) {
            Student student = findStudent(students, studentId);
            if (student != null) {
                int attended = presentCounts.get(studentId);
                if (attended > classesHeld) {
                    attended = classesHeld;
                }
                result.add(new AttendanceSummary(student, classesHeld, attended));
            }
        }

        result.sort(Comparator.comparing(summary -> summary.getStudent().getId()));
        return result;
    }

    public double averageAttendance(ArrayList<AttendanceSummary> summaries) {
        if (summaries.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (AttendanceSummary summary : summaries) {
            total += summary.getPercentage();
        }

        return total / summaries.size();
    }
}
