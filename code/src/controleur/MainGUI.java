package controleur;

import modele. jeu.Partie;
import vue.FenetrePrincipale;
import vue.EcranConfiguration;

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
            ecranConfig.getBtnValider().addActionListener(e -> lancerPartie(ecranConfig));

            // 3. Configurer les boutons de l'écran de fin
            fenetre.getEcranFinPartie().getBtnRejouer().addActionListener(e -> rejouer());
            fenetre.getEcranFinPartie().getBtnQuitter().addActionListener(e -> System.exit(0));

            // 4. Afficher la fenêtre
            fenetre.setVisible(true);
        });
    }

    /**
     * Lance une nouvelle partie avec les paramètres de configuration
     */
    private static void lancerPartie(EcranConfiguration config) {
        // Récupérer les paramètres
        int tailleGrille = config.getTailleGrille();
        boolean modeIle = config.isModeIle();

        // TODO : Utiliser le nombre de bateaux personnalisé (D2 Niveau 2)
        // int nbPorteAvion = config.getNbPorteAvion();
        // ...

        // Créer la partie
        partie = new Partie(tailleGrille);
        partie.initialiserPartie();

        // Initialiser l'écran de jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie. getOrdi().getGrille()
        );

        // Lier l'Observer
        if (fenetre.getEcranJeu() != null) {
            partie.ajouterObservateur(fenetre.getEcranJeu());

            // Créer le contrôleur
            controleurJeu = new ControleurJeu(partie, fenetre.getEcranJeu(), fenetre);
        }

        // Afficher l'écran de jeu
        fenetre.afficherEcran(FenetrePrincipale. ECRAN_JEU);
    }

    /**
     * Recommence une nouvelle partie
     */
    private static void rejouer() {
        // Retourner à l'écran de configuration
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_CONFIGURATION);
    }
}