import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new LoginFrame(new AuthService()).setVisible(true));
    }
}

abstract class User {
    private final String id;
    private String name, email, password;

    User(String id, String name, String email, String password) {
        this.id = id; this.name = name; this.email = email; this.password = password;
    }
    String getId() { return id; }
    String getName() { return name; }
    String getEmail() { return email; }
    void setName(String name) { this.name = name; }
    void setEmail(String email) { this.email = email; }
    void setPassword(String password) { this.password = password; }
    boolean checkPassword(String p) { return password.equals(p); }

    abstract String getRole();
    abstract boolean hasPermission(String feature);

    String toFileLine() { return String.join(",", id, name, email, password, getRole()); }
}

class Admin extends User {
    Admin(String id, String name, String email, String password) { super(id, name, email, password); }
    String getRole() { return "ADMIN"; }
    boolean hasPermission(String feature) { return true; }
}

class Instructor extends User {
    private static final Set<String> PERMS = Set.of("GRADES", "ATTENDANCE", "REPORTS", "HISTORY");
    Instructor(String id, String name, String email, String password) { super(id, name, email, password); }
    String getRole() { return "INSTRUCTOR"; }
    boolean hasPermission(String feature) { return PERMS.contains(feature); }
}

class Student extends User {
    private static final Set<String> PERMS = Set.of("HISTORY");
    Student(String id, String name, String email, String password) { super(id, name, email, password); }
    String getRole() { return "STUDENT"; }
    boolean hasPermission(String feature) { return PERMS.contains(feature); }
}

class UserFileManager {
    static final File DATA_DIR = new File("data");
    private static final File FILE = new File(DATA_DIR, "users.txt");

    static List<User> loadAll() {
        List<User> list = new ArrayList<>();
        DATA_DIR.mkdirs();
        if (!FILE.exists()) {
            list.add(new Admin("admin", "System Admin", "admin@uni.edu", "admin123"));
            list.add(new Instructor("instructor", "Dr. Ahmed", "ahmed@uni.edu", "1234"));
            list.add(new Student("student", "Sara Ali", "sara@uni.edu", "1234"));
            saveAll(list);
            return list;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length < 5) continue;
                list.add(create(p[0], p[1], p[2], p[3], p[4]));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    static void saveAll(List<User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (User u : users) pw.println(u.toFileLine());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static User create(String id, String name, String email, String pass, String role) {
        switch (role) {
            case "ADMIN":      return new Admin(id, name, email, pass);
            case "INSTRUCTOR": return new Instructor(id, name, email, pass);
            default:           return new Student(id, name, email, pass);
        }
    }
}

class AuthService {
    private final List<User> users = UserFileManager.loadAll();
    private User currentUser;

    User login(String id, String password) {
        for (User u : users) {
            if (u.getId().equals(id.trim()) && u.checkPassword(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    void logout() { currentUser = null; }
    User getCurrentUser() { return currentUser; }

    void updateProfile(String name, String email, String newPassword) {
        currentUser.setName(name);
        currentUser.setEmail(email);
        if (!newPassword.isEmpty()) currentUser.setPassword(newPassword);
        UserFileManager.saveAll(users);
    }
}

class UiHelper {
    static final String APP_TITLE = "Student Affairs Management System";

    static JPanel header(String moduleName) {
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel(APP_TITLE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        text.add(title);
        text.add(new JLabel(moduleName));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(text, BorderLayout.CENTER);
        wrapper.add(new JSeparator(), BorderLayout.SOUTH);
        return wrapper;
    }

    static JPanel footer() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        p.add(new JLabel("Data folder: " + UserFileManager.DATA_DIR.getAbsolutePath()));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(new JSeparator(), BorderLayout.NORTH);
        wrapper.add(p, BorderLayout.CENTER);
        return wrapper;
    }

    static JPanel sectionHeading(String title, String description) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 18f));
        p.add(t);
        p.add(new JLabel(description));
        return p;
    }

    static void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 4, 4, 10);
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.insets = new Insets(4, 0, 4, 4);
        form.add(field, c);
    }
}

class LoginFrame extends JFrame {
    private final AuthService auth;
    private final JTextField idField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);

