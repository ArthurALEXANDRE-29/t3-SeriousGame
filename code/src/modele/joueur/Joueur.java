package modele.joueur;

import modele.Coordonnee;
import modele.arme.TypeArme;
import modele.arme.Arme;
import modele.arme.MissileStandard;
import modele.arme.Bombe;
import modele.arme.Sonar;
import modele.jeu.Case;
import modele.jeu.ConfigurationJeu; // Nécessaire pour D2
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;
import modele.navire.*;
import modele.piege.Piege;
import modele.piege.Tornade;
import modele.piege.TrouNoir;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Joueur {
    private String nom;
    private Grille grille;
    private Inventaire inventaire;

    private List<Navire> navires;
    private StrategieTir strategie;

    public Joueur(String nom, int tailleGrille) {
        this.nom = nom;
        this.grille = new Grille(tailleGrille);
        this.inventaire = new Inventaire();
        this.navires = new ArrayList<>();
        this.strategie = new StrategieAleatoire();
    }

    /**
     * MODIFICATION D2 : Place la flotte en fonction de la configuration choisie.
     * Correction : La logique aléatoire est faite ici directement.
     */
    public void placerFlotteAleatoire(ConfigurationJeu config) {
        viderNavires();
        grille.reinitialiser();

        Random rand = new Random();

        // On parcourt la configuration (ex: Porte-Avion -> 2, Croiseur -> 0...)
        for (Map.Entry<TypeNavire, Integer> entry : config.getConfigNavires().entrySet()) {
            TypeNavire type = entry.getKey();
            int nombre = entry.getValue();

            for (int i = 0; i < nombre; i++) {
                Navire n = fabriqueNavire(type);
                boolean place = false;
                int essais = 0;

                while (!place && essais < 1000) {
                    // --- Logique de placement aléatoire ---
                    int x = rand.nextInt(grille.getTaille());
                    int y = rand.nextInt(grille.getTaille());
                    boolean vertical = rand.nextBoolean(); // Orientation au hasard

                    place = grille.placerNavire(n, new Coordonnee(x, y), vertical);
                    essais++;
                }

                if (place) {
                    ajouterNavire(n);
                } else {
                    System.err.println("Impossible de placer " + type + " après " + essais + " essais.");
                }
            }
        }
    }

    /**
     * Ancienne méthode (garde la compatibilité si besoin, ou pour debug)
     */
    public void placerFlotteAleatoire() {
        // Configuration par défaut : 1 de chaque
        ConfigurationJeu configDefaut = new ConfigurationJeu(grille.getTaille(), false);
        placerFlotteAleatoire(configDefaut);
    }

    /**
     * Méthode helper pour créer les instances de navires selon le type.
     */
    private Navire fabriqueNavire(TypeNavire type) {
        switch(type) {
            case PORTE_AVION: return new PorteAvion();
            case CROISEUR: return new Croiseur();
            case CONTRE_TORPILLEUR: return new ContreTorpilleur();
            case SOUS_MARIN: return new SousMarin();
            case TORPILLEUR: return new Torpilleur();
            default: return new Torpilleur();
        }
    }

    // --- PLACEMENT DES PIÈGES ---
    public void placerPiegesAleatoire() {
        Random rand = new Random();
        int taille = grille.getTaille();
        String[] typesPieges = { "TrouNoir", "Tornade" };

        for (String type : typesPieges) {
            boolean place = false;
            int essais = 0;
            while (!place && essais < 100) {
                int x = rand.nextInt(taille);
                int y = rand.nextInt(taille);
                Coordonnee c = new Coordonnee(x, y);

                Piege p = type.equals("TrouNoir") ? new TrouNoir(c) : new Tornade(c);
                place = grille.placerPiege(p, c);
                essais++;
            }
        }
    }

    // --- RESTE DU CODE (Tirs, Armes, Getters) ---

    public ResultatTir subirTir(Coordonnee c, Arme arme) {
        return arme.utiliser(this.grille, c);
    }

    public Arme selectionnerArme(TypeArme type) {
        if (!inventaire.aMunition(type)) return null;
        switch (type) {
            case BOMBE: return new Bombe();
            case SONAR: return new Sonar();
            case MISSILE: default: return new MissileStandard();
        }
    }

    public void consommerMunition(TypeArme type) {
        inventaire.consommerMunition(type);
    }

    public Grille getGrille() { return grille; }
    public String getNom() { return nom; }
    public int getStock(TypeArme type) { return inventaire.getStock(type); }

    public void setStrategie(StrategieTir strategie) { this.strategie = strategie; }
    public Coordonnee choisirCible(Grille grilleAdverse) { return strategie.choisirCible(grilleAdverse); }

    public void retourTir(Coordonnee c, ResultatTir resultat) {
        if (strategie instanceof StrategieIntelligente) {
            // Si votre StrategieIntelligente a cette méthode, décommentez :
            ((StrategieIntelligente) strategie).retourTir(c, resultat);
        }
    }

    public boolean aPerdu() {
        for(int x=0; x<grille.getTaille(); x++) {
            for(int y=0; y<grille.getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                if (c.getEtat() == EtatCase.NAV_INTACT || c.getEtat() == EtatCase.NAV_TOUCHE) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean aSousMarinVivant() {
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                if (c.getContenu() instanceof SousMarin) {
                    SousMarin sm = (SousMarin) c.getContenu();
                    if (! sm.estCoule()) return true;
                }
            }
        }
        return false;
    }

    public void ajouterNavire(Navire navire) { this.navires.add(navire); }
    public List<Navire> getNavires() { return this.navires; }
    public void viderNavires() { this.navires.clear(); }
}