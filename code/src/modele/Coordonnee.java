package modele;

import java.util.Objects;

/**
 * Objet de valeur immuable représentant une position (x, y).
 * Surcharge equals/hashCode pour être utilisé dans des HashMaps ou Listes.
 */
public class Coordonnee {
    private final int x;
    private final int y;

    public Coordonnee(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }

    public int getY() { return y; }

    @Override
    public boolean equals(Object autre)
    {
        if (autre instanceof Coordonnee autrePosition)
        {
            return this.x == autrePosition.getX() && this.y == autrePosition.getY();
        }
        return false;
    }

    @Override
    public int hashCode() {

        return Objects.hash(x, y);

    }

    public String toString()
    {
        return "(" + x + ", " + y + ")";
    }
}
