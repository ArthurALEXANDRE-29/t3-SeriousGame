package vue;

import modele.Observateur;
import modele.arme.TypeArme;
import modele.jeu. Grille;

import javax.swing.*;
import java.awt.*;

/**
 * Écran principal de jeu.
 * Affiche les deux grilles, l'historique et les boutons d'armes.
 *
 * @version 1.0
 */
public class EcranJeu implements Observateur {

    // Emojis Unicode
    private static final String EMOJI_FUSEE = "\uD83D\uDE80";
    private static final String EMOJI_BOMBE = "\uD83D\uDCA3";
    private static final String EMOJI_SONAR = "\uD83D\uDCE1";
    private static final String EMOJI_TORNADE = "\uD83C\uDF2A";

    private static final Dimension TAILLE_BOUTON = new Dimension(170, 50);
    private static final Dimension TAILLE_HISTORIQUE = new Dimension(280, 0);

    private JPanel mainPanel;
    private JLabel lblMessage;
    private JTextArea zoneHistorique;
    private JButton btnMissile;
    private JButton btnBombe;
    private JButton btnSonar;
    private PanneauGrille vueGrilleJoueur;
    private PanneauGrille vueGrilleAdversaire;
    private JPanel conteneurGrilleJoueur;
    private JPanel conteneurGrilleAdversaire;
    private JPanel conteneurGrilles;

    private final boolean modeIle;

