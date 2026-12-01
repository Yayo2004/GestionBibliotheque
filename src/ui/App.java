package ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Point d'entree de l'application graphique : lance cette classe. */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // look and feel par defaut
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
