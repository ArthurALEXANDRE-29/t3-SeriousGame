package controleur;

import modele.Coordonnee;
import modele.arme.TypeArme;
import modele.jeu.Partie;
import vue.EcranJeu;
import vue.FenetrePrincipale;

public class ControleurJeu {
    private Partie partie;
    private EcranJeu vue;
    private FenetrePrincipale fenetre;

    // Arme sélectionnée par défaut
    private TypeArme armeSelectionnee = TypeArme.MISSILE;

    public ControleurJeu(Partie partie, EcranJeu vue, FenetrePrincipale fenetre) {
        this.partie = partie;
        this.vue = vue;
        this.fenetre = fenetre;

        initListeners();
    }

    private void initListeners() {
        // --- GESTION DES BOUTONS D'ARMES ---
        // Ajout de l'appel à selectionnerArmeUI pour le visuel

        if (vue.getBtnMissile() != null) {
            vue.getBtnMissile().addActionListener(e -> {
                armeSelectionnee = TypeArme.MISSILE;
                vue.selectionnerArmeUI(TypeArme.MISSILE);
                vue.setMessage("Arme : 🚀 Missile Standard");
            });
        }

        if (vue.getBtnBombe() != null) {
            vue.getBtnBombe().addActionListener(e -> {
                armeSelectionnee = TypeArme.BOMBE;
                vue.selectionnerArmeUI(TypeArme.BOMBE);
                vue.setMessage("Arme : 💣 Bombe (Zone)");
            });
        }

        if (vue.getBtnSonar() != null) {
            vue.getBtnSonar().addActionListener(e -> {
                armeSelectionnee = TypeArme.SONAR;
                vue.selectionnerArmeUI(TypeArme.SONAR);
                vue.setMessage("Arme : 📡 Sonar (Détection)");
            });
        }

        // Clic sur la grille
        if (vue.getVueGrilleAdversaire() != null) {
            vue.getVueGrilleAdversaire().setEcouteurClic((x, y) -> {
                jouerCoup(x, y);
            });
        }
    }

    private void jouerCoup(int x, int y) {
        if (!partie.estEnCours()) {
            afficherFinPartie();
            return;
        }

        // Si on tente d'utiliser le Sonar alors qu'il est désactivé (clic triche ou bug)
        // La partie.jouerCoup gère déjà ça, mais on peut être proactif
        if (armeSelectionnee == TypeArme.SONAR && !partie.getJoueurHumain().aSousMarinVivant()) {
            // Repli automatique sur missile si sonar devient impossible
            armeSelectionnee = TypeArme.MISSILE;
            vue.selectionnerArmeUI(TypeArme.MISSILE);
            vue.setMessage("Sonar HS -> Retour au Missile");
        }

        partie.jouerCoup(new Coordonnee(x, y), armeSelectionnee);

        if (!partie.estEnCours()) {
            afficherFinPartie();
        }
    }

    private void afficherFinPartie() {
        if (fenetre == null) return;
        String stats = genererStatistiques();
        boolean victoire = partie.getOrdi().aPerdu();
        fenetre.afficherFinPartie(victoire, stats);
    }

    private String genererStatistiques() {
        StringBuilder sb = new StringBuilder();
        sb.append("Nombre de tours : ").append(partie.getNumeroTour()).append("\n");
        sb.append("Tirs du joueur dans l'eau : ").append(partie.getTirsJoueurDansEau()).append("\n");
        sb.append("Tirs de l'IA dans l'eau : ").append(partie.getTirsOrdiDansEau());
        return sb.toString();
    }
}