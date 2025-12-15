package vue;

import javax. swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import modele.jeu.Grille;
import modele.navire.TypeNavire;
import modele. Observateur;

public class EcranPlacement extends JPanel implements Observateur {

    private PanneauGrillePlacement vueGrilleJoueur;
    private JButton btnPlacementAleatoire;
    private JButton btnValider;
    private JButton btnChangerOrientation;
    private JLabel lblInstruction;
    private JLabel lblInfo;

    private Grille grilleJoueur;

    // Boutons pour chaque type de navire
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
    }

    private PlacementListener listener;

    public EcranPlacement(Grille grilleJoueur) {
        this.grilleJoueur = grilleJoueur;
        initialiserNaviresRestants();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // === PANNEAU NORD :  Titre et instructions ===
        JPanel panelNord = new JPanel();
        panelNord.setLayout(new BoxLayout(panelNord, BoxLayout.Y_AXIS));

        lblInstruction = new JLabel("Placez vos bateaux", SwingConstants.CENTER);
        lblInstruction.setFont(new Font("Arial", Font. BOLD, 24));
        lblInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblInfo = new JLabel("Sélectionnez un bateau puis cliquez sur la grille pour le placer", SwingConstants. CENTER);
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelNord.add(lblInstruction);
        panelNord.add(Box.createRigidArea(new Dimension(0, 10)));
        panelNord.add(lblInfo);

        add(panelNord, BorderLayout.NORTH);

        // === PANNEAU CENTRAL : Grille du joueur ===
        vueGrilleJoueur = new PanneauGrillePlacement(grilleJoueur);
        vueGrilleJoueur. setEcouteurClic((x, y) -> {
            if (navireSelectionne != null && listener != null) {
                listener. onPlacerNavire(x, y, navireSelectionne, orientationVerticale);
            }
        });

        JPanel panelGrille = new JPanel(new GridBagLayout());
        panelGrille.add(vueGrilleJoueur);

        add(panelGrille, BorderLayout.CENTER);

        // === PANNEAU EST : Sélection des bateaux ===
        JPanel panelNavires = creerPanelNavires();
        add(panelNavires, BorderLayout. EAST);

        // === PANNEAU SUD : Boutons d'action ===
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        btnPlacementAleatoire = new JButton("🎲 Placement Aléatoire");
        btnPlacementAleatoire. setFont(new Font("Arial", Font. PLAIN, 14));
        btnPlacementAleatoire. setPreferredSize(new Dimension(200, 40));
        btnPlacementAleatoire.addActionListener(e -> {
            if (listener != null) listener.onPlacementAleatoire();
        });

        btnValider = new JButton("✅ Valider et Commencer");
        btnValider. setFont(new Font("Arial", Font.BOLD, 14));
        btnValider.setPreferredSize(new Dimension(200, 40));
        btnValider.setBackground(new Color(76, 175, 80));
        btnValider.setEnabled(false); // Désactivé tant que tous les bateaux ne sont pas placés
        btnValider.addActionListener(e -> {
            if (listener != null) listener.onValiderPlacement();
        });

        panelBoutons.add(btnPlacementAleatoire);
        panelBoutons.add(btnValider);

        add(panelBoutons, BorderLayout. SOUTH);
    }

    private void initialiserNaviresRestants() {
        naviresRestants = new HashMap<>();
        naviresRestants. put(TypeNavire. PORTE_AVION, 1);
        naviresRestants.put(TypeNavire. CROISEUR, 1);
        naviresRestants.put(TypeNavire.CONTRE_TORPILLEUR, 1);
        naviresRestants.put(TypeNavire.SOUS_MARIN, 1);
        naviresRestants.put(TypeNavire.TORPILLEUR, 1);
    }

    private JPanel creerPanelNavires() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout. Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Navires"));
        panel.setPreferredSize(new Dimension(220, 400));

        boutonsNavires = new HashMap<>();

        // Bouton pour changer l'orientation
        btnChangerOrientation = new JButton("🔄 Horizontal");
        btnChangerOrientation.setFont(new Font("Arial", Font.BOLD, 12));
        btnChangerOrientation.setMaximumSize(new Dimension(200, 35));
        btnChangerOrientation.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChangerOrientation.addActionListener(e -> {
            orientationVerticale = !orientationVerticale;
            btnChangerOrientation.setText(orientationVerticale ? "🔄 Vertical" : "🔄 Horizontal");
            mettreAJourPreview();
        });

        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnChangerOrientation);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Créer un bouton pour chaque type de navire
        for (TypeNavire type : TypeNavire. values()) {
            JButton btn = creerBoutonNavire(type);
            boutonsNavires.put(type, btn);
            panel.add(btn);
            panel.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        return panel;
    }

    private JButton creerBoutonNavire(TypeNavire type) {
        String nom = getNomNavire(type);
        int restants = naviresRestants. get(type);
        int taille = type.getTaille();

        JButton btn = new JButton(String.format("%s (%d) - [%d cases]", nom, restants, taille));
        btn.setFont(new Font("Arial", Font. PLAIN, 11));
        btn.setMaximumSize(new Dimension(200, 35));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addActionListener(e -> {
            if (naviresRestants.get(type) > 0) {
                navireSelectionne = type;
                lblInfo.setText("Placez le " + nom + " (" + taille + " cases) - " +
                        (orientationVerticale ? "Vertical" : "Horizontal"));
                mettreAJourSelectionBoutons();
                mettreAJourPreview();
            }
        });

        return btn;
    }

    private String getNomNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION:  return "Porte-Avion";
            case CROISEUR: return "Croiseur";
            case CONTRE_TORPILLEUR: return "Contre-Torpilleur";
            case SOUS_MARIN: return "Sous-Marin";
            case TORPILLEUR: return "Torpilleur";
            default: return type.name();
        }
    }

    private void mettreAJourSelectionBoutons() {
        for (Map.Entry<TypeNavire, JButton> entry : boutonsNavires.entrySet()) {
            TypeNavire type = entry.getKey();
            JButton btn = entry.getValue();

            if (type == navireSelectionne) {
                btn.setBackground(new Color(100, 149, 237)); // Bleu pour sélection
                btn.setForeground(Color.WHITE);
            } else {
                btn. setBackground(null);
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

    /**
     * Appelé après un placement réussi
     */
    public void navirePlaceAvecSucces(TypeNavire type) {
        int restants = naviresRestants.get(type) - 1;
        naviresRestants.put(type, restants);

        // Mettre à jour le bouton
        JButton btn = boutonsNavires. get(type);
        String nom = getNomNavire(type);
        btn.setText(String.format("%s (%d) - [%d cases]", nom, restants, type.getTaille()));

        // Désactiver si plus de navires de ce type
        if (restants <= 0) {
            btn.setEnabled(false);
            btn.setBackground(Color. LIGHT_GRAY);
        }

        // Désélectionner le navire
        navireSelectionne = null;
        vueGrilleJoueur. clearPreview();
        mettreAJourSelectionBoutons();

        // Vérifier si tous les bateaux sont placés
        verifierTousPlaces();

        lblInfo.setText("Navire placé !  Sélectionnez le prochain navire.");
    }

    /**
     * Appelé si le placement échoue
     */
    public void placementEchoue(String raison) {
        lblInfo.setText("⚠️ " + raison);
    }

    private void verifierTousPlaces() {
        boolean tousPlaces = true;
        for (int restant : naviresRestants. values()) {
            if (restant > 0) {
                tousPlaces = false;
                break;
            }
        }
        btnValider.setEnabled(tousPlaces);
    }

    /**
     * Réinitialise l'écran pour un nouveau placement
     */
    public void reinitialiser() {
        initialiserNaviresRestants();
        navireSelectionne = null;
        orientationVerticale = false;
        btnChangerOrientation.setText("🔄 Horizontal");
        vueGrilleJoueur. clearPreview();

        for (Map.Entry<TypeNavire, JButton> entry : boutonsNavires.entrySet()) {
            TypeNavire type = entry.getKey();
            JButton btn = entry.getValue();
            btn.setEnabled(true);
            btn.setBackground(null);
            btn.setForeground(Color.BLACK);
            String nom = getNomNavire(type);
            btn.setText(String.format("%s (%d) - [%d cases]", nom, 1, type.getTaille()));
        }

        btnValider.setEnabled(false);
        lblInfo.setText("Sélectionnez un bateau puis cliquez sur la grille pour le placer");
    }

    /**
     * Active tous les navires comme placés (pour le placement aléatoire)
     */
    public void tousNaviresPlaces() {
        for (TypeNavire type : TypeNavire. values()) {
            naviresRestants.put(type, 0);
            JButton btn = boutonsNavires. get(type);
            String nom = getNomNavire(type);
            btn.setText(String.format("%s (0) - [%d cases]", nom, type.getTaille()));
            btn.setEnabled(false);
            btn.setBackground(Color. LIGHT_GRAY);
        }
        navireSelectionne = null;
        vueGrilleJoueur.clearPreview();
        btnValider.setEnabled(true);
        lblInfo.setText("Placement aléatoire effectué !  Vous pouvez valider.");
    }

    public void setGrille(Grille nouvelleGrille) {
        this.grilleJoueur = nouvelleGrille;
        vueGrilleJoueur.setGrille(nouvelleGrille);
    }

    public void setPlacementListener(PlacementListener listener) {
        this.listener = listener;
    }

    public PanneauGrillePlacement getVueGrilleJoueur() {
        return vueGrilleJoueur;
    }

    public JButton getBtnPlacementAleatoire() { return btnPlacementAleatoire; }
    public JButton getBtnValider() { return btnValider; }

    // Implémentation Observateur
    @Override
    public void miseAJourGrilles() {
        vueGrilleJoueur.repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblInfo != null) lblInfo.setText(nouveauMessage);
    }

    @Override
    public void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade, int stockBombe, int stockSonar) {}

    @Override
    public void finDePartie(String messageFin, boolean joueurAGagne) {}
}