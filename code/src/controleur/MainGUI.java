package controleur;

import modele.jeu.ConfigurationJeu;
import modele.jeu.Partie;
import modele.navire.TypeNavire;
import vue.EcranConfiguration;
import vue. EcranFinPartie;
import vue.FenetrePrincipale;

import javax.swing.*;

/**
 * Point d'entrée de l'application graphique.
 * Gère la navigation entre les écrans et le cycle de vie de la partie.
 *
 * @version 1.0
 */
public class MainGUI {

    private static FenetrePrincipale fenetre;
    private static Partie partie;
    private static ControleurJeu controleurJeu;
    private static ControleurPlacement controleurPlacement;

    /**
     * Point d'entrée principal.
     *
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        SwingUtilities. invokeLater(() -> {
            fenetre = new FenetrePrincipale();

            EcranConfiguration ecranConfig = fenetre.getEcranConfiguration();
            if (ecranConfig != null) {
                ecranConfig.getBtnValider().addActionListener(e -> allerVersPlacement());
            } else {
                lancerPartie();
            }

            fenetre.setVisible(true);
        });
    }

    /**
     * Passe à l'écran de placement.
     */
    private static void allerVersPlacement() {
        ConfigurationJeu config = creerConfiguration();

        partie = new Partie(config);
        partie.getJoueurHumain().getGrille().reinitialiser();
        partie.getJoueurHumain().viderNavires();

        // Activer le mode île si nécessaire
        if (config.isModeIle()) {
            partie. getJoueurHumain().getGrille().activerModeIle();
        }

        fenetre.initialiserEcranPlacement(partie.getJoueurHumain().getGrille(), config);

        controleurPlacement = new ControleurPlacement(
                partie.getJoueurHumain(),
                fenetre. getEcranPlacement(),
                fenetre,
                config
        );

        controleurPlacement.setOnPlacementValide(MainGUI::lancerPartie);
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_PLACEMENT);
    }

    /**
     * Crée la configuration à partir de l'écran de configuration.
     *
     * @return La configuration créée
     */
    private static ConfigurationJeu creerConfiguration() {
        EcranConfiguration ecranConfig = fenetre. getEcranConfiguration();

        if (ecranConfig == null) {
            return new ConfigurationJeu(10, false);
        }

        int taille = ecranConfig.getTailleGrille();
        boolean modeIle = ecranConfig.isModeIle();

        ConfigurationJeu config = new ConfigurationJeu(taille, modeIle);
        config.setNbNavire(TypeNavire. PORTE_AVION, ecranConfig.getNbPorteAvion());
        config.setNbNavire(TypeNavire.CROISEUR, ecranConfig.getNbCroiseur());
        config.setNbNavire(TypeNavire.CONTRE_TORPILLEUR, ecranConfig. getNbContreTorpilleur());
        config.setNbNavire(TypeNavire. SOUS_MARIN, ecranConfig.getNbSousMarin());
        config.setNbNavire(TypeNavire.TORPILLEUR, ecranConfig.getNbTorpilleur());

        return config;
    }

    /**
     * Lance la partie.
     */
    private static void lancerPartie() {
        if (partie == null) {
            partie = new Partie(new ConfigurationJeu(10, false));
        }

        // Démarrer la logique de jeu
        partie. demarrerPartie();

        // Initialiser l'interface de jeu
        fenetre.initialiserEcranJeu(
                partie.getJoueurHumain().getGrille(),
                partie. getOrdi().getGrille(),
                partie.getConfig().isModeIle()
        );

        // Connecter le contrôleur et l'observateur
        if (fenetre.getEcranJeu() != null) {
            partie.abonner(fenetre.getEcranJeu());
            controleurJeu = new ControleurJeu(partie, fenetre.getEcranJeu(), fenetre);
            partie.forcerMiseAJourVues();
        }

        configurerBoutonsFinPartie();
        fenetre.afficherEcran(FenetrePrincipale.ECRAN_JEU);
    }

    /**
     * Configure les boutons de l'écran de fin de partie.
     */
    private static void configurerBoutonsFinPartie() {
        EcranFinPartie ecranFin = fenetre. getEcranFinPartie();
        if (ecranFin == null) return;

        // Supprimer les anciens listeners
        supprimerListeners(ecranFin. getBtnRejouer());
        supprimerListeners(ecranFin. getBtnQuitter());

        // Ajouter les nouveaux listeners
        ecranFin.getBtnRejouer().addActionListener(e -> rejouerPartie());
        ecranFin.getBtnQuitter().addActionListener(e -> System.exit(0));
    }

    /**
     * Supprime tous les ActionListeners d'un bouton.
     *
     * @param bouton Le bouton à nettoyer
     */
    private static void supprimerListeners(JButton bouton) {
        for (var listener : bouton. getActionListeners()) {
            bouton.removeActionListener(listener);
        }
    }

    /**
     * Recommence une nouvelle partie.
     */
    private static void rejouerPartie() {
        partie = null;
        controleurJeu = null;
        controleurPlacement = null;
        fenetre. afficherEcran(FenetrePrincipale. ECRAN_CONFIGURATION);
    }
}