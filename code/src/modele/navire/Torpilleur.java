package modele.navire;

/**
 * Navire de type Torpilleur.
 * Le plus petit navire du jeu, occupant 2 cases.
 *
 * @version 1.0
 */
public class Torpilleur extends Navire {

    /**
     * Constructeur du torpilleur.
     */
    public Torpilleur() {
        super(TypeNavire.TORPILLEUR);
    }
}