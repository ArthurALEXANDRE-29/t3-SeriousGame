package controleur;

import modele.jeu.Partie;
import vue.FenetrePrincipale;
import vue.EcranFinPartie;
import javax.swing.*;

public class MainGUI {

    private static FenetrePrincipale fenetre;
    private static Partie partie;
    private static ControleurJeu controleurJeu;
    private static ControleurPlacement controleurPlacement; // Référence gardée

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            fenetre = new FenetrePrincipale();

            if (fenetre.getEcranConfiguration() != null) {
                fenetre.getEcranConfiguration().getBtnValider().addActionListener(e -> allerVersPlacement());
            } else {
                lancerPartie();
            }

            fenetre.setVisible(true);
        });
    }

    private static void allerVersPlacement() {
        // 1. Création Modèle
        int taille = (fenetre.getEcranConfiguration() != null)
                ? fenetre.getEcranConfiguration().getTailleGrille()
                : 10;

        if (partie == null) {
            partie = new Partie(taille);
        }

        // On s'assure que la grille est vide au départ
        partie.getJoueurHumain().getGrille().reinitialiser();
        partie.getJoueurHumain().viderNavires();

        // 2. Initialisation Vue Placement
        fenetre.initialiserEcranPlacement(partie.getJoueurHumain().getGrille());

        // 3. >>> CONNEXION DU CONTROLEUR <<< (C'était le point manquant)
        controleurPlacement = new ControleurPlacement(
                partie.getJoueurHumain(),
                fenetre.getEcranPlacement(),
                fenetre
        );

        // Définir ce qui se passe quand on clique sur VALIDER dans l'écran de placement
        controleurPlacement.setOnPlacementValide(() -> lancerPartie());

        // 4. Affichage
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_PLACEMENT);
    }

    private static void lancerPartie() {
        if (partie == null) partie = new Partie(10); // Fallback debug

        // Si le joueur n'a pas placé ses bateaux (ex: debug), on génère auto
        if (partie.getJoueurHumain().getNavires().isEmpty()) {
            partie.getJoueurHumain().placerFlotteAleatoire();
        }

        // Placement IA toujours auto
        partie.getOrdi().placerFlotteAleatoire();
        partie.getOrdi().placerPiegesAleatoire();

        // Init Vue Jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie.getOrdi().getGrille()
        );

        if (fenetre.getEcranJeu() != null) {
            partie.abonner(fenetre.getEcranJeu());
            controleurJeu = new ControleurJeu(partie, fenetre.getEcranJeu(), fenetre);
        }

        configurerBoutonsFinPartie();
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_JEU);

        // Démarrage (sans replacer les bateaux du joueur humain)
        partie.demarrerPartieSansPlacement();
    }

    private static void configurerBoutonsFinPartie() {
        EcranFinPartie ecranFin = fenetre.getEcranFinPartie();
        if (ecranFin != null) {
            for (var l : ecranFin.getBtnRejouer().getActionListeners()) ecranFin.getBtnRejouer().removeActionListener(l);
            for (var l : ecranFin.getBtnQuitter().getActionListeners()) ecranFin.getBtnQuitter().removeActionListener(l);

            ecranFin.getBtnRejouer().addActionListener(e -> rejouerPartie());
            ecranFin.getBtnQuitter().addActionListener(e -> System.exit(0));
        }
    }

    private static void rejouerPartie() {
        partie = null;
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_CONFIGURATION);
    }
}