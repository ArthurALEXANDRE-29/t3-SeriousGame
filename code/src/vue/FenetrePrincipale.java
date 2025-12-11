package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;

public class FenetrePrincipale extends JFrame {

    // Les différents écrans
    private EcranConfiguration ecranConfiguration;
    private EcranPlacement ecranPlacement;  // NOUVEAU
    private EcranJeu ecranJeu;
    private EcranFinPartie ecranFinPartie;

    // Layout pour changer d'écran
    private CardLayout cardLayout;
    private JPanel conteneurPrincipal;

    // Constantes pour les noms d'écrans
    public static final String ECRAN_CONFIGURATION = "CONFIGURATION";
    public static final String ECRAN_PLACEMENT = "PLACEMENT";  // NOUVEAU
    public static final String ECRAN_JEU = "JEU";
    public static final String ECRAN_FIN = "FIN";

    public FenetrePrincipale() {
        this.setTitle("Bataille Navale - Projet A31");
        this.setSize(900, 700);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        // Initialiser le CardLayout
        cardLayout = new CardLayout();
        conteneurPrincipal = new JPanel(cardLayout);

        // Créer l'écran de configuration
        ecranConfiguration = new EcranConfiguration();
        conteneurPrincipal.add(ecranConfiguration, ECRAN_CONFIGURATION);

        // Créer l'écran de fin de partie
        ecranFinPartie = new EcranFinPartie();
        conteneurPrincipal.add(ecranFinPartie, ECRAN_FIN);

        this.setContentPane(conteneurPrincipal);

        // Afficher l'écran de configuration au démarrage
        afficherEcran(ECRAN_CONFIGURATION);
    }

    /**
     * NOUVEAU : Initialise l'écran de placement avec la grille du joueur
     */
    public void initialiserEcranPlacement(Grille grilleJoueur) {
        this.ecranPlacement = new EcranPlacement(grilleJoueur);
        conteneurPrincipal.add(ecranPlacement, ECRAN_PLACEMENT);
        this.revalidate();
        this.repaint();
    }

    /**
     * NOUVEAU : Met à jour la grille dans l'écran de placement
     */
    public void mettreAJourEcranPlacement(Grille nouvelleGrille) {
        if (ecranPlacement != null) {
            ecranPlacement. setGrille(nouvelleGrille);
        }
    }

    /**
     * Initialise l'écran de jeu avec les grilles
     */
    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire) {
        this.ecranJeu = new EcranJeu(gJoueur, gAdversaire);
        conteneurPrincipal.add(ecranJeu. getMainPanel(), ECRAN_JEU);
        this.revalidate();
        this.repaint();
    }

    /**
     * Change l'écran affiché
     */
    public void afficherEcran(String nomEcran) {
        cardLayout.show(conteneurPrincipal, nomEcran);
    }

    /**
     * Affiche l'écran de fin avec les résultats
     */
    public void afficherFinPartie(boolean victoire, String stats) {
        if (victoire) {
            ecranFinPartie.afficherVictoire(stats);
        } else {
            ecranFinPartie.afficherDefaite(stats);
        }
        afficherEcran(ECRAN_FIN);
    }

    // --- GETTERS ---
    public EcranConfiguration getEcranConfiguration() { return ecranConfiguration; }
    public EcranPlacement getEcranPlacement() { return ecranPlacement; }  // NOUVEAU
    public EcranJeu getEcranJeu() { return ecranJeu; }
    public EcranFinPartie getEcranFinPartie() { return ecranFinPartie; }
}