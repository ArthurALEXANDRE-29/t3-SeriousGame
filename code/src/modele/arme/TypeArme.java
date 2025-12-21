package modele.arme;

/**
 * Énumération des types d'armes disponibles dans le jeu.
 *
 * <p>Types d'armes :
 * <ul>
 *   <li>{@link #MISSILE} : tir standard sur une seule case</li>
 *   <li>{@link #BOMBE} : arme de zone touchant 5 cases en croix (règle C1)</li>
 *   <li>{@link #SONAR} : détection sans dégâts sur 9 cases (règle C2)</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public enum TypeArme {

    /** Missile standard :  touche une seule case */
    MISSILE,

    /** Bombe :  touche 5 cases en croix (+) */
    BOMBE,

    /** Sonar : détecte les navires dans un carré 3x3 sans les endommager */
    SONAR
}