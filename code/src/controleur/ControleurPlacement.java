package controleur;

import modele. Coordonnee;
import modele.jeu.Grille;
import modele.joueur.Joueur;
import modele.navire.*;
import vue.EcranPlacement;
import vue.FenetrePrincipale;

public class ControleurPlacement implements EcranPlacement.PlacementListener {

    private Joueur joueur;
    private Grille grille;
    private EcranPlacement vue;
    private FenetrePrincipale fenetre;
    private Runnable onPlacementValide;

    public ControleurPlacement(Joueur joueur, EcranPlacement vue, FenetrePrincipale fenetre) {
        this.joueur = joueur;
        this. grille = joueur.getGrille();
        this.vue = vue;
        this.fenetre = fenetre;

        vue.setPlacementListener(this);
    }

    public void setOnPlacementValide(Runnable callback) {
        this.onPlacementValide = callback;
    }

    @Override
    public void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical) {
        Coordonnee coord = new Coordonnee(x, y);

        // Vérifier si on peut placer
        if (!grille.peutPlacer(type. getTaille(), coord, vertical)) {
            vue.placementEchoue("Impossible de placer ici !  Vérifiez l'espace disponible.");
            return;
        }

        // Créer le navire correspondant
        Navire navire = creerNavire(type);

        // Placer le navire
        boolean succes = grille.placerNavire(navire, coord, vertical);

        if (succes) {
            navire.setPosition(coord, vertical);
            joueur.ajouterNavire(navire);
            vue.navirePlaceAvecSucces(type);
            vue.miseAJourGrilles();
        } else {
            vue.placementEchoue("Erreur lors du placement.");
        }
    }

    @Override
    public void onPlacementAleatoire() {
        // Réinitialiser la grille
        grille.reinitialiser();
        joueur.getNavires().clear();

        // Placer tous les navires aléatoirement
        joueur.placerFlotteAleatoire();

        // Mettre à jour la vue
        vue.setGrille(grille);
        vue.tousNaviresPlaces();
        vue.miseAJourGrilles();
    }

    @Override
    public void onValiderPlacement() {
        if (onPlacementValide != null) {
            onPlacementValide.run();
        }
    }

    private Navire creerNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION:
                return new PorteAvion();
            case CROISEUR:
                return new Croiseur();
            case CONTRE_TORPILLEUR:
                return new ContreTorpilleur();
            case SOUS_MARIN:
                return new SousMarin();
            case TORPILLEUR:
                return new Torpilleur();
            default:
                throw new IllegalArgumentException("Type de navire inconnu:  " + type);
        }
    }
}