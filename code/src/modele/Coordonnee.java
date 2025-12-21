package modele;

import java.util.Objects;

/**
 * Objet de valeur immuable représentant une position (x, y) sur la grille.
 * Cette classe est thread-safe grâce à son immuabilité.
 *
 * <p>Surcharge {@code equals()} et {@code hashCode()} pour permettre
 * l'utilisation dans des collections (HashMap, HashSet, etc.).</p>
 *
 * @version 1.0
 */
public class Coordonnee {

    /** Coordonnée X (colonne) */
    private final int x;

    /** Coordonnée Y (ligne) */
    private final int y;

    /**
     * Constructeur d'une coordonnée.
     *
     * @param x La coordonnée X (colonne, 0-indexé)
     * @param y La coordonnée Y (ligne, 0-indexé)
     */
    public Coordonnee(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Retourne la coordonnée X.
     *
     * @return La valeur X (colonne)
     */
    public int getX() {
        return x;
    }

    /**
     * Retourne la coordonnée Y.
     *
     * @return La valeur Y (ligne)
     */
    public int getY() {
        return y;
    }

    /**
     * Compare cette coordonnée avec un autre objet.
     * Deux coordonnées sont égales si elles ont les mêmes valeurs X et Y.
     *
     * @param autre L'objet à comparer
     * @return true si les coordonnées sont identiques
     */
    @Override
    public boolean equals(Object autre) {
        if (autre instanceof Coordonnee autrePosition) {
            return this.x == autrePosition.getX() && this.y == autrePosition.getY();
        }
        return false;
    }

    /**
     * Calcule le code de hachage de la coordonnée.
     * Cohérent avec {@code equals()}.
     *
     * @return Le code de hachage
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    /**
     * Retourne une représentation textuelle de la coordonnée.
     * Format :  "(x, y)"
     *
     * @return La chaîne représentant la coordonnée
     */
    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}