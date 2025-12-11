package modele.jeu;

/**
 * Définit le résultat d'une action de tir.
 * Indispensable pour que le Contrôleur sache quoi afficher ou si un effet se déclenche.
 */
public enum ResultatTir {
    MANQUE,             // Tir dans l'eau
    TOUCHE,             // Navire touché mais pas coulé
    COULE,              // Navire coulé
    DEJA_TOUCHE,        // Case déjà visée auparavant
    PIEGE_TROU_NOIR,    // Un piège Trou Noir a été activé
    PIEGE_TORNADE,      // Un piège Tornade a été activé
    IMPOSSIBLE          // Tir hors grille ou invalide
}