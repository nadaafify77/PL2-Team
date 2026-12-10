import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class DataStore {
    private String folder;
    private ArrayList<Student> students = new ArrayList<>();
    private ArrayList<Course> courses = new ArrayList<>();
    private ArrayList<Grade> grades = new ArrayList<>();
    private ArrayList<Attendance> attendance = new ArrayList<>();

    public DataStore(String folder) {
        this.folder = folder;
    }

    public String loadAll() {
        StringBuilder errors = new StringBuilder();

        try {
            loadStudents();
        } catch (IOException e) {
            errors.append("students.txt - ").append(e.getMessage()).append("\n");
        }

        try {
            loadCourses();
        } catch (IOException e) {
            errors.append("courses.txt - ").append(e.getMessage()).append("\n");
        }

        try {
            loadGrades();
        } catch (IOException e) {
            errors.append("grades.txt - ").append(e.getMessage()).append("\n");
        }

        try {
            loadAttendance();
        } catch (IOException e) {
            errors.append("attendance.txt - ").append(e.getMessage()).append("\n");
        }

        return errors.toString();
    }

    private void loadStudents() throws IOException {
        students = new ArrayList<>();

        for (String line : readFile("students.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 5) {
                continue;
            }

            try {
                students.add(new Student(
                        parts[0].trim(),
                        parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        parts[3].trim(),
                        parts[4].trim()
                ));
            } catch (NumberFormatException e) {
                System.out.println("Skipped student line: " + line);
            }
        }
    }

    private void loadCourses() throws IOException {
        courses = new ArrayList<>();

        for (String line : readFile("courses.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 3) {
                continue;
            }

            courses.add(new Course(parts[0].trim(), parts[1].trim(), parts[2].trim()));
        }
    }

    private void loadGrades() throws IOException {
        grades = new ArrayList<>();

        for (String line : readFile("grades.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 3) {
                continue;
            }

            try {
                grades.add(new Grade(
                        parts[0].trim(),
                        parts[1].trim(),
                        Double.parseDouble(parts[2].trim())
                ));
            } catch (NumberFormatException e) {
                System.out.println("Skipped grade line: " + line);
            }
        }
    }

    private void loadAttendance() throws IOException {
        attendance = new ArrayList<>();

        for (String line : readFile("attendance.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 4) {
                continue;
            }

            boolean present = parts[3].trim().equalsIgnoreCase("P");
            attendance.add(new Attendance(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    present
            ));
        }
    }

    private ArrayList<String> readFile(String fileName) throws IOException {
        Path path = Paths.get(folder, fileName);
        if (!Files.exists(path)) {
            throw new IOException("File not found at " + path.toAbsolutePath());
        }

        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while (line != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
        }

        return lines;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public ArrayList<Grade> getGrades() {
        return grades;
    }

    public ArrayList<Attendance> getAttendance() {
        return attendance;
    }
}
