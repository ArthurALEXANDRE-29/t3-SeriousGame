package vue;

import javax. swing.*;
import java.awt.*;
import java.util.HashMap;
import java. util.Map;
import modele.jeu.ConfigurationJeu;
import modele.jeu. Grille;
import modele.navire.TypeNavire;
import modele. Observateur;

public class EcranPlacement extends JPanel implements Observateur {

    private PanneauGrillePlacement vueGrilleJoueur;
    private JRadioButton radioManuel, radioAleatoire;
    private JButton btnValider, btnPlacementAleatoire, btnChangerOrientation;
    private JPanel panelDroit, panelOutilsManuel, panelOutilsAleatoire;
    private CardLayout cardLayout;
    private JLabel lblInfo;

    private static final String CARD_MANUEL = "MANUEL";
    private static final String CARD_ALEATOIRE = "ALEATOIRE";

    // Emojis Unicode Sécurisés
    private static final String EMOJI_TROU_NOIR = "\u26AB"; // ⚫
    private static final String EMOJI_TORNADE = "\uD83C\uDF2A"; // 🌪️

    private Grille grilleJoueur;
    private ConfigurationJeu config;

    private Map<TypeNavire, JButton> boutonsNavires;
    private Map<TypeNavire, Integer> naviresRestants;
    private TypeNavire navireSelectionne = null;

    private Map<String, JButton> boutonsPieges;
    private Map<String, Integer> piegesRestants;
    private String piegeSelectionne = null;

    private boolean orientationVerticale = false;
    private PlacementListener listener;

