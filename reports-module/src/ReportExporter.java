import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportExporter {

    public static void saveTable(Component parent, String defaultName, String heading,
                                 String details, JTable table, String summary) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Report");
        chooser.setSelectedFile(new File(defaultName));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getAbsolutePath() + ".txt");
        }

        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(parent,
                    "A file with that name already exists. Replace it?",
                    "Replace File", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            writeTable(file, heading, details, table, summary);
            JOptionPane.showMessageDialog(parent, "Report saved to:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Could not save the report.\n" + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void writeTable(File file, String heading, String details, JTable table,
                           String summary) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writer.println(heading);
            writer.println("Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
            if (details != null && !details.trim().isEmpty()) {
                writer.println(details);
            }
            writer.println();

            for (int column = 0; column < table.getColumnCount(); column++) {
                if (column > 0) {
                    writer.print("\t");
                }
                writer.print(table.getColumnName(column));
            }
            writer.println();

            for (int row = 0; row < table.getRowCount(); row++) {
                for (int column = 0; column < table.getColumnCount(); column++) {
                    if (column > 0) {
                        writer.print("\t");
                    }
                    Object value = table.getValueAt(row, column);
                    writer.print(value == null ? "" : value.toString());
                }
                writer.println();
            }

            writer.println();
            writer.println(summary);
        }
    }
}
