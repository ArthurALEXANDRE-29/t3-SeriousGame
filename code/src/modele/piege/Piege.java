package modele.piege;

import modele.jeu.ElementGrille;
import modele. Coordonnee;

/**
 * Classe abstraite représentant un piège dans le jeu.
 * Les pièges sont des éléments placés sur la grille qui déclenchent
 * des effets spéciaux lorsqu'ils sont touchés par un tir adverse.
 *
 * <p>Hérite de {@link ElementGrille} pour pouvoir être placé sur une case. </p>
 *
 * @version 1.0
 * @see TrouNoir
 * @see Tornade
 */
public abstract class Piege extends ElementGrille {

    /**
     * Constructeur d'un piège.
     *
     * @param coordonnee La position du piège sur la grille
     */
    public Piege(Coordonnee coordonnee) {
        super(coordonnee);
    }

    /**
     * Déclenche l'effet du piège.
     * Cette méthode est appelée lorsqu'un tir touche la case du piège.
     *
     * @return true si le piège a été activé avec succès
     */
    public abstract boolean declencher();

    /**
     * Retourne le nom d'affichage du piège.
     * Utilisé pour l'interface graphique et les messages.
     *
     * @return Le nom du piège
     */
    public abstract String getNom();

    /**
     * {@inheritDoc}
     *
     * @return "PIEGE" pour tous les types de pièges
     */
    @Override
    public String getType() {
        return "PIEGE";
    }
}