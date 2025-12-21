package modele. jeu;

/**
 * Énumération définissant les résultats possibles d'une action de tir.
 * Permet au contrôleur de déterminer l'action à effectuer et le message à afficher.
 *
 * @version 1.0
 */
public enum ResultatTir {
    /** Tir dans l'eau, aucun élément touché */
    MANQUE,
    /** Navire touché mais pas encore coulé */
    TOUCHE,
    /** Navire touché et entièrement coulé */
    COULE,
    /** Case déjà visée auparavant */
    DEJA_TOUCHE,
    /** Piège Trou Noir activé - le tir se retourne contre l'attaquant */
    PIEGE_TROU_NOIR,
    /** Piège Tornade activé - les prochains tirs seront déviés */
    PIEGE_TORNADE,
    /** Tir hors grille ou invalide */
    IMPOSSIBLE,
    /** Fouille de l'île :  case vide */
    ILE_VIDE,
    /** Fouille de l'île : bombe trouvée */
    ILE_ARME_BOMBE,
    /** Fouille de l'île :  sonar trouvé */
    ILE_ARME_SONAR
}