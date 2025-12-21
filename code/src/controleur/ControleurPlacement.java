package controleur;

import modele.Coordonnee;
import modele.jeu.ConfigurationJeu;
import modele.jeu.Grille;
import modele.joueur.Joueur;
import modele.navire.*;
import modele.piege. Piege;
import modele.piege. Tornade;
import modele.piege. TrouNoir;
import vue.EcranPlacement;
import vue.FenetrePrincipale;

/**
 * Contrôleur pour l'écran de placement des navires.
 * Gère les interactions entre la vue et le modèle.
 *
 * @version 1.0
 */
public class ControleurPlacement implements EcranPlacement. PlacementListener {

    private static final int ILE_DEBUT = 3;
    private static final int ILE_FIN = 6;
    private static final int TAILLE_GRILLE_ILE = 10;

    private final Joueur joueur;
    private final Grille grille;
    private final EcranPlacement vue;
    private final ConfigurationJeu config;
    private Runnable onPlacementValide;

    /**
     * Constructeur du contrôleur.
     *
     * @param joueur Le joueur dont on place les navires
     * @param vue L'écran de placement
     * @param fenetre La fenêtre principale
     * @param config La configuration de la partie
     */
    public ControleurPlacement(Joueur joueur, EcranPlacement vue,
                               FenetrePrincipale fenetre, ConfigurationJeu config) {
        this. joueur = joueur;
        this. grille = joueur.getGrille();
        this.vue = vue;
        this.config = config;

        vue.setPlacementListener(this);
    }

    @Override
    public void onPlacerNavire(int x, int y, TypeNavire type, boolean vertical) {
        Coordonnee debut = new Coordonnee(x, y);

        // Vérifier chevauchement avec l'île
        if (config.isModeIle() && chevaucheIle(x, y, type. getTaille(), vertical)) {
            vue. placementEchoue("Impossible de placer un navire sur l'île !");
            return;
        }

        Navire navire = creerNavire(type);

        if (grille. placerNavire(navire, debut, vertical)) {
            joueur.ajouterNavire(navire);
            vue.navirePlaceAvecSucces(type);
            vue.miseAJourGrilles();
        } else {
            vue.placementEchoue("Impossible de placer le navire ici (chevauchement ?).");
        }
    }

    @Override
    public void onPlacerPiege(int x, int y, String typePiege) {
        if (config. isModeIle()) {
            vue.placementEchoue("Pas de pièges en mode Île !");
            return;
        }

        Coordonnee c = new Coordonnee(x, y);
        Piege piege = creerPiege(typePiege, c);

        if (piege != null && grille.placerPiege(piege, c)) {
            vue.piegePlaceAvecSucces(typePiege);
            vue.miseAJourGrilles();
        } else {
            vue. placementEchoue("Impossible de placer le piège ici (déjà occupé ?).");
        }
    }

    @Override
    public void onPlacementAleatoire() {
        joueur.placerFlotteAleatoire(config);

        if (! config.isModeIle()) {
            joueur.placerPiegesAleatoire();
        }

        vue. tousNaviresPlaces();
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

        // Réactiver le mode île si nécessaire
        if (config.isModeIle()) {
            grille.activerModeIle();
        }

        vue.miseAJourGrilles();
    }

    /**
     * Définit le callback à exécuter quand le placement est validé.
     *
     * @param onPlacementValide Le callback
     */
    public void setOnPlacementValide(Runnable onPlacementValide) {
        this.onPlacementValide = onPlacementValide;
    }

    /**
     * Vérifie si une case est dans la zone île.
     *
     * @param x Coordonnée X
     * @param y Coordonnée Y
     * @return true si la case est dans l'île
     */
    private boolean estDansIle(int x, int y) {
        if (! config.isModeIle() || grille.getTaille() != TAILLE_GRILLE_ILE) {
            return false;
        }
        return x >= ILE_DEBUT && x <= ILE_FIN && y >= ILE_DEBUT && y <= ILE_FIN;
    }

    /**
     * Vérifie si un placement chevauche l'île.
     *
     * @param startX Position X de départ
     * @param startY Position Y de départ
     * @param taille Taille de l'élément
     * @param vertical true si placement vertical
     * @return true si le placement chevauche l'île
     */
    private boolean chevaucheIle(int startX, int startY, int taille, boolean vertical) {
        for (int i = 0; i < taille; i++) {
            int x = vertical ? startX : startX + i;
            int y = vertical ?  startY + i : startY;
            if (estDansIle(x, y)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Crée un navire selon son type.
     *
     * @param type Le type de navire
     * @return Le navire créé
     */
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
                return new Torpilleur();
        }
    }

    /**
     * Crée un piège selon son type.
     *
     * @param typePiege Le type de piège ("TrouNoir" ou "Tornade")
     * @param coordonnee La position du piège
     * @return Le piège créé ou null
     */
    private Piege creerPiege(String typePiege, Coordonnee coordonnee) {
        switch (typePiege) {
            case "TrouNoir":
                return new TrouNoir(coordonnee);
            case "Tornade":
                return new Tornade(coordonnee);
            default:
                return null;
        }
    }
}