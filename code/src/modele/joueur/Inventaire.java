package modele.joueur;

import java.util.HashMap;
import java.util.Map;
import modele.arme.TypeArme;

public class Inventaire {
    // On associe un Type d'arme à une quantité
    private Map<TypeArme, Integer> munitions;

    public Inventaire() {
        this.munitions = new HashMap<>();
        // Par défaut (Règles C1 et C2), on a 1 bombe et 1 sonar.
        // Le missile standard est infini (on ne le stocke pas ou on met -1).
        munitions.put(TypeArme.BOMBE, 1);
        munitions.put(TypeArme.SONAR, 1);
    }

    public boolean aMunition(TypeArme arme) {
        if (arme == TypeArme.MISSILE) return true; // Infini
        return munitions.getOrDefault(arme, 0) > 0;
    }

    public void consommerMunition(TypeArme arme) {
        if (arme == TypeArme.MISSILE) return; // Infini

        if (aMunition(arme)) {
            int stock = munitions.get(arme);
            munitions.put(arme, stock - 1);
        }
    }

    // Pour l'affichage dans la vue plus tard
    public int getStock(TypeArme arme) {
        if (arme == TypeArme.MISSILE) return 999;
        return munitions.getOrDefault(arme, 0);
    }
}