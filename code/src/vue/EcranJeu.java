package vue;

import modele.Observateur;
import modele.jeu.Grille;
import javax.swing.*;
import java.awt.*;

public class EcranJeu implements Observateur {

    // Composants principaux
    private JPanel mainPanel;
    private JLabel lblMessage;

    // Boutons
    private JButton btnMissile;
    private JButton btnBombe;
    private JButton btnSonar;

    // Grilles graphiques
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    // --- Composants liés au fichier .form ---
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        // Cas 1 : Création manuelle
        if (mainPanel == null) {
            creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        }
        // Cas 2 : Utilisation du .form
        else {
            initialiserDepuisForm(gJoueur, gAdversaire);
        }
    }

    private void initialiserDepuisForm(Grille gJoueur, Grille gAdversaire) {
        // 1. On crée les grilles graphiques
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);

        // 2. On les injecte dans les panneaux vides du .form
        if (conteneurGrilleJoueur != null) {
            conteneurGrilleJoueur.setLayout(new BorderLayout());
            conteneurGrilleJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);
        }
        if (conteneurGrilleAdversaire != null) {
            conteneurGrilleAdversaire.setLayout(new BorderLayout());
            conteneurGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        }


        JPanel panelBoutons = new JPanel();
        btnMissile = new JButton("\uD83D\uDE80 Missile");
        btnBombe = new JButton("Bombe");
        btnSonar = new JButton("Sonar");

        panelBoutons.add(btnMissile);
        panelBoutons.add(btnBombe);
        panelBoutons.add(btnSonar);

        // On ajoute les boutons au panneau principal (qui est en BorderLayout)
        mainPanel.add(panelBoutons, BorderLayout.SOUTH);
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

        JPanel sud = new JPanel();
        btnMissile = new JButton("Missile");
        btnBombe = new JButton("Bombe");
        btnSonar = new JButton("Sonar");
        sud.add(btnMissile); sud.add(btnBombe); sud.add(btnSonar);
        mainPanel.add(sud, BorderLayout.SOUTH);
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
        // Stats dans le label principal
        String stats = String.format(" [Tour: %d | Eau(J): %d | Eau(IA): %d]", tour, tirsJoueurEau, tirsOrdiEau);
        if (malusTornade > 0) stats += " 🌪️ MALUS";

        if (lblMessage != null) {
            String current = lblMessage.getText().split(" \\[")[0];
            lblMessage.setText(current + stats);
        }

        // Mise à jour du texte des boutons
        if (btnBombe != null) {
            btnBombe.setText("💣 Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0); // Désactive si 0
        }
        if (btnSonar != null) {
            btnSonar.setText("📡 Sonar (" + stockSonar + ")");
            btnSonar.setEnabled(stockSonar > 0); // Désactive si 0
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean aGagne) {
        miseAJourMessage("FIN : " + messageFin);
        miseAJourGrilles();
        // Désactiver les boutons à la fin
        if (btnMissile != null) btnMissile.setEnabled(false);
        if (btnBombe != null) btnBombe.setEnabled(false);
        if (btnSonar != null) btnSonar.setEnabled(false);
    }

    // --- GETTERS ---
    public JButton getBtnMissile() { return btnMissile; }
    public JButton getBtnBombe() { return btnBombe; }
    public JButton getBtnSonar() { return btnSonar; }
    public PanneauGrille getVueGrilleAdversaire() { return vueGrilleAdversaire; }
    public JPanel getMainPanel() { return mainPanel; }
    public void setMessage(String msg) { if(lblMessage!=null) lblMessage.setText(msg); }
}