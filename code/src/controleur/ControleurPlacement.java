package controleur;

import modele.Coordonnee;
import modele.jeu.ConfigurationJeu;
import modele.jeu.Grille;
import modele.joueur.Joueur;
import modele.navire.TypeNavire;
import modele.piege.Piege;
import modele.piege.Tornade;
import modele.piege.TrouNoir;
import vue.EcranPlacement;
import vue.FenetrePrincipale;

public class ControleurPlacement implements EcranPlacement.PlacementListener {

    private Joueur joueur;
    private Grille grille;
    private EcranPlacement vue;
    private FenetrePrincipale fenetre;
    private ConfigurationJeu config; // La configuration stockée
    private Runnable onPlacementValide;

    public ControleurPlacement(Joueur joueur, EcranPlacement vue, FenetrePrincipale fenetre, ConfigurationJeu config) {
        this.joueur = joueur;
        this.grille = joueur.getGrille();
        this.vue = vue;
        this.fenetre = fenetre;
        this.config = config;

        vue.setPlacementListener(this);
    }

    @Override
    public void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical) {
        Coordonnee debut = new Coordonnee(x, y);
        // On crée une instance temporaire juste pour le placement
        // (La vraie gestion est faite par Joueur/Grille)
        modele.navire.Navire n = fabriqueNavire(type);

        if (grille.placerNavire(n, debut, vertical)) {
            joueur.ajouterNavire(n);
            vue.navirePlaceAvecSucces(type);
            vue.miseAJourGrilles();
        } else {
            vue.placementEchoue("Impossible de placer le navire ici (chevauchement ou hors grille).");
        }
    }

    @Override
    public void onPlacerPiege(int x, int y, String typePiege) {
        Coordonnee c = new Coordonnee(x, y);
        Piege p = null;
        if (typePiege.equals("TrouNoir")) p = new TrouNoir(c);
        else if (typePiege.equals("Tornade")) p = new Tornade(c);

        if (grille.placerPiege(p, c)) {
            vue.miseAJourGrilles();
            // Note: Il faudrait ajouter une gestion du stock de pièges dans la vue si nécessaire
        } else {
            vue.placementEchoue("Impossible de placer le piège ici.");
        }
    }

    @Override
    public void onPlacementAleatoire() {
        // --- CORRECTION ICI ---
        // On passe la config pour respecter le nombre de bateaux choisis
        joueur.placerFlotteAleatoire(config);

        // On vide la liste visuelle car tout est placé
        vue.tousNaviresPlaces();
        vue.miseAJourGrilles();
    }

    @Override
    public void onValiderPlacement() {
        if (onPlacementValide != null) {
            onPlacementValide.run();
        }
    }

    @Override
    public void onReinitialiser() {
        joueur.viderNavires();
        grille.reinitialiser();
        vue.miseAJourGrilles();
    }

    public void setOnPlacementValide(Runnable onPlacementValide) {
        this.onPlacementValide = onPlacementValide;
    }

    private modele.navire.Navire fabriqueNavire(TypeNavire type) {
        switch(type) {
            case PORTE_AVION: return new modele.navire.PorteAvion();
            case CROISEUR: return new modele.navire.Croiseur();
            case CONTRE_TORPILLEUR: return new modele.navire.ContreTorpilleur();
            case SOUS_MARIN: return new modele.navire.SousMarin();
            case TORPILLEUR: return new modele.navire.Torpilleur();
            default: return new modele.navire.Torpilleur();
        }
    }
}