package modele.jeu;

import modele.arme.TypeArme;
import modele.navire.Navire;
import modele.piege. Piege;
import modele.piege.TrouNoir;
import modele.piege. Tornade;

/**
 * Représente une case de la grille de jeu.
 * Une case peut contenir un navire, un piège, une arme cachée (mode île), ou être vide.
 *
 * @version 1.0
 */
public class Case {

    private final int x;
    private final int y;
    private EtatCase etat;
    private ElementGrille contenu;
    private boolean estIle;
    private TypeArme armeIle;

    /**
     * Constructeur d'une case.
     *
     * @param x Coordonnée X de la case
     * @param y Coordonnée Y de la case
     */
    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.etat = EtatCase.EAU;
        this.contenu = null;
        this.estIle = false;
        this.armeIle = null;
    }

    /**
     * Gère l'impact d'un tir sur cette case.
     * Détermine le résultat selon le contenu :  navire, piège, île ou eau.
     *
     * @return Le résultat du tir
     */
    public ResultatTir recevoirImpact() {
        // Cas de l'île
        if (estIle) {
            return fouillerIle();
        }

        // Cas déjà touché
        if (estDejaTouchee()) {
            return ResultatTir. DEJA_TOUCHE;
        }

        // Cas eau vide
        if (contenu == null) {
            etat = EtatCase. TIR_MANQUE;
            return ResultatTir. MANQUE;
        }

        // Cas navire
        if (contenu instanceof Navire) {
            return traiterImpactNavire((Navire) contenu);
        }

        // Cas piège
        if (contenu instanceof Piege) {
            return traiterImpactPiege();
        }

        return ResultatTir. MANQUE;
    }

    /**
     * Vérifie si la case a déjà été touchée.
     *
     * @return true si la case a déjà reçu un tir
     */
    private boolean estDejaTouchee() {
        return etat == EtatCase.TIR_MANQUE
                || etat == EtatCase. NAV_TOUCHE
                || etat == EtatCase.NAV_COULE;
    }

    /**
     * Traite l'impact sur un navire.
     *
     * @param navire Le navire touché
     * @return COULE si le navire est détruit, TOUCHE sinon
     */
    private ResultatTir traiterImpactNavire(Navire navire) {
        navire.toucher();
        if (navire.estCoule()) {
            etat = EtatCase.NAV_COULE;
            return ResultatTir.COULE;
        }
        etat = EtatCase.NAV_TOUCHE;
        return ResultatTir.TOUCHE;
    }

    /**
     * Traite l'impact sur un piège.
     *
     * @return Le type de piège déclenché
     */
    private ResultatTir traiterImpactPiege() {
        etat = EtatCase.TIR_MANQUE;

        if (contenu instanceof TrouNoir) {
            return ResultatTir. PIEGE_TROU_NOIR;
        }
        if (contenu instanceof Tornade) {
            return ResultatTir. PIEGE_TORNADE;
        }
        return ResultatTir.MANQUE;
    }

    /**
     * Fouille une case de l'île pour trouver une arme.
     *
     * @return Le résultat de la fouille (vide, bombe ou sonar)
     */
    private ResultatTir fouillerIle() {
        // Déjà fouillée
        if (etat == EtatCase.ILE_FOUILLE_VIDE || etat == EtatCase.ILE_FOUILLE_ARME) {
            return ResultatTir. DEJA_TOUCHE;
        }

        // Arme trouvée
        if (armeIle != null) {
            etat = EtatCase.ILE_FOUILLE_ARME;
            TypeArme arme = armeIle;
            armeIle = null;
            return arme == TypeArme. BOMBE ? ResultatTir.ILE_ARME_BOMBE :  ResultatTir. ILE_ARME_SONAR;
        }

        // Case vide
        etat = EtatCase.ILE_FOUILLE_VIDE;
        return ResultatTir.ILE_VIDE;
    }

    // ==================== GETTERS & SETTERS ====================

    /**
     * Définit le contenu de la case (navire ou piège).
     *
     * @param contenu L'élément à placer sur la case
     */
    public void setContenu(ElementGrille contenu) {
        this. contenu = contenu;
        if (contenu instanceof Navire) {
            this.etat = EtatCase.NAV_INTACT;
        }
    }

    public ElementGrille getContenu() { return contenu; }
    public EtatCase getEtat() { return etat; }
    public void setEtat(EtatCase etat) { this.etat = etat; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean estIle() { return estIle; }
    public TypeArme getArmeIle() { return armeIle; }

    /**
     * Définit si cette case fait partie de l'île.
     *
     * @param estIle true si la case est sur l'île
     */
    public void setEstIle(boolean estIle) {
        this.estIle = estIle;
        if (estIle) {
            this.etat = EtatCase.ILE;
        }
    }

    /**
     * Cache une arme sur cette case de l'île.
     *
     * @param arme Le type d'arme à cacher
     */
    public void setArmeIle(TypeArme arme) {
        this. armeIle = arme;
    }
}