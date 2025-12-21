package modele.arme;

import java.util.Collections;
import java. util.List;
import modele. Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

/**
 * Missile standard : l'arme de base du jeu.
 * Touche uniquement la case ciblée.
 *
 * <p>Cette arme est disponible en quantité illimitée pour tous les joueurs. </p>
 *
 * @version 1.0
 */
public class MissileStandard implements Arme {

    /**
     * {@inheritDoc}
     *
     * @return Une liste contenant uniquement la case ciblée
     */
    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        return Collections.singletonList(cible);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Délègue le tir à la grille cible.</p>
     */
    @Override
    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        return g.recevoirTir(cible);
    }
}