package modele.joueur;

import modele.jeu.Grille;
import modele.navire.*;
import java.util.ArrayList;
import java.util.List;

public abstract class Joueur {
    protected String nom;
    protected Grille grille;
    protected List<Navire> flotte;

    public Joueur(String nom) {
        this.nom = nom;
        this.grille = new Grille(); // Le joueur possède sa propre grille
        this.flotte = new ArrayList<>();
        creerFlotte(); // On fabrique les 5 bateaux
    }

    /**
     * Crée les 5 navires réglementaires (Règle B)
     */
    private void creerFlotte() {
        flotte.add(new PorteAvion());      // 5 cases
        flotte.add(new Croiseur());        // 4 cases
        flotte.add(new ContreTorpilleur());// 3 cases
        flotte.add(new SousMarin());       // 3 cases
        flotte.add(new Torpilleur());      // 2 cases
    }

    /**
     * Méthode abstraite : chaque type de joueur (Humain/Ordi)
     * placera ses bateaux différemment.
     */
    public abstract void placerFlotteDebut();

    /**
     * Vérifie si le joueur a perdu (tous les bateaux coulés).
     */
    public boolean aPerdu() {
        for (Navire n : flotte) {
            if (!n.estCoule()) {
                return false; // Il reste au moins un survivant
            }
        }
        return true;
    }

    // --- Getters ---
    public Grille getGrille() { return grille; }
    public String getNom() { return nom; }
    public List<Navire> getFlotte() { return flotte; }
}