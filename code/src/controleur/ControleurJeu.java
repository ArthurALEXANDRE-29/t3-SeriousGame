package controleur;

import modele.Coordonnee;
import modele.arme.TypeArme;
import modele.jeu.Partie;
import vue.EcranJeu;
import vue.FenetrePrincipale;

/**
 * Contrôleur pour l'écran de jeu principal.
 * Gère les interactions entre la vue de jeu et la partie.
 *
 * @version 1.0
 */
public class ControleurJeu {

    private final Partie partie;
    private final EcranJeu vue;
    private final FenetrePrincipale fenetre;
    private TypeArme armeSelectionnee;

    /**
     * Constructeur du contrôleur de jeu.
     *
     * @param partie La partie en cours
     * @param vue L'écran de jeu
     * @param fenetre La fenêtre principale
     */
    public ControleurJeu(Partie partie, EcranJeu vue, FenetrePrincipale fenetre) {
        this. partie = partie;
        this.vue = vue;
        this.fenetre = fenetre;
        this.armeSelectionnee = TypeArme.MISSILE;

        initialiserListeners();
    }

    /**
     * Initialise les écouteurs d'événements.
     */
    private void initialiserListeners() {
        configurerBoutonArme(vue.getBtnMissile(), TypeArme.MISSILE, "Arme :  🚀 Missile Standard");
        configurerBoutonArme(vue.getBtnBombe(), TypeArme.BOMBE, "Arme : 💣 Bombe (Zone)");
        configurerBoutonArme(vue.getBtnSonar(), TypeArme.SONAR, "Arme : 📡 Sonar (Détection)");

        // Clic sur la grille adverse
        if (vue.getVueGrilleAdversaire() != null) {
            vue.getVueGrilleAdversaire().setEcouteurClic(this::jouerCoup);
        }
    }

    /**
     * Configure un bouton d'arme.
     *
     * @param bouton Le bouton à configurer
     * @param type Le type d'arme associé
     * @param message Le message à afficher
     */
    private void configurerBoutonArme(javax.swing.JButton bouton, TypeArme type, String message) {
        if (bouton != null) {
            bouton.addActionListener(e -> {
                armeSelectionnee = type;
                vue. selectionnerArmeUI(type);
                vue.setMessage(message);
            });
        }
    }

    /**
     * Joue un coup aux coordonnées spécifiées.
     *
     * @param x Coordonnée X
     * @param y Coordonnée Y
     */
    private void jouerCoup(int x, int y) {
        if (! partie.estEnCours()) {
            afficherFinPartie();
            return;
        }

        // Vérifier si le sonar est utilisable
        if (armeSelectionnee == TypeArme. SONAR && !partie.getJoueurHumain().aSousMarinVivant()) {
            armeSelectionnee = TypeArme. MISSILE;
            vue.selectionnerArmeUI(TypeArme.MISSILE);
            vue.setMessage("Sonar HS -> Retour au Missile");
        }

        partie.jouerCoup(new Coordonnee(x, y), armeSelectionnee);

        if (! partie.estEnCours()) {
            afficherFinPartie();
        }
    }

    /**
     * Affiche l'écran de fin de partie.
     */
    private void afficherFinPartie() {
        if (fenetre == null) return;

        String stats = genererStatistiques();
        boolean victoire = partie.getOrdi().aPerdu();
        fenetre.afficherFinPartie(victoire, stats);
    }

    /**
     * Génère les statistiques de la partie.
     *
     * @return Les statistiques formatées
     */
    private String genererStatistiques() {
        return String.format(
                "Nombre de tours :  %d%nTirs du joueur dans l'eau : %d%nTirs de l'IA dans l'eau : %d",
                partie.getNumeroTour(),
                partie. getTirsJoueurDansEau(),
                partie. getTirsOrdiDansEau()
        );
    }
}