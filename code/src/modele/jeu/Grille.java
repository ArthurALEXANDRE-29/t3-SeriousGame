package modele.jeu;

import modele.Coordonnee;
import modele.navire.Navire;
import modele.piege.Piege;


public class Grille {
    private final int taille;
    private final Case[][] cases; // Tableau 2D de cases

    public Grille(int taille) {
        this.taille = taille;
        this.cases = new Case[taille][taille];
        initialiserGrille();
    }

    private void initialiserGrille() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                cases[i][j] = new Case(i, j);
            }
        }
    }

    /**
     * Reçoit un tir à une coordonnée donnée.
     * @param c La coordonnée visée.
     * @return Le résultat (Manqué, Touché, Coulé, etc.)
     */
    public ResultatTir recevoirTir(Coordonnee c) {
        if (!estDansGrille(c)) {
            return ResultatTir.IMPOSSIBLE;
        }

        Case caseVisee = getCase(c);
        ResultatTir resultat = caseVisee.recevoirImpact();

        if (resultat == ResultatTir.COULE) {
            if (caseVisee.getContenu() instanceof Navire) {
                majNavireCoule((Navire) caseVisee.getContenu());
            }
        }

        return resultat;
    }

    /**
     * Met à jour visuellement toutes les cases d'un navire coulé.
     */
    private void majNavireCoule(Navire n) {
        for(int i=0; i<taille; i++) {
            for(int j=0; j<taille; j++) {
                if (cases[i][j].getContenu() == n) {
                    cases[i][j].setEtat(EtatCase.NAV_COULE);
                }
            }
        }
    }


    /**
     * Place un navire sur la grille.
     * Vérifie les débordements et les chevauchements.
     */
    public boolean placerNavire(Navire n, Coordonnee depart, boolean vertical) {
        if (!peutPlacer(n.getTaille(), depart, vertical)) {
            return false;
        }

        int x = depart.getX();
        int y = depart.getY();

        for (int i = 0; i < n.getTaille(); i++) {
            if (vertical) {
                cases[x][y + i].setContenu(n);
            } else {
                cases[x + i][y].setContenu(n);
            }
        }
        return true;
    }


    public boolean placerPiege(Piege p, Coordonnee c) {
        if (!estDansGrille(c) || cases[c.getX()][c.getY()].getContenu() != null) {
            return false;
        }
        cases[c.getX()][c.getY()].setContenu(p);
        return true;
    }


    /**
     * Vérifie si un emplacement est valide pour une taille donnée.
     */
    public boolean peutPlacer(int tailleNavire, Coordonnee depart, boolean vertical) {
        int x = depart.getX();
        int y = depart.getY();

        for (int i = 0; i < tailleNavire; i++) {
            int cx = vertical ? x : x + i;
            int cy = vertical ? y + i : y;

            Coordonnee c = new Coordonnee(cx, cy);

            if (!estDansGrille(c) || cases[cx][cy].getContenu() != null) {
                return false;
            }
        }
        return true;
    }

    public boolean estDansGrille(Coordonnee c) {
        return c.getX() >= 0 && c.getX() < taille &&
                c.getY() >= 0 && c.getY() < taille;
    }

    /**
     * Réinitialise la grille (vide toutes les cases)
     */
    public void reinitialiser() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                cases[i][j] = new Case(i, j);
            }
        }
    }

    public Case getCase(Coordonnee c) {
        if (estDansGrille(c)) {
            return cases[c.getX()][c.getY()];
        }
        return null;
    }

    public int getTaille() {
        return taille;
    }
}