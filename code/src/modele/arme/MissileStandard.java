package modele.arme;

import java.util.Collections;
import java.util.List;
import modele.Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

public class MissileStandard implements Arme {

    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        // Le missile ne touche que la case visée
        return Collections.singletonList(cible);
    }

    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        // Délègue simplement le tir à la grille
        return g.recevoirTir(cible);
    }
}