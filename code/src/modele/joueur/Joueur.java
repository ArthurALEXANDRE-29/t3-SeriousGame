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

import java.util.Random;

public class Joueur {
    private String nom;
    private Grille grille;
    private Inventaire inventaire;


    public Joueur(String nom, int tailleGrille) {
        this.nom = nom;
        this.grille = new Grille(tailleGrille);
        this.inventaire = new Inventaire();
    }

    /**
     * Place automatiquement tous les navires de façon aléatoire.
     * Utile pour l'IA (D3) et le placement auto du joueur (D4 Niv 2).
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
            }
        }
    }

    // --- PLACEMENT DES PIÈGES ---
    public void placerPiegesAleatoire() {
        // On place 1 Trou Noir et 1 Tornade
        Piege[] pieges = { new TrouNoir(), new Tornade() };
        Random rand = new Random();
        int taille = grille.getTaille();

        for (Piege p : pieges) {
            boolean place = false;
            while (!place) {
                int x = rand.nextInt(taille);
                int y = rand.nextInt(taille);
                Coordonnee c = new Coordonnee(x, y);
                // On utilise la méthode placerPiege de la grille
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

    // Vérifie si le joueur a perdu (tous navires coulés)
    public boolean aPerdu() {
        // On parcourt la grille pour voir s'il reste des morceaux de navires non coulés
        // Une méthode plus optimisée serait de garder une liste de navires vivants.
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
}