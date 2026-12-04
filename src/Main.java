import java.sql.SQLException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Swing will use its default appearance.
        }

        // Keep standard Swing dialogs and dropdowns readable across operating systems.
        UIManager.put("OptionPane.background", java.awt.Color.WHITE);
        UIManager.put("Panel.background", java.awt.Color.WHITE);
        UIManager.put("OptionPane.messageForeground", new java.awt.Color(43, 54, 72));
        UIManager.put("OptionPane.buttonBackground", new java.awt.Color(38, 59, 94));
        UIManager.put("OptionPane.buttonForeground", java.awt.Color.WHITE);
        UIManager.put("ButtonUI", "javax.swing.plaf.basic.BasicButtonUI");
        UIManager.put("Button.background", new java.awt.Color(38, 59, 94));
        UIManager.put("Button.foreground", java.awt.Color.WHITE);
        UIManager.put("Button.select", new java.awt.Color(20, 137, 130));
        UIManager.put("Button.focus", new java.awt.Color(20, 137, 130));
        UIManager.put("ComboBox.background", java.awt.Color.WHITE);
        UIManager.put("ComboBox.foreground", new java.awt.Color(43, 54, 72));
        UIManager.put("ComboBox.selectionBackground", new java.awt.Color(20, 137, 130));
        UIManager.put("ComboBox.selectionForeground", java.awt.Color.WHITE);

        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager database = new DatabaseManager("lost_found.db");
                LostFoundSystem system = new LostFoundSystem(database);
                LostFoundGUI window = new LostFoundGUI(system, database);
                window.setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "The application could not connect to SQLite.\n"
                                + e.getMessage() + "\n\nOpen the project with Maven so the SQLite JDBC driver is added.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
