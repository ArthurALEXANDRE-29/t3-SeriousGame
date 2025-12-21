package modele.joueur;

import modele. Coordonnee;
import modele.arme.*;
import modele. jeu.*;
import modele. navire.*;
import modele.piege.*;

import java.util. ArrayList;
import java.util.List;
import java.util.Map;
import java.util. Random;

/**
 * Représente un joueur (humain ou ordinateur).
 * Gère sa grille, son inventaire et sa stratégie de tir.
 *
 * @version 1.0
 */
public class Joueur {

    private static final int MAX_ESSAIS_PLACEMENT = 1000;

    private final String nom;
    private final Grille grille;
    private final Inventaire inventaire;
    private final List<Navire> navires;
    private final Random random;
    private StrategieTir strategie;

    /**
     * Constructeur du joueur.
     *
     * @param nom Le nom du joueur
     * @param tailleGrille La taille de sa grille
     */
    public Joueur(String nom, int tailleGrille) {
        this.nom = nom;
        this. grille = new Grille(tailleGrille);
        this.inventaire = new Inventaire();
        this.navires = new ArrayList<>();
        this.random = new Random();
        this.strategie = new StrategieAleatoire();
    }

    /**
     * Configure le joueur pour le mode île.
     * Active l'île et retire les armes de départ.
     */
    public void configurerModeIle() {
        grille.activerModeIle();
        inventaire.setStock(TypeArme.BOMBE, 0);
        inventaire.setStock(TypeArme.SONAR, 0);
    }

    /**
     * Place la flotte aléatoirement selon la configuration.
     *
     * @param config La configuration de la partie
     */
    public void placerFlotteAleatoire(ConfigurationJeu config) {
        viderNavires();
        grille.reinitialiser();

        if (config.isModeIle()) {
            grille.activerModeIle();
        }

        for (Map.Entry<TypeNavire, Integer> entry : config.getConfigNavires().entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                placerNavireAleatoire(entry.getKey());
            }
        }
    }

    /**
     * Place un navire aléatoirement sur la grille.
     *
     * @param type Le type de navire à placer
     */
    private void placerNavireAleatoire(TypeNavire type) {
        Navire navire = creerNavire(type);
        int essais = 0;

        while (essais < MAX_ESSAIS_PLACEMENT) {
            int x = random.nextInt(grille.getTaille());
            int y = random.nextInt(grille.getTaille());
            boolean vertical = random.nextBoolean();

            if (grille.placerNavire(navire, new Coordonnee(x, y), vertical)) {
                ajouterNavire(navire);
                return;
            }
            essais++;
        }
    }

    /**
     * Place les pièges aléatoirement (1 trou noir, 1 tornade).
     */
    public void placerPiegesAleatoire() {
        placerPiegeAleatoire(true);  // Trou noir
        placerPiegeAleatoire(false); // Tornade
    }

    /**
     * Place un piège aléatoirement.
     *
     * @param trouNoir true pour un trou noir, false pour une tornade
     */
    private void placerPiegeAleatoire(boolean trouNoir) {
        int essais = 0;
        while (essais < 100) {
            int x = random.nextInt(grille. getTaille());
            int y = random. nextInt(grille.getTaille());
            Coordonnee c = new Coordonnee(x, y);
            Piege piege = trouNoir ? new TrouNoir(c) : new Tornade(c);

            if (grille. placerPiege(piege, c)) {
                return;
            }
            essais++;
        }
    }

    /**
     * Crée un navire selon son type.
     *
     * @param type Le type de navire
     * @return Le navire créé
     */
    private Navire creerNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION:  return new PorteAvion();
            case CROISEUR: return new Croiseur();
            case CONTRE_TORPILLEUR: return new ContreTorpilleur();
            case SOUS_MARIN: return new SousMarin();
            case TORPILLEUR: return new Torpilleur();
            default: return new Torpilleur();
        }
    }

    /**
     * Subit un tir adverse.
     *
     * @param c La coordonnée ciblée
     * @param arme L'arme utilisée
     * @return Le résultat du tir
     */
    public ResultatTir subirTir(Coordonnee c, Arme arme) {
        return arme.utiliser(grille, c);
    }

    /**
     * Sélectionne une arme de l'inventaire.
     *
     * @param type Le type d'arme souhaité
     * @return L'arme ou null si pas de munitions
     */
    public Arme selectionnerArme(TypeArme type) {
        if (! inventaire.aMunition(type)) return null;

        switch (type) {
            case BOMBE: return new Bombe();
            case SONAR: return new Sonar();
            default: return new MissileStandard();
        }
    }

    /**
     * Consomme une munition de l'inventaire.
     *
     * @param type Le type d'arme consommée
     */
    public void consommerMunition(TypeArme type) {
        inventaire.consommerMunition(type);
    }

    /**
     * Ajoute une arme à l'inventaire (trouvée sur l'île).
     *
     * @param type Le type d'arme à ajouter
     */
    public void ajouterArme(TypeArme type) {
        inventaire.ajouterMunition(type);
    }

    /**
     * Choisit une cible selon la stratégie.
     *
     * @param grilleAdverse La grille adverse
     * @return La coordonnée choisie
     */
    public Coordonnee choisirCible(Grille grilleAdverse) {
        return strategie.choisirCible(grilleAdverse);
    }

    /**
     * Retourne le résultat d'un tir à la stratégie.
     *
     * @param c La coordonnée tirée
     * @param resultat Le résultat obtenu
     */
    public void retourTir(Coordonnee c, ResultatTir resultat) {
        if (strategie instanceof StrategieIntelligente) {
            ((StrategieIntelligente) strategie).retourTir(c, resultat);
        }
    }

    /**
     * Vérifie si le joueur a perdu (tous ses navires sont coulés).
     *
     * @return true si le joueur a perdu
     */
    public boolean aPerdu() {
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                EtatCase etat = grille.getCase(new Coordonnee(x, y)).getEtat();
                if (etat == EtatCase.NAV_INTACT || etat == EtatCase.NAV_TOUCHE) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Vérifie si le sous-marin est encore en vie (nécessaire pour le sonar).
     *
     * @return true si au moins un sous-marin est intact
     */
    public boolean aSousMarinVivant() {
        for (Navire navire :  navires) {
            if (navire instanceof SousMarin && ! navire.estCoule()) {
                return true;
            }
        }
        return false;
    }

    // ==================== GETTERS & SETTERS ====================

    public Grille getGrille() { return grille; }
    public String getNom() { return nom; }
    public Inventaire getInventaire() { return inventaire; }
    public int getStock(TypeArme type) { return inventaire.getStock(type); }
    public List<Navire> getNavires() { return navires; }
    public void setStrategie(StrategieTir strategie) { this.strategie = strategie; }
    public void ajouterNavire(Navire navire) { navires.add(navire); }
    public void viderNavires() { navires.clear(); }
}