package vue;

import modele.Observateur;
import modele.arme.TypeArme;
import modele.jeu.Grille;
import javax.swing.*;
import java.awt.*;

public class EcranJeu implements Observateur {

    private JPanel mainPanel;
    private JLabel lblMessage;
    private JTextArea zoneHistorique;
    private JButton btnMissile, btnBombe, btnSonar;
    private PanneauGrille vueGrilleJoueur, vueGrilleAdversaire;

    // Composants liés au form IntelliJ (compatibilité)
    private JPanel conteneurGrilleJoueur, conteneurGrilleAdversaire, conteneurGrilles;

    // Emojis
    private static final String EMOJI_FUSEE = "\uD83D\uDE80"; // 🚀
    private static final String EMOJI_BOMBE = "\uD83D\uDCA3"; // 💣
    private static final String EMOJI_SONAR = "\uD83D\uDCE1"; // 📡
    private static final String EMOJI_TORNADE = "\uD83C\uDF2A"; // 🌪️

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        if (mainPanel == null) creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        else initialiserDepuisForm(gJoueur, gAdversaire);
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
        // Ajout historique à droite
        mainPanel.add(creerComposantHistorique(), BorderLayout.EAST);
        ajouterPanelBoutons();
    }

    private void creerInterfaceProgrammatiquement(Grille gJoueur, Grille gAdversaire) {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblMessage = new JLabel("La partie commence !", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Arial", Font.BOLD, 16));
        lblMessage.setForeground(new Color(50, 50, 150));
        mainPanel.add(lblMessage, BorderLayout.NORTH);

        JPanel centreGrilles = new JPanel(new GridLayout(1, 2, 20, 0));

        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        JPanel pJoueur = new JPanel(new BorderLayout());
        pJoueur.add(new JLabel("MA FLOTTE", SwingConstants.CENTER), BorderLayout.NORTH);
        pJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);

        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);
        JPanel pAdv = new JPanel(new BorderLayout());
        pAdv.add(new JLabel("RADAR ADVERSE", SwingConstants.CENTER), BorderLayout.NORTH);
        pAdv.add(vueGrilleAdversaire, BorderLayout.CENTER);

        centreGrilles.add(pJoueur);
        centreGrilles.add(pAdv);
        mainPanel.add(centreGrilles, BorderLayout.CENTER);

        mainPanel.add(creerComposantHistorique(), BorderLayout.EAST);
        ajouterPanelBoutons();
    }

    private JScrollPane creerComposantHistorique() {
        zoneHistorique = new JTextArea(20, 20); // Taille en colonnes/lignes
        zoneHistorique.setEditable(false);
        // Police pour historique
        zoneHistorique.setFont(new Font("Monospaced", Font.PLAIN, 12));
        zoneHistorique.setLineWrap(true);
        zoneHistorique.setWrapStyleWord(true);
        zoneHistorique.setText("--- Historique ---\n");

        JScrollPane scroll = new JScrollPane(zoneHistorique);
        scroll.setBorder(BorderFactory.createTitledBorder("Historique"));

        // CORRECTION 1 : Fixer une taille fixe pour éviter que ça pousse la grille
        scroll.setPreferredSize(new Dimension(280, 0));

        return scroll;
    }

    private void ajouterPanelBoutons() {
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        btnMissile = new JButton(EMOJI_FUSEE + " Missile");
        btnBombe = new JButton(EMOJI_BOMBE + " Bombe");
        btnSonar = new JButton(EMOJI_SONAR + " Sonar");

        // Application de la police Emoji
        Font emojiFont = getEmojiFont();
        btnMissile.setFont(emojiFont);
        btnBombe.setFont(emojiFont);
        btnSonar.setFont(emojiFont);

        Dimension dimBtn = new Dimension(170, 50);
        btnMissile.setPreferredSize(dimBtn);
        btnBombe.setPreferredSize(dimBtn);
        btnSonar.setPreferredSize(dimBtn);

        panelBoutons.add(btnMissile);
        panelBoutons.add(btnBombe);
        panelBoutons.add(btnSonar);

        if (mainPanel != null) {
            if (mainPanel.getLayout() instanceof BorderLayout) mainPanel.add(panelBoutons, BorderLayout.SOUTH);
            else mainPanel.add(panelBoutons);
        }

        // Sélection par défaut
        selectionnerArmeUI(TypeArme.MISSILE);
    }

    public void selectionnerArmeUI(TypeArme type) {
        resetButtonStyle(btnMissile);
        resetButtonStyle(btnBombe);
        resetButtonStyle(btnSonar);

        JButton active = null;
        switch (type) {
            case MISSILE: active = btnMissile; break;
            case BOMBE: active = btnBombe; break;
            case SONAR: active = btnSonar; break;
        }
        // On ne met en rouge que si le bouton est activé
        if (active != null && active.isEnabled()) {
            active.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
            active.setBackground(new Color(220, 230, 255));
        }
    }

    private void resetButtonStyle(JButton btn) {
        if (btn == null) return;
        btn.setBorder(UIManager.getBorder("Button.border"));
        btn.setBackground(null);
    }

    /**
     * Tente de trouver une police compatible Emoji sur Windows/Mac
     */
    private Font getEmojiFont() {
        // Liste de polices connues pour supporter les emojis
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Symbola", "Dialog"};

        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font.PLAIN, 14);
            // Vérifie si la police peut afficher la fusée (code point 0x1F680)
            if (f.canDisplay(0x1F680)) {
                return f;
            }
        }
        return new Font("SansSerif", Font.PLAIN, 14);
    }

    @Override
    public void miseAJourGrilles() {
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblMessage != null) lblMessage.setText(nouveauMessage);
        if (zoneHistorique != null) {
            zoneHistorique.append("> " + nouveauMessage + "\n");
            // Scroll auto en bas
            zoneHistorique.setCaretPosition(zoneHistorique.getDocument().getLength());
        }
    }

    @Override
    public void miseAJourStats(int tour, int j, int o, int m, int stockBombe, int stockSonar, boolean sonarUtilisable) {
        // CORRECTION 2 : Affichage immédiat des munitions
        if (btnBombe != null) {
            btnBombe.setText(EMOJI_BOMBE + " Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0);
        }

        if (btnSonar != null) {
            if (!sonarUtilisable) {
                // CORRECTION 4 : Si pas de sous-marin, on affiche (0) ou (HS) pour ne pas tromper le joueur
                btnSonar.setText(EMOJI_SONAR + " Sonar (HS)");
                btnSonar.setEnabled(false);
                btnSonar.setToolTipText("Nécessite un Sous-Marin vivant !");
                resetButtonStyle(btnSonar); // Enlève le cadre rouge si c'était sélectionné
            } else {
                btnSonar.setText(EMOJI_SONAR + " Sonar (" + stockSonar + ")");
                btnSonar.setEnabled(stockSonar > 0);
                if (stockSonar == 0) btnSonar.setToolTipText("Plus de munitions");
                else btnSonar.setToolTipText("Détecte les navires dans une zone");
            }
        }

        if (m > 0 && lblMessage != null) {
            lblMessage.setText(EMOJI_TORNADE + " MALUS ACTIF (" + m + " tours) " + EMOJI_TORNADE);
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean aGagne) {
        miseAJourMessage("--- FIN : " + messageFin + " ---");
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