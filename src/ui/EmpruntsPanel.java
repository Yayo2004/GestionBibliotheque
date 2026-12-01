package ui;

import exception.BibliothequeException;
import model.DocumentBibliotheque;
import model.Emprunt;
import model.Utilisateur;
import service.BibliothequeService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/** Onglet "Emprunts" : emprunter, retourner, voir retards et penalites. */
public class EmpruntsPanel extends JPanel {
    // Colonnes du tableau (pour eviter les "nombres magiques")
    private static final int COL_ID = 0;
    private static final int COL_RETOURNE = 5;
    private static final int COL_RETARD = 6;

    private static final int DELAI_ACTUALISATION_MS = 60_000; // 60 secondes

    private static final Color FOND_RETARD = new Color(255, 205, 205);       // rouge clair
    private static final Color TEXTE_RETARD = new Color(150, 0, 0);          // rouge fonce
    private static final Color FOND_RETARD_RENDU = new Color(255, 235, 200); // orange clair

    private final BibliothequeService service;
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Utilisateur", "Document", "Date emprunt", "Retour prevu",
                    "Retourne", "Jours de retard", "Penalite (DH)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public EmpruntsPanel(BibliothequeService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEmprunter = new JButton("Nouvel emprunt");
        JButton btnRetourner = new JButton("Retourner la selection");
        JButton btnActualiser = new JButton("Actualiser");
        bas.add(btnEmprunter);
        bas.add(btnRetourner);
        bas.add(btnActualiser);

        JLabel legende = new JLabel("   Rouge = en retard (non rendu)  |  Orange = rendu en retard");
        legende.setForeground(Color.GRAY);
        bas.add(legende);

        table.setRowHeight(24);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new RenduLignes());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnEmprunter.addActionListener(e -> emprunter());
        btnRetourner.addActionListener(e -> retourner());
        btnActualiser.addActionListener(e -> actualiser());

        actualiser();

        // Actualisation automatique : seulement quand l'onglet est visible,
        // et sans fenetre d'erreur (silencieuse) pour ne pas deranger l'utilisateur.
        Timer minuteur = new Timer(DELAI_ACTUALISATION_MS, e -> {
            if (isShowing()) {
                actualiser(true);
            }
        });
        minuteur.start();
    }

    /** Colore les lignes selon l'etat de l'emprunt. */
    private class RenduLignes extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valeur, boolean selectionne,
                                                       boolean focus, int ligne, int colonne) {
            Component c = super.getTableCellRendererComponent(t, valeur, selectionne, focus, ligne, colonne);
            if (selectionne) {
                return c; // on garde la couleur de selection standard
            }
            int m = t.convertRowIndexToModel(ligne);
            boolean retourne = "Oui".equals(model.getValueAt(m, COL_RETOURNE));
            long retard = ((Number) model.getValueAt(m, COL_RETARD)).longValue();

            if (retard > 0 && !retourne) {
                c.setBackground(FOND_RETARD);
                c.setForeground(TEXTE_RETARD);
            } else if (retard > 0) {
                c.setBackground(FOND_RETARD_RENDU);
                c.setForeground(t.getForeground());
            } else {
                c.setBackground(t.getBackground());
                c.setForeground(t.getForeground());
            }
            return c;
        }
    }

    public void actualiser() {
        actualiser(false);
    }

    private void actualiser(boolean silencieux) {
        // on retient la ligne selectionnee pour la retrouver apres rechargement
        Long idSelectionne = null;
        int selection = table.getSelectedRow();
        if (selection >= 0) {
            idSelectionne = ((Number) model.getValueAt(selection, COL_ID)).longValue();
        }

        try {
            List<Emprunt> emprunts = service.listerEmprunts();
            model.setRowCount(0);
            for (Emprunt e : emprunts) {
                model.addRow(new Object[]{
                        e.getId(),
                        e.getUtilisateur() != null ? e.getUtilisateur().getNomComplet() : "?",
                        e.getDocument() != null ? e.getDocument().getTitre() : "?",
                        format.format(e.getDateEmprunt()),
                        format.format(e.getDateRetourPrevue()),
                        e.isRetourne() ? "Oui" : "Non",
                        e.calculerJoursRetard(),
                        e.calculerPenalite()});
            }
            if (idSelectionne != null) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (idSelectionne.equals(((Number) model.getValueAt(i, COL_ID)).longValue())) {
                        table.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }
        } catch (BibliothequeException ex) {
            if (!silencieux) {
                Messages.erreur(this, ex);
            }
        }
    }

    private void emprunter() {
        try {
            List<Utilisateur> utilisateurs = service.listerUtilisateurs();
            List<DocumentBibliotheque> disponibles = new ArrayList<>();
            for (DocumentBibliotheque d : service.listerDocuments()) {
                if (d.isDisponible()) {
                    disponibles.add(d);
                }
            }
            if (utilisateurs.isEmpty()) {
                Messages.info(this, "Aucun utilisateur : inscrivez-en un d'abord (onglet Utilisateurs).");
                return;
            }
            if (disponibles.isEmpty()) {
                Messages.info(this, "Aucun document disponible.");
                return;
            }

            JComboBox<Utilisateur> cbUser = new JComboBox<>(utilisateurs.toArray(new Utilisateur[0]));
            JComboBox<DocumentBibliotheque> cbDoc = new JComboBox<>(disponibles.toArray(new DocumentBibliotheque[0]));
            cbUser.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean sel, boolean focus) {
                    Utilisateur u = (Utilisateur) value;
                    return super.getListCellRendererComponent(list,
                            u == null ? "" : u.getNomComplet() + " (" + u.getEmail() + ")", index, sel, focus);
                }
            });
            cbDoc.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean sel, boolean focus) {
                    DocumentBibliotheque d = (DocumentBibliotheque) value;
                    return super.getListCellRendererComponent(list,
                            d == null ? "" : "[" + d.getType() + "] " + d.getTitre(), index, sel, focus);
                }
            });

            JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
            p.add(new JLabel("Utilisateur"));
            p.add(cbUser);
            p.add(new JLabel("Document"));
            p.add(cbDoc);

            int choix = JOptionPane.showConfirmDialog(this, p, "Nouvel emprunt",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choix != JOptionPane.OK_OPTION) {
                return;
            }
            Utilisateur u = (Utilisateur) cbUser.getSelectedItem();
            DocumentBibliotheque d = (DocumentBibliotheque) cbDoc.getSelectedItem();
            Emprunt e = service.emprunterDocument(u.getId(), d.getId());
            Messages.info(this, "Emprunt enregistre.\nRetour prevu le " + format.format(e.getDateRetourPrevue())
                    + " (" + d.getDureeEmpruntMax() + " jours).");
            actualiser();
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }

    private void retourner() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            Messages.info(this, "Selectionnez d'abord un emprunt dans la liste.");
            return;
        }
        Long id = ((Number) model.getValueAt(ligne, COL_ID)).longValue();
        try {
            double penalite = service.retournerDocument(id);
            Messages.info(this, penalite > 0
                    ? "Document retourne avec retard.\nPenalite a payer : " + penalite + " DH"
                    : "Document retourne. Aucune penalite.");
            actualiser();
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }
}
