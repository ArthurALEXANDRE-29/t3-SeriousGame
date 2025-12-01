package vue;

import javax.swing.*;
import java.awt.*;

public class FenetrePrincipale extends JFrame {

    public FenetrePrincipale() {
        this.setTitle("Bataille Navale - Projet A31");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null); // Centrer

        // Layout principal
        this.setLayout(new BorderLayout());
    }

    /**
     * Ajoute les grilles à l'écran pour le test
     */
    public void afficherEcranJeu(PanneauGrille grilleJoueur, PanneauGrille grilleAdversaire) {
        JPanel panneauCentral = new JPanel();
        panneauCentral.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 50)); // Espace entre les grilles

        // Ajout de labels pour savoir qui est qui
        JPanel p1 = new JPanel(new BorderLayout());
        p1.add(new JLabel("Ma Flotte", SwingConstants.CENTER), BorderLayout.NORTH);
        p1.add(grilleJoueur, BorderLayout.CENTER);

        JPanel p2 = new JPanel(new BorderLayout());
        p2.add(new JLabel("Radar (Adversaire)", SwingConstants.CENTER), BorderLayout.NORTH);
        p2.add(grilleAdversaire, BorderLayout.CENTER);

        panneauCentral.add(p1);
        panneauCentral.add(p2);

        this.add(panneauCentral, BorderLayout.CENTER);

        // Rafraîchir
        this.revalidate();
        this.repaint();
    }
}