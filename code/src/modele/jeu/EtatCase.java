package modele.jeu;

/**
 * Représente l'état visuel ou logique d'une case.
 * Utile pour la Vue (savoir quelle couleur/icône dessiner).
 */
public enum EtatCase {
    INCONNUE,       // Pour le placement : case vide
    EAU,            // Case déjà tirée dans l'eau
    NAV_INTACT,     // Pour le placement : case avec bateau
    NAV_TOUCHE,     // Tir réussi
    NAV_COULE,      // Tir réussi et bateau entièrement détruit
    TIR_MANQUE,      // Tir dans l'eau
    ILE,            // Case appartenant à l'île (Mode C5)
    ILE_EXPLOREE    // Case de l'île déjà fouillée
}