package modele.joueur;

import modele. Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu. Grille;
import modele.jeu.ResultatTir;

import java.util.Random;

/**
 * Stratégie de tir aléatoire (Niveau 1 de difficulté).
 * L'IA tire sur des cases au hasard, en évitant celles déjà visées.
 *
 * <p>Cette stratégie ne tient pas compte des résultats des tirs précédents
 * et ne cherche pas à couler un navire une fois qu'il est touché.</p>
 *
 * @version 1.0
 */
public class StrategieAleatoire implements StrategieTir {

    /** Générateur de nombres aléatoires */
    private final Random rand = new Random();

    /**
     * {@inheritDoc}
     *
     * <p>Choisit une case aléatoire parmi celles non encore visées.</p>
     */
    @Override
    public Coordonnee choisirCible(Grille grilleAdverse) {
        int taille = grilleAdverse.getTaille();
        int x, y;

        // Recherche une case non encore touchée
        do {
            x = rand.nextInt(taille);
            y = rand.nextInt(taille);
        } while (estDejaVisee(grilleAdverse, x, y));

        return new Coordonnee(x, y);
    }

    /**
     * {@inheritDoc}
     *
     * <p>La stratégie aléatoire ignore le résultat des tirs. </p>
     */
    @Override
    public void retourTir(Coordonnee c, ResultatTir resultat) {
        // L'IA aléatoire n'utilise pas le retour
    }

    /**
     * Vérifie si une case a déjà été visée.
     *
     * @param g La grille à vérifier
     * @param x Coordonnée X
     * @param y Coordonnée Y
     * @return true si la case a déjà reçu un tir
     */
    private boolean estDejaVisee(Grille g, int x, int y) {
        EtatCase etat = g.getCase(new Coordonnee(x, y)).getEtat();
        return etat == EtatCase.TIR_MANQUE
                || etat == EtatCase. NAV_TOUCHE
                || etat == EtatCase.NAV_COULE;
    }
}