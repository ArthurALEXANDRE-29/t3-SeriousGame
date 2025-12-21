package modele.arme;

import java.util.ArrayList;
import java. util.List;
import modele. Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

/**
 * Bombe : arme de zone selon la règle C1.
 *
 * <p>Touche la case ciblée ainsi que les 4 cases adjacentes (forme de croix +) :
 * <pre>
 *     +
 *   + o +
 *     +
 * </pre>
 * </p>
 *
 * <p>Chaque joueur possède une bombe à usage unique par défaut.</p>
 *
 * @version 1.0
 */
public class Bombe implements Arme {

    /**
     * {@inheritDoc}
     *
     * @return Les 5 cases en croix (centre + 4 voisins)
     */
    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        List<Coordonnee> zone = new ArrayList<>();
        int x = cible.getX();
        int y = cible. getY();

        // Centre
        ajouterSiValide(zone, x, y, tailleGrille);
        // Voisins (Haut, Bas, Gauche, Droite)
        ajouterSiValide(zone, x + 1, y, tailleGrille);
        ajouterSiValide(zone, x - 1, y, tailleGrille);
        ajouterSiValide(zone, x, y + 1, tailleGrille);
        ajouterSiValide(zone, x, y - 1, tailleGrille);

        return zone;
    }

    /**
     * Ajoute une coordonnée à la liste si elle est dans les limites de la grille.
     *
     * @param zone La liste des coordonnées
     * @param x Coordonnée X
     * @param y Coordonnée Y
     * @param taille La taille de la grille
     */
    private void ajouterSiValide(List<Coordonnee> zone, int x, int y, int taille) {
        if (x >= 0 && x < taille && y >= 0 && y < taille) {
            zone. add(new Coordonnee(x, y));
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Tire sur toutes les cases de la zone d'impact.
     * Retourne le meilleur résultat obtenu (COULE > TOUCHE > MANQUE).</p>
     */
    @Override
    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        List<Coordonnee> impact = getZoneImpact(cible, g.getTaille());
        ResultatTir meilleurResultat = ResultatTir. MANQUE;

        for (Coordonnee c : impact) {
            ResultatTir res = g.recevoirTir(c);

            // Priorité :  COULE > TOUCHE > MANQUE
            if (res == ResultatTir.COULE) {
                meilleurResultat = ResultatTir. COULE;
            } else if (res == ResultatTir.TOUCHE && meilleurResultat != ResultatTir. COULE) {
                meilleurResultat = ResultatTir.TOUCHE;
            }
        }
        return meilleurResultat;
    }
}