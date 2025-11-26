package modele.navire;

public abstract class Navire {
    // Attributs
    private final int taille;      // Taille fixe du bateau (ex: 5)
    private int pointsDeVie;       // Vie restante (diminue quand touché)
    private final String nom;      // Nom pour l'affichage (ex: "Porte-Avion")

    // Constructeur
    public Navire(int taille, String nom) {
        this.taille = taille;
        this.nom = nom;
        this.pointsDeVie = taille; // Au début, la vie est égale à la taille
    }

    /**
     * Applique une blessure au navire.
     */
    public void recevoirDegat() {
        if (pointsDeVie > 0) {
            pointsDeVie--;
        }
    }

    /**
     * Vérifie si le navire est coulé.
     * @return true si les points de vie sont à 0.
     */
    public boolean estCoule() {
        return pointsDeVie <= 0;
    }

    // --- Getters ---

    public int getTaille() {
        return taille;
    }

    public String getNom() {
        return nom;
    }

    public int getPointsDeVie() {
        return pointsDeVie;
    }

    @Override
    public String toString() {
        return nom + " (" + pointsDeVie + "/" + taille + ")";
    }
}