package modele;

public class Coordonnee {
    private int x;
    private int y;

    public Coordonnee(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    public int getX()
    {
        return x;
    }

    public int getY()
    {
        return y;
    }

    public boolean equals(Object autre)
    {
        if (autre instanceof Coordonnee autrePosition)
        {
            return this.x == autrePosition.getX() && this.y == autrePosition.getY();
        }
        return false;
    }

    public String toString()
    {
        return "(" + x + ", " + y + ")";
    }
}
