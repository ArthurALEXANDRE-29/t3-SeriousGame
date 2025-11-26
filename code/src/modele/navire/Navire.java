package modele.navire;

public abstract class Navire {
    int taille;
    boolean estCoule;

    public Navire(int taille) {
        this.taille = taille;
        this.estCoule = false;
    }

    public void toucher() {
        taille--;
        if (taille <= 0) {
            estCoule = true;
        }
    }

    public boolean estCoule() {
        return estCoule;
    }
}
