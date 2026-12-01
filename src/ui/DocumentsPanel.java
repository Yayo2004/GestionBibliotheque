package ui;

import exception.BibliothequeException;
import model.DVD;
import model.DocumentBibliotheque;
import model.Livre;
import model.Magazine;
import service.BibliothequeService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Onglet "Documents" : liste, recherche, ajout et suppression. */
public class DocumentsPanel extends JPanel {
    private final BibliothequeService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Titre", "Annee", "Disponible", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField champRecherche = new JTextField(18);
    private final JComboBox<String> critere = new JComboBox<>(
            new String[]{"Titre", "Auteur / Realisateur / Editeur", "Genre"});

    public DocumentsPanel(BibliothequeService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- barre de recherche (haut) -----
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRechercher = new JButton("Rechercher");
        JButton btnTout = new JButton("Tout afficher");
        haut.add(new JLabel("Rechercher par :"));
        haut.add(critere);
        haut.add(champRecherche);
        haut.add(btnRechercher);
        haut.add(btnTout);

        // ----- boutons d'action (bas) -----
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter un document");
        JButton btnSupprimer = new JButton("Supprimer la selection");
        bas.add(btnAjouter);
        bas.add(btnSupprimer);

        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnRechercher.addActionListener(e -> rechercher());
        champRecherche.addActionListener(e -> rechercher());
        btnTout.addActionListener(e -> {
            champRecherche.setText("");
            actualiser();
        });
        btnAjouter.addActionListener(e -> ajouter());
        btnSupprimer.addActionListener(e -> supprimer());

        actualiser();
    }

    // ---------------- chargement ----------------
    public void actualiser() {
        try {
            afficher(service.listerDocuments());
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }

    private void rechercher() {
        String motif = champRecherche.getText().trim();
        if (motif.isEmpty()) {
            actualiser();
            return;
        }
        try {
            List<DocumentBibliotheque> resultat;
            switch (critere.getSelectedIndex()) {
                case 0:
                    resultat = service.rechercherParTitre(motif);
                    break;
                case 1:
                    resultat = service.rechercherParAuteur(motif);
                    break;
                default:
                    resultat = service.rechercherParGenre(motif);
                    break;
            }
            afficher(resultat);
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }

    private void afficher(List<DocumentBibliotheque> docs) {
        model.setRowCount(0);
        for (DocumentBibliotheque d : docs) {
            model.addRow(new Object[]{d.getId(), d.getType(), d.getTitre(), d.getAnneePublication(),
                    d.isDisponible() ? "Oui" : "Non", details(d)});
        }
    }

    private String details(DocumentBibliotheque d) {
        if (d instanceof Livre) {
            Livre l = (Livre) d;
            return l.getAuteur() + " | ISBN " + l.getIsbn() + " | " + l.getNombrePages() + " p. | " + l.getGenre();
        } else if (d instanceof Magazine) {
            Magazine m = (Magazine) d;
            return "N° " + m.getNumeroEdition() + " | " + m.getMois() + " | " + m.getEditeur();
        } else if (d instanceof DVD) {
            DVD v = (DVD) d;
            return v.getRealisateur() + " | " + v.getDuree() + " min | " + v.getGenre() + " | " + v.getClassification();
        }
        return "";
    }

    // ---------------- ajout ----------------
    private void ajouter() {
        JComboBox<String> cbType = new JComboBox<>(new String[]{"LIVRE", "MAGAZINE", "DVD"});
        JTextField titre = new JTextField(20);
        JTextField annee = new JTextField(6);

        JTextField lAuteur = new JTextField(), lIsbn = new JTextField(), lPages = new JTextField(), lGenre = new JTextField();
        JTextField mNum = new JTextField(), mMois = new JTextField(), mEditeur = new JTextField();
        JTextField dReal = new JTextField(), dDuree = new JTextField(), dGenre = new JTextField(), dClass = new JTextField();

        CardLayout cartes = new CardLayout();
        JPanel zoneSpecifique = new JPanel(cartes);
        zoneSpecifique.add(formulaire("Auteur", lAuteur, "ISBN", lIsbn, "Nombre de pages", lPages, "Genre", lGenre), "LIVRE");
        zoneSpecifique.add(formulaire("Numero d'edition", mNum, "Mois", mMois, "Editeur", mEditeur), "MAGAZINE");
        zoneSpecifique.add(formulaire("Realisateur", dReal, "Duree (min)", dDuree, "Genre", dGenre, "Classification", dClass), "DVD");
        cbType.addActionListener(e -> cartes.show(zoneSpecifique, (String) cbType.getSelectedItem()));

        JPanel commun = new JPanel(new GridLayout(0, 2, 6, 6));
        commun.add(new JLabel("Type"));
        commun.add(cbType);
        commun.add(new JLabel("Titre"));
        commun.add(titre);
        commun.add(new JLabel("Annee de publication"));
        commun.add(annee);

        JPanel contenu = new JPanel(new BorderLayout(6, 10));
        contenu.add(commun, BorderLayout.NORTH);
        contenu.add(zoneSpecifique, BorderLayout.CENTER);

        int choix = JOptionPane.showConfirmDialog(this, contenu, "Ajouter un document",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int an = Integer.parseInt(annee.getText().trim());
            DocumentBibliotheque doc;
            switch ((String) cbType.getSelectedItem()) {
                case "LIVRE":
                    doc = new Livre(null, titre.getText().trim(), an, lAuteur.getText().trim(),
                            lIsbn.getText().trim(), Integer.parseInt(lPages.getText().trim()), lGenre.getText().trim());
                    break;
                case "MAGAZINE":
                    doc = new Magazine(null, titre.getText().trim(), an,
                            Integer.parseInt(mNum.getText().trim()), mMois.getText().trim(), mEditeur.getText().trim());
                    break;
                default:
                    doc = new DVD(null, titre.getText().trim(), an, dReal.getText().trim(),
                            Integer.parseInt(dDuree.getText().trim()), dGenre.getText().trim(), dClass.getText().trim());
                    break;
            }
            service.ajouterDocument(doc);
            actualiser();
        } catch (NumberFormatException e) {
            Messages.erreur(this, "Annee, pages, numero d'edition et duree doivent etre des nombres.");
        } catch (BibliothequeException e) {
            Messages.erreur(this, e);
        }
    }

    /** Construit un petit formulaire : "etiquette, champ, etiquette, champ, ...". */
    private JPanel formulaire(Object... elements) {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int i = 0; i < elements.length; i += 2) {
            p.add(new JLabel((String) elements[i]));
            p.add((JTextField) elements[i + 1]);
        }
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.add(p, BorderLayout.NORTH);
        return conteneur;
    }

    // ---------------- suppression ----------------
    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            Messages.info(this, "Selectionnez d'abord un document dans la liste.");
            return;
        }
        Long id = ((Number) model.getValueAt(ligne, 0)).longValue();
        String titre = String.valueOf(model.getValueAt(ligne, 2));
        int choix = JOptionPane.showConfirmDialog(this, "Supprimer \"" + titre + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.supprimerDocument(id);
            actualiser();
        } catch (BibliothequeException e) {
            Messages.erreur(this, "Suppression impossible (le document a peut-etre deja ete emprunte).\n"
                    + e.getMessage());
        }
    }
}
