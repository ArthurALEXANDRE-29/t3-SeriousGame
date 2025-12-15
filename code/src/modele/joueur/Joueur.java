package modele.joueur;

import modele.*;
import modele.arme.TypeArme;
import modele.arme.Arme;
import modele.arme.MissileStandard;
import modele.arme.Bombe;
import modele.arme.Sonar;
import modele.jeu.Case;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;
import modele.navire.*;
import modele.piege.Piege;
import modele.piege.Tornade;
import modele.piege.TrouNoir;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Joueur {
    private String nom;
    private Grille grille;
    private Inventaire inventaire;

    // Attributs issus de la fusion
    private List<Navire> navires;  // Pour suivre la flotte (Fichier 1)
    private StrategieTir strategie; // Pour l'IA (Fichier 2)

    public Joueur(String nom, int tailleGrille) {
        this.nom = nom;
        this.grille = new Grille(tailleGrille);
        this.inventaire = new Inventaire();

        // Initialisation fusionnée
        this.navires = new ArrayList<>();
        this.strategie = new StrategieAleatoire(); // Stratégie par défaut
    }

    /**
     * Place automatiquement tous les navires de façon aléatoire.
     * Met également à jour la liste des navires (Version Fichier 1).
     */
    public void placerFlotteAleatoire() {
        // Liste des navires à placer (Règles officielles)
        Navire[] flotte = {
                new PorteAvion(),
                new Croiseur(),
                new ContreTorpilleur(),
                new SousMarin(),
                new Torpilleur()
        };

        Random rand = new Random();
        int taille = grille.getTaille();

        for (Navire n : flotte) {
            boolean place = false;
            while (!place) {
                int x = rand.nextInt(taille);
                int y = rand.nextInt(taille);
                boolean vertical = rand.nextBoolean();

                place = grille.placerNavire(n, new Coordonnee(x, y), vertical);
                if (place) {
                    navires.add(n);  // Ajout à la liste (Spécifique Fichier 1)
                }
            }
        }
    }

    // --- PLACEMENT DES PIÈGES ---
    public void placerPiegesAleatoire() {
        Random rand = new Random();
        int taille = grille.getTaille();

        // Liste des types de pièges à placer
        String[] typesPieges = { "TrouNoir", "Tornade" };

        for (String type : typesPieges) {
            boolean place = false;
            while (! place) {
                int x = rand.nextInt(taille);
                int y = rand.nextInt(taille);
                Coordonnee c = new Coordonnee(x, y);

                // On crée le piège AVEC sa coordonnée
                Piege p;
                if (type.equals("TrouNoir")) {
                    p = new TrouNoir(c);
                } else {
                    p = new Tornade(c);
                }

                place = grille.placerPiege(p, c);
            }
        }
    }

    /**
     * Subit un tir de l'adversaire sur sa propre grille.
     */
    public ResultatTir subirTir(Coordonnee c, Arme arme) {
        return arme.utiliser(this.grille, c);
    }

    /**
     * Choisit une arme dans l'inventaire et renvoie l'objet Arme correspondant.
     * C'est ici qu'on vérifie si on a le droit de tirer.
     */
    public Arme selectionnerArme(TypeArme type) {
        // 1. Vérifie les munitions
        if (!inventaire.aMunition(type)) {
            return null;
        }

        // 2. Retourne la bonne arme
        switch (type) {
            case BOMBE:
                return new Bombe();
            case SONAR:
                return new Sonar();
            case MISSILE:
            default:
                return new MissileStandard();
        }
    }

    public void consommerMunition(TypeArme type) {
        inventaire.consommerMunition(type);
    }

    public Grille getGrille() { return grille; }
    public String getNom() { return nom; }
    public int getStock(TypeArme type) {
        return inventaire.getStock(type);
    }

    // --- GESTION DE LA STRATÉGIE (IA) - Fichier 2 ---

    public void setStrategie(StrategieTir strategie) {
        this.strategie = strategie;
    }

    public Coordonnee choisirCible(Grille grilleAdverse) {
        return strategie.choisirCible(grilleAdverse);
    }

    public void retourTir(Coordonnee c, ResultatTir resultat) {
        // Certaines stratégies intelligentes ont besoin de connaître le résultat du tir précédent
        // (Méthode supposée exister dans l'interface StrategieTir ou ajoutée ici par sécurité)
        if (strategie instanceof StrategieIntelligente) {
            // ((StrategieIntelligente) strategie).retourTir(c, resultat);
            // Note: Décommentez ou adaptez selon votre interface StrategieTir
        }
    }

    // --- VERIFICATIONS FIN DE PARTIE ---

    // Vérifie si le joueur a perdu (tous navires coulés)
    public boolean aPerdu() {
        // On parcourt la grille pour voir s'il reste des morceaux de navires non coulés
        for(int x=0; x<grille.getTaille(); x++) {
            for(int y=0; y<grille.getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                // S'il reste au moins une case de navire intact ou juste touché (pas coulé)
                if (c.getEtat() == EtatCase.NAV_INTACT || c.getEtat() == EtatCase.NAV_TOUCHE) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Vérifie si le sous-marin du joueur est encore en vie.
     * Nécessaire pour utiliser le sonar (règle C2).
     */
    public boolean aSousMarinVivant() {
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                Case c = grille.getCase(new Coordonnee(x, y));
                if (c.getContenu() instanceof SousMarin) {
                    SousMarin sm = (SousMarin) c.getContenu();
                    if (! sm.estCoule()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // --- GESTION LISTE NAVIRES (Placement Manuel) - Fichier 1 ---

    /**
     * Ajoute un navire à la liste des navires du joueur
     */
    public void ajouterNavire(Navire navire) {
        this.navires.add(navire);
    }

    /**
     * Retourne la liste des navires du joueur
     */
    public List<Navire> getNavires() {
        return this.navires;
    }

    /**
     * Vide la liste des navires (pour réinitialisation)
     */
    public void viderNavires() {
        this.navires.clear();
    }
}