package vue;

import modele.Observateur;
import modele.jeu.Grille;
import javax.swing.*;
import java.awt.*;

public class EcranJeu implements Observateur {

    private JPanel mainPanel;
    private JLabel lblMessage;
    private JButton btnMissile, btnBombe, btnSonar;
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    // Composants liés au form (pour compatibilité)
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        // Si le mainPanel n'est pas null, c'est que le .form a été chargé par IntelliJ
        if (mainPanel == null) {
            creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        } else {
            initialiserDepuisForm(gJoueur, gAdversaire);
        }
    }

    private void initialiserDepuisForm(Grille gJoueur, Grille gAdversaire) {
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);

        if (conteneurGrilleJoueur != null) {
            conteneurGrilleJoueur.setLayout(new BorderLayout());
            conteneurGrilleJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);
        }
        if (conteneurGrilleAdversaire != null) {
            conteneurGrilleAdversaire.setLayout(new BorderLayout());
            conteneurGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        }
        ajouterPanelBoutons();
    }

    private void creerInterfaceProgrammatiquement(Grille gJoueur, Grille gAdversaire) {
        mainPanel = new JPanel(new BorderLayout(10, 10));

        lblMessage = new JLabel("En attente...", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(lblMessage, BorderLayout.NORTH);

        JPanel centre = new JPanel(new GridLayout(1, 2));
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);

        JPanel pJoueur = new JPanel(new BorderLayout());
        pJoueur.add(new JLabel("MA FLOTTE", SwingConstants.CENTER), BorderLayout.NORTH);
        pJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);

        JPanel pAdv = new JPanel(new BorderLayout());
        pAdv.add(new JLabel("RADAR ADVERSE", SwingConstants.CENTER), BorderLayout.NORTH);
        pAdv.add(vueGrilleAdversaire, BorderLayout.CENTER);

        centre.add(pJoueur);
        centre.add(pAdv);
        mainPanel.add(centre, BorderLayout.CENTER);

        ajouterPanelBoutons();
    }

    // Méthode factorisée pour ajouter les boutons (Optimisation maintenue)
    private void ajouterPanelBoutons() {
        JPanel panelBoutons = new JPanel();
        btnMissile = new JButton("🚀 Missile");
        btnBombe = new JButton("Bombe");
        btnSonar = new JButton("Sonar");

        panelBoutons.add(btnMissile);
        panelBoutons.add(btnBombe);
        panelBoutons.add(btnSonar);

        if (mainPanel != null) {
            mainPanel.add(panelBoutons, BorderLayout.SOUTH);
        }
    }

    // --- IMPLÉMENTATION OBSERVATEUR ---
    @Override
    public void miseAJourGrilles() {
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblMessage != null) lblMessage.setText(nouveauMessage);
    }

    @Override
    public void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade, int stockBombe, int stockSonar) {
        String stats = String.format(" [Tour: %d | Eau(J): %d | Eau(IA): %d]", tour, tirsJoueurEau, tirsOrdiEau);
        if (malusTornade > 0) stats += " 🌪️ MALUS";

        if (lblMessage != null) {
            String current = lblMessage.getText().split(" \\[")[0];
            lblMessage.setText(current + stats);
        }

        if (btnBombe != null) {
            btnBombe.setText("💣 Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0);
        }
        if (btnSonar != null) {
            btnSonar.setText("📡 Sonar (" + stockSonar + ")");
            btnSonar.setEnabled(stockSonar > 0);
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean aGagne) {
        miseAJourMessage("FIN : " + messageFin);
        miseAJourGrilles();
        if (btnMissile != null) btnMissile.setEnabled(false);
        if (btnBombe != null) btnBombe.setEnabled(false);
        if (btnSonar != null) btnSonar.setEnabled(false);
    }

    public JButton getBtnMissile() { return btnMissile; }
    public JButton getBtnBombe() { return btnBombe; }
    public JButton getBtnSonar() { return btnSonar; }
    public PanneauGrille getVueGrilleAdversaire() { return vueGrilleAdversaire; }
    public JPanel getMainPanel() { return mainPanel; }
    public void setMessage(String msg) { if(lblMessage!=null) lblMessage.setText(msg); }
}