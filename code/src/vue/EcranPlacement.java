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

    // Composants
    private JRadioButton radioManuel;
    private JRadioButton radioAleatoire;
    private JButton btnValider;
    private JButton btnPlacementAleatoire;
    private JPanel panelDroit;
    private CardLayout cardLayout;
    private JPanel panelOutilsManuel;
    private JPanel panelOutilsAleatoire;
    private JLabel lblInfo;
    private JButton btnChangerOrientation;

    // Constantes CardLayout
    private static final String CARD_MANUEL = "MANUEL";
    private static final String CARD_ALEATOIRE = "ALEATOIRE";

    private Grille grilleJoueur;

    // État Mode Manuel
    private Map<TypeNavire, JButton> boutonsNavires;
    private Map<TypeNavire, Integer> naviresRestants;
    private TypeNavire navireSelectionne = null;
    private boolean orientationVerticale = false;

    // Interface Listener pour le Contrôleur
    public interface PlacementListener {
        void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical);
        void onPlacementAleatoire();
        void onValiderPlacement();
        void onReinitialiser();
    }

    private PlacementListener listener;

    public EcranPlacement(Grille grilleJoueur) {
        this.grilleJoueur = grilleJoueur;
        initialiserNaviresRestants();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- TITRE ---
        JLabel lblTitre = new JLabel("Configuration de la Flotte", SwingConstants.CENTER);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 24));
        add(lblTitre, BorderLayout.NORTH);

        // --- GRILLE ---
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        vueGrilleJoueur.setEcouteurClic((x, y) -> {
            // Uniquement en mode MANUEL
            if (radioManuel.isSelected() && navireSelectionne != null && listener != null) {
                listener.onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
            }
        });
        JPanel pGrille = new JPanel(new GridBagLayout());
        pGrille.add(vueGrilleJoueur);
        add(pGrille, BorderLayout.CENTER);

        // --- PANNEAU DROIT (CardLayout) ---
        panelDroit = new JPanel(new CardLayout());
        cardLayout = (CardLayout) panelDroit.getLayout();
        panelDroit.setPreferredSize(new Dimension(240, 400));

        panelOutilsManuel = creerPanelManuel();
        panelOutilsAleatoire = creerPanelAleatoire();

        panelDroit.add(panelOutilsManuel, CARD_MANUEL);
        panelDroit.add(panelOutilsAleatoire, CARD_ALEATOIRE);

        add(panelDroit, BorderLayout.EAST);

        // --- PANNEAU BAS (Modes + Valider) ---
        JPanel panelSud = new JPanel(new BorderLayout());

        lblInfo = new JLabel("Sélectionnez un navire à placer.", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 14));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5,0,10,0));
        panelSud.add(lblInfo, BorderLayout.NORTH);

        JPanel pControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        radioManuel = new JRadioButton("Manuel", true);
        radioAleatoire = new JRadioButton("Aléatoire");
        ButtonGroup bg = new ButtonGroup();
        bg.add(radioManuel);
        bg.add(radioAleatoire);

        // LISTENERS CHANGEMENT DE MODE
        radioManuel.addActionListener(e -> basculerMode(true));
        radioAleatoire.addActionListener(e -> basculerMode(false));

        btnValider = new JButton("✅ Valider et Jouer");
        btnValider.setFont(new Font("Arial", Font.BOLD, 14));
        btnValider.setBackground(new Color(76, 175, 80));
        btnValider.setPreferredSize(new Dimension(200, 40));
        btnValider.setEnabled(false); // Désactivé au départ !

        btnValider.addActionListener(e -> {
            if (listener != null) listener.onValiderPlacement();
        });

        pControles.add(radioManuel);
        pControles.add(radioAleatoire);
        pControles.add(Box.createHorizontalStrut(20));
        pControles.add(btnValider);

        panelSud.add(pControles, BorderLayout.CENTER);
        add(panelSud, BorderLayout.SOUTH);
    }

    private JPanel creerPanelManuel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Navires disponibles"));

        btnChangerOrientation = new JButton("Orientation : Horizontal");
        btnChangerOrientation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChangerOrientation.addActionListener(e -> {
            orientationVerticale = !orientationVerticale;
            btnChangerOrientation.setText("Orientation : " + (orientationVerticale ? "Vertical" : "Horizontal"));
            mettreAJourPreview();
        });
        p.add(btnChangerOrientation);
        p.add(Box.createVerticalStrut(10));

        boutonsNavires = new HashMap<>();
        for (TypeNavire type : TypeNavire.values()) {
            JButton b = new JButton(getTexteBouton(type));
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(220, 30));
            b.addActionListener(e -> selectionnerNavire(type));
            boutonsNavires.put(type, b);
            p.add(b);
            p.add(Box.createVerticalStrut(5));
        }
        return p;
    }

    private JPanel creerPanelAleatoire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Génération"));

        btnPlacementAleatoire = new JButton("<html><center>🎲 Générer<br>aléatoirement</center></html>");
        btnPlacementAleatoire.setPreferredSize(new Dimension(150, 80));
        btnPlacementAleatoire.addActionListener(e -> {
            if (listener != null) listener.onPlacementAleatoire();
        });

        p.add(btnPlacementAleatoire);
        return p;
    }

    // --- LOGIQUE METIER VUE ---

    private void basculerMode(boolean modeManuel) {
        // 1. Demander au contrôleur de tout vider (Logique + Visuel)
        if (listener != null) listener.onReinitialiser();

        // 2. Désactiver le bouton valider (il faut refaire le placement)
        btnValider.setEnabled(false);

        // 3. Reset interface
        if (modeManuel) {
            reinitialiserEtatManuel();
            cardLayout.show(panelDroit, CARD_MANUEL);
            lblInfo.setText("Placez vos navires manuellement.");
        } else {
            vueGrilleJoueur.clearPreview();
            cardLayout.show(panelDroit, CARD_ALEATOIRE);
            lblInfo.setText("Cliquez sur le dé pour générer votre flotte.");
        }
    }

    private void selectionnerNavire(TypeNavire type) {
        if (naviresRestants.get(type) > 0) {
            navireSelectionne = type;
            lblInfo.setText("Placement : " + type.name() + " (" + type.getTaille() + " cases)");
            // Visuel bouton actif
            boutonsNavires.values().forEach(b -> b.setBackground(null));
            boutonsNavires.get(type).setBackground(Color.CYAN);
            mettreAJourPreview();
        }
    }

    private void mettreAJourPreview() {
        if (navireSelectionne != null) {
            vueGrilleJoueur.setPreview(navireSelectionne.getTaille(), orientationVerticale);
        } else {
            vueGrilleJoueur.clearPreview();
        }
    }

    public void navirePlaceAvecSucces(TypeNavire type) {
        int reste = naviresRestants.get(type) - 1;
        naviresRestants.put(type, reste);

        JButton btn = boutonsNavires.get(type);
        btn.setText(getTexteBouton(type));

        if (reste <= 0) {
            btn.setEnabled(false);
            btn.setBackground(Color.LIGHT_GRAY);
            navireSelectionne = null;
            vueGrilleJoueur.clearPreview();
        }

        verifierSiComplet();
    }

    public void placementEchoue(String raison) {
        JOptionPane.showMessageDialog(this, raison, "Erreur Placement", JOptionPane.WARNING_MESSAGE);
    }

    public void tousNaviresPlaces() {
        // Appelé par le mode aléatoire quand c'est fini
        btnValider.setEnabled(true);
        lblInfo.setText("Flotte prête ! Cliquez sur Valider.");
    }

    private void verifierSiComplet() {
        boolean complet = naviresRestants.values().stream().allMatch(i -> i == 0);
        btnValider.setEnabled(complet);
        if (complet) lblInfo.setText("Flotte complète ! Cliquez sur Valider.");
    }

    private void reinitialiserEtatManuel() {
        initialiserNaviresRestants();
        navireSelectionne = null;
        vueGrilleJoueur.clearPreview();
        for (TypeNavire t : TypeNavire.values()) {
            JButton b = boutonsNavires.get(t);
            b.setEnabled(true);
            b.setBackground(null);
            b.setText(getTexteBouton(t));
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

    private String getTexteBouton(TypeNavire t) {
        return t.name() + " (" + naviresRestants.get(t) + ")";
    }

    // --- SETTERS / OBSERVER ---
    public void setPlacementListener(PlacementListener l) { this.listener = l; }
    public void setGrille(Grille g) {
        this.grilleJoueur = g;
        this.vueGrilleJoueur.setGrille(g);
    }

    @Override public void miseAJourGrilles() { vueGrilleJoueur.repaint(); }
    @Override public void miseAJourMessage(String m) {}
    @Override public void miseAJourStats(int t, int j, int o, int m, int b, int s) {}
    @Override public void finDePartie(String m, boolean g) {}
}