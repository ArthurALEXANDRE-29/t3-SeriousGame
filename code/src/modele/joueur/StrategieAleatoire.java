package modele.joueur;

import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;
import java.util.Random;

public class StrategieAleatoire implements StrategieTir {

    private Random rand = new Random();

    @Override
    public Coordonnee choisirCible(Grille grilleAdverse) {
        int taille = grilleAdverse.getTaille();
        int x, y;

        // On cherche une case qui n'a pas encore été touchée
        do {
            x = rand.nextInt(taille);
            y = rand.nextInt(taille);
        } while (estDejaVisee(grilleAdverse, x, y));

        return new Coordonnee(x, y);
    }

    @Override
    public void retourTir(Coordonnee c, ResultatTir resultat) {
        // L'IA aléatoire s'en blc du résultat
    }

    private boolean estDejaVisee(Grille g, int x, int y) {
        EtatCase etat = g.getCase(new Coordonnee(x, y)).getEtat();
        return etat == EtatCase.TIR_MANQUE || etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE;
    }
}