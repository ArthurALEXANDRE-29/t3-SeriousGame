package modele.jeu;

import modele. Coordonnee;
import modele.arme.TypeArme;
import modele.navire. Navire;
import modele.piege.Piege;

import java.util. ArrayList;
import java.util.Collections;
import java. util.List;

/**
 * Représente la grille de jeu d'un joueur.
 * Gère le placement des navires, pièges et l'île (mode C5).
 *
 * @version 1.0
 */
public class Grille {

    /** Taille minimale de la grille */
    public static final int TAILLE_MIN = 6;
    /** Taille maximale de la grille */
    public static final int TAILLE_MAX = 10;
    /** Taille de l'île (4x4) */
    private static final int TAILLE_ILE = 4;
    /** Position de départ de l'île (centre) */
    private static final int ILE_DEBUT = 3;
    /** Position de fin de l'île */
    private static final int ILE_FIN = 6;

    private final int taille;
    private final Case[][] cases;
    private boolean modeIle;

    /**
     * Constructeur de la grille.
     *
     * @param taille La taille de la grille (entre TAILLE_MIN et TAILLE_MAX)
     */
    public Grille(int taille) {
        this. taille = Math.max(TAILLE_MIN, Math.min(TAILLE_MAX, taille));
        this.cases = new Case[this.taille][this.taille];
        this.modeIle = false;
        initialiserGrille();
    }

    /**
     * Initialise toutes les cases de la grille.
     */
    private void initialiserGrille() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                cases[i][j] = new Case(i, j);
            }
        }
    }

    /**
     * Réinitialise la grille et réactive l'île si nécessaire.
     */
    public void reinitialiser() {
        initialiserGrille();
        if (modeIle) {
            initialiserIle();
        }
    }

    /**
     * Active le mode île et initialise la zone avec des armes cachées.
     */
    public void activerModeIle() {
        this.modeIle = true;
        initialiserIle();
    }

    /**
     * Initialise la zone île 4x4 au centre avec des armes cachées aléatoirement.
     * Place 1 bombe et 1 sonar sur des cases aléatoires de l'île.
     */
    private void initialiserIle() {
        if (taille != TAILLE_MAX) return;

        // Marquer les cases de l'île
        List<Coordonnee> casesIle = new ArrayList<>();
        for (int x = ILE_DEBUT; x <= ILE_FIN; x++) {
            for (int y = ILE_DEBUT; y <= ILE_FIN; y++) {
                cases[x][y]. setEstIle(true);
                casesIle.add(new Coordonnee(x, y));
            }
        }

        // Placer les armes aléatoirement
        Collections.shuffle(casesIle);
        if (casesIle.size() >= 2) {
            getCase(casesIle.get(0)).setArmeIle(TypeArme.BOMBE);
            getCase(casesIle.get(1)).setArmeIle(TypeArme.SONAR);
        }
    }

    /**
     * Vérifie si une coordonnée est dans la zone île.
     *
     * @param c La coordonnée à vérifier
     * @return true si la coordonnée est sur l'île
     */
    public boolean estDansIle(Coordonnee c) {
        if (! modeIle || taille != TAILLE_MAX) return false;
        return c.getX() >= ILE_DEBUT && c.getX() <= ILE_FIN
                && c. getY() >= ILE_DEBUT && c.getY() <= ILE_FIN;
    }

    /**
     * Reçoit un tir sur une coordonnée.
     *
     * @param c La coordonnée ciblée
     * @return Le résultat du tir
     */
    public ResultatTir recevoirTir(Coordonnee c) {
        if (!estDansGrille(c)) {
            return ResultatTir.IMPOSSIBLE;
        }

        Case caseVisee = getCase(c);
        ResultatTir resultat = caseVisee.recevoirImpact();

        if (resultat == ResultatTir. COULE && caseVisee. getContenu() instanceof Navire) {
            marquerNavireCoule((Navire) caseVisee.getContenu());
        }
        return resultat;
    }

    /**
     * Marque toutes les cases d'un navire comme coulées.
     *
     * @param navire Le navire coulé
     */
    private void marquerNavireCoule(Navire navire) {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (cases[i][j].getContenu() == navire) {
                    cases[i][j]. setEtat(EtatCase.NAV_COULE);
                }
            }
        }
    }

    /**
     * Place un navire sur la grille.
     *
     * @param navire Le navire à placer
     * @param depart La coordonnée de départ
     * @param vertical true pour un placement vertical
     * @return true si le placement a réussi
     */
    public boolean placerNavire(Navire navire, Coordonnee depart, boolean vertical) {
        if (! peutPlacer(navire. getTaille(), depart, vertical)) {
            return false;
        }

        int x = depart.getX();
        int y = depart. getY();
        for (int i = 0; i < navire.getTaille(); i++) {
            if (vertical) {
                cases[x][y + i].setContenu(navire);
            } else {
                cases[x + i][y]. setContenu(navire);
            }
        }
        return true;
    }

    /**
     * Place un piège sur la grille.
     *
     * @param piege Le piège à placer
     * @param c La coordonnée
     * @return true si le placement a réussi
     */
    public boolean placerPiege(Piege piege, Coordonnee c) {
        if (!estDansGrille(c) || estDansIle(c) || cases[c.getX()][c.getY()].getContenu() != null) {
            return false;
        }
        cases[c.getX()][c.getY()].setContenu(piege);
        return true;
    }

    /**
     * Vérifie si un élément peut être placé à une position donnée.
     *
     * @param tailleElement La taille de l'élément
     * @param depart La coordonnée de départ
     * @param vertical true pour un placement vertical
     * @return true si le placement est possible
     */
    public boolean peutPlacer(int tailleElement, Coordonnee depart, boolean vertical) {
        int x = depart.getX();
        int y = depart. getY();

        for (int i = 0; i < tailleElement; i++) {
            int cx = vertical ? x : x + i;
            int cy = vertical ? y + i : y;
            Coordonnee c = new Coordonnee(cx, cy);

            if (! estDansGrille(c) || estDansIle(c) || cases[cx][cy]. getContenu() != null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Vérifie si une coordonnée est dans les limites de la grille.
     *
     * @param c La coordonnée à vérifier
     * @return true si la coordonnée est valide
     */
    public boolean estDansGrille(Coordonnee c) {
        return c.getX() >= 0 && c. getX() < taille && c.getY() >= 0 && c.getY() < taille;
    }

    /**
     * Récupère une case de la grille.
     *
     * @param c La coordonnée de la case
     * @return La case ou null si hors grille
     */
    public Case getCase(Coordonnee c) {
        return estDansGrille(c) ? cases[c.getX()][c.getY()] : null;
    }

    public int getTaille() { return taille; }
    public boolean isModeIle() { return modeIle; }
}