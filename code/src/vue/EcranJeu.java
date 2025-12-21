package vue;

import modele.Observateur;
import modele.arme.TypeArme;
import modele.jeu.Grille;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class EcranJeu implements Observateur {

    private JPanel mainPanel;
    private JLabel lblMessage;
    private JTextArea zoneHistorique;

    private JButton btnMissile, btnBombe, btnSonar;
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;

    // Composants Form IntelliJ
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;

    // Codes Unicode
    private static final String EMOJI_FUSEE = "\uD83D\uDE80";
    private static final String EMOJI_BOMBE = "\uD83D\uDCA3";
    private static final String EMOJI_SONAR = "\uD83D\uDCE1";

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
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
        zoneHistorique = new JTextArea(15, 25);
        zoneHistorique.setEditable(false);
        zoneHistorique.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        zoneHistorique.setLineWrap(true);
        zoneHistorique.setWrapStyleWord(true);
        zoneHistorique.setText("--- Historique ---\n");

        JScrollPane scroll = new JScrollPane(zoneHistorique);
        scroll.setBorder(BorderFactory.createTitledBorder("Historique"));
        return scroll;
    }

    private void ajouterPanelBoutons() {
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        btnMissile = new JButton(EMOJI_FUSEE + " Missile");
        btnBombe = new JButton(EMOJI_BOMBE + " Bombe");
        btnSonar = new JButton(EMOJI_SONAR + " Sonar");

        Font emojiFont = getEmojiFont();
        btnMissile.setFont(emojiFont);
        btnBombe.setFont(emojiFont);
        btnSonar.setFont(emojiFont);

        Dimension dimBtn = new Dimension(160, 45);
        btnMissile.setPreferredSize(dimBtn);
        btnBombe.setPreferredSize(dimBtn);
        btnSonar.setPreferredSize(dimBtn);

        panelBoutons.add(btnMissile);
        panelBoutons.add(btnBombe);
        panelBoutons.add(btnSonar);

        if (mainPanel != null) {
            if (mainPanel.getLayout() instanceof BorderLayout) {
                mainPanel.add(panelBoutons, BorderLayout.SOUTH);
            } else {
                mainPanel.add(panelBoutons);
            }
        }

        // Sélection par défaut visuelle
        selectionnerArmeUI(TypeArme.MISSILE);
    }

    /**
     * NOUVEAU : Met en évidence l'arme sélectionnée avec une bordure et couleur.
     */
    public void selectionnerArmeUI(TypeArme type) {
        // Reset styles
        resetButtonStyle(btnMissile);
        resetButtonStyle(btnBombe);
        resetButtonStyle(btnSonar);

        // Highlight active
        JButton active = null;
        switch (type) {
            case MISSILE: active = btnMissile; break;
            case BOMBE: active = btnBombe; break;
            case SONAR: active = btnSonar; break;
        }

        if (active != null) {
            active.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
            active.setBackground(new Color(220, 230, 255)); // Bleu très clair
        }
    }

    private void resetButtonStyle(JButton btn) {
        if (btn == null) return;
        btn.setBorder(UIManager.getBorder("Button.border")); // Bordure par défaut
        btn.setBackground(null); // Couleur par défaut
    }

    private Font getEmojiFont() {
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Dialog"};
        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font.PLAIN, 14);
            if (f.canDisplay(0x1F680)) return f;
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
            zoneHistorique.setCaretPosition(zoneHistorique.getDocument().getLength());
        }
    }

    /**
     * MODIFICATION : Utilise sonarUtilisable pour activer/désactiver le bouton
     */
    @Override
    public void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade, int stockBombe, int stockSonar, boolean sonarUtilisable) {
        if (btnBombe != null) {
            btnBombe.setText(EMOJI_BOMBE + " Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0);
        }

        if (btnSonar != null) {
            btnSonar.setText(EMOJI_SONAR + " Sonar (" + stockSonar + ")");
            // Le sonar est actif SI il reste des munitions ET si le sous-marin est vivant
            boolean actif = (stockSonar > 0) && sonarUtilisable;
            btnSonar.setEnabled(actif);

            // Tooltip explicatif si désactivé
            if (!sonarUtilisable) {
                btnSonar.setToolTipText("Nécessite un Sous-Marin vivant !");
            } else if (stockSonar == 0) {
                btnSonar.setToolTipText("Plus de munitions");
            } else {
                btnSonar.setToolTipText("Détecte les navires dans une zone");
            }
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