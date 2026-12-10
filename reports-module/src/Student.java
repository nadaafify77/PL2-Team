public class Student extends Person {
    private int level;
    private String department;
    private String program;

    public Student(String id, String name, int level, String department, String program) {
        super(id, name);
        this.level = level;
        this.department = department;
        this.program = program;
    }

    public int getLevel() {
        return level;
    }

    public String getDepartment() {
        return department;
    }

    public String getProgram() {
        return program;
    }
}
