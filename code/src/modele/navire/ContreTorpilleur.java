package modele.navire;

/**
 * Navire de type Contre-torpilleur.
 * Navire de taille moyenne occupant 3 cases.
 *
 * @version 1.0
 */
public class ContreTorpilleur extends Navire {

    /**
     * Constructeur du contre-torpilleur.
     */
    public ContreTorpilleur() {
        super(TypeNavire.CONTRE_TORPILLEUR);
    }
}