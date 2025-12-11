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
    private JLabel lblMessage;

    // Boutons d'armes (créés dynamiquement si pas dans le .form)
    private JButton btnMissile;
    private JButton btnBombe;
    private JButton btnSonar;

    // Composants custom
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        // Si mainPanel est null (pas de . form), créer l'interface programmatiquement
        if (mainPanel == null) {
            creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        } else {
            // Utiliser le .form
            vueGrilleJoueur = new PanneauGrille(gJoueur, false);
            vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);

            if (conteneurGrilleJoueur != null) {
                conteneurGrilleJoueur.setLayout(new BorderLayout());
                conteneurGrilleJoueur. add(vueGrilleJoueur, BorderLayout.CENTER);
            }

            if (conteneurGrilleAdversaire != null) {
                conteneurGrilleAdversaire.setLayout(new BorderLayout());
                conteneurGrilleAdversaire. add(vueGrilleAdversaire, BorderLayout.CENTER);
            }
        }
    }

    /**
     * Crée l'interface sans fichier .form
     */
    private void creerInterfaceProgrammatiquement(Grille gJoueur, Grille gAdversaire) {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory. createEmptyBorder(10, 10, 10, 10));

        // --- NORD :  Message ---
        lblMessage = new JLabel("Bataille Navale - À vous de jouer !", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Arial", Font.BOLD, 16));
        lblMessage.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        mainPanel.add(lblMessage, BorderLayout.NORTH);

        // --- CENTRE : Grilles ---
        JPanel panelGrilles = new JPanel(new GridLayout(1, 2, 20, 0));

        // Grille joueur
        JPanel panelGrilleJoueur = new JPanel(new BorderLayout());
        panelGrilleJoueur.add(new JLabel("Votre flotte", SwingConstants.CENTER), BorderLayout.NORTH);
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        panelGrilleJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);
        panelGrilles.add(panelGrilleJoueur);

        // Grille adversaire
        JPanel panelGrilleAdversaire = new JPanel(new BorderLayout());
        panelGrilleAdversaire. add(new JLabel("Flotte ennemie", SwingConstants.CENTER), BorderLayout.NORTH);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);
        panelGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        panelGrilles.add(panelGrilleAdversaire);

        mainPanel.add(panelGrilles, BorderLayout.CENTER);

        // --- SUD : Boutons d'armes ---
        JPanel panelArmes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        btnMissile = new JButton("🚀 Missile");
        btnBombe = new JButton("💣 Bombe");
        btnSonar = new JButton("📡 Sonar");

        panelArmes.add(btnMissile);
        panelArmes.add(btnBombe);
        panelArmes.add(btnSonar);

        mainPanel.add(panelArmes, BorderLayout. SOUTH);
    }

    // --- IMPLÉMENTATION OBSERVATEUR (uniquement ce qui est nécessaire) ---

    @Override
    public void miseAJourGrilles() {
        if (vueGrilleJoueur != null) vueGrilleJoueur. repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    @Override
    public void miseAJourMessage(String message) {
        if (lblMessage != null) {
            lblMessage.setText(message);
        }
    }

    @Override
    public void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade) {
        // Optionnel : afficher les stats dans un label dédié si besoin
        // Pour l'instant, on peut les intégrer au message ou les ignorer
    }

    @Override
    public void finDePartie(String message, boolean victoire) {
        miseAJourGrilles();
        miseAJourMessage(message);
        // L'écran de fin est géré par le ControleurJeu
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