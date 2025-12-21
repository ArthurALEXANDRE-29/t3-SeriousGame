package vue;

import modele. Observateur;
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

    private JPanel conteneurGrilleJoueur, conteneurGrilleAdversaire, conteneurGrilles;
    private boolean modeIle = false;

    // CODES UNICODE (Compatible Windows/Mac/Linux)
    private static final String EMOJI_FUSEE = "\uD83D\uDE80";
    private static final String EMOJI_BOMBE = "\uD83D\uDCA3";
    private static final String EMOJI_SONAR = "\uD83D\uDCE1";
    private static final String EMOJI_TORNADE = "\uD83C\uDF2A";

    public EcranJeu(Grille gJoueur, Grille gAdversaire) {
        if (mainPanel == null) creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        else initialiserDepuisForm(gJoueur, gAdversaire);
    }

    public EcranJeu(Grille gJoueur, Grille gAdversaire, boolean modeIle) {
        this.modeIle = modeIle;
        if (mainPanel == null) creerInterfaceProgrammatiquement(gJoueur, gAdversaire);
        else initialiserDepuisForm(gJoueur, gAdversaire);
    }

    private void initialiserDepuisForm(Grille gJoueur, Grille gAdversaire) {
        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);
        vueGrilleJoueur.setModeIle(modeIle);
        vueGrilleAdversaire.setModeIle(modeIle);

        if (conteneurGrilleJoueur != null) {
            conteneurGrilleJoueur.setLayout(new BorderLayout());
            conteneurGrilleJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);
        }
        if (conteneurGrilleAdversaire != null) {
            conteneurGrilleAdversaire.setLayout(new BorderLayout());
            conteneurGrilleAdversaire.add(vueGrilleAdversaire, BorderLayout.CENTER);
        }
        mainPanel. add(creerComposantHistorique(), BorderLayout. EAST);
        ajouterPanelBoutons();
    }

    private void creerInterfaceProgrammatiquement(Grille gJoueur, Grille gAdversaire) {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel. setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblMessage = new JLabel("La partie commence !", SwingConstants.CENTER);
        lblMessage.setFont(new Font("Arial", Font.BOLD, 16));
        lblMessage.setForeground(new Color(50, 50, 150));
        mainPanel.add(lblMessage, BorderLayout.NORTH);

        JPanel centreGrilles = new JPanel(new GridLayout(1, 2, 20, 0));

        vueGrilleJoueur = new PanneauGrille(gJoueur, false);
        vueGrilleJoueur.setModeIle(modeIle);
        JPanel pJoueur = new JPanel(new BorderLayout());
        pJoueur.add(new JLabel("MA FLOTTE", SwingConstants.CENTER), BorderLayout.NORTH);
        pJoueur.add(vueGrilleJoueur, BorderLayout.CENTER);

        vueGrilleAdversaire = new PanneauGrille(gAdversaire, true);
        vueGrilleAdversaire.setModeIle(modeIle);
        JPanel pAdv = new JPanel(new BorderLayout());
        pAdv. add(new JLabel("RADAR ADVERSE", SwingConstants. CENTER), BorderLayout.NORTH);
        pAdv.add(vueGrilleAdversaire, BorderLayout.CENTER);

        centreGrilles.add(pJoueur);
        centreGrilles.add(pAdv);
        mainPanel.add(centreGrilles, BorderLayout. CENTER);

        mainPanel.add(creerComposantHistorique(), BorderLayout.EAST);
        ajouterPanelBoutons();
    }

    private JScrollPane creerComposantHistorique() {
        zoneHistorique = new JTextArea(20, 20);
        zoneHistorique.setEditable(false);
        zoneHistorique.setFont(new Font("Segoe UI Emoji", Font. PLAIN, 12));
        zoneHistorique.setLineWrap(true);
        zoneHistorique.setWrapStyleWord(true);
        zoneHistorique.setText("--- Historique ---\n");

        JScrollPane scroll = new JScrollPane(zoneHistorique);
        scroll.setBorder(BorderFactory. createTitledBorder("Historique"));
        scroll.setPreferredSize(new Dimension(280, 0));
        return scroll;
    }

    private void ajouterPanelBoutons() {
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        Font emojiFont = getEmojiFont();
        Dimension dimBtn = new Dimension(170, 50);

        btnMissile = new JButton(EMOJI_FUSEE + " Missile");
        btnMissile.setFont(emojiFont);
        btnMissile.setPreferredSize(dimBtn);
        panelBoutons. add(btnMissile);

        // TOUJOURS créer les boutons Bombe et Sonar (même en mode île)
        // Ils seront désactivés si pas de munitions
        btnBombe = new JButton(EMOJI_BOMBE + " Bombe (0)");
        btnBombe.setFont(emojiFont);
        btnBombe.setPreferredSize(dimBtn);
        btnBombe.setEnabled(false); // Désactivé par défaut en mode île (0 munitions)
        panelBoutons.add(btnBombe);

        btnSonar = new JButton(EMOJI_SONAR + " Sonar (0)");
        btnSonar.setFont(emojiFont);
        btnSonar.setPreferredSize(dimBtn);
        btnSonar.setEnabled(false); // Désactivé par défaut en mode île (0 munitions)
        panelBoutons.add(btnSonar);

        if (mainPanel != null) {
            if (mainPanel.getLayout() instanceof BorderLayout) {
                mainPanel.add(panelBoutons, BorderLayout. SOUTH);
            } else {
                mainPanel.add(panelBoutons);
            }
        }
        selectionnerArmeUI(TypeArme.MISSILE);
    }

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

    private void resetButtonStyle(JButton btn) {
        if (btn == null) return;
        btn.setBorder(UIManager.getBorder("Button.border"));
        btn.setBackground(null);
    }

    private Font getEmojiFont() {
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Dialog"};
        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font.PLAIN, 14);
            if (f.canDisplay(0x1F680)) return f;
        }
        return new Font("SansSerif", Font. PLAIN, 14);
    }

    @Override
    public void miseAJourGrilles() {
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
        if (vueGrilleAdversaire != null) vueGrilleAdversaire. repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblMessage != null) lblMessage.setText(nouveauMessage);
        if (zoneHistorique != null) {
            zoneHistorique.append("> " + nouveauMessage + "\n");
            zoneHistorique.setCaretPosition(zoneHistorique.getDocument().getLength());
        }
    }

    @Override
    public void miseAJourStats(int tour, int j, int o, int m, int stockBombe, int stockSonar, boolean sonarUtilisable) {
        // Mise à jour du bouton Bombe
        if (btnBombe != null) {
            btnBombe.setText(EMOJI_BOMBE + " Bombe (" + stockBombe + ")");
            btnBombe.setEnabled(stockBombe > 0);
        }

        // Mise à jour du bouton Sonar
        if (btnSonar != null) {
            if (! sonarUtilisable) {
                btnSonar. setText(EMOJI_SONAR + " Sonar (HS)");
                btnSonar.setEnabled(false);
                resetButtonStyle(btnSonar);
            } else {
                btnSonar. setText(EMOJI_SONAR + " Sonar (" + stockSonar + ")");
                btnSonar.setEnabled(stockSonar > 0);
            }
        }

        if (m > 0 && lblMessage != null) {
            lblMessage. setText(EMOJI_TORNADE + " MALUS (" + m + " trs) " + EMOJI_TORNADE);
        }
    }

    @Override
    public void finDePartie(String messageFin, boolean aGagne) {
        miseAJourMessage("--- FIN :  " + messageFin + " ---");
        if (btnMissile != null) btnMissile.setEnabled(false);
        if (btnBombe != null) btnBombe.setEnabled(false);
        if (btnSonar != null) btnSonar.setEnabled(false);
    }

    public JButton getBtnMissile() { return btnMissile; }
    public JButton getBtnBombe() { return btnBombe; }
    public JButton getBtnSonar() { return btnSonar; }
    public PanneauGrille getVueGrilleAdversaire() { return vueGrilleAdversaire; }
    public JPanel getMainPanel() { return mainPanel; }
    public void setMessage(String msg) { if (lblMessage != null) lblMessage.setText(msg); }
}