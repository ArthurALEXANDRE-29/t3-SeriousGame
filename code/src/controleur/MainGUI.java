package controleur;

import modele.jeu.Partie;
import modele.joueur.Joueur;
import vue.FenetrePrincipale;
import vue.EcranConfiguration;
import vue.EcranPlacement;

import javax.swing.*;

public class MainGUI {

    private static FenetrePrincipale fenetre;
    private static Partie partie;
    private static ControleurJeu controleurJeu;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Créer la fenêtre principale
            fenetre = new FenetrePrincipale();

            // 2. Configurer le bouton de l'écran de configuration
            EcranConfiguration ecranConfig = fenetre.getEcranConfiguration();
            ecranConfig.getBtnValider().addActionListener(e -> allerEcranPlacement(ecranConfig));

            // 3. Configurer les boutons de l'écran de fin
            fenetre.getEcranFinPartie().getBtnRejouer().addActionListener(e -> rejouer());
            fenetre.getEcranFinPartie().getBtnQuitter().addActionListener(e -> System.exit(0));

            // 4. Afficher la fenêtre
            fenetre. setVisible(true);
        });
    }

    /**
     * NOUVEAU : Passe à l'écran de placement après la configuration
     */
    private static void allerEcranPlacement(EcranConfiguration config) {
        // Récupérer les paramètres
        int tailleGrille = config. getTailleGrille();

        // Créer la partie (mais ne pas encore initialiser l'ordi)
        partie = new Partie(tailleGrille);

        // Placer les bateaux du joueur aléatoirement pour commencer
        partie.getJoueurHumain().placerFlotteAleatoire();
        partie.getJoueurHumain().placerPiegesAleatoire();

        // Initialiser l'écran de placement
        fenetre.initialiserEcranPlacement(partie.getJoueurHumain().getGrille());

        // Configurer les boutons de l'écran de placement
        EcranPlacement ecranPlacement = fenetre.getEcranPlacement();

        // Bouton placement aléatoire
        ecranPlacement.getBtnPlacementAleatoire().addActionListener(e -> {
            // Recréer le joueur avec un nouveau placement
            partie.getJoueurHumain().getGrille().reinitialiser();
            partie.getJoueurHumain().placerFlotteAleatoire();
            partie.getJoueurHumain().placerPiegesAleatoire();

            // Mettre à jour l'affichage
            fenetre.mettreAJourEcranPlacement(partie.getJoueurHumain().getGrille());
        });

        // Bouton valider → lancer la partie
        ecranPlacement. getBtnValider().addActionListener(e -> lancerPartie());

        // Afficher l'écran de placement
        fenetre.afficherEcran(FenetrePrincipale. ECRAN_PLACEMENT);
    }

    /**
     * Lance la partie après validation du placement
     */
    private static void lancerPartie() {
        // Initialiser l'ordinateur
        partie.getOrdi().placerFlotteAleatoire();
        partie.getOrdi().placerPiegesAleatoire();

        // Démarrer la partie
        partie.demarrerPartie();

        // Initialiser l'écran de jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie.getOrdi().getGrille()
        );

        // Lier l'Observer
        if (fenetre.getEcranJeu() != null) {
            partie.ajouterObservateur(fenetre.getEcranJeu());

            // Créer le contrôleur
            controleurJeu = new ControleurJeu(partie, fenetre. getEcranJeu(), fenetre);
        }

        // Afficher l'écran de jeu
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_JEU);
    }

    /**
     * Recommence une nouvelle partie
     */
    private static void rejouer() {
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_CONFIGURATION);
    }
}