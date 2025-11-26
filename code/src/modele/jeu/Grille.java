package modele.jeu;

import modele.Coordonnee;
import modele.navire.Navire;

public class Grille {
    // Taille grille
    private int taille;

    private Case[][] cases;

    public Grille(int taille) {
        this.taille = taille;
        this.cases = new Case[taille][taille];
        initialiserGrille();
    }

    private void initialiserGrille() {
        for (int x = 0; x < taille; x++) {
            for (int y = 0; y < taille; y++) {
                cases[x][y] = new Case(x, y);
            }
        }
    }

    /**
     * Place un navire sur la grille.
     * @param navire Le navire à placer
     * @param depart La coordonnée de la première case (Haut-Gauche du bateau)
     * @param estVertical true pour vertical, false pour horizontal
     * @return true si le placement est réussi, false si impossible (hors limite ou collision)
     */
    public boolean placerNavire(Navire navire, Coordonnee depart, boolean estVertical) {
        int x = depart.getX();
        int y = depart.getY();
        int tailleNavire = navire.getTaille();

        // 1. Vérification : Est-ce que ça rentre et est-ce que c'est libre ?
        if (estVertical) {
            if (y + tailleNavire > taille) return false; // Sort de la grille en bas
            for (int i = 0; i < tailleNavire; i++) {
                if (cases[x][y + i].getNavire() != null) return false; // Collision
            }
        } else { // Horizontal
            if (x + tailleNavire > taille) return false; // Sort de la grille à droite
            for (int i = 0; i < tailleNavire; i++) {
                if (cases[x + i][y].getNavire() != null) return false; // Collision
            }
        }

        // 2. Placement : On lie le navire aux cases
        if (estVertical) {
            for (int i = 0; i < tailleNavire; i++) {
                cases[x][y + i].setNavire(navire);
            }
        } else {
            for (int i = 0; i < tailleNavire; i++) {
                cases[x + i][y].setNavire(navire);
            }
        }
        return true;
    }

    /**
     * Traite un tir reçu à une coordonnée donnée.
     * @param c Coordonnée visée
     * @return L'état résultant (TOUCHÉ, COULÉ, MANQUÉ)
     */
    public EtatCase recevoirTir(Coordonnee c) {
        if (!estDansGrille(c)) {
            throw new IllegalArgumentException("Tir hors de la grille !");
        }

        Case laCase = getCase(c);

        // Si on a déjà tiré ici, on ne fait rien (ou on renvoie l'état actuel)
        if (laCase.aEteVisee()) {
            return laCase.getEtat(false);
        }

        // On déclenche le tir sur la case
        return laCase.recevoirTir();
    }

    /**
     * Vérifie si une coordonnée est valide (dans les bornes).
     */
    public boolean estDansGrille(Coordonnee c) {
        return c.getX() >= 0 && c.getX() < taille &&
                c.getY() >= 0 && c.getY() < taille;
    }

    /**
     * Récupère l'objet Case à une position donnée.
     */
    public Case getCase(Coordonnee c) {
        if (estDansGrille(c)) {
            return cases[c.getX()][c.getY()];
        }
        return null;
    }

    // Utile pour l'affichage debug ou console
    public int getTaille() {
        return taille;
    }
}