package modele.jeu;

import modele.navire.TypeNavire;
import java.util.HashMap;
import java.util.Map;

public class ConfigurationJeu {
    private int tailleGrille;
    private boolean modeIle;
    private Map<TypeNavire, Integer> nbNavires;

    public ConfigurationJeu(int tailleGrille, boolean modeIle) {
        this.tailleGrille = tailleGrille;
        this.modeIle = modeIle;
        this.nbNavires = new HashMap<>();

        // Initialisation par défaut (1 de chaque)
        for (TypeNavire type : TypeNavire.values()) {
            nbNavires.put(type, 1);
        }
    }

    public void setNbNavire(TypeNavire type, int nombre) {
        if (nombre < 0) nombre = 0;
        nbNavires.put(type, nombre);
    }

    public int getNbNavire(TypeNavire type) {
        return nbNavires.getOrDefault(type, 0);
    }

    public int getTailleGrille() { return tailleGrille; }
    public boolean isModeIle() { return modeIle; }

    // Retourne une copie de la configuration des navires
    public Map<TypeNavire, Integer> getConfigNavires() {
        return new HashMap<>(nbNavires);
    }
}