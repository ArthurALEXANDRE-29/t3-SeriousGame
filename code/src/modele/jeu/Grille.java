package modele.jeu;

import modele. Coordonnee;
import modele.arme.TypeArme;
import modele.navire.Navire;
import modele.piege. Piege;

import java.util.ArrayList;
import java. util.Collections;
import java. util.List;
import java.util. Random;

public class Grille {
    private final int taille;
    private final Case[][] cases;
    private boolean modeIle;

    public Grille(int taille) {
        this. taille = taille;
        this. cases = new Case[taille][taille];
        this. modeIle = false;
        initialiserGrille();
    }

    private void initialiserGrille() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                cases[i][j] = new Case(i, j);
            }
        }
    }

    public void reinitialiser() {
        initialiserGrille();
        if (modeIle) {
            initialiserIle();
        }
    }

    /**
     * Active le mode île et initialise la zone île avec des armes cachées
     */
    public void activerModeIle() {
        this.modeIle = true;
        initialiserIle();
    }

    /**
     * Initialise la zone île 4x4 au centre (cases 3-6, 3-6) avec des armes cachées
     */
    private void initialiserIle() {
        if (taille != 10) return; // L'île n'est disponible que pour une grille 10x10

        // Marquer les cases de l'île
        for (int x = 3; x <= 6; x++) {
            for (int y = 3; y <= 6; y++) {
                cases[x][y].setEstIle(true);
            }
        }

        // Placer les armes aléatoirement sur l'île (1 bombe, 1 sonar)
        List<Coordonnee> casesIle = new ArrayList<>();
        for (int x = 3; x <= 6; x++) {
            for (int y = 3; y <= 6; y++) {
                casesIle.add(new Coordonnee(x, y));
            }
        }
        Collections.shuffle(casesIle);

        // Placer une bombe et un sonar sur des cases aléatoires de l'île
        if (casesIle.size() >= 2) {
            Coordonnee posBombe = casesIle.get(0);
            Coordonnee posSonar = casesIle.get(1);
            cases[posBombe. getX()][posBombe.getY()].setArmeIle(TypeArme.BOMBE);
            cases[posSonar.getX()][posSonar. getY()].setArmeIle(TypeArme. SONAR);
        }
    }

    /**
     * Vérifie si une coordonnée est dans la zone île
     */
    public boolean estDansIle(Coordonnee c) {
        if (! modeIle || taille != 10) return false;
        return c.getX() >= 3 && c.getX() <= 6 && c.getY() >= 3 && c.getY() <= 6;
    }

    public ResultatTir recevoirTir(Coordonnee c) {
        if (!estDansGrille(c)) {
            return ResultatTir. IMPOSSIBLE;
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

    private void majNavireCoule(Navire n) {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (cases[i][j].getContenu() == n) {
                    cases[i][j]. setEtat(EtatCase.NAV_COULE);
                }
            }
        }
    }

    public boolean placerNavire(Navire n, Coordonnee depart, boolean vertical) {
        if (!peutPlacer(n. getTaille(), depart, vertical)) {
            return false;
        }
        int x = depart. getX();
        int y = depart.getY();

        for (int i = 0; i < n.getTaille(); i++) {
            if (vertical) cases[x][y + i].setContenu(n);
            else cases[x + i][y].setContenu(n);
        }
        return true;
    }

    public boolean placerPiege(Piege p, Coordonnee c) {
        if (!estDansGrille(c) || cases[c.getX()][c.getY()].getContenu() != null) {
            return false;
        }
        // On ne peut pas placer de piège sur l'île
        if (estDansIle(c)) {
            return false;
        }
        cases[c.getX()][c.getY()].setContenu(p);
        return true;
    }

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
            // On ne peut pas placer de bateau sur l'île
            if (estDansIle(c)) {
                return false;
            }
        }
        return true;
    }

    public boolean estDansGrille(Coordonnee c) {
        return c. getX() >= 0 && c.getX() < taille && c.getY() >= 0 && c.getY() < taille;
    }

    public Case getCase(Coordonnee c) {
        if (estDansGrille(c)) return cases[c.getX()][c.getY()];
        return null;
    }

    public int getTaille() { return taille; }

    public boolean isModeIle() { return modeIle; }
}