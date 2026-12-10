import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;

public class ReportFrame extends JFrame {

    public ReportFrame() {
        setTitle("Project 7 - Student Affairs Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 660);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        DataStore store = new DataStore("data");
        String errors = store.loadAll();

        add(buildHeader(), BorderLayout.NORTH);

        ReportService service = new ReportService();
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Student Reports", new StudentReportPanel(store.getStudents(), service));
        tabs.addTab("Grade Reports",
                new GradeReportPanel(store.getStudents(), store.getCourses(),
                        store.getGrades(), service));
        tabs.addTab("Attendance Reports",
                new AttendanceReportPanel(store.getStudents(), store.getCourses(),
                        store.getAttendance(), service));
        add(tabs, BorderLayout.CENTER);

        JLabel dataLabel = new JLabel("Data folder: " + new File("data").getAbsolutePath());
        dataLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 12));
        add(dataLabel, BorderLayout.SOUTH);

        if (!errors.isEmpty()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Some data files could not be loaded:\n\n" + errors,
                    "Data Warning", JOptionPane.WARNING_MESSAGE));
        }
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(242, 242, 242));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(190, 190, 190)),
                BorderFactory.createEmptyBorder(12, 16, 10, 16)
        ));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("Student Affairs Management System");
        title.setFont(new Font("Dialog", Font.BOLD, 20));

        JLabel subtitle = new JLabel("Reporting Module");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 13));

        textPanel.add(title);
        textPanel.add(subtitle);
        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }
}
