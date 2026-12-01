package ui;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Petites boites de dialogue reutilisables. */
public final class Messages {
    private Messages() {
    }

    public static void erreur(Component parent, Exception e) {
        String msg = e.getMessage();
        if (e.getCause() != null && e.getCause().getMessage() != null) {
            msg += "\n(" + e.getCause().getMessage() + ")";
        }
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
