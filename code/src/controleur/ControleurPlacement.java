package controleur;

import modele.Coordonnee;
import modele.jeu. ConfigurationJeu;
import modele.jeu. Grille;
import modele.joueur.Joueur;
import modele.navire.TypeNavire;
import modele.piege. Piege;
import modele.piege. Tornade;
import modele.piege.TrouNoir;
import vue.EcranPlacement;
import vue.FenetrePrincipale;

public class ControleurPlacement implements EcranPlacement. PlacementListener {

    private Joueur joueur;
    private Grille grille;
    private EcranPlacement vue;
    private FenetrePrincipale fenetre;
    private ConfigurationJeu config;
    private Runnable onPlacementValide;

    public ControleurPlacement(Joueur joueur, EcranPlacement vue, FenetrePrincipale fenetre, ConfigurationJeu config) {
        this.joueur = joueur;
        this.grille = joueur. getGrille();
        this.vue = vue;
        this.fenetre = fenetre;
        this.config = config;

        vue.setPlacementListener(this);
    }

    @Override
    public void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical) {
        Coordonnee debut = new Coordonnee(x, y);

        // Vérifier si le placement chevauche l'île en mode île
        if (config.isModeIle() && chevaucheIle(x, y, type.getTaille(), vertical)) {
            vue.placementEchoue("Impossible de placer un navire sur l'île !");
            return;
        }

        modele.navire.Navire n = fabriqueNavire(type);

        if (grille.placerNavire(n, debut, vertical)) {
            joueur.ajouterNavire(n);
            vue.navirePlaceAvecSucces(type);
            vue.miseAJourGrilles();
        } else {
            vue.placementEchoue("Impossible de placer le navire ici (chevauchement ?).");
        }
    }

    @Override
    public void onPlacerPiege(int x, int y, String typePiege) {
        // En mode île, pas de pièges
        if (config.isModeIle()) {
            vue.placementEchoue("Pas de pièges en mode Île !");
            return;
        }

        Coordonnee c = new Coordonnee(x, y);
        Piege p = null;
        if (typePiege.equals("TrouNoir")) p = new TrouNoir(c);
        else if (typePiege. equals("Tornade")) p = new Tornade(c);

        if (grille.placerPiege(p, c)) {
            vue.piegePlaceAvecSucces(typePiege);
            vue.miseAJourGrilles();
        } else {
            vue.placementEchoue("Impossible de placer le piège ici (déjà occupé ?).");
        }
    }

    @Override
    public void onPlacementAleatoire() {
        joueur.placerFlotteAleatoire(config);

        // En mode île, pas de pièges
        if (! config.isModeIle()) {
            joueur.placerPiegesAleatoire();
        }

        vue.tousNaviresPlaces();
        vue.miseAJourGrilles();
    }

    @Override
    public void onValiderPlacement() {
        if (onPlacementValide != null) onPlacementValide.run();
    }

    @Override
    public void onReinitialiser() {
        joueur.viderNavires();
        grille.reinitialiser();
        // Réactiver le mode île si nécessaire
        if (config.isModeIle()) {
            grille.activerModeIle();
        }
        vue.miseAJourGrilles();
    }

    public void setOnPlacementValide(Runnable onPlacementValide) {
        this.onPlacementValide = onPlacementValide;
    }

    /**
     * Vérifie si une case est dans la zone île (4x4 au centre pour une grille 10x10)
     */
    private boolean estDansIle(int x, int y) {
        if (!config.isModeIle() || grille.getTaille() != 10) return false;
        return x >= 3 && x <= 6 && y >= 3 && y <= 6;
    }

    /**
     * Vérifie si un placement de bateau chevauche l'île
     */
    private boolean chevaucheIle(int startX, int startY, int taille, boolean vertical) {
        for (int i = 0; i < taille; i++) {
            int x = vertical ? startX : startX + i;
            int y = vertical ? startY + i : startY;
            if (estDansIle(x, y)) return true;
        }
        return false;
    }

    private modele.navire. Navire fabriqueNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION:  return new modele.navire. PorteAvion();
            case CROISEUR: return new modele.navire.Croiseur();
            case CONTRE_TORPILLEUR: return new modele.navire.ContreTorpilleur();
            case SOUS_MARIN:  return new modele. navire.SousMarin();
            case TORPILLEUR: return new modele.navire. Torpilleur();
            default: return new modele.navire.Torpilleur();
        }
    }
}