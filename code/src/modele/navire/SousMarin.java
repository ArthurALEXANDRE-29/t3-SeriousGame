package modele.navire;

/**
 * Navire de type Sous-marin.
 * Navire de taille moyenne occupant 3 cases.
 *
 * <p>Le sous-marin a un rôle spécial :  il est nécessaire pour utiliser le sonar.
 * Si tous les sous-marins sont coulés, le sonar devient inutilisable.</p>
 *
 * @version 1.0
 */
public class SousMarin extends Navire {

    /**
     * Constructeur du sous-marin.
     */
    public SousMarin() {
        super(TypeNavire.SOUS_MARIN);
    }
}