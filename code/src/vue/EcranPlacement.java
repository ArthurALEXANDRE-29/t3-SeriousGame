package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;
import modele. Observateur;

public class EcranPlacement extends JPanel implements Observateur {

    private JPanel mainPanel;
    private PanneauGrille vueGrilleJoueur;
    private JButton btnPlacementAleatoire;
    private JButton btnValider;
    private JLabel lblInstruction;

    private Grille grilleJoueur;

    public EcranPlacement(Grille grilleJoueur) {
        this.grilleJoueur = grilleJoueur;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre / Instructions
        lblInstruction = new JLabel("Placement de vos bateaux", SwingConstants.CENTER);
        lblInstruction.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblInstruction, BorderLayout.NORTH);

        // Grille du joueur
        vueGrilleJoueur = new PanneauGrille(grilleJoueur, false);
        add(vueGrilleJoueur, BorderLayout.CENTER);

        // Panneau de boutons
        JPanel panelBoutons = new JPanel(new FlowLayout());

        btnPlacementAleatoire = new JButton("🎲 Placement Aléatoire");
        btnValider = new JButton("✅ Valider et Commencer");

        panelBoutons.add(btnPlacementAleatoire);
        panelBoutons.add(btnValider);

        add(panelBoutons, BorderLayout.SOUTH);
    }

    // --- IMPLÉMENTATION OBSERVATEUR ---
    @Override
    public void miseAJourTir() {
        if (vueGrilleJoueur != null) vueGrilleJoueur. repaint();
    }

    @Override
    public void changementMessage(String nouveauMessage) {
        if (lblInstruction != null) lblInstruction.setText(nouveauMessage);
    }

    @Override
    public void finDePartie(String messageFin, boolean joueurAGagne) {
        // Non utilisé ici
    }

    // --- GETTERS ---
    public JButton getBtnPlacementAleatoire() { return btnPlacementAleatoire; }
    public JButton getBtnValider() { return btnValider; }
    public PanneauGrille getVueGrilleJoueur() { return vueGrilleJoueur; }
}