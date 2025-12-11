package modele.jeu;

import modele.navire.Navire;
import modele.piege.Piege;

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
        if (this.etat == EtatCase.TIR_MANQUE ||
                this.etat == EtatCase.NAV_TOUCHE ||
                this.etat == EtatCase.NAV_COULE) {
            return ResultatTir.DEJA_TOUCHE;
        }

        if (this.contenu == null) {
            this.etat = EtatCase.TIR_MANQUE;
            return ResultatTir.MANQUE;
        }

        // Cas : C'est un NAVIRE
        if (this.contenu instanceof modele.navire.Navire) {
            modele.navire.Navire n = (modele.navire.Navire) this.contenu;
            n.toucher();
            if (n.estCoule()) {
                this.etat = EtatCase.NAV_COULE;
                return ResultatTir.COULE;
            } else {
                this.etat = EtatCase.NAV_TOUCHE;
                return ResultatTir.TOUCHE;
            }
        }

        // Cas : C'est un PIÈGE
        if (this.contenu instanceof modele.piege.Piege) {
            // Un piège est "consommé" ou "révélé" quand on tombe dessus
            this.etat = EtatCase.TIR_MANQUE; // On le marque visuellement comme manqué (ou autre selon choix)

            if (this.contenu instanceof modele.piege.TrouNoir) {
                return ResultatTir.PIEGE_TROU_NOIR;
            }
            if (this.contenu instanceof modele.piege.Tornade) {
                return ResultatTir.PIEGE_TORNADE;
            }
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