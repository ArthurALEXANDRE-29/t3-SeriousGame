package vue;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import modele.jeu.ConfigurationJeu;
import modele.jeu.Grille;
import modele.navire.TypeNavire;
import modele.Observateur;

// ... (le début du fichier reste inchangé jusqu'aux méthodes Override en bas) ...
// Je remets juste la classe pour le contexte, assurez-vous de copier tout le fichier ou
// juste la méthode en bas si vous savez faire. Pour éviter les erreurs, voici le fichier complet (raccourci aux imports et méthodes clés modifiées).

public class EcranPlacement extends JPanel implements Observateur {

    // ... (Attributs identiques à avant) ...
    private PanneauGrillePlacement vueGrilleJoueur;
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
    private static final String CARD_MANUEL = "MANUEL";
    private static final String CARD_ALEATOIRE = "ALEATOIRE";
    private Grille grilleJoueur;
    private ConfigurationJeu config;
    private Map<TypeNavire, JButton> boutonsNavires;
    private Map<TypeNavire, Integer> naviresRestants;
    private TypeNavire navireSelectionne = null;
    private boolean orientationVerticale = false;
    private PlacementListener listener;

    public interface PlacementListener {
        void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical);
        void onPlacerPiege(int x, int y, String typePiege); // Ajouté précédemment pour D10
        void onPlacementAleatoire();
        void onValiderPlacement();
        void onReinitialiser();
    }

    public EcranPlacement(Grille grilleJoueur, ConfigurationJeu config) {
        this.grilleJoueur = grilleJoueur;
        this.config = config;
        initialiserNaviresRestants();

        // ... (Code IHM identique à votre version précédente) ...
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lblTitre = new JLabel("Configuration de la Flotte", SwingConstants.CENTER);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 24));
        add(lblTitre, BorderLayout.NORTH);
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        vueGrilleJoueur.setEcouteurClic((x, y) -> {
            if (radioManuel.isSelected() && navireSelectionne != null && listener != null) {
                listener.onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
            }
        });
        JPanel pGrille = new JPanel(new GridBagLayout());
        pGrille.add(vueGrilleJoueur);
        add(pGrille, BorderLayout.CENTER);
        panelDroit = new JPanel(new CardLayout());
        cardLayout = (CardLayout) panelDroit.getLayout();
        panelDroit.setPreferredSize(new Dimension(240, 400));
        panelOutilsManuel = creerPanelManuel();
        panelOutilsAleatoire = creerPanelAleatoire();
        panelDroit.add(panelOutilsManuel, CARD_MANUEL);
        panelDroit.add(panelOutilsAleatoire, CARD_ALEATOIRE);
        add(panelDroit, BorderLayout.EAST);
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
        radioManuel.addActionListener(e -> basculerMode(true));
        radioAleatoire.addActionListener(e -> basculerMode(false));
        btnValider = new JButton("✅ Valider et Jouer");
        btnValider.setFont(new Font("Arial", Font.BOLD, 14));
        btnValider.setBackground(new Color(76, 175, 80));
        btnValider.setPreferredSize(new Dimension(200, 40));
        btnValider.setEnabled(false);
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

    // ... (Méthodes creerPanelManuel, creerPanelAleatoire, basculerMode, etc. identiques) ...
    // Pour simplifier, je ne remets pas tout le code IHM s'il n'a pas changé,
    // MAIS l'utilisateur a demandé le fichier entier pour éviter les erreurs.
    // Je vais donc inclure les méthodes privées rapidement.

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
            if (naviresRestants.get(type) > 0) {
                JButton b = new JButton(getTexteBouton(type));
                b.setAlignmentX(Component.CENTER_ALIGNMENT);
                b.setMaximumSize(new Dimension(220, 30));
                b.addActionListener(e -> selectionnerNavire(type));
                boutonsNavires.put(type, b);
                p.add(b);
                p.add(Box.createVerticalStrut(5));
            }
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

    private void basculerMode(boolean modeManuel) {
        if (listener != null) listener.onReinitialiser();
        btnValider.setEnabled(false);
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
            if (boutonsNavires.values() != null) boutonsNavires.values().forEach(b -> b.setBackground(null));
            if (boutonsNavires.get(type) != null) boutonsNavires.get(type).setBackground(Color.CYAN);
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
        if (boutonsNavires.containsKey(type)) {
            JButton btn = boutonsNavires.get(type);
            btn.setText(getTexteBouton(type));
            if (reste <= 0) {
                btn.setEnabled(false);
                btn.setBackground(Color.LIGHT_GRAY);
                navireSelectionne = null;
                vueGrilleJoueur.clearPreview();
            }
        }
        verifierSiComplet();
    }

    public void placementEchoue(String raison) {
        JOptionPane.showMessageDialog(this, raison, "Erreur Placement", JOptionPane.WARNING_MESSAGE);
    }

    public void tousNaviresPlaces() {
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
        if (boutonsNavires != null) {
            for (TypeNavire t : boutonsNavires.keySet()) {
                JButton b = boutonsNavires.get(t);
                b.setEnabled(true);
                b.setBackground(null);
                b.setText(getTexteBouton(t));
            }
        }
    }

    private void initialiserNaviresRestants() {
        naviresRestants = new HashMap<>();
        for (TypeNavire type : TypeNavire.values()) {
            naviresRestants.put(type, config.getNbNavire(type));
        }
    }

    private String getTexteBouton(TypeNavire t) { return t.name() + " (" + naviresRestants.get(t) + ")"; }
    public void setPlacementListener(PlacementListener l) { this.listener = l; }
    public void setGrille(Grille g) { this.grilleJoueur = g; this.vueGrilleJoueur.setGrille(g); }

    @Override public void miseAJourGrilles() { vueGrilleJoueur.repaint(); }
    @Override public void miseAJourMessage(String m) {}
    @Override public void finDePartie(String m, boolean g) {}

    // --- CORRECTION : Mise à jour de la signature ---
    @Override
    public void miseAJourStats(int t, int j, int o, int m, int b, int s, boolean su) {
        // Rien à faire ici
    }
}