    /**
     * Constructeur de l'écran de jeu.
     *
     * @param gJoueur Grille du joueur
     * @param gAdversaire Grille de l'adversaire
     */
    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        this(gJoueur, gAdversaire, false);
    }

    /**
     * Constructeur avec mode île.
     *
     * @param gJoueur Grille du joueur
     * @param gAdversaire Grille de l'adversaire
     * @param modeIle true si mode île actif
     */
    public EcranJeu(Grille gJoueur, Grille gAdversaire, boolean modeIle) {
        this. modeIle = modeIle;
        creerInterface(gJoueur, gAdversaire);
    }

    /**
     * Crée l'interface graphique.
     */
    private void creerInterface(Grille gJoueur, Grille gAdversaire) {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel. setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Message en haut
        creerZoneMessage();

        // Grilles au centre
        creerZoneGrilles(gJoueur, gAdversaire);

        // Historique à droite
        mainPanel.add(creerZoneHistorique(), BorderLayout.EAST);

        // Boutons en bas
        creerZoneBoutons();

        selectionnerArmeUI(TypeArme.MISSILE);
    }

    /**
     * Crée la zone de message.
     */
    private void creerZoneMessage() {
        lblMessage = new JLabel("La partie commence !", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Arial", Font.BOLD, 16));
        lblMessage.setForeground(new Color(50, 50, 150));
        mainPanel.add(lblMessage, BorderLayout. NORTH);
    }

    /**
     * Crée la zone des grilles.
     */
    private void creerZoneGrilles(Grille gJoueur, Grille gAdversaire) {
        JPanel centreGrilles = new JPanel(new GridLayout(1, 2, 20, 0));

        // Grille du joueur
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleJoueur.setModeIle(modeIle);
        JPanel pJoueur = creerPanelGrille("MA FLOTTE", vueGrilleJoueur);

        // Grille adverse
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);
        vueGrilleAdversaire.setModeIle(modeIle);
        JPanel pAdv = creerPanelGrille("RADAR ADVERSE", vueGrilleAdversaire);

        centreGrilles.add(pJoueur);
        centreGrilles.add(pAdv);
        mainPanel.add(centreGrilles, BorderLayout. CENTER);
    }

    /**
     * Crée un panel contenant une grille avec son titre.
     */
    private JPanel creerPanelGrille(String titre, PanneauGrille grille) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(titre, SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(grille, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Crée la zone d'historique.
     */
    private JScrollPane creerZoneHistorique() {
        zoneHistorique = new JTextArea(20, 20);
        zoneHistorique.setEditable(false);
        zoneHistorique.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        zoneHistorique.setLineWrap(true);
        zoneHistorique.setWrapStyleWord(true);
        zoneHistorique.setText("--- Historique ---\n");

        JScrollPane scroll = new JScrollPane(zoneHistorique);
        scroll.setBorder(BorderFactory. createTitledBorder("Historique"));
        scroll.setPreferredSize(TAILLE_HISTORIQUE);
        return scroll;
    }

    /**
     * Crée la zone des boutons d'armes.
     */
    private void creerZoneBoutons() {
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        Font emojiFont = getEmojiFont();

        // Missile (toujours disponible)
        btnMissile = creerBoutonArme(EMOJI_FUSEE + " Missile", emojiFont);
        panelBoutons.add(btnMissile);

        // Bombe
        btnBombe = creerBoutonArme(EMOJI_BOMBE + " Bombe (0)", emojiFont);
        btnBombe.setEnabled(false);
        panelBoutons.add(btnBombe);

        // Sonar
        btnSonar = creerBoutonArme(EMOJI_SONAR + " Sonar (0)", emojiFont);
        btnSonar.setEnabled(false);
        panelBoutons.add(btnSonar);

        mainPanel.add(panelBoutons, BorderLayout. SOUTH);
    }

    /**
     * Crée un bouton d'arme.
     */
    private JButton creerBoutonArme(String texte, Font font) {
        JButton btn = new JButton(texte);
        btn.setFont(font);
        btn.setPreferredSize(TAILLE_BOUTON);
        return btn;
    }

    /**
     * Récupère une police compatible avec les emojis.
     */
    private Font getEmojiFont() {
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Dialog"};
        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font. PLAIN, 14);
            if (f.canDisplay(0x1F680)) {
                return f;
            }
        }
        return new Font("SansSerif", Font. PLAIN, 14);
    }

    /**
     * Met en surbrillance le bouton de l'arme sélectionnée.
     *
     * @param type Le type d'arme sélectionné
     */
    public void selectionnerArmeUI(TypeArme type) {
        resetButtonStyle(btnMissile);
        resetButtonStyle(btnBombe);
        resetButtonStyle(btnSonar);

        JButton active = null;
        switch (type) {
            case MISSILE:  active = btnMissile; break;
            case BOMBE: active = btnBombe; break;
            case SONAR: active = btnSonar; break;
        }

        if (active != null && active.isEnabled()) {
            active.setBorder(BorderFactory. createLineBorder(Color.RED, 3));
            active. setBackground(new Color(220, 230, 255));
        }
    }

    /**
     * Réinitialise le style d'un bouton.
     */
    private void resetButtonStyle(JButton btn) {
        if (btn != null) {
            btn. setBorder(UIManager.getBorder("Button.border"));
            btn.setBackground(null);
        }
    }

    // ==================== IMPLEMENTATION OBSERVATEUR ====================

    @Override
    public void miseAJourGrilles() {
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire.repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblMessage != null) {
            lblMessage. setText(nouveauMessage);
        }
        if (zoneHistorique != null) {
            zoneHistorique.append("> " + nouveauMessage + "\n");
            zoneHistorique.setCaretPosition(zoneHistorique.getDocument().getLength());
        }
    }

    @Override
    public void miseAJourStats(int tour, int tirsJoueur, int tirsOrdi, int malusTornade,
                               int stockBombe, int stockSonar, boolean sonarUtilisable) {
        // Mise à jour bouton Bombe
        if (btnBombe != null) {
            btnBombe.setText(EMOJI_BOMBE + " Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0);
        }

        // Mise à jour bouton Sonar
        if (btnSonar != null) {
            if (! sonarUtilisable) {
                btnSonar. setText(EMOJI_SONAR + " Sonar (HS)");
                btnSonar.setEnabled(false);
                resetButtonStyle(btnSonar);
            } else {
                btnSonar. setText(EMOJI_SONAR + " Sonar (" + stockSonar + ")");
                btnSonar. setEnabled(stockSonar > 0);
            }
        }

        // Affichage malus tornade
        if (malusTornade > 0 && lblMessage != null) {
            lblMessage. setText(EMOJI_TORNADE + " MALUS (" + malusTornade + " tours) " + EMOJI_TORNADE);
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean aGagne) {
        miseAJourMessage("--- FIN :  " + messageFin + " ---");
        if (btnMissile != null) btnMissile.setEnabled(false);
        if (btnBombe != null) btnBombe.setEnabled(false);
        if (btnSonar != null) btnSonar.setEnabled(false);
    }

    // ==================== GETTERS ====================

    public JButton getBtnMissile() { return btnMissile; }
    public JButton getBtnBombe() { return btnBombe; }
    public JButton getBtnSonar() { return btnSonar; }
    public PanneauGrille getVueGrilleAdversaire() { return vueGrilleAdversaire; }
    public JPanel getMainPanel() { return mainPanel; }

    /**
     * Définit le message affiché.
     *
     * @param msg Le message
     */
    public void setMessage(String msg) {
        if (lblMessage != null) {
            lblMessage.setText(msg);
        }
    }
}