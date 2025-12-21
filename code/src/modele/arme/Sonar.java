package modele. arme;

import java.util.ArrayList;
import java. util.List;
import modele. Coordonnee;
import modele.jeu.Grille;
import modele.jeu.Case;
import modele.jeu.ResultatTir;

/**
 * Sonar : arme de détection selon la règle C2.
 *
 * <p>Permet de détecter le nombre de cases occupées par des navires dans une zone 3x3 :
 * <pre>
 *   + + +
 *   + o +
 *   + + +
 * </pre>
 * </p>
 *
 * <p>Caractéristiques :
 * <ul>
 *   <li>N'inflige aucun dégât</li>
 *   <li>N'indique pas la position exacte des navires</li>
 *   <li>Ne peut pas être utilisé si le sous-marin est détruit</li>
 *   <li>Chaque joueur possède un sonar à usage unique par défaut</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public class Sonar implements Arme {

    /**
     * {@inheritDoc}
     *
     * @return Les 9 cases du carré 3x3 centré sur la cible
     */
    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        List<Coordonnee> zone = new ArrayList<>();
        int cx = cible.getX();
        int cy = cible. getY();

        // Carré 3x3 centré sur la cible
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int y = cy - 1; y <= cy + 1; y++) {
                if (x >= 0 && x < tailleGrille && y >= 0 && y < tailleGrille) {
                    zone.add(new Coordonnee(x, y));
                }
            }
        }
        return zone;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Le sonar ne modifie pas la grille.  Retourne toujours MANQUE.
     * Le nombre de détections doit être récupéré via {@link #sonder(Grille, Coordonnee)}.</p>
     */
    @Override
    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        int detecte = sonder(g, cible);
        System.out.println(">>> SONAR ACTIVÉ :  " + detecte + " case(s) de navire détectée(s) dans la zone !");
        return ResultatTir.MANQUE;
    }

    /**
     * Sonde la zone autour de la cible pour détecter les navires.
     *
     * <p>Compte toutes les cases contenant un élément (navire ou piège),
     * conformément à la règle C2 qui stipule que le sonar détecte aussi les trous noirs.</p>
     *
     * @param g La grille à sonder
     * @param cible Le centre de la zone de sondage
     * @return Le nombre de cases occupées dans la zone 3x3
     */
    public int sonder(Grille g, Coordonnee cible) {
        List<Coordonnee> zone = getZoneImpact(cible, g. getTaille());
        int compteur = 0;

        for (Coordonnee c :  zone) {
            Case laCase = g.getCase(c);
            if (laCase.getContenu() != null) {
                compteur++;
            }
        }
        return compteur;
    }
}