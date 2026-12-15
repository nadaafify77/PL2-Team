import java.util.Scanner;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;

class Student {
    private int Student_id;
    private String Student_name;
    private int Student_age;
    private String Student_department;
    private String Student_email;

    public Student(int S_id, String S_name, int S_age, String S_department, String S_email) {
        Student_id = S_id;
        Student_name = S_name;
        Student_age = S_age;
        Student_department = S_department;
        Student_email = S_email;
    }

    public void setid(int S_id) {
        Student_id = S_id;
    }

    public void setname(String S_name) {
        Student_name = S_name;
    }

    public void setage(int S_age) {
        Student_age = S_age;
    }

    public void setdepartment(String S_department) {
        Student_department = S_department;
    }

    public void setemail(String S_email) {
        Student_email = S_email;
    }

    public int getid() {
        return Student_id;
    }

    public String getname() {
        return Student_name;
    }

    public int getage() {
        return Student_age;
    }

    public String getdepartment() {
        return Student_department;
    }

    public String getemail() {
        return Student_email;
    }

    public void displayinfo() {
        System.out.println("The S_id is " + Student_id);
        System.out.println("The S_name is " + Student_name);
        System.out.println("The S_age is " + Student_age);
        System.out.println("The S_department is " + Student_department);
        System.out.println("The S_email is " + Student_email);
    }
}

class Studentmanager {
    ArrayList<Student> students = new ArrayList<Student>();

    public void addstudent(Student student) {
        students.add(student);
    }

    public void displayaddstudents() {
        for (int i = 0; i < students.size(); i++) {
            students.get(i).displayinfo();
        }
    }

    public void searchstudent(int id) {
        for (int i = 0; i < students.size(); i++) {
            if (id == students.get(i).getid()) {
                students.get(i).displayinfo();
                return;
            }
        }
    }

    public void delete(int id) {
        for (int i = 0; i < students.size(); i++) {
            if (id == students.get(i).getid()) {
                students.remove(i);
                return;
            }
        }
    }

    public void updateStudent(int id, String name, int age, String department, String email) {
        for (int i = 0; i < students.size(); i++) {
            if (id == students.get(i).getid()) {

                students.get(i).setname(name);
                students.get(i).setage(age);
                students.get(i).setdepartment(department);
                students.get(i).setemail(email);

                System.out.println("Student updated successfully");
                return;
            }
        }

        System.out.println("Student not found");
    }
}

class StudentFile {

    static void save(Studentmanager sm) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter("students.txt")) {

            for (int i = 0; i < sm.students.size(); i++) {
                Student s = sm.students.get(i);

                writer.println(
                        s.getid() + ";" +
                                s.getname() + ";" +
                                s.getage() + ";" +
                                s.getdepartment() + ";" +
                                s.getemail());
            }

        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(null, "Error Saving File");
        }
    }

    static boolean load(Studentmanager sm) {
        java.io.File file = new java.io.File("students.txt");

        if (!file.exists())
            return false;

        try (java.util.Scanner reader = new java.util.Scanner(file)) {

            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split(";", -1);

                if (data.length != 5)
                    continue;

                try {
                    Student s = new Student(
                            Integer.parseInt(data[0]),
                            data[1],
                            Integer.parseInt(data[2]),
                            data[3],
                            data[4]);

                    sm.addstudent(s);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid student data");
                }
            }

            return true;

        } catch (java.io.FileNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Error Loading File");
            return false;
        }
    }
}

public class Main extends JFrame {

    Studentmanager sm1;
    JTextField[] fields = new JTextField[5];
    JTextArea output = new JTextArea();

    public Main(Studentmanager sm) {

        sm1 = sm;

        setTitle("Student Management");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] labels = { "ID", "Name", "Age", "Department", "Email" };

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));

        for (int i = 0; i < 5; i++) {
            form.add(new JLabel(labels[i]));
            fields[i] = new JTextField();
            form.add(fields[i]);
        }

        JButton add = new JButton("Add");
        JButton show = new JButton("Show All");
        JButton search = new JButton("Search");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel(new GridLayout(2, 3, 5, 5));

        buttons.add(add);
        buttons.add(show);
        buttons.add(search);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        output.setEditable(false);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Add
        add.addActionListener(e -> {
            try {
                Student s = new Student(
                        Integer.parseInt(fields[0].getText().trim()),
                        fields[1].getText(),
                        Integer.parseInt(fields[2].getText().trim()),
                        fields[3].getText(),
                        fields[4].getText());

                sm1.addstudent(s);
                StudentFile.save(sm1);

                JOptionPane.showMessageDialog(this, "Student Added");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid ID and Age");
            }
        });

        // Show All
        show.addActionListener(e -> {
            output.setText("");

            for (int i = 0; i < sm1.students.size(); i++) {
                Student s = sm1.students.get(i);

                output.append(
                        s.getid() + " | " +
                                s.getname() + " | " +
                                s.getage() + " | " +
                                s.getdepartment() + " | " +
                                s.getemail() + "\n");
            }
        });

        // Search
        search.addActionListener(e -> {
            try {
                int id = Integer.parseInt(fields[0].getText().trim());

                output.setText("Student Not Found");

                for (int i = 0; i < sm1.students.size(); i++) {
                    Student s = sm1.students.get(i);

                    if (s.getid() == id) {
                        output.setText(
                                s.getid() + " | " +
                                        s.getname() + " | " +
                                        s.getage() + " | " +
                                        s.getdepartment() + " | " +
                                        s.getemail());

                        break;
                    }
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid ID");
            }
        });

        // Update
        update.addActionListener(e -> {
            try {
                int id = Integer.parseInt(fields[0].getText().trim());
                int age = Integer.parseInt(fields[2].getText().trim());

                boolean found = false;

                for (int i = 0; i < sm1.students.size(); i++) {
                    if (sm1.students.get(i).getid() == id) {
                        found = true;
                        break;
                    }
                }

                if (found) {
                    sm1.updateStudent(
                            id,
                            fields[1].getText(),
                            age,
                            fields[3].getText(),
                            fields[4].getText());

                    StudentFile.save(sm1);

                    JOptionPane.showMessageDialog(this, "Student Updated");

                } else {
                    JOptionPane.showMessageDialog(this, "Student Not Found");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid ID and Age");
            }
        });

        // Delete
        delete.addActionListener(e -> {
            try {
                int id = Integer.parseInt(fields[0].getText().trim());

                int oldSize = sm1.students.size();

                sm1.delete(id);

                if (oldSize > sm1.students.size()) {
                    StudentFile.save(sm1);

                    JOptionPane.showMessageDialog(this, "Student Deleted");

                } else {
                    JOptionPane.showMessageDialog(this, "Student Not Found");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid ID");
            }
        });

        // Clear
        clear.addActionListener(e -> {
            for (int i = 0; i < 5; i++) {
                fields[i].setText("");
            }
        });
    }

    public static void main(String[] args) {

        Studentmanager sm1 = new Studentmanager();

        boolean loaded = StudentFile.load(sm1);

        if (!loaded) {
            Student student1 = new Student(1, "Hady", 19, "Front-End", "efwe@gmail.com");
            Student student2 = new Student(2, "Hassan", 25, "Back-End", "efwww@gmail.com");

            sm1.addstudent(student1);
            sm1.addstudent(student2);

            StudentFile.save(sm1);
        }

        Main window = new Main(sm1);
        window.setVisible(true);
    }
}