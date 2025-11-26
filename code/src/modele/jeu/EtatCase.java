package modele.jeu;

public enum EtatCase {
    INCONNUE,       // Pour le placement : case vide
    EAU,            // Case déjà tirée dans l'eau
    NAV_INTACT,     // Pour le placement : case avec bateau
    NAV_TOUCHE,     // Tir réussi
    NAV_COULE,      // Tir réussi et bateau entièrement détruit
    TIR_MANQUE      // Tir dans l'eau
}