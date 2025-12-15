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

            // 2. Branchement du bouton de configuration (si tu as l'écran de config)
            if (fenetre.getEcranConfiguration() != null) {
                fenetre.getEcranConfiguration().getBtnValider().addActionListener(e -> lancerPartie());
            } else {
                // Sinon lancement direct (mode debug)
                lancerPartie();
            }

            fenetre.setVisible(true);
        });
    }

    private static void lancerPartie() {
        // Récupération de la taille (défaut 10 si pas de config)
        int taille = 10;
        if (fenetre.getEcranConfiguration() != null) {
            taille = fenetre.getEcranConfiguration().getTailleGrille();
        }

        // Création du Modèle
        partie = new Partie(taille);
        partie.demarrerPartie();

        // Création de la Vue Jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie.getOrdi().getGrille()
        );

        // LIAISON OBSERVATEUR (Le point important !)
        if (fenetre.getEcranJeu() != null) {
            partie.abonner(fenetre.getEcranJeu()); // On abonne l'écran à la partie

            // Création du Contrôleur
            new ControleurJeu(partie, fenetre.getEcranJeu(), fenetre);
        }

        // NOUVEAU : Configuration des boutons de fin de partie
        configurerBoutonsFinPartie();

        fenetre.afficherEcran(FenetrePrincipale.ECRAN_JEU);
    }

    // NOUVELLE MÉTHODE :  Configure les boutons de l'écran de fin
    private static void configurerBoutonsFinPartie() {
        EcranFinPartie ecranFin = fenetre.getEcranFinPartie();

        if (ecranFin != null) {
            // Bouton Rejouer :  relance une nouvelle partie
            ecranFin.getBtnRejouer().addActionListener(e -> {
                rejouerPartie();
            });

            // Bouton Quitter : ferme l'application
            ecranFin.getBtnQuitter().addActionListener(e -> {
                System.exit(0);
            });
        }
    }

    // NOUVELLE MÉTHODE :  Relance une nouvelle partie
    private static void rejouerPartie() {
        // Retourner à l'écran de configuration ou relancer directement
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_CONFIGURATION);
    }
}