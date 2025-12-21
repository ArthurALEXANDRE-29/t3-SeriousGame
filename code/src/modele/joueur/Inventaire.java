package modele.joueur;

import modele.arme.TypeArme;
import java.util.EnumMap;
import java.util.Map;

/**
 * Gère l'inventaire des armes d'un joueur.
 * Les missiles sont illimités, les autres armes ont un stock limité.
 *
 * @version 1.0
 */
public class Inventaire {

    private final Map<TypeArme, Integer> stocks;

    /**
     * Constructeur avec valeurs par défaut.
     * Missiles illimités, 1 bombe, 1 sonar.
     */
    public Inventaire() {
        stocks = new EnumMap<>(TypeArme.class);
        stocks.put(TypeArme.MISSILE, Integer.MAX_VALUE);
        stocks.put(TypeArme.BOMBE, 1);
        stocks.put(TypeArme.SONAR, 1);
    }

    /**
     * Vérifie si une munition est disponible.
     *
     * @param type Le type d'arme
     * @return true si au moins 1 munition disponible
     */
    public boolean aMunition(TypeArme type) {
        return getStock(type) > 0;
    }

    /**
     * Consomme une munition.
     *
     * @param type Le type d'arme à consommer
     */
    public void consommerMunition(TypeArme type) {
        if (type == TypeArme. MISSILE) return;
        int stock = getStock(type);
        if (stock > 0) {
            stocks.put(type, stock - 1);
        }
    }

    /**
     * Ajoute une munition (quand on trouve une arme sur l'île).
     *
     * @param type Le type d'arme à ajouter
     */
    public void ajouterMunition(TypeArme type) {
        if (type == TypeArme.MISSILE) return;
        stocks.put(type, getStock(type) + 1);
    }

    /**
     * Récupère le stock d'une arme.
     *
     * @param type Le type d'arme
     * @return Le nombre de munitions
     */
    public int getStock(TypeArme type) {
        if (type == TypeArme.MISSILE) return Integer.MAX_VALUE;
        return stocks.getOrDefault(type, 0);
    }

    /**
     * Définit le stock d'une arme.
     *
     * @param type Le type d'arme
     * @param quantite La nouvelle quantité
     */
    public void setStock(TypeArme type, int quantite) {
        stocks.put(type, quantite);
    }
}