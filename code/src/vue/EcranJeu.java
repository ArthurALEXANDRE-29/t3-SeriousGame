package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;
import modele. Observateur;

public class EcranJeu implements Observateur {

    // Composants liés au . form
    private JPanel mainPanel;
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;
    private JButton btnMissile;
    private JButton btnBombe;
    private JButton btnSonar;
    private JLabel lblMessage;
    private JLabel lblNumeroTour;
    private JLabel lblBateauxJoueur;
    private JLabel lblBateauxOrdi;
    private JLabel lblTirsDansEau;
    private JLabel lblArmesDisponibles;

    // Composants custom
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);

        if (conteneurGrilleJoueur != null) {
            conteneurGrilleJoueur.setLayout(new BorderLayout());
            conteneurGrilleJoueur. add(vueGrilleJoueur, BorderLayout.CENTER);
        }

        if (conteneurGrilleAdversaire != null) {
            conteneurGrilleAdversaire.setLayout(new BorderLayout());
            conteneurGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        }
    }

    public void mettreAJourStats(int tour, int tirsEau, String armesInfo) {
        if (lblNumeroTour != null) lblNumeroTour.setText("Tour :  " + tour);
        if (lblTirsDansEau != null) lblTirsDansEau. setText("Tirs dans l'eau : " + tirsEau);
        if (lblArmesDisponibles != null) lblArmesDisponibles.setText(armesInfo);
    }

    // --- IMPLÉMENTATION OBSERVATEUR ---

    @Override
    public void miseAJourTir() {
        if (vueGrilleJoueur != null) vueGrilleJoueur. repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    @Override
    public void changementMessage(String nouveauMessage) {
        if (lblMessage != null) {
            lblMessage.setText(nouveauMessage);
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean joueurAGagne) {
        // Rafraîchir les grilles une dernière fois
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire. repaint();

        if (lblMessage != null) {
            lblMessage.setText(messageFin);
        }

        // Note : L'écran de fin est maintenant géré par ControleurJeu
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