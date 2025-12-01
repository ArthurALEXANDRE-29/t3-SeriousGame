package modele.jeu;

import modele.navire.Navire;
import modele.piege.Piege;
import modele.arme.Arme;

public class Case {
    private int x;
    private int y;
    private EtatCase etat;
    private ElementGrille contenu; // Peut être un Navire ou un Piege (null si eau)
    private boolean estIle;        // Pour le mode C5

    public Case(int x, int y) {
        this.x = x;
        this.y = y;
        this.etat = EtatCase.EAU;
        this.contenu = null;
        this.estIle = false;
    }

    /**
     * Gère la logique lorsqu'un tir frappe cette case.
     * C'est ici que se fait la distinction entre toucher un bateau ou déclencher un piège.
     */
    public ResultatTir recevoirImpact() {
        // 1. Si la case a déjà été traitée
        if (this.etat == EtatCase.TIR_MANQUE ||
                this.etat == EtatCase.NAV_TOUCHE ||
                this.etat == EtatCase.NAV_COULE) {
            return ResultatTir.DEJA_TOUCHE;
        }

        // 2. Si la case est vide
        if (this.contenu == null) {
            this.etat = EtatCase.TIR_MANQUE;
            return ResultatTir.MANQUE;
        }

        // 3. Si la case contient un Navire
        if (this.contenu instanceof Navire) {
            Navire navire = (Navire) this.contenu;
            navire.toucher(); // Réduit les PV du navire

            if (navire.estCoule()) {
                this.etat = EtatCase.NAV_COULE;
                return ResultatTir.COULE;
            } else {
                this.etat = EtatCase.NAV_TOUCHE;
                return ResultatTir.TOUCHE;
            }

        }

        // 4. Si la case contient un Piège (Mode C3/C4)
        if (this.contenu instanceof Piege) {
            // Le piège ne change pas visuellement d'état comme un navire,
            // mais il renvoie un signal spécial au contrôleur.
            // On peut décider de le marquer comme vu ou le laisser caché.
            return ResultatTir.EFFET_PIEGE;
        }

        return ResultatTir.MANQUE;
    }

    // --- Getters et Setters ---
    public void setContenu(ElementGrille contenu) {
        this.contenu = contenu;
        // Si c'est un navire, on change l'état interne pour le propriétaire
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

    // Utilisé quand un navire coule pour mettre à jour l'état visuel
    public void setEtat(EtatCase etat) {
        this.etat = etat;
    }

    public void setEstIle(boolean estIle) {
        this.estIle = estIle;
        if(estIle) this.etat = EtatCase.ILE;
    }

    public boolean estIle() {
        return estIle;
    }
}