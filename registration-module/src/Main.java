import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Keep the default look and feel if the system one is not available.
        }

        SwingUtilities.invokeLater(() -> new RegistrationFrame().setVisible(true));
    }
}