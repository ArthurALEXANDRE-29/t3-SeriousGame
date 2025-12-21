package modele.joueur;

import modele.arme. TypeArme;
import java.util.HashMap;
import java. util.Map;

public class Inventaire {
    private Map<TypeArme, Integer> stocks;

    public Inventaire() {
        stocks = new HashMap<>();
        // Valeurs par défaut
        stocks. put(TypeArme.MISSILE, Integer.MAX_VALUE); // Missiles illimités
        stocks.put(TypeArme.BOMBE, 1);
        stocks.put(TypeArme. SONAR, 1);
    }

    public boolean aMunition(TypeArme type) {
        return stocks.getOrDefault(type, 0) > 0;
    }

    public void consommerMunition(TypeArme type) {
        if (type == TypeArme. MISSILE) return; // Missiles illimités
        int stock = stocks.getOrDefault(type, 0);
        if (stock > 0) {
            stocks.put(type, stock - 1);
        }
    }

    public int getStock(TypeArme type) {
        if (type == TypeArme.MISSILE) return Integer.MAX_VALUE;
        return stocks.getOrDefault(type, 0);
    }

    public void setStock(TypeArme type, int quantite) {
        stocks.put(type, quantite);
    }

    /**
     * Ajoute une munition à l'inventaire (quand on trouve une arme sur l'île)
     */
    public void ajouterMunition(TypeArme type) {
        if (type == TypeArme.MISSILE) return;
        int stock = stocks.getOrDefault(type, 0);
        stocks.put(type, stock + 1);
    }
}