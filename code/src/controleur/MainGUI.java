package controleur;

import modele.jeu.ConfigurationJeu;
import modele.jeu.Partie;
import modele.navire.TypeNavire;
import vue.EcranConfiguration;
import vue.FenetrePrincipale;
import vue.EcranFinPartie;
import javax.swing.*;

public class MainGUI {

    private static FenetrePrincipale fenetre;
    private static Partie partie;
    private static ControleurJeu controleurJeu;
    private static ControleurPlacement controleurPlacement;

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
        // 1. Récupération des paramètres de l'IHM
        EcranConfiguration ecranConfig = fenetre.getEcranConfiguration();
        int taille = 10;
        boolean modeIle = false;

        ConfigurationJeu config;

        if (ecranConfig != null) {
            taille = ecranConfig.getTailleGrille();
            modeIle = ecranConfig.isModeIle();

            config = new ConfigurationJeu(taille, modeIle);

            // Remplissage D2 (Nombres de navires)
            config.setNbNavire(TypeNavire.PORTE_AVION, ecranConfig.getNbPorteAvion());
            config.setNbNavire(TypeNavire.CROISEUR, ecranConfig.getNbCroiseur());
            config.setNbNavire(TypeNavire.CONTRE_TORPILLEUR, ecranConfig.getNbContreTorpilleur());
            config.setNbNavire(TypeNavire.SOUS_MARIN, ecranConfig.getNbSousMarin());
            config.setNbNavire(TypeNavire.TORPILLEUR, ecranConfig.getNbTorpilleur());
        } else {
            config = new ConfigurationJeu(10, false); // Défaut
        }

        // 2. Création de la Partie
        partie = new Partie(config);
        partie.getJoueurHumain().getGrille().reinitialiser();
        partie.getJoueurHumain().viderNavires();

        // 3. Initialisation Vue Placement
        fenetre.initialiserEcranPlacement(partie.getJoueurHumain().getGrille(), config);

        // 4. Création du Contrôleur (CORRECTION ICI : Ajout de config)
        controleurPlacement = new ControleurPlacement(
                partie.getJoueurHumain(),
                fenetre.getEcranPlacement(),
                fenetre,
                config // <--- L'argument manquant était ici
        );

        controleurPlacement.setOnPlacementValide(() -> lancerPartie());
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_PLACEMENT);
    }

    private static void lancerPartie() {
        if (partie == null) {
            partie = new Partie(new ConfigurationJeu(10, false));
        }

        partie.demarrerPartie();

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