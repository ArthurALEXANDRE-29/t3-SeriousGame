package modele.piege;

import modele.Coordonnee;

/**
 * Piège Trou Noir selon la règle C3.
 *
 * <p>Lorsqu'un joueur touche un trou noir, l'attaque a en réalité lieu
 * sur sa propre grille, aux mêmes coordonnées. </p>
 *
 * <p>Caractéristiques :
 * <ul>
 *   <li>Le sonar considère le trou noir comme un bateau</li>
 *   <li>La bombe peut passer par le trou noir et avoir son effet sur sa propre grille</li>
 *   <li>Chaque joueur possède un trou noir à placer en début de partie</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public class TrouNoir extends Piege {

    /**
     * Constructeur du piège Trou Noir.
     *
     * @param coordonnee La position du trou noir sur la grille
     */
    public TrouNoir(Coordonnee coordonnee) {
        super(coordonnee);
    }

    /**
     * {@inheritDoc}
     *
     * @return "Trou Noir"
     */
    @Override
    public String getType() {
        return "Trou Noir";
    }

    /**
     * {@inheritDoc}
     *
     * @return "Trou Noir"
     */
    @Override
    public String getNom() {
        return "Trou Noir";
    }

    /**
     * Déclenche l'effet du trou noir.
     * Le tir sera redirigé vers la grille de l'attaquant.
     *
     * @return true pour signaler que le tir doit être redirigé
     */
    @Override
    public boolean declencher() {
        return true;
    }
}