    public interface PlacementListener {
        void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical);
        void onPlacerPiege(int x, int y, String typePiege);
        void onPlacementAleatoire();
        void onValiderPlacement();
        void onReinitialiser();
    }

    public EcranPlacement(Grille grilleJoueur, ConfigurationJeu config) {
        this. grilleJoueur = grilleJoueur;
        this.config = config;

        initialiserNaviresRestants();
        initialiserPiegesRestants();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory. createEmptyBorder(20, 20, 20, 20));

        // TITRE
        JLabel lblTitre = new JLabel("Configuration de la Flotte", SwingConstants.CENTER);
        lblTitre. setFont(new Font("Arial", Font. BOLD, 24));
        add(lblTitre, BorderLayout.NORTH);

        // GRILLE (CENTRE)
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        // Activer le mode île sur le panneau de grille si configuré
        vueGrilleJoueur.setModeIle(config.isModeIle());

        vueGrilleJoueur.setEcouteurClic((x, y) -> {
            if (radioManuel.isSelected() && listener != null) {
                // En mode île, empêcher le placement sur l'île
                if (config.isModeIle() && estDansIle(x, y)) {
                    JOptionPane.showMessageDialog(this, "Impossible de placer sur l'île !", "Erreur", JOptionPane. WARNING_MESSAGE);
                    return;
                }
                if (navireSelectionne != null) {
                    listener.onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
                } else if (piegeSelectionne != null) {
                    listener. onPlacerPiege(x, y, piegeSelectionne);
                }
            }
        });

        JPanel pGrille = new JPanel(new GridBagLayout());
        pGrille.add(vueGrilleJoueur);
        add(pGrille, BorderLayout.CENTER);

        // PANNEAU DE DROITE (OUTILS)
        panelDroit = new JPanel(new CardLayout());
        cardLayout = (CardLayout) panelDroit.getLayout();
        panelDroit.setPreferredSize(new Dimension(280, 400));

        panelOutilsManuel = creerPanelManuel();
        panelOutilsAleatoire = creerPanelAleatoire();

        panelDroit.add(panelOutilsManuel, CARD_MANUEL);
        panelDroit.add(panelOutilsAleatoire, CARD_ALEATOIRE);

        add(panelDroit, BorderLayout. EAST);

        // PANNEAU BAS (VALIDATION)
        JPanel panelSud = new JPanel(new BorderLayout());
        lblInfo = new JLabel("Sélectionnez un élément à placer.", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 14));
        panelSud.add(lblInfo, BorderLayout. NORTH);

        JPanel pControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        radioManuel = new JRadioButton("Manuel", true);
        radioAleatoire = new JRadioButton("Aléatoire");
        ButtonGroup bg = new ButtonGroup();
        bg.add(radioManuel);
        bg.add(radioAleatoire);

        radioManuel.addActionListener(e -> basculerMode(true));
        radioAleatoire.addActionListener(e -> basculerMode(false));

        btnValider = new JButton("✅ Valider et Jouer");
        btnValider.setFont(getEmojiFont());
        btnValider.setEnabled(false);
        btnValider.addActionListener(e -> { if(listener!=null) listener.onValiderPlacement(); });

        pControles.add(radioManuel);
        pControles.add(radioAleatoire);
        pControles.add(btnValider);
        panelSud.add(pControles, BorderLayout.CENTER);
        add(panelSud, BorderLayout. SOUTH);
    }

    /**
     * Vérifie si une case est dans la zone île (4x4 au centre pour une grille 10x10)
     */
    private boolean estDansIle(int x, int y) {
        if (! config.isModeIle() || grilleJoueur.getTaille() != 10) return false;
        return x >= 3 && x <= 6 && y >= 3 && y <= 6;
    }

    private JPanel creerPanelManuel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Outils de placement"));

        btnChangerOrientation = new JButton("Orientation :  Horizontal");
        btnChangerOrientation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChangerOrientation.addActionListener(e -> {
            orientationVerticale = !orientationVerticale;
            btnChangerOrientation.setText("Orientation : " + (orientationVerticale ? "Vertical" : "Horizontal"));
            mettreAJourPreview();
        });
        p.add(btnChangerOrientation);
        p.add(Box.createVerticalStrut(10));

        // -- NAVIRES --
        JLabel lblNav = new JLabel("--- NAVIRES ---");
        lblNav.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(lblNav);
        p.add(Box.createVerticalStrut(5));

        boutonsNavires = new HashMap<>();
        Font emojiFont = getEmojiFont();

        for (TypeNavire type : TypeNavire. values()) {
            if (naviresRestants. get(type) > 0) {
                JButton b = new JButton(getTexteBouton(type));
                b.setFont(emojiFont);
                b.setAlignmentX(Component.CENTER_ALIGNMENT);
                b.setMaximumSize(new Dimension(250, 30));
                b. addActionListener(e -> selectionnerNavire(type));
                boutonsNavires.put(type, b);
                p.add(b);
                p.add(Box.createVerticalStrut(5));
            }
        }

        p.add(Box. createVerticalStrut(15));

        // -- PIÈGES -- (Seulement si mode île n'est PAS activé)
        if (! config.isModeIle()) {
            JLabel lblPieges = new JLabel("--- PIÈGES SPÉCIAUX ---");
            lblPieges.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(lblPieges);
            p.add(Box.createVerticalStrut(5));

            boutonsPieges = new HashMap<>();

            JButton btnTrouNoir = new JButton(EMOJI_TROU_NOIR + " Trou Noir (" + piegesRestants.get("TrouNoir") + ")");
            btnTrouNoir.setFont(emojiFont);
            btnTrouNoir.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnTrouNoir.setMaximumSize(new Dimension(250, 30));
            btnTrouNoir.addActionListener(e -> selectionnerPiege("TrouNoir"));
            boutonsPieges. put("TrouNoir", btnTrouNoir);
            p.add(btnTrouNoir);
            p.add(Box.createVerticalStrut(5));

            JButton btnTornade = new JButton(EMOJI_TORNADE + " Tornade (" + piegesRestants.get("Tornade") + ")");
            btnTornade. setFont(emojiFont);
            btnTornade. setAlignmentX(Component.CENTER_ALIGNMENT);
            btnTornade. setMaximumSize(new Dimension(250, 30));
            btnTornade.addActionListener(e -> selectionnerPiege("Tornade"));
            boutonsPieges.put("Tornade", btnTornade);
            p.add(btnTornade);
        } else {
            // En mode île, afficher un message
            JLabel lblModeIle = new JLabel("Mode Île : Pas de pièges");
            lblModeIle.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblModeIle. setForeground(Color. GRAY);
            p.add(lblModeIle);
            boutonsPieges = new HashMap<>(); // Initialiser vide
        }

        return p;
    }

    private JPanel creerPanelAleatoire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory. createTitledBorder("Génération Automatique"));

        String btnText = config.isModeIle() ? "🎲 Générer Flotte" : "🎲 Générer Flotte & Pièges";
        btnPlacementAleatoire = new JButton(btnText);
        btnPlacementAleatoire.setFont(getEmojiFont());
        btnPlacementAleatoire.setPreferredSize(new Dimension(200, 50));
        btnPlacementAleatoire.addActionListener(e -> { if(listener!=null) listener.onPlacementAleatoire(); });

        p.add(btnPlacementAleatoire);
        return p;
    }

    private void basculerMode(boolean modeManuel) {
        if(listener!=null) listener.onReinitialiser();
        btnValider.setEnabled(false);
        if(modeManuel) {
            reinitialiserEtatManuel();
            cardLayout.show(panelDroit, CARD_MANUEL);
            lblInfo.setText("Mode Manuel : Placez vos navires" + (config.isModeIle() ? "." : " et pièges. "));
        } else {
            vueGrilleJoueur.clearPreview();
            cardLayout.show(panelDroit, CARD_ALEATOIRE);
            lblInfo.setText("Mode Aléatoire : Laissez l'IA décider.");
        }
    }

    private void selectionnerNavire(TypeNavire type) {
        if (naviresRestants. get(type) > 0) {
            navireSelectionne = type;
            piegeSelectionne = null;
            lblInfo.setText("Placement Navire : " + type);
            resetBoutonsCouleurs();
            if(boutonsNavires.get(type)!=null) boutonsNavires.get(type).setBackground(Color.CYAN);
            mettreAJourPreview();
        }
    }

    private void selectionnerPiege(String type) {
        if (config.isModeIle()) return; // Pas de pièges en mode île
        if (piegesRestants.get(type) > 0) {
            piegeSelectionne = type;
            navireSelectionne = null;
            lblInfo.setText("Placement Piège :  " + type);
            resetBoutonsCouleurs();
            if(boutonsPieges. get(type)!=null) boutonsPieges.get(type).setBackground(Color.ORANGE);
            vueGrilleJoueur.setPreview(1, false);
        }
    }

    private void resetBoutonsCouleurs() {
        if(boutonsNavires!=null) boutonsNavires.values().forEach(b -> b.setBackground(null));
        if(boutonsPieges!=null) boutonsPieges.values().forEach(b -> b.setBackground(null));
    }

    private void mettreAJourPreview() {
        if (navireSelectionne != null) vueGrilleJoueur.setPreview(navireSelectionne. getTaille(), orientationVerticale);
        else if (piegeSelectionne != null) vueGrilleJoueur.setPreview(1, false);
        else vueGrilleJoueur. clearPreview();
    }

    public void navirePlaceAvecSucces(TypeNavire type) {
        int reste = naviresRestants.get(type) - 1;
        naviresRestants. put(type, reste);
        if (boutonsNavires.containsKey(type)) {
            JButton btn = boutonsNavires.get(type);
            btn.setText(getTexteBouton(type));
            if (reste <= 0) {
                btn.setEnabled(false);
                btn.setBackground(Color. LIGHT_GRAY);
                navireSelectionne = null;
                vueGrilleJoueur.clearPreview();
            }
        }
        verifierSiComplet();
    }

    public void piegePlaceAvecSucces(String type) {
        if (config.isModeIle()) return; // Pas de pièges en mode île
        int reste = piegesRestants.get(type) - 1;
        piegesRestants.put(type, reste);
        JButton btn = boutonsPieges.get(type);
        if (btn != null) {
            String emoji = type. equals("TrouNoir") ? EMOJI_TROU_NOIR :  EMOJI_TORNADE;
            btn. setText(emoji + " " + type + " (" + reste + ")");
            if (reste <= 0) {
                btn.setEnabled(false);
                btn. setBackground(Color. LIGHT_GRAY);
                piegeSelectionne = null;
                vueGrilleJoueur.clearPreview();
            }
        }
    }

    public void placementEchoue(String raison) { JOptionPane.showMessageDialog(this, raison, "Erreur", JOptionPane.WARNING_MESSAGE); }
    public void tousNaviresPlaces() { btnValider.setEnabled(true); lblInfo.setText("Prêt ! "); }

    private void verifierSiComplet() {
        boolean naviresOk = naviresRestants. values().stream().allMatch(i -> i == 0);
        btnValider.setEnabled(naviresOk);
        if(naviresOk) lblInfo.setText("Flotte prête !  Vous pouvez valider.");
    }

    private void reinitialiserEtatManuel() {
        initialiserNaviresRestants();
        initialiserPiegesRestants();
        navireSelectionne = null;
        piegeSelectionne = null;
        vueGrilleJoueur.clearPreview();

        if (boutonsNavires != null) {
            for (TypeNavire t : boutonsNavires.keySet()) {
                JButton b = boutonsNavires.get(t);
                b.setEnabled(true);
                b.setBackground(null);
                b.setText(getTexteBouton(t));
            }
        }
        if (boutonsPieges != null && !config.isModeIle()) {
            for (String pType : boutonsPieges.keySet()) {
                JButton b = boutonsPieges.get(pType);
                b.setEnabled(true);
                b.setBackground(null);
                String emoji = pType. equals("TrouNoir") ? EMOJI_TROU_NOIR :  EMOJI_TORNADE;
                b. setText(emoji + " " + pType + " (1)");
            }
        }
    }

    private void initialiserNaviresRestants() {
        naviresRestants = new HashMap<>();
        for (TypeNavire type : TypeNavire. values()) naviresRestants. put(type, config.getNbNavire(type));
    }

    private void initialiserPiegesRestants() {
        piegesRestants = new HashMap<>();
        if (config.isModeIle()) {
            // Pas de pièges en mode île
            piegesRestants.put("TrouNoir", 0);
            piegesRestants.put("Tornade", 0);
        } else {
            piegesRestants.put("TrouNoir", 1);
            piegesRestants.put("Tornade", 1);
        }
    }

    private Font getEmojiFont() {
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Dialog"};
        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font.PLAIN, 12);
            if (f.canDisplay(0x1F680)) return f;
        }
        return new Font("SansSerif", Font. PLAIN, 12);
    }

    private String getTexteBouton(TypeNavire t) { return t.name() + " (" + naviresRestants. get(t) + ")"; }

    public void setPlacementListener(PlacementListener l) { this.listener = l; }
    public void setGrille(Grille g) { this.grilleJoueur = g; this.vueGrilleJoueur. setGrille(g); }

    @Override public void miseAJourGrilles() { vueGrilleJoueur.repaint(); }
    @Override public void miseAJourMessage(String m) {}
    @Override public void finDePartie(String m, boolean g) {}
    @Override public void miseAJourStats(int t, int j, int o, int m, int b, int s, boolean su) {}
}