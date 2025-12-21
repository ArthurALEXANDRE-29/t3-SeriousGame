package vue;

import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java. util.HashMap;
import java. util.Map;

import modele.Observateur;
import modele.jeu.ConfigurationJeu;
import modele.jeu.Grille;
import modele. navire.TypeNavire;

/**
 * Écran de placement des navires et pièges.
 * Permet le placement manuel ou aléatoire.
 *
 * @version 1.0
 */
public class EcranPlacement extends JPanel implements Observateur {

    /** Interface pour les événements de placement */
    public interface PlacementListener {
        void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical);
        void onPlacerPiege(int x, int y, String typePiege);
        void onPlacementAleatoire();
        void onValiderPlacement();
        void onReinitialiser();
    }

    // Emojis
    private static final String EMOJI_TROU_NOIR = "\u26AB";
    private static final String EMOJI_TORNADE = "\uD83C\uDF2A";

    private static final String CARD_MANUEL = "MANUEL";
    private static final String CARD_ALEATOIRE = "ALEATOIRE";

    private final ConfigurationJeu config;
    private Grille grilleJoueur;
    private PanneauGrillePlacement vueGrilleJoueur;
    private PlacementListener listener;

    // Composants UI
    private JRadioButton radioManuel;
    private JRadioButton radioAleatoire;
    private JButton btnValider;
    private JButton btnChangerOrientation;
    private JLabel lblInfo;
    private JPanel panelDroit;
    private CardLayout cardLayout;

    // État du placement
    private Map<TypeNavire, JButton> boutonsNavires;
    private Map<TypeNavire, Integer> naviresRestants;
    private Map<String, JButton> boutonsPieges;
    private Map<String, Integer> piegesRestants;
    private TypeNavire navireSelectionne;
    private String piegeSelectionne;
    private boolean orientationVerticale = false;

    /**
     * Constructeur de l'écran de placement.
     *
     * @param grilleJoueur La grille du joueur
     * @param config La configuration de la partie
     */
    public EcranPlacement(Grille grilleJoueur, ConfigurationJeu config) {
        this. grilleJoueur = grilleJoueur;
        this.config = config;

        initialiserCompteurs();
        creerInterface();
    }

    /**
     * Initialise les compteurs de navires et pièges restants.
     */
    private void initialiserCompteurs() {
        naviresRestants = new EnumMap<>(TypeNavire.class);
        for (TypeNavire type : TypeNavire. values()) {
            naviresRestants.put(type, config.getNbNavire(type));
        }

        piegesRestants = new HashMap<>();
        if (config.isModeIle()) {
            piegesRestants.put("TrouNoir", 0);
            piegesRestants.put("Tornade", 0);
        } else {
            piegesRestants.put("TrouNoir", 1);
            piegesRestants.put("Tornade", 1);
        }
    }

    /**
     * Crée l'interface graphique.
     */
    private void creerInterface() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory. createEmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel lblTitre = new JLabel("Configuration de la Flotte", SwingConstants.CENTER);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 24));
        add(lblTitre, BorderLayout. NORTH);

        // Grille au centre
        creerZoneGrille();

        // Panneau d'outils à droite
        creerPanelOutils();

        // Panneau de contrôle en bas
        creerPanelControle();
    }

    /**
     * Crée la zone de la grille.
     */
    private void creerZoneGrille() {
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        vueGrilleJoueur.setModeIle(config.isModeIle());
        vueGrilleJoueur.setEcouteurClic(this::handleClicGrille);

        JPanel pGrille = new JPanel(new GridBagLayout());
        pGrille. add(vueGrilleJoueur);
        add(pGrille, BorderLayout.CENTER);
    }

    /**
     * Gère un clic sur la grille.
     */
    private void handleClicGrille(int x, int y) {
        if (! radioManuel.isSelected() || listener == null) return;

        // Vérifier si on est sur l'île en mode île
        if (config.isModeIle() && estDansIle(x, y)) {
            JOptionPane.showMessageDialog(this, "Impossible de placer sur l'île !",
                    "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (navireSelectionne != null) {
            listener.onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
        } else if (piegeSelectionne != null) {
            listener.onPlacerPiege(x, y, piegeSelectionne);
        }
    }

    /**
     * Vérifie si une position est dans l'île.
     */
    private boolean estDansIle(int x, int y) {
        if (! config.isModeIle() || grilleJoueur. getTaille() != 10) return false;
        return x >= 3 && x <= 6 && y >= 3 && y <= 6;
    }

    /**
     * Crée le panneau d'outils (droite).
     */
    private void creerPanelOutils() {
        panelDroit = new JPanel(new CardLayout());
        cardLayout = (CardLayout) panelDroit.getLayout();
        panelDroit.setPreferredSize(new Dimension(280, 400));

        panelDroit.add(creerPanelManuel(), CARD_MANUEL);
        panelDroit.add(creerPanelAleatoire(), CARD_ALEATOIRE);

        add(panelDroit, BorderLayout.EAST);
    }

    /**
     * Crée le panneau pour le mode manuel.
     */
    private JPanel creerPanelManuel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Outils de placement"));

        // Bouton orientation
        btnChangerOrientation = new JButton("Orientation :  Horizontal");
        btnChangerOrientation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChangerOrientation.addActionListener(e -> changerOrientation());
        panel.add(btnChangerOrientation);
        panel.add(Box. createVerticalStrut(10));

        // Section navires
        panel.add(creerLabelCentre("--- NAVIRES ---"));
        panel.add(Box.createVerticalStrut(5));
        boutonsNavires = new EnumMap<>(TypeNavire.class);
        for (TypeNavire type :  TypeNavire.values()) {
            if (naviresRestants. get(type) > 0) {
                JButton btn = creerBoutonNavire(type);
                boutonsNavires.put(type, btn);
                panel.add(btn);
                panel.add(Box.createVerticalStrut(5));
            }
        }

        panel.add(Box. createVerticalStrut(15));

        // Section pièges (seulement si pas en mode île)
        if (!config. isModeIle()) {
            panel.add(creerLabelCentre("--- PIÈGES SPÉCIAUX ---"));
            panel.add(Box.createVerticalStrut(5));
            boutonsPieges = new HashMap<>();

            JButton btnTrouNoir = creerBoutonPiege("TrouNoir", EMOJI_TROU_NOIR);
            boutonsPieges.put("TrouNoir", btnTrouNoir);
            panel.add(btnTrouNoir);
            panel.add(Box.createVerticalStrut(5));

            JButton btnTornade = creerBoutonPiege("Tornade", EMOJI_TORNADE);
            boutonsPieges.put("Tornade", btnTornade);
            panel.add(btnTornade);
        } else {
            JLabel lblModeIle = new JLabel("Mode Île :  Pas de pièges");
            lblModeIle.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblModeIle. setForeground(Color. GRAY);
            panel.add(lblModeIle);
            boutonsPieges = new HashMap<>();
        }

        return panel;
    }

    /**
     * Crée un label centré.
     */
    private JLabel creerLabelCentre(String texte) {
        JLabel label = new JLabel(texte);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /**
     * Crée un bouton pour un type de navire.
     */
    private JButton creerBoutonNavire(TypeNavire type) {
        JButton btn = new JButton(getTexteBoutonNavire(type));
        btn.setFont(getEmojiFont());
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(250, 30));
        btn.addActionListener(e -> selectionnerNavire(type));
        return btn;
    }

    /**
     * Crée un bouton pour un piège.
     */
    private JButton creerBoutonPiege(String type, String emoji) {
        JButton btn = new JButton(emoji + " " + type + " (" + piegesRestants.get(type) + ")");
        btn.setFont(getEmojiFont());
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(250, 30));
        btn.addActionListener(e -> selectionnerPiege(type));
        return btn;
    }

    /**
     * Crée le panneau pour le mode aléatoire.
     */
    private JPanel creerPanelAleatoire() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory. createTitledBorder("Génération Automatique"));

        String btnText = config.isModeIle() ? "🎲 Générer Flotte" : "🎲 Générer Flotte & Pièges";
        JButton btnPlacementAleatoire = new JButton(btnText);
        btnPlacementAleatoire.setFont(getEmojiFont());
        btnPlacementAleatoire. setPreferredSize(new Dimension(200, 50));
        btnPlacementAleatoire.addActionListener(e -> {
            if (listener != null) listener.onPlacementAleatoire();
        });

        panel.add(btnPlacementAleatoire);
        return panel;
    }

    /**
     * Crée le panneau de contrôle (bas).
     */
    private void creerPanelControle() {
        JPanel panelSud = new JPanel(new BorderLayout());

        lblInfo = new JLabel("Sélectionnez un élément à placer.", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 14));
        panelSud.add(lblInfo, BorderLayout.NORTH);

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
        btnValider. addActionListener(e -> {
            if (listener != null) listener.onValiderPlacement();
        });

        pControles.add(radioManuel);
        pControles.add(radioAleatoire);
        pControles.add(btnValider);
        panelSud.add(pControles, BorderLayout.CENTER);

        add(panelSud, BorderLayout. SOUTH);
    }

    /**
     * Change l'orientation du placement.
     */
    private void changerOrientation() {
        orientationVerticale = !orientationVerticale;
        btnChangerOrientation. setText("Orientation : " + (orientationVerticale ? "Vertical" : "Horizontal"));
        mettreAJourPreview();
    }

    /**
     * Bascule entre mode manuel et aléatoire.
     */
    private void basculerMode(boolean modeManuel) {
        if (listener != null) listener.onReinitialiser();
        btnValider.setEnabled(false);

        if (modeManuel) {
            reinitialiserEtatManuel();
            cardLayout.show(panelDroit, CARD_MANUEL);
            lblInfo.setText("Mode Manuel :  Placez vos navires" + (config.isModeIle() ? "." : " et pièges. "));
        } else {
            vueGrilleJoueur. clearPreview();
            cardLayout.show(panelDroit, CARD_ALEATOIRE);
            lblInfo.setText("Mode Aléatoire : Laissez l'IA décider.");
        }
    }

    /**
     * Sélectionne un navire à placer.
     */
    private void selectionnerNavire(TypeNavire type) {
        if (naviresRestants. get(type) <= 0) return;

        navireSelectionne = type;
        piegeSelectionne = null;
        lblInfo.setText("Placement Navire : " + type);
        resetBoutonsCouleurs();

        if (boutonsNavires.get(type) != null) {
            boutonsNavires.get(type).setBackground(Color. CYAN);
        }
        mettreAJourPreview();
    }

    /**
     * Sélectionne un piège à placer.
     */
    private void selectionnerPiege(String type) {
        if (config.isModeIle() || piegesRestants. get(type) <= 0) return;

        piegeSelectionne = type;
        navireSelectionne = null;
        lblInfo.setText("Placement Piège :  " + type);
        resetBoutonsCouleurs();

        if (boutonsPieges.get(type) != null) {
            boutonsPieges.get(type).setBackground(Color.ORANGE);
        }
        vueGrilleJoueur.setPreview(1, false);
    }

    /**
     * Réinitialise les couleurs des boutons.
     */
    private void resetBoutonsCouleurs() {
        if (boutonsNavires != null) {
            boutonsNavires.values().forEach(b -> b.setBackground(null));
        }
        if (boutonsPieges != null) {
            boutonsPieges. values().forEach(b -> b.setBackground(null));
        }
    }

    /**
     * Met à jour la prévisualisation.
     */
    private void mettreAJourPreview() {
        if (navireSelectionne != null) {
            vueGrilleJoueur.setPreview(navireSelectionne. getTaille(), orientationVerticale);
        } else if (piegeSelectionne != null) {
            vueGrilleJoueur.setPreview(1, false);
        } else {
            vueGrilleJoueur.clearPreview();
        }
    }

    /**
     * Appelé quand un navire est placé avec succès.
     *
     * @param type Le type de navire placé
     */
    public void navirePlaceAvecSucces(TypeNavire type) {
        int reste = naviresRestants.get(type) - 1;
        naviresRestants. put(type, reste);

        if (boutonsNavires.containsKey(type)) {
            JButton btn = boutonsNavires.get(type);
            btn.setText(getTexteBoutonNavire(type));
            if (reste <= 0) {
                btn.setEnabled(false);
                btn.setBackground(Color. LIGHT_GRAY);
                navireSelectionne = null;
                vueGrilleJoueur.clearPreview();
            }
        }
        verifierSiComplet();
    }

    /**
     * Appelé quand un piège est placé avec succès.
     *
     * @param type Le type de piège placé
     */
    public void piegePlaceAvecSucces(String type) {
        if (config.isModeIle()) return;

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

    /**
     * Affiche un message d'échec de placement.
     *
     * @param raison La raison de l'échec
     */
    public void placementEchoue(String raison) {
        JOptionPane.showMessageDialog(this, raison, "Erreur", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Appelé quand tous les navires sont placés.
     */
    public void tousNaviresPlaces() {
        btnValider.setEnabled(true);
        lblInfo.setText("Prêt !");
    }

    /**
     * Vérifie si tous les navires sont placés.
     */
    private void verifierSiComplet() {
        boolean naviresOk = naviresRestants. values().stream().allMatch(i -> i == 0);
        btnValider.setEnabled(naviresOk);
        if (naviresOk) {
            lblInfo.setText("Flotte prête !  Vous pouvez valider.");
        }
    }

    /**
     * Réinitialise l'état du mode manuel.
     */
    private void reinitialiserEtatManuel() {
        initialiserCompteurs();
        navireSelectionne = null;
        piegeSelectionne = null;
        vueGrilleJoueur.clearPreview();

        if (boutonsNavires != null) {
            for (TypeNavire t : boutonsNavires.keySet()) {
                JButton b = boutonsNavires.get(t);
                b.setEnabled(true);
                b. setBackground(null);
                b.setText(getTexteBoutonNavire(t));
            }
        }

        if (boutonsPieges != null && ! config.isModeIle()) {
            for (String p : boutonsPieges.keySet()) {
                JButton b = boutonsPieges.get(p);
                b.setEnabled(true);
                b. setBackground(null);
                String emoji = p.equals("TrouNoir") ? EMOJI_TROU_NOIR : EMOJI_TORNADE;
                b.setText(emoji + " " + p + " (1)");
            }
        }
    }

    /**
     * Génère le texte d'un bouton de navire.
     */
    private String getTexteBoutonNavire(TypeNavire type) {
        return type.name() + " (" + naviresRestants.get(type) + ")";
    }

    /**
     * Récupère une police compatible avec les emojis.
     */
    private Font getEmojiFont() {
        String[] fontNames = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", "Dialog"};
        for (String fontName : fontNames) {
            Font f = new Font(fontName, Font. PLAIN, 12);
            if (f.canDisplay(0x1F680)) return f;
        }
        return new Font("SansSerif", Font. PLAIN, 12);
    }

    // ==================== SETTERS & IMPLEMENTATION OBSERVATEUR ====================

    public void setPlacementListener(PlacementListener listener) {
        this. listener = listener;
    }

    public void setGrille(Grille grille) {
        this.grilleJoueur = grille;
        this.vueGrilleJoueur. setGrille(grille);
    }

    @Override
    public void miseAJourGrilles() {
        vueGrilleJoueur.repaint();
    }

    @Override
    public void miseAJourMessage(String m) {}

    @Override
    public void finDePartie(String m, boolean g) {}

    @Override
    public void miseAJourStats(int t, int j, int o, int m, int b, int s, boolean su) {}
}