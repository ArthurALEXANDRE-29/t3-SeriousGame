package modele.joueur;

import modele. Coordonnee;
import modele.arme.TypeArme;
import modele.arme.Arme;
import modele.arme.MissileStandard;
import modele.arme.Bombe;
import modele.arme. Sonar;
import modele.jeu.Case;
import modele.jeu.ConfigurationJeu;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;
import modele.navire.*;
import modele. piege.Piege;
import modele.piege. Tornade;
import modele.piege.TrouNoir;

import java.util. ArrayList;
import java.util.List;
import java.util.Map;
import java. util.Random;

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

    public Inventaire getInventaire() {
        return this.inventaire;
    }

    /**
     * Configure le joueur pour le mode île :
     * - Active l'île sur la grille
     * - Retire les armes et pièges (on commence sans)
     */
    public void configurerModeIle() {
        grille.activerModeIle();
        // En mode île, on commence sans bombe ni sonar (on les trouve sur l'île adverse)
        inventaire.setStock(TypeArme.BOMBE, 0);
        inventaire. setStock(TypeArme.SONAR, 0);
    }

    public void placerFlotteAleatoire(ConfigurationJeu config) {
        viderNavires();
        grille.reinitialiser();

        // Réactiver le mode île si nécessaire après réinitialisation
        if (config. isModeIle()) {
            grille.activerModeIle();
        }

        Random rand = new Random();

        for (Map.Entry<TypeNavire, Integer> entry : config.getConfigNavires().entrySet()) {
            TypeNavire type = entry.getKey();
            int nombre = entry.getValue();

            for (int i = 0; i < nombre; i++) {
                Navire n = fabriqueNavire(type);
                boolean place = false;
                int essais = 0;
                while (! place && essais < 1000) {
                    int x = rand.nextInt(grille. getTaille());
                    int y = rand.nextInt(grille.getTaille());
                    boolean vertical = rand.nextBoolean();
                    place = grille.placerNavire(n, new Coordonnee(x, y), vertical);
                    essais++;
                }
                if (place) ajouterNavire(n);
            }
        }
    }

    public void placerFlotteAleatoire() {
        placerFlotteAleatoire(new ConfigurationJeu(grille.getTaille(), false));
    }

    private Navire fabriqueNavire(TypeNavire type) {
        switch (type) {
            case PORTE_AVION:  return new PorteAvion();
            case CROISEUR: return new Croiseur();
            case CONTRE_TORPILLEUR: return new ContreTorpilleur();
            case SOUS_MARIN: return new SousMarin();
            case TORPILLEUR: return new Torpilleur();
            default: return new Torpilleur();
        }
    }

    public void placerPiegesAleatoire() {
        Random rand = new Random();
        String[] types = {"TrouNoir", "Tornade"};
        for (String type : types) {
            boolean place = false;
            int essais = 0;
            while (!place && essais < 100) {
                int x = rand.nextInt(grille. getTaille());
                int y = rand. nextInt(grille.getTaille());
                Coordonnee c = new Coordonnee(x, y);
                Piege p = type.equals("TrouNoir") ? new TrouNoir(c) : new Tornade(c);
                place = grille.placerPiege(p, c);
                essais++;
            }
        }
    }

    public ResultatTir subirTir(Coordonnee c, Arme arme) {
        return arme.utiliser(this. grille, c);
    }

    public Arme selectionnerArme(TypeArme type) {
        if (! inventaire. aMunition(type)) return null;
        switch (type) {
            case BOMBE: return new Bombe();
            case SONAR: return new Sonar();
            case MISSILE:
            default: return new MissileStandard();
        }
    }

    public void consommerMunition(TypeArme type) {
        inventaire.consommerMunition(type);
    }

    /**
     * Ajoute une arme à l'inventaire (quand on la trouve sur l'île)
     */
    public void ajouterArme(TypeArme type) {
        inventaire.ajouterMunition(type);
    }

    public Grille getGrille() { return grille; }
    public String getNom() { return nom; }
    public int getStock(TypeArme type) { return inventaire.getStock(type); }
    public void setStrategie(StrategieTir strategie) { this.strategie = strategie; }
    public Coordonnee choisirCible(Grille grilleAdverse) { return strategie.choisirCible(grilleAdverse); }

    public void retourTir(Coordonnee c, ResultatTir resultat) {
        if (strategie instanceof StrategieIntelligente) {
            ((StrategieIntelligente) strategie).retourTir(c, resultat);
        }
    }

    public boolean aPerdu() {
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille. getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                if (c. getEtat() == EtatCase.NAV_INTACT || c.getEtat() == EtatCase.NAV_TOUCHE) return false;
            }
        }
        return true;
    }

    public boolean aSousMarinVivant() {
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                if (c.getContenu() instanceof SousMarin) {
                    if (! ((SousMarin) c.getContenu()).estCoule()) return true;
                }
            }
        }
        return false;
    }

    public void ajouterNavire(Navire navire) { this.navires.add(navire); }
    public List<Navire> getNavires() { return this.navires; }
    public void viderNavires() { this.navires. clear(); }
}