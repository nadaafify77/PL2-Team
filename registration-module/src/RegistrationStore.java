import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class RegistrationStore {
    private String folder;
    private ArrayList<Registration> registrations = new ArrayList<>();
    private ArrayList<CourseRule> rules = new ArrayList<>();

    public RegistrationStore(String folder) {
        this.folder = folder;
    }

    public String loadAll() {
        StringBuilder errors = new StringBuilder();

        try {
            loadRegistrations();
        } catch (IOException e) {
            errors.append("registrations.txt - ").append(e.getMessage()).append("\n");
        }

        try {
            loadRules();
        } catch (IOException e) {
            errors.append("course_rules.txt - ").append(e.getMessage()).append("\n");
        }

        return errors.toString();
    }

    private void loadRegistrations() throws IOException {
        registrations = new ArrayList<>();

        for (String line : readFile("registrations.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 2) {
                continue;
            }

            registrations.add(new Registration(parts[0].trim(), parts[1].trim()));
        }
    }

    private void loadRules() throws IOException {
        rules = new ArrayList<>();

        for (String line : readFile("course_rules.txt")) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 3) {
                continue;
            }

            try {
                String prerequisite = parts[2].trim();
                if (prerequisite.equals("-")) {
                    prerequisite = "";
                }

                rules.add(new CourseRule(
                        parts[0].trim(),
                        Integer.parseInt(parts[1].trim()),
                        prerequisite
                ));
            } catch (NumberFormatException e) {
                System.out.println("Skipped rule line: " + line);
            }
        }
    }

    public void saveRegistrations() throws IOException {
        Path path = Paths.get(folder, "registrations.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("# Registration records: studentId|courseCode");
            writer.newLine();

            for (Registration registration : registrations) {
                writer.write(registration.getStudentId() + "|" + registration.getCourseCode());
                writer.newLine();
            }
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

    public ArrayList<Registration> getRegistrations() {
        return registrations;
    }

    public ArrayList<CourseRule> getRules() {
        return rules;
    }
}