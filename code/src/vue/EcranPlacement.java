package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;
import modele. Observateur;

public class EcranPlacement extends JPanel implements Observateur {

    private PanneauGrille vueGrilleJoueur;
    private JButton btnPlacementAleatoire;
    private JButton btnValider;
    private JLabel lblInstruction;
    private JLabel lblInfo;

    private Grille grilleJoueur;

    public EcranPlacement(Grille grilleJoueur) {
        this.grilleJoueur = grilleJoueur;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // === PANNEAU NORD :  Titre et instructions ===
        JPanel panelNord = new JPanel();
        panelNord.setLayout(new BoxLayout(panelNord, BoxLayout.Y_AXIS));

        lblInstruction = new JLabel("Placement de vos bateaux", SwingConstants.CENTER);
        lblInstruction.setFont(new Font("Arial", Font.BOLD, 24));
        lblInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblInfo = new JLabel("Vérifiez le placement de vos bateaux puis validez pour commencer", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Arial", Font. PLAIN, 14));
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelNord.add(lblInstruction);
        panelNord.add(Box. createRigidArea(new Dimension(0, 10)));
        panelNord.add(lblInfo);

        add(panelNord, BorderLayout. NORTH);

        // === PANNEAU CENTRAL : Grille du joueur ===
        vueGrilleJoueur = new PanneauGrille(grilleJoueur, false); // false = on voit nos bateaux

        // Centrer la grille
        JPanel panelGrille = new JPanel(new GridBagLayout());
        panelGrille.add(vueGrilleJoueur);

        add(panelGrille, BorderLayout.CENTER);

        // === PANNEAU SUD : Boutons ===
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        btnPlacementAleatoire = new JButton("🎲 Nouveau Placement Aléatoire");
        btnPlacementAleatoire.setFont(new Font("Arial", Font.PLAIN, 14));
        btnPlacementAleatoire.setPreferredSize(new Dimension(250, 40));

        btnValider = new JButton("✅ Valider et Commencer");
        btnValider.setFont(new Font("Arial", Font.BOLD, 14));
        btnValider.setPreferredSize(new Dimension(250, 40));
        btnValider.setBackground(new Color(76, 175, 80));

        panelBoutons.add(btnPlacementAleatoire);
        panelBoutons.add(btnValider);

        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     * Met à jour la grille affichée avec une nouvelle grille
     */
    public void setGrille(Grille nouvelleGrille) {
        this.grilleJoueur = nouvelleGrille;

        // Recréer le panneau grille
        vueGrilleJoueur = new PanneauGrille(nouvelleGrille, false);

        // Mettre à jour l'affichage
        Component centre = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (centre instanceof JPanel) {
            JPanel panelGrille = (JPanel) centre;
            panelGrille.removeAll();
            panelGrille.add(vueGrilleJoueur);
            panelGrille.revalidate();
            panelGrille.repaint();
        }
    }

    // --- IMPLÉMENTATION OBSERVATEUR ---
    @Override
    public void miseAJourGrilles() {
        // Anciennement miseAJourTir
        if (vueGrilleJoueur != null) vueGrilleJoueur.repaint();
    }

    @Override
    public void miseAJourMessage(String nouveauMessage) {
        if (lblInfo != null) lblInfo.setText(nouveauMessage);
    }


    @Override
    public void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade, int stockBombe, int stockSonar) {
        // Pas besoin de stats ici
    }

    @Override
    public void finDePartie(String messageFin, boolean joueurAGagne) {
    }

    // --- GETTERS ---
    public JButton getBtnPlacementAleatoire() { return btnPlacementAleatoire; }
    public JButton getBtnValider() { return btnValider; }
    public PanneauGrille getVueGrilleJoueur() { return vueGrilleJoueur; }
}