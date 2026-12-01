package ui;

import exception.BibliothequeException;
import model.Utilisateur;
import service.BibliothequeService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Onglet "Utilisateurs" : liste et inscription. */
public class UtilisateursPanel extends JPanel {
    private final BibliothequeService service;
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prenom", "Email", "Date d'inscription"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public UtilisateursPanel(BibliothequeService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnInscrire = new JButton("Inscrire un utilisateur");
        JButton btnActualiser = new JButton("Actualiser");
        bas.add(btnInscrire);
        bas.add(btnActualiser);

        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnInscrire.addActionListener(e -> inscrire());
        btnActualiser.addActionListener(e -> actualiser());

        actualiser();
    }

    public void actualiser() {
        try {
            model.setRowCount(0);
            for (Utilisateur u : service.listerUtilisateurs()) {
                model.addRow(new Object[]{u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                        u.getDateInscription() != null ? format.format(u.getDateInscription()) : ""});
            }
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }

    private void inscrire() {
        JTextField nom = new JTextField(18);
        JTextField prenom = new JTextField(18);
        JTextField email = new JTextField(18);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Nom"));
        p.add(nom);
        p.add(new JLabel("Prenom"));
        p.add(prenom);
        p.add(new JLabel("Email"));
        p.add(email);

        int choix = JOptionPane.showConfirmDialog(this, p, "Inscrire un utilisateur",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            service.inscrireUtilisateur(new Utilisateur(null, nom.getText().trim(),
                    prenom.getText().trim(), email.getText().trim(), new Date()));
            actualiser();
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }
}
