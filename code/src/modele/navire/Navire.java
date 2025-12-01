package modele.navire;

import modele.Coordonnee;
import modele.jeu.ElementGrille;

public abstract class Navire extends ElementGrille {
    private final TypeNavire type;
    private int pointsDeVie;
    private boolean orientationVerticale;

    public Navire(TypeNavire type) {
        // Au début, un navire n'est pas placé, donc coordonnee est null
        super(null);
        this.type = type;
        this.pointsDeVie = type.getTaille();
    }

    public void setPosition(Coordonnee c, boolean vertical) {
        this.coordonnee = c;
        this.orientationVerticale = vertical;
    }

    public void toucher() {
        if (pointsDeVie > 0) {
            pointsDeVie--;
        }
    }

    public boolean estCoule() {
        return pointsDeVie <= 0;
    }

    public int getTaille() {
        return type.getTaille();
    }

    public boolean isVertical() {
        return orientationVerticale;
    }

    @Override
    public String getType() {
        return type.name();
    }
}