package ui;

import service.BibliothequeService;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.Dimension;

/** Fenetre principale : trois onglets (Documents, Utilisateurs, Emprunts). */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Gestion de Bibliotheque");
        BibliothequeService service = new BibliothequeService();

        DocumentsPanel documents = new DocumentsPanel(service);
        UtilisateursPanel utilisateurs = new UtilisateursPanel(service);
        EmpruntsPanel emprunts = new EmpruntsPanel(service);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Documents", documents);
        onglets.addTab("Utilisateurs", utilisateurs);
        onglets.addTab("Emprunts", emprunts);

        // quand on change d'onglet, on recharge les donnees a jour
        onglets.addChangeListener(e -> {
            switch (onglets.getSelectedIndex()) {
                case 0:
                    documents.actualiser();
                    break;
                case 1:
                    utilisateurs.actualiser();
                    break;
                default:
                    emprunts.actualiser();
                    break;
            }
        });

        setContentPane(onglets);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 450));
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }
}
