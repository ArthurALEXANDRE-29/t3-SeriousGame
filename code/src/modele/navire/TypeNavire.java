package modele.navire;

/**
 * Énumération des types de navires disponibles dans le jeu.
 * Chaque type définit la taille du navire (nombre de cases occupées).
 *
 * <p>Selon les règles officielles :
 * <ul>
 *   <li>Porte-avion : 5 cases</li>
 *   <li>Croiseur : 4 cases</li>
 *   <li>Contre-torpilleur : 3 cases</li>
 *   <li>Sous-marin : 3 cases</li>
 *   <li>Torpilleur : 2 cases</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public enum TypeNavire {

    /** Porte-avion :  le plus grand navire (5 cases) */
    PORTE_AVION(5),

    /** Croiseur : grand navire (4 cases) */
    CROISEUR(4),

    /** Contre-torpilleur : navire moyen (3 cases) */
    CONTRE_TORPILLEUR(3),

    /** Sous-marin :  navire moyen, nécessaire pour utiliser le sonar (3 cases) */
    SOUS_MARIN(3),

    /** Torpilleur : le plus petit navire (2 cases) */
    TORPILLEUR(2);

    /** Taille du navire en nombre de cases */
    private final int taille;

    /**
     * Constructeur de l'énumération.
     *
     * @param taille Le nombre de cases occupées par ce type de navire
     */
    TypeNavire(int taille) {
        this.taille = taille;
    }

    /**
     * Retourne la taille du navire.
     *
     * @return Le nombre de cases occupées
     */
    public int getTaille() {
        return taille;
    }
}