package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;
import modele.Observateur; // Import important

public class EcranJeu implements Observateur {

    // Composants liés au .form
    private JPanel mainPanel;
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;
    private JButton btnMissile;
    private JButton btnBombe;
    private JButton btnSonar;
    private JLabel lblMessage;

    // Composants custom
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        // 1. Création des grilles graphiques
        vueGrilleJoueur = new PanneauGrille(gJoueur, false); // false = on voit nos bateaux
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true); // true = caché

        // 2. Injection dans les panneaux du .form
        if (conteneurGrilleJoueur != null) {
            conteneurGrilleJoueur.setLayout(new BorderLayout());
            conteneurGrilleJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);
        }

        if (conteneurGrilleAdversaire != null) {
            conteneurGrilleAdversaire.setLayout(new BorderLayout());
            conteneurGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        }
    }

    // --- IMPLÉMENTATION OBSERVER ---
    // Cette méthode est appelée automatiquement quand la Partie change
    @Override
    public void miseAJour() {
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    // --- GETTERS POUR LE CONTROLEUR ---
    public JButton getBtnMissile() { return btnMissile; }
    public JButton getBtnBombe() { return btnBombe; }
    public JButton getBtnSonar() { return btnSonar; }

    public PanneauGrille getVueGrilleAdversaire() {
        return vueGrilleAdversaire;
    }

    public void setMessage(String msg) {
        if (lblMessage != null) lblMessage.setText(msg);
    }

    public JPanel getMainPanel() { return mainPanel; }
}