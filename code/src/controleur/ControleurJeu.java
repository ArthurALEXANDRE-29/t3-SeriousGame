package controleur;

import modele. Coordonnee;
import modele. arme.TypeArme;
import modele. jeu.Partie;
import vue.EcranJeu;
import vue.FenetrePrincipale;

public class ControleurJeu {
    private Partie partie;
    private EcranJeu vue;
    private FenetrePrincipale fenetre;

    // Arme sélectionnée par défaut
    private TypeArme armeSelectionnee = TypeArme. MISSILE;

    public ControleurJeu(Partie partie, EcranJeu vue, FenetrePrincipale fenetre) {
        this.partie = partie;
        this.vue = vue;
        this.fenetre = fenetre;

        initListeners();
    }

    // Ancien constructeur pour compatibilité
    public ControleurJeu(Partie partie, EcranJeu vue) {
        this(partie, vue, null);
    }

    private void initListeners() {
        // 1. Écoute des Boutons d'Armes
        if (vue. getBtnMissile() != null) {
            vue.getBtnMissile().addActionListener(e -> {
                armeSelectionnee = TypeArme.MISSILE;
                vue.setMessage("Arme :  Missile Standard");
            });
        }

        if (vue.getBtnBombe() != null) {
            vue.getBtnBombe().addActionListener(e -> {
                armeSelectionnee = TypeArme.BOMBE;
                vue.setMessage("Arme : Bombe (Zone)");
            });
        }

        if (vue.getBtnSonar() != null) {
            vue.getBtnSonar().addActionListener(e -> {
                armeSelectionnee = TypeArme.SONAR;
                vue.setMessage("Arme : Sonar (Détection)");
            });
        }

        // 2. Écoute du Clic sur la Grille Adverse
        if (vue.getVueGrilleAdversaire() != null) {
            vue.getVueGrilleAdversaire().setEcouteurClic((x, y) -> {
                jouerCoup(x, y);
            });
        }
    }

    private void jouerCoup(int x, int y) {
        if (! partie.estEnCours()) {
            afficherFinPartie();
            return;
        }

        // Action vers le Modèle
        partie.jouerCoup(new Coordonnee(x, y), armeSelectionnee);

        // Mise à jour immédiate du message
        vue.setMessage(partie.getMessageInfo());

        // Vérifier si la partie est terminée
        if (! partie.estEnCours()) {
            afficherFinPartie();
        }
    }

    /**
     * Affiche l'écran de fin de partie
     */
    private void afficherFinPartie() {
        if (fenetre == null) return;

        // Générer les statistiques
        String stats = genererStatistiques();

        // Déterminer si le joueur a gagné
        boolean victoire = partie.getOrdi().aPerdu();

        // Afficher l'écran de fin
        fenetre.afficherFinPartie(victoire, stats);
    }

    /**
     * Génère les statistiques de fin de partie
     */
    private String genererStatistiques() {
        StringBuilder sb = new StringBuilder();
        sb.append("Nombre de tours : ").append(partie.getNumeroTour()).append("\n");
        sb.append("Tirs du joueur dans l'eau : ").append(partie.getTirsJoueurDansEau()).append("\n");
        sb.append("Tirs de l'IA dans l'eau : ").append(partie.getTirsOrdiDansEau());
        return sb.toString();
    }
}