    LoginFrame(AuthService auth) {
        this.auth = auth;
        setTitle(UiHelper.APP_TITLE);
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);

        JPanel form = new JPanel(new GridBagLayout());
        UiHelper.addRow(form, 0, "User ID:", idField);
        UiHelper.addRow(form, 1, "Password:", passField);
        UiHelper.addRow(form, 2, "", loginBtn);

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        wrap.add(form);

        JPanel page = new JPanel(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        page.add(UiHelper.sectionHeading("Login", "Enter your ID and password to continue."),
                BorderLayout.NORTH);
        page.add(wrap, BorderLayout.CENTER);

        add(UiHelper.header("User Module"), BorderLayout.NORTH);
        add(page, BorderLayout.CENTER);
        add(UiHelper.footer(), BorderLayout.SOUTH);
    }

    private void doLogin() {
        User u = auth.login(idField.getText(), new String(passField.getPassword()));
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Wrong ID or password.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        new MainFrame(auth).setVisible(true);
        dispose();
    }
}

class MainFrame extends JFrame {
    private final AuthService auth;

    MainFrame(AuthService auth) {
        this.auth = auth;
        User u = auth.getCurrentUser();

        setTitle(UiHelper.APP_TITLE);
        setSize(984, 621);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Features", buildFeatures());
        tabs.addTab("My Profile", buildProfile(u));

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            auth.logout();
            new LoginFrame(auth).setVisible(true);
            dispose();
        });
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bar.add(new JLabel("Logged in as: " + u.getName() + " (" + u.getRole() + ")"),
                BorderLayout.WEST);
        bar.add(logout, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
        center.add(tabs, BorderLayout.CENTER);
        center.add(bar, BorderLayout.SOUTH);

        add(UiHelper.header("User Module"), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(UiHelper.footer(), BorderLayout.SOUTH);
    }

    private JPanel buildFeatures() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.add(featureButton("Student Management", "MANAGE_STUDENTS"));
        grid.add(featureButton("Course Registration", "REGISTRATION"));
        grid.add(featureButton("Grades Entry", "GRADES"));
        grid.add(featureButton("Attendance", "ATTENDANCE"));
        grid.add(featureButton("Academic History", "HISTORY"));
        grid.add(featureButton("Reports", "REPORTS"));

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 14));
        wrap.add(grid);

        JPanel page = new JPanel(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        page.add(UiHelper.sectionHeading("Features",
                "Features are restricted according to your role."), BorderLayout.NORTH);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    private JButton featureButton(String text, String permission) {
        JButton b = new JButton(text);
        b.setEnabled(auth.getCurrentUser().hasPermission(permission));
        return b;
    }

    private JPanel buildProfile(User u) {
        JTextField idField = new JTextField(u.getId(), 20);
        idField.setEditable(false);
        JTextField nameField = new JTextField(u.getName(), 20);
        JTextField emailField = new JTextField(u.getEmail(), 20);
        JPasswordField passField = new JPasswordField(20);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            auth.updateProfile(nameField.getText(), emailField.getText(),
                    new String(passField.getPassword()));
            passField.setText("");
            JOptionPane.showMessageDialog(this, "Profile updated.");
        });

        JPanel form = new JPanel(new GridBagLayout());
        UiHelper.addRow(form, 0, "ID:", idField);
        UiHelper.addRow(form, 1, "Name:", nameField);
        UiHelper.addRow(form, 2, "Email:", emailField);
        UiHelper.addRow(form, 3, "New password:", passField);
        UiHelper.addRow(form, 4, "", save);

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        wrap.add(form);

        JPanel page = new JPanel(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        page.add(UiHelper.sectionHeading("My Profile",
                "Update your personal information. Your ID can't be changed."),
                BorderLayout.NORTH);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }
}
