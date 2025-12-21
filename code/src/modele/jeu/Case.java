package modele.jeu;

import modele.navire.Navire;
import modele.piege.Piege;
import modele.arme.TypeArme;

public class Case {
    private int x;
    private int y;
    private EtatCase etat;
    private ElementGrille contenu; // Peut être un Navire ou un Piege (null si eau)
    private boolean estIle;        // Pour le mode C5
    private TypeArme armeIle;      // Arme cachée sur l'île (null si vide)

    public Case(int x, int y) {
        this. x = x;
        this.y = y;
        this.etat = EtatCase.EAU;
        this.contenu = null;
        this.estIle = false;
        this.armeIle = null;
    }

    /**
     * Gère la logique lorsqu'un tir frappe cette case.
     * C'est ici que se fait la distinction entre toucher un bateau ou déclencher un piège.
     */
    public ResultatTir recevoirImpact() {
        // Si c'est une case de l'île
        if (this.estIle) {
            return fouillerIle();
        }

        if (this.etat == EtatCase.TIR_MANQUE ||
                this.etat == EtatCase.NAV_TOUCHE ||
                this. etat == EtatCase.NAV_COULE) {
            return ResultatTir. DEJA_TOUCHE;
        }

        if (this. contenu == null) {
            this.etat = EtatCase.TIR_MANQUE;
            return ResultatTir. MANQUE;
        }

        // Cas :  C'est un NAVIRE
        if (this.contenu instanceof modele.navire. Navire) {
            modele.navire. Navire n = (modele. navire.Navire) this.contenu;
            n.toucher();
            if (n.estCoule()) {
                this.etat = EtatCase.NAV_COULE;
                return ResultatTir. COULE;
            } else {
                this.etat = EtatCase.NAV_TOUCHE;
                return ResultatTir. TOUCHE;
            }
        }

        // Cas : C'est un PIÈGE
        if (this.contenu instanceof modele. piege.Piege) {
            this.etat = EtatCase.TIR_MANQUE;

            if (this. contenu instanceof modele. piege.TrouNoir) {
                return ResultatTir. PIEGE_TROU_NOIR;
            }
            if (this. contenu instanceof modele.piege. Tornade) {
                return ResultatTir.PIEGE_TORNADE;
            }
        }

        return ResultatTir. MANQUE;
    }

    /**
     * Fouille une case de l'île pour trouver une arme
     */
    private ResultatTir fouillerIle() {
        // Déjà fouillée ?
        if (this.etat == EtatCase.ILE_FOUILLE_VIDE || this.etat == EtatCase.ILE_FOUILLE_ARME) {
            return ResultatTir. DEJA_TOUCHE;
        }

        if (this.armeIle != null) {
            this.etat = EtatCase.ILE_FOUILLE_ARME;
            TypeArme arme = this.armeIle;
            this.armeIle = null; // L'arme est récupérée
            if (arme == TypeArme. BOMBE) {
                return ResultatTir.ILE_ARME_BOMBE;
            } else if (arme == TypeArme.SONAR) {
                return ResultatTir.ILE_ARME_SONAR;
            }
        }

        this.etat = EtatCase.ILE_FOUILLE_VIDE;
        return ResultatTir.ILE_VIDE;
    }

    // --- Getters et Setters ---
    public void setContenu(ElementGrille contenu) {
        this.contenu = contenu;
        if (contenu instanceof Navire) {
            this.etat = EtatCase.NAV_INTACT;
        }
    }

    public ElementGrille getContenu() {
        return contenu;
    }

    public EtatCase getEtat() {
        return etat;
    }

    public void setEtat(EtatCase etat) {
        this. etat = etat;
    }

    public void setEstIle(boolean estIle) {
        this. estIle = estIle;
        if (estIle) this.etat = EtatCase.ILE;
    }

    public boolean estIle() {
        return estIle;
    }

    public void setArmeIle(TypeArme arme) {
        this.armeIle = arme;
    }

    public TypeArme getArmeIle() {
        return armeIle;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}