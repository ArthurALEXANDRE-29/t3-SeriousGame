package modele. navire;

/**
 * Navire de type Porte-avion.
 * Le plus grand navire du jeu, occupant 5 cases.
 *
 * @version 1.0
 */
public class PorteAvion extends Navire {

    /**
     * Constructeur du porte-avion.
     */
    public PorteAvion() {
        super(TypeNavire. PORTE_AVION);
    }
}