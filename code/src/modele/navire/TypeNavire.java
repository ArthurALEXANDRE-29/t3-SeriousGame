package modele.navire;

public enum TypeNavire {
    PORTE_AVION(5),
    CROISEUR(4),
    CONTRE_TORPILLEUR(3),
    SOUS_MARIN(3),
    TORPILLEUR(2);

    private final int taille;

    TypeNavire(int taille) {
        this.taille = taille;
    }

    public int getTaille() {
        return taille;
    }
}