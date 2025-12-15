package modele.piege;

import modele.jeu.ElementGrille;
import modele.Coordonnee;

public abstract class Piege extends ElementGrille {

    public Piege(Coordonnee coordonnee) {
        super(coordonnee);
    }

    public abstract boolean declencher();

    // Chaque piège a un nom (pour l'affichage)
    public abstract String getNom();

    @Override
    public String getType() {
        return "PIEGE";
    }
}