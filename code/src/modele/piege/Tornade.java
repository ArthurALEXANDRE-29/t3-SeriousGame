package modele.piege;

import modele.Coordonnee;

/**
 * Piège Tornade (C4) : modifie les coordonnées des 3 prochains tirs.
 */
public class Tornade extends Piege {

    private static final int TOURS_EFFET = 3;

    public Tornade(Coordonnee coordonnee) {
        super(coordonnee);
    }

    @Override
    public String getType() {
        return "Tornade";
    }

    @Override
    public boolean declencher() {
        return true;
    }

    @Override
    public String getNom() {
        return "Tornade";
    }
    /**
     * Modifie les coordonnées selon l'effet tornade.
     */
    public Coordonnee modifierCoordonnees(Coordonnee originale, int tailleGrille) {
        int newX = (originale.getX() + 5) % tailleGrille;
        int newY = (originale.getY() + 5) % tailleGrille;
        return new Coordonnee(newX, newY);
    }

    public int getToursEffet() {
        return TOURS_EFFET;
    }
}