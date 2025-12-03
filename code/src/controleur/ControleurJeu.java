package controleur;

import modele.Coordonnee;
import modele.arme.TypeArme;
import modele.jeu.Partie;
import vue.EcranJeu;

public class ControleurJeu {
    private Partie partie;
    private EcranJeu vue;

    // Arme sélectionnée par défaut
    private TypeArme armeSelectionnee = TypeArme.MISSILE;

    public ControleurJeu(Partie partie, EcranJeu vue) {
        this.partie = partie;
        this.vue = vue;

        initListeners();
    }

    private void initListeners() {
        // 1. Écoute des Boutons d'Armes
        if (vue.getBtnMissile() != null) {
            vue.getBtnMissile().addActionListener(e -> {
                armeSelectionnee = TypeArme.MISSILE;
                vue.setMessage("Arme : Missile Standard");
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
        if (!partie.estEnCours()) {
            vue.setMessage("Partie terminée !");
            return;
        }

        // Action vers le Modèle
        partie.jouerCoup(new Coordonnee(x, y), armeSelectionnee);

        // Mise à jour immédiate du message (le reste se met à jour via l'Observer)
        vue.setMessage(partie.getMessageInfo());
    }
}