package modele.jeu;

/**
 * Énumération représentant les différents états possibles d'une case de la grille.
 * Utilisée par la vue pour déterminer la couleur et l'icône à afficher.
 *
 * @version 1.0
 */
public enum EtatCase {
    /** Case vide, état initial */
    INCONNUE,
    /** Case d'eau non touchée */
    EAU,
    /** Case contenant un navire intact (non touché) */
    NAV_INTACT,
    /** Case contenant un navire touché mais pas coulé */
    NAV_TOUCHE,
    /** Case contenant un navire coulé */
    NAV_COULE,
    /** Case où un tir a manqué (eau) */
    TIR_MANQUE,
    /** Case appartenant à l'île (Mode C5) - non fouillée */
    ILE,
    /** Case de l'île fouillée mais vide */
    ILE_FOUILLE_VIDE,
    /** Case de l'île fouillée contenant une arme */
    ILE_FOUILLE_ARME
}