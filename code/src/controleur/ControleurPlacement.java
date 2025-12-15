package controleur;

import modele.Coordonnee;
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
        this.grille = joueur.getGrille();
        this.vue = vue;
        this.fenetre = fenetre;

        // C'est ici que l'on connecte le contrôleur à la vue !
        vue.setPlacementListener(this);
    }

    public void setOnPlacementValide(Runnable callback) {
        this.onPlacementValide = callback;
    }

    @Override
    public void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical) {
        Coordonnee coord = new Coordonnee(x, y);

        // 1. Vérifier si placement possible
        if (!grille.peutPlacer(type.getTaille(), coord, vertical)) {
            vue.placementEchoue("Impossible de placer le navire ici !");
            return;
        }

        // 2. Créer et placer le navire
        Navire navire = creerNavire(type);
        boolean succes = grille.placerNavire(navire, coord, vertical);

        if (succes) {
            navire.setPosition(coord, vertical);
            joueur.ajouterNavire(navire);
            // 3. Mettre à jour la vue
            vue.navirePlaceAvecSucces(type);
            vue.miseAJourGrilles();
        }
    }

    @Override
    public void onPlacementAleatoire() {
        // 1. On vide tout d'abord pour éviter les doublons
        onReinitialiser();

        // 2. Placement des bateaux
        joueur.placerFlotteAleatoire();

        // 3. Placement des pièges (optionnel selon vos règles)
        joueur.placerPiegesAleatoire();

        // 4. Mettre à jour la vue et activer le bouton valider
        vue.miseAJourGrilles();
        vue.tousNaviresPlaces();
    }

    @Override
    public void onReinitialiser() {
        // Vide la grille logique
        grille.reinitialiser();
        // Vide la liste des bateaux du joueur
        joueur.viderNavires();
        // Met à jour l'affichage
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
            case PORTE_AVION: return new PorteAvion();
            case CROISEUR: return new Croiseur();
            case CONTRE_TORPILLEUR: return new ContreTorpilleur();
            case SOUS_MARIN: return new SousMarin();
            case TORPILLEUR: return new Torpilleur();
            default: throw new IllegalArgumentException("Type inconnu");
        }
    }
}