package vue;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import modele.jeu.Grille;
import modele.navire.TypeNavire;
import modele.Observateur;

public class EcranPlacement extends JPanel implements Observateur {

    private PanneauGrillePlacement vueGrilleJoueur;

    // Composants de mode et validation
    private JRadioButton radioManuel;
    private JRadioButton radioAleatoire;
    private JButton btnValider;

    // Composants pour le mode Aléatoire
    private JButton btnPlacementAleatoire;
    private JPanel panelOutilsAleatoire;

    // Composants pour le mode Manuel
    private JPanel panelOutilsManuel;
    private JButton btnChangerOrientation;
    private JLabel lblInstruction;
    private JLabel lblInfo;

    // Gestion de l'affichage (Switch entre Manuel et Aléatoire)
    private JPanel panelDroit;
    private CardLayout cardLayout;
    private static final String CARD_MANUEL = "MANUEL";
    private static final String CARD_ALEATOIRE = "ALEATOIRE";

    private Grille grilleJoueur;

    // Boutons pour chaque type de navire (Mode Manuel)
    private Map<TypeNavire, JButton> boutonsNavires;
    private Map<TypeNavire, Integer> naviresRestants;

    // État du placement
    private TypeNavire navireSelectionne = null;
    private boolean orientationVerticale = false;

