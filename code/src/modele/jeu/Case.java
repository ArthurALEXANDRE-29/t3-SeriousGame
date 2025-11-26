package modele.jeu;

import modele.Coordonnee;
import modele.navire.Navire;

public class Case {

    // Position de la case (utile si la case doit se connaître elle-même)
    private final int x;
    private final int y;

    // Contenu
    private Navire navire; // null = eau, sinon référence vers l'objet Navire

    // État du jeu
    private boolean aEteVisee; // true si un tir a déjà eu lieu ici

    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.navire = null;      // Par défaut, c'est de l'eau
        this.aEteVisee = false;  // Par défaut, personne n'a tiré
    }

    /**
     * Méthode appelée quand cette case reçoit un tir.
     * C'est ici qu'on blesse le bateau si présent.
     * @return L'état résultant du tir (MANQUÉ, TOUCHÉ ou COULÉ)
     */
    public EtatCase recevoirTir() {
        // 1. On marque la case comme visée
        this.aEteVisee = true;

        // 2. Analyse du contenu
        if (this.navire == null) {
            // Pas de bateau -> Plouf
            return EtatCase.TIR_MANQUE;
        } else {
            // Il y a un bateau -> On lui inflige des dégâts
            this.navire.recevoirDegat();

            // On vérifie immédiatement l'état du bateau après le dégât
            if (this.navire.estCoule()) {
                return EtatCase.NAV_COULE;
            } else {
                return EtatCase.NAV_TOUCHE;
            }
        }
    }

    /**
     * Renvoie l'état VISUEL de la case.
     * C'est crucial pour l'interface graphique : on ne doit pas montrer les bateaux
     * de l'ennemi s'ils n'ont pas été touchés !
     * @param estProprietaire : true si c'est ma grille (je vois mes bateaux),
     * false si c'est la grille adverse.
     * @return L'état à afficher (Enum)
     */
    public EtatCase getEtat(boolean estProprietaire) {
        // CAS 1 : La case a déjà été visée (le tir est visible par tout le monde)
        if (aEteVisee) {
            if (navire == null) {
                return EtatCase.TIR_MANQUE;
            }
            if (navire.estCoule()) {
                return EtatCase.NAV_COULE;
            }
            return EtatCase.NAV_TOUCHE;
        }

        // CAS 2 : La case n'a pas été visée (Brouillard de guerre)
        else {
            if (estProprietaire) {
                // Si c'est ma grille, je vois mes bateaux intacts
                if (navire != null) {
                    return EtatCase.NAV_INTACT;
                }
                return EtatCase.EAU; // Je vois l'eau chez moi
            } else {
                // Si c'est l'ennemi, je ne vois rien (ou juste de l'eau/brouillard)
                return EtatCase.INCONNUE;
            }
        }
    }

    // --- Getters et Setters ---

    /**
     * Permet à la Grille de placer un navire ici.
     */
    public void setNavire(Navire navire) {
        this.navire = navire;
    }

    public Navire getNavire() {
        return navire;
    }

    /**
     * Utile pour savoir si on a le droit de tirer à nouveau ici
     */
    public boolean aEteVisee() {
        return aEteVisee;
    }

    /**
     * Récupère la coordonnée sous forme d'objet (utile pour le contrôleur)
     */
    public Coordonnee getCoordonnee() {
        return new Coordonnee(x, y);
    }
}