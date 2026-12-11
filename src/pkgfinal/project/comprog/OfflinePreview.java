package pkgfinal.project.comprog;

import java.awt.Component;
import java.awt.Container;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;

final class OfflinePreview {

    private OfflinePreview() {
    }

    static void showIfUnavailable(JFrame frame) {
        boolean available;
        try (Connection connection = dbconnection.connect()) {
            available = connection != null;
        } catch (SQLException ex) {
            available = false;
        }
        showIfUnavailable(frame, available);
    }

    static void showIfUnavailable(JFrame frame, boolean databaseAvailable) {
        if (databaseAvailable) {
            return;
        }

        disableDatabaseControls(frame.getContentPane());
        JOptionPane.showMessageDialog(frame,
                "The database is unavailable. This screen is open for preview only; "
                + "database actions are disabled.",
                "Offline preview",
                JOptionPane.WARNING_MESSAGE);
    }

    private static void disableDatabaseControls(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof AbstractButton
                    || component instanceof JComboBox<?>
                    || component instanceof JSpinner
                    || component instanceof JTable
                    || component instanceof JTextComponent) {
                component.setEnabled(false);
            }
            if (component instanceof Container child) {
                disableDatabaseControls(child);
            }
        }
    }
}
