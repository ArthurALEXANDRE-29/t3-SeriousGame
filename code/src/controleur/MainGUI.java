package controleur;

import modele.jeu.Partie;
import vue.FenetrePrincipale;
import vue.EcranFinPartie;
import javax.swing.*;

public class MainGUI {

    private static FenetrePrincipale fenetre;
    private static Partie partie;
    private static ControleurJeu controleurJeu;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // 1. Création de la fenêtre
            fenetre = new FenetrePrincipale();

            // 2. Branchement du bouton de configuration
            if (fenetre.getEcranConfiguration() != null) {
                // CORRECTION : On va vers l'écran de placement au lieu de lancer direct
                fenetre.getEcranConfiguration().getBtnValider().addActionListener(e -> allerVersPlacement());
            } else {
                // Mode debug (si pas d'écran config)
                lancerPartie();
            }

            fenetre.setVisible(true);
        });
    }

    /**
     * NOUVELLE MÉTHODE : Gère la transition Configuration -> Placement
     */
    private static void allerVersPlacement() {
        // 1. Récupération de la configuration
        int taille = 10;
        if (fenetre.getEcranConfiguration() != null) {
            taille = fenetre.getEcranConfiguration().getTailleGrille();
        }

        // 2. Création de la Partie (le Modèle)
        if (partie == null) {
            partie = new Partie(taille);
        }

        // 3. Premier placement aléatoire pour que le joueur voie ses bateaux
        // Note : Il faudra adapter Partie.demarrerPartie() pour ne pas les replacer une 2ème fois.
        partie.getJoueurHumain().getGrille().reinitialiser();
        partie.getJoueurHumain().placerFlotteAleatoire();
        // On place aussi les pièges si besoin, ou on attend le début de partie
        partie.getJoueurHumain().placerPiegesAleatoire();

        // 4. Initialisation de l'écran de placement dans la Vue
        fenetre.initialiserEcranPlacement(partie.getJoueurHumain().getGrille());

        // 5. Branchement des boutons de l'écran de placement
        if (fenetre.getEcranPlacement() != null) {

            // Bouton "Nouveau Placement Aléatoire"
            fenetre.getEcranPlacement().getBtnPlacementAleatoire().addActionListener(e -> {
                partie.getJoueurHumain().getGrille().reinitialiser();
                partie.getJoueurHumain().placerFlotteAleatoire();
                partie.getJoueurHumain().placerPiegesAleatoire();

                // Mise à jour visuelle
                fenetre.mettreAJourEcranPlacement(partie.getJoueurHumain().getGrille());
            });

            // Bouton "Valider et Commencer" -> Lancement du jeu
            fenetre.getEcranPlacement().getBtnValider().addActionListener(e -> lancerPartie());
        }

        // 6. Affichage de l'écran
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_PLACEMENT);
    }

    private static void lancerPartie() {
        // Sécurité : si on arrive ici sans passer par allerVersPlacement (ex: debug)
        if (partie == null) {
            partie = new Partie(10);
            partie.getJoueurHumain().placerFlotteAleatoire();
        }

        // 1. Création de la Vue Jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie.getOrdi().getGrille()
        );

        // 2. Abonnement (Observer)
        if (fenetre.getEcranJeu() != null) {
            partie.abonner(fenetre.getEcranJeu());
            controleurJeu = new ControleurJeu(partie, fenetre.getEcranJeu(), fenetre);
        }

        // 3. Gestion de la fin de partie (Rejouer / Quitter)
        configurerBoutonsFinPartie();

        // 4. Affichage de l'écran de jeu
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_JEU);

        // 5. Démarrage de la partie
        // IMPORTANT : Vérifiez que partie.demarrerPartie() ne re-mélange pas tout !
        partie.demarrerPartie();
    }

    private static void configurerBoutonsFinPartie() {
        EcranFinPartie ecranFin = fenetre.getEcranFinPartie();
        if (ecranFin != null) {
            // Pour éviter d'ajouter plusieurs fois les listeners si on rejoue
            for (var l : ecranFin.getBtnRejouer().getActionListeners()) ecranFin.getBtnRejouer().removeActionListener(l);
            for (var l : ecranFin.getBtnQuitter().getActionListeners()) ecranFin.getBtnQuitter().removeActionListener(l);

            ecranFin.getBtnRejouer().addActionListener(e -> rejouerPartie());
            ecranFin.getBtnQuitter().addActionListener(e -> System.exit(0));
        }
    }

    private static void rejouerPartie() {
        partie = null; // On reset le modèle
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_CONFIGURATION);
    }
}