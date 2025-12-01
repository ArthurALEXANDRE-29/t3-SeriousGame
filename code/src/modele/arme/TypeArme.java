package modele.arme;

/**
 * Liste des armes disponibles pour le joueur.
 * Correspond aux consignes C1 (Bombe) et C2 (Sonar).
 */
public enum TypeArme {
    MISSILE,  // Tir standard (par défaut)
    BOMBE,    // Arme de zone (en croix)
    SONAR     // Détection sans dégâts
}