package modele.piege;

import modele.Coordonnee;
import modele.jeu. ElementGrille;

/**
 * Classe abstraite pour tous les pièges du jeu.
 * Hérite de ElementGrille pour pouvoir être placé sur la grille.
 */
public abstract class Piege extends ElementGrille {

    public Piege(Coordonnee coordonnee) {
        super(coordonnee);
    }

    /**
     * Déclenche l'effet du piège.
     * @return true si un effet spécial doit être appliqué
     */
    public abstract boolean declencher();
}