    // Interface pour communiquer avec le contrôleur
    public interface PlacementListener {
        void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical);
        void onPlacementAleatoire();
        void onValiderPlacement();
        void onReinitialiser(); // Nouvelle méthode pour vider la grille
    }

    private PlacementListener listener;

    public EcranPlacement(Grille grilleJoueur) {
        this.grilleJoueur = grilleJoueur;
        initialiserNaviresRestants();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // === PANNEAU NORD : Titre ===
        JPanel panelNord = new JPanel();
        lblInstruction = new JLabel("Configuration de la Flotte", SwingConstants.CENTER);
        lblInstruction.setFont(new Font("Arial", Font.BOLD, 24));
        panelNord.add(lblInstruction);
        add(panelNord, BorderLayout.NORTH);

        // === PANNEAU CENTRAL : Grille du joueur ===
        // On initialise une grille vide visuellement
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        vueGrilleJoueur.setEcouteurClic((x, y) -> {
            // Le clic ne fonctionne que si on est en mode Manuel (radioManuel sélectionné)
            if (radioManuel.isSelected() && navireSelectionne != null && listener != null) {
                listener.onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
            }
        });

        JPanel panelGrille = new JPanel(new GridBagLayout());
        panelGrille.add(vueGrilleJoueur);
        add(panelGrille, BorderLayout.CENTER);

        // === PANNEAU EST : Outils changeants (CardLayout) ===
        panelDroit = new JPanel();
        cardLayout = new CardLayout();
        panelDroit.setLayout(cardLayout);
        panelDroit.setPreferredSize(new Dimension(240, 400));

        // 1. Carte Manuel : Les boutons de navires
        panelOutilsManuel = creerPanelNavires();
        panelDroit.add(panelOutilsManuel, CARD_MANUEL);

        // 2. Carte Aléatoire : Le bouton de génération
        panelOutilsAleatoire = creerPanelAleatoire();
        panelDroit.add(panelOutilsAleatoire, CARD_ALEATOIRE);

        add(panelDroit, BorderLayout.EAST);

        // === PANNEAU SUD : Choix du mode et Validation ===
        JPanel panelSud = new JPanel(new BorderLayout());

        // Zone Info
        lblInfo = new JLabel("Choisissez un mode de placement", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 14));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panelSud.add(lblInfo, BorderLayout.NORTH);

        // Zone Boutons
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Groupe de boutons radio
        ButtonGroup groupMode = new ButtonGroup();
        radioManuel = new JRadioButton("Placement Manuel");
        radioAleatoire = new JRadioButton("Placement Aléatoire");
        radioManuel.setFont(new Font("Arial", Font.PLAIN, 14));
        radioAleatoire.setFont(new Font("Arial", Font.PLAIN, 14));

        groupMode.add(radioManuel);
        groupMode.add(radioAleatoire);

        // Sélection par défaut : Manuel
        radioManuel.setSelected(true);

        // Listeners pour le changement de mode
        radioManuel.addActionListener(e -> basculerMode(true));
        radioAleatoire.addActionListener(e -> basculerMode(false));

        panelControles.add(radioManuel);
        panelControles.add(radioAleatoire);
        panelControles.add(Box.createHorizontalStrut(30)); // Espace

        // Bouton Valider
        btnValider = new JButton("✅ Valider et Commencer");
        btnValider.setFont(new Font("Arial", Font.BOLD, 14));
        btnValider.setPreferredSize(new Dimension(220, 40));
        btnValider.setBackground(new Color(76, 175, 80));
        btnValider.setEnabled(false); // Grisé par défaut tant que tout n'est pas placé
        btnValider.addActionListener(e -> {
            if (listener != null) listener.onValiderPlacement();
        });

        panelControles.add(btnValider);
        panelSud.add(panelControles, BorderLayout.CENTER);

        add(panelSud, BorderLayout.SOUTH);
    }

    /**
     * Crée le panneau contenant les boutons de navires (Mode Manuel)
     */
    private JPanel creerPanelNavires() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Outils Manuel"));

        // Bouton Orientation
        btnChangerOrientation = new JButton("🔄 Horizontal");
        btnChangerOrientation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChangerOrientation.addActionListener(e -> {
            orientationVerticale = !orientationVerticale;
            btnChangerOrientation.setText(orientationVerticale ? "🔄 Vertical" : "🔄 Horizontal");
            mettreAJourPreview();
        });

        panel.add(Box.createVerticalStrut(10));
        panel.add(btnChangerOrientation);
        panel.add(Box.createVerticalStrut(20));

        // Boutons Navires
        boutonsNavires = new HashMap<>();
        for (TypeNavire type : TypeNavire.values()) {
            JButton btn = creerBoutonNavire(type);
            boutonsNavires.put(type, btn);
            panel.add(btn);
            panel.add(Box.createVerticalStrut(8));
        }

        return panel;
    }

    /**
     * Crée le panneau contenant le bouton de génération (Mode Aléatoire)
     */
    private JPanel creerPanelAleatoire() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout()); // Pour centrer le bouton
        panel.setBorder(BorderFactory.createTitledBorder("Outils Aléatoire"));

        btnPlacementAleatoire = new JButton("<html><center>🎲<br>Nouveau Placement<br>Aléatoire</center></html>");
        btnPlacementAleatoire.setFont(new Font("Arial", Font.PLAIN, 16));
        btnPlacementAleatoire.setPreferredSize(new Dimension(180, 100));

        btnPlacementAleatoire.addActionListener(e -> {
            if (listener != null) listener.onPlacementAleatoire();
        });

        panel.add(btnPlacementAleatoire);
        return panel;
    }

    /**
     * Bascule l'affichage et la logique entre Manuel et Aléatoire
     */
    private void basculerMode(boolean modeManuel) {
        // 1. Réinitialiser la grille (Vide tout)
        if (listener != null) listener.onReinitialiser();

        // 2. Désactiver le bouton valider
        btnValider.setEnabled(false);

        // 3. Reset de l'état manuel
        reinitialiserEtatManuel();

        // 4. Changer la vue à droite
        if (modeManuel) {
            cardLayout.show(panelDroit, CARD_MANUEL);
            lblInfo.setText("Sélectionnez un bateau puis cliquez sur la grille.");
        } else {
            cardLayout.show(panelDroit, CARD_ALEATOIRE);
            lblInfo.setText("Cliquez sur le dé pour générer une flotte.");
        }
    }

    private void reinitialiserEtatManuel() {
        initialiserNaviresRestants();
        navireSelectionne = null;
        vueGrilleJoueur.clearPreview();

        // Réactiver tous les boutons de navires
        for (Map.Entry<TypeNavire, JButton> entry : boutonsNavires.entrySet()) {
            TypeNavire type = entry.getKey();
            JButton btn = entry.getValue();
            btn.setEnabled(true);
            btn.setBackground(null);
            btn.setForeground(Color.BLACK);
            String nom = getNomNavire(type);
            btn.setText(String.format("%s (%d) - [%d cases]", nom, 1, type.getTaille()));
        }
    }

    private void initialiserNaviresRestants() {
        naviresRestants = new HashMap<>();
        naviresRestants.put(TypeNavire.PORTE_AVION, 1);
        naviresRestants.put(TypeNavire.CROISEUR, 1);
        naviresRestants.put(TypeNavire.CONTRE_TORPILLEUR, 1);
        naviresRestants.put(TypeNavire.SOUS_MARIN, 1);
        naviresRestants.put(TypeNavire.TORPILLEUR, 1);
    }

    private JButton creerBoutonNavire(TypeNavire type) {
        String nom = getNomNavire(type);
        int taille = type.getTaille();
        int restants = naviresRestants.get(type);

        JButton btn = new JButton(String.format("%s (%d) - [%d cases]", nom, restants, taille));
        btn.setFont(new Font("Arial", Font.PLAIN, 11));
        btn.setMaximumSize(new Dimension(200, 35));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addActionListener(e -> {
            if (naviresRestants.get(type) > 0) {
                navireSelectionne = type;
                lblInfo.setText("Placement : " + nom + " (" + taille + " cases)");
                mettreAJourSelectionBoutons();
                mettreAJourPreview();
            }
        });

        return btn;
    }

    private void mettreAJourSelectionBoutons() {
        for (Map.Entry<TypeNavire, JButton> entry : boutonsNavires.entrySet()) {
            TypeNavire type = entry.getKey();
            JButton btn = entry.getValue();

            if (type == navireSelectionne) {
                btn.setBackground(new Color(100, 149, 237));
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(null);
                btn.setForeground(Color.BLACK);
            }
        }
    }

    private void mettreAJourPreview() {
        if (navireSelectionne != null && naviresRestants.get(navireSelectionne) > 0) {
            vueGrilleJoueur.setPreview(navireSelectionne.getTaille(), orientationVerticale);
        } else {
            vueGrilleJoueur.clearPreview();
        }
    }

    // --- Méthodes appelées par le Contrôleur ---

    public void navirePlaceAvecSucces(TypeNavire type) {
        int restants = naviresRestants.get(type) - 1;
        naviresRestants.put(type, restants);

        // MAJ Bouton
        JButton btn = boutonsNavires.get(type);
        String nom = getNomNavire(type);
        btn.setText(String.format("%s (%d) - [%d cases]", nom, restants, type.getTaille()));

        if (restants <= 0) {
            btn.setEnabled(false);
            btn.setBackground(Color.LIGHT_GRAY);
        }

        // Reset sélection
        navireSelectionne = null;
        vueGrilleJoueur.clearPreview();
        mettreAJourSelectionBoutons();

        verifierTousPlaces(); // Vérifie si on peut valider
        lblInfo.setText("Navire placé !");
    }

    public void placementEchoue(String raison) {
        lblInfo.setText("⚠️ " + raison);
    }

    public void tousNaviresPlaces() {
        // Appelé par le mode aléatoire
        btnValider.setEnabled(true);
        lblInfo.setText("Placement généré ! Vous pouvez valider.");
    }

    private void verifierTousPlaces() {
        boolean tousPlaces = true;
        for (int restant : naviresRestants.values()) {
            if (restant > 0) {
                tousPlaces = false;
                break;
            }
        }
        btnValider.setEnabled(tousPlaces);
        if (tousPlaces) lblInfo.setText("Flotte complète ! Vous pouvez valider.");
    }

    public void reinitialiser() {
        // Remet l'écran à zéro (par défaut en manuel)
        radioManuel.setSelected(true);
        basculerMode(true);
    }

    public void setGrille(Grille nouvelleGrille) {
        this.grilleJoueur = nouvelleGrille;
        vueGrilleJoueur.setGrille(nouvelleGrille);
    }

    public void setPlacementListener(PlacementListener listener) {
        this.listener = listener;
    }

    // Getters pour compatibilité si nécessaire
    public PanneauGrillePlacement getVueGrilleJoueur() { return vueGrilleJoueur; }
    public JButton getBtnValider() { return btnValider; }
    public JButton getBtnPlacementAleatoire() { return btnPlacementAleatoire; } // Ajouté pour le contrôleur

    private String getNomNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION: return "Porte-Avion";
            case CROISEUR: return "Croiseur";
            case CONTRE_TORPILLEUR: return "Contre-Torpilleur";
            case SOUS_MARIN: return "Sous-Marin";
            case TORPILLEUR: return "Torpilleur";
            default: return type.name();
        }
    }

    // Implémentation Observateur
    @Override
    public void miseAJourGrilles() {
        vueGrilleJoueur.repaint();
    }
    @Override public void miseAJourMessage(String m) {}
    @Override public void miseAJourStats(int t, int j, int o, int m, int b, int s) {}
    @Override public void finDePartie(String m, boolean g) {}
}