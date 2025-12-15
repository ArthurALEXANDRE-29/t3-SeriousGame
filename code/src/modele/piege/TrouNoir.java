
package modele.piege;

import modele.Coordonnee;

/**
 * Piège Trou Noir (C3) : redirige l'attaque sur la grille de l'attaquant.
 */
public class TrouNoir extends Piege {

    public TrouNoir(Coordonnee coordonnee) {
        super(coordonnee);
    }

    @Override
    public String getType() {
        return "Trou Noir";
    }

    @Override
    public String getNom() {
        return "Trou Noir";
    }

    @Override
    public boolean declencher() {
        return true; // Signal que le tir doit être redirigé
    }
}