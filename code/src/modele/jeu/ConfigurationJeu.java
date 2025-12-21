package modele. jeu;

import modele.navire.TypeNavire;
import java.util.EnumMap;
import java.util.Map;

/**
 * Configuration d'une partie de bataille navale.
 * Stocke les paramètres choisis par le joueur :  taille de grille, mode île, nombre de navires.
 *
 * @version 1.0
 */
public class ConfigurationJeu {

    private final int tailleGrille;
    private final boolean modeIle;
    private final Map<TypeNavire, Integer> nbNavires;

    /**
     * Constructeur de la configuration.
     *
     * @param tailleGrille Taille de la grille (6-10)
     * @param modeIle true pour activer le mode île
     */
    public ConfigurationJeu(int tailleGrille, boolean modeIle) {
        this.tailleGrille = tailleGrille;
        this.modeIle = modeIle;
        this.nbNavires = new EnumMap<>(TypeNavire. class);

        // Initialisation par défaut (1 de chaque)
        for (TypeNavire type : TypeNavire. values()) {
            nbNavires.put(type, 1);
        }
    }

    /**
     * Définit le nombre de navires d'un type.
     *
     * @param type Le type de navire
     * @param nombre Le nombre (0-3)
     */
    public void setNbNavire(TypeNavire type, int nombre) {
        nbNavires.put(type, Math.max(0, nombre));
    }

    /**
     * Récupère le nombre de navires d'un type.
     *
     * @param type Le type de navire
     * @return Le nombre configuré
     */
    public int getNbNavire(TypeNavire type) {
        return nbNavires.getOrDefault(type, 0);
    }

    public int getTailleGrille() { return tailleGrille; }
    public boolean isModeIle() { return modeIle; }

    /**
     * Retourne une copie de la configuration des navires.
     *
     * @return Map des types de navires et leurs quantités
     */
    public Map<TypeNavire, Integer> getConfigNavires() {
        return new EnumMap<>(nbNavires);
    }
}