package vue;

import javax.swing.*;
import java.awt.*;

import modele.jeu.ConfigurationJeu;
import modele.jeu.Grille;

/**
 * Fenêtre principale de l'application.
 * Gère la navigation entre les différents écrans via un CardLayout.
 *
 * @version 1.0
 */
public class FenetrePrincipale extends JFrame {

    /** Identifiant de l'écran de configuration */
    public static final String ECRAN_CONFIGURATION = "CONFIGURATION";
    /** Identifiant de l'écran de placement */
    public static final String ECRAN_PLACEMENT = "PLACEMENT";
    /** Identifiant de l'écran de jeu */
    public static final String ECRAN_JEU = "JEU";
    /** Identifiant de l'écran de fin */
    public static final String ECRAN_FIN = "FIN";

    private static final int LARGEUR_FENETRE = 1150;
    private static final int HAUTEUR_FENETRE = 750;

    private final CardLayout cardLayout;
    private final JPanel conteneurPrincipal;

    private EcranConfiguration ecranConfiguration;
    private EcranPlacement ecranPlacement;
    private EcranJeu ecranJeu;
    private EcranFinPartie ecranFinPartie;

    /**
     * Constructeur de la fenêtre principale.
     */
    public FenetrePrincipale() {
        configurerFenetre();

        cardLayout = new CardLayout();
        conteneurPrincipal = new JPanel(cardLayout);

        initialiserEcrans();

        setContentPane(conteneurPrincipal);
        afficherEcran(ECRAN_CONFIGURATION);
    }

    /**
     * Configure les propriétés de la fenêtre.
     */
    private void configurerFenetre() {
        setTitle("Bataille Navale - Projet A31");
        setSize(LARGEUR_FENETRE, HAUTEUR_FENETRE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /**
     * Initialise les écrans de base.
     */
    private void initialiserEcrans() {
        ecranConfiguration = new EcranConfiguration();
        conteneurPrincipal.add(ecranConfiguration, ECRAN_CONFIGURATION);

        ecranFinPartie = new EcranFinPartie();
        conteneurPrincipal. add(ecranFinPartie, ECRAN_FIN);
    }

    /**
     * Initialise l'écran de placement.
     *
     * @param grilleJoueur La grille du joueur
     * @param config La configuration de la partie
     */
    public void initialiserEcranPlacement(Grille grilleJoueur, ConfigurationJeu config) {
        ecranPlacement = new EcranPlacement(grilleJoueur, config);
        conteneurPrincipal. add(ecranPlacement, ECRAN_PLACEMENT);
        rafraichir();
    }

    /**
     * Met à jour la grille de l'écran de placement.
     *
     * @param nouvelleGrille La nouvelle grille
     */
    public void mettreAJourEcranPlacement(Grille nouvelleGrille) {
        if (ecranPlacement != null) {
            ecranPlacement.setGrille(nouvelleGrille);
        }
    }

    /**
     * Initialise l'écran de jeu.
     *
     * @param gJoueur La grille du joueur
     * @param gAdversaire La grille de l'adversaire
     * @param modeIle true si le mode île est actif
     */
    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire, boolean modeIle) {
        ecranJeu = new EcranJeu(gJoueur, gAdversaire, modeIle);
        conteneurPrincipal.add(ecranJeu. getMainPanel(), ECRAN_JEU);
        rafraichir();
    }

    /**
     * Initialise l'écran de jeu (sans mode île).
     *
     * @param gJoueur La grille du joueur
     * @param gAdversaire La grille de l'adversaire
     */
    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire) {
        initialiserEcranJeu(gJoueur, gAdversaire, false);
    }

    /**
     * Affiche un écran spécifique.
     *
     * @param nomEcran L'identifiant de l'écran
     */
    public void afficherEcran(String nomEcran) {
        cardLayout.show(conteneurPrincipal, nomEcran);
    }

    /**
     * Affiche l'écran de fin de partie.
     *
     * @param victoire true si le joueur a gagné
     * @param stats Les statistiques de la partie
     */
    public void afficherFinPartie(boolean victoire, String stats) {
        if (victoire) {
            ecranFinPartie.afficherVictoire(stats);
        } else {
            ecranFinPartie.afficherDefaite(stats);
        }
        afficherEcran(ECRAN_FIN);
    }

    /**
     * Rafraîchit l'affichage de la fenêtre.
     */
    private void rafraichir() {
        revalidate();
        repaint();
    }

    // ==================== GETTERS ====================

    public EcranConfiguration getEcranConfiguration() { return ecranConfiguration; }
    public EcranPlacement getEcranPlacement() { return ecranPlacement; }
    public EcranJeu getEcranJeu() { return ecranJeu; }
    public EcranFinPartie getEcranFinPartie() { return ecranFinPartie; }
}