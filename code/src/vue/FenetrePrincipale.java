package vue;

import javax.swing.*;
import modele.jeu.Grille;

public class FenetrePrincipale extends JFrame {

    private EcranJeu ecranJeu; // L'écran qui contient les grilles

    public FenetrePrincipale() {
        this.setTitle("Bataille Navale - Projet A31");
        this.setSize(900, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null); // Centrer la fenêtre
    }

    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire) {
        // On crée l'écran grâce à notre classe EcranJeu
        this.ecranJeu = new EcranJeu(gJoueur, gAdversaire);

        // On l'ajoute dans la fenêtre (plus précisément dans le ContentPane)
        // On récupère le JPanel principal de l'EcranJeu
        this.setContentPane(ecranJeu.getMainPanel());

        // On rafraîchit l'affichage pour être sûr que tout apparaît
        this.revalidate();
        this.repaint();
    }

    public EcranJeu getEcranJeu() {
        return this.ecranJeu;
    }
}