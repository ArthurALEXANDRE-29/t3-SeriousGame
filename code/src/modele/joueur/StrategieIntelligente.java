package modele.joueur;

import modele. Coordonnee;
import modele. jeu.EtatCase;
import modele.jeu. Grille;
import modele.jeu.ResultatTir;

import java.util.Stack;
import java.util. Random;

/**
 * Stratégie de tir intelligente "Chasse et Cible" (Niveau 2 de difficulté).
 *
 * <p>Fonctionnement :
 * <ul>
 *   <li><b>Mode Chasse</b> : tire au hasard tant qu'aucun navire n'est touché</li>
 *   <li><b>Mode Cible</b> : dès qu'un navire est touché, explore les cases voisines
 *       (haut, bas, gauche, droite) pour le couler</li>
 * </ul>
 * </p>
 *
 * <p>Utilise une pile pour mémoriser les cibles prioritaires à explorer.</p>
 *
 * @version 1.0
 */
public class StrategieIntelligente implements StrategieTir {

    /** Générateur de nombres aléatoires */
    private final Random rand = new Random();

    /** Pile des cibles prioritaires (cases autour d'un navire touché) */
    private final Stack<Coordonnee> ciblesPrioritaires = new Stack<>();

    /**
     * {@inheritDoc}
     *
     * <p>Priorité aux cibles mémorisées, sinon tir aléatoire.</p>
     */
    @Override
    public Coordonnee choisirCible(Grille grilleAdverse) {
        // Mode Cible : essayer les cases prioritaires
        while (!ciblesPrioritaires.isEmpty()) {
            Coordonnee c = ciblesPrioritaires.pop();
            if (estTirable(grilleAdverse, c)) {
                return c;
            }
        }

        // Mode Chasse : tir aléatoire
        int taille = grilleAdverse.getTaille();
        Coordonnee c;
        do {
            int x = rand.nextInt(taille);
            int y = rand.nextInt(taille);
            c = new Coordonnee(x, y);
        } while (! estTirable(grilleAdverse, c));

        return c;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Si un navire est touché, ajoute les cases voisines à la pile des priorités.</p>
     */
    @Override
    public void retourTir(Coordonnee c, ResultatTir resultat) {
        if (resultat == ResultatTir. TOUCHE) {
            ajouterVoisins(c);
        }
        // Note : on pourrait vider la pile si COULE, mais on continue
        // au cas où deux bateaux seraient adjacents
    }

    /**
     * Ajoute les 4 cases voisines (haut, bas, gauche, droite) à la pile.
     *
     * @param c La coordonnée centrale
     */
    private void ajouterVoisins(Coordonnee c) {
        int x = c.getX();
        int y = c.getY();

        ciblesPrioritaires.push(new Coordonnee(x, y - 1)); // Haut
        ciblesPrioritaires.push(new Coordonnee(x, y + 1)); // Bas
        ciblesPrioritaires.push(new Coordonnee(x - 1, y)); // Gauche
        ciblesPrioritaires. push(new Coordonnee(x + 1, y)); // Droite
    }

    /**
     * Vérifie si une case peut être ciblée.
     * Une case est tirable si elle est dans la grille et n'a pas encore été touchée.
     *
     * @param g La grille
     * @param c Les coordonnées à vérifier
     * @return true si la case peut être ciblée
     */
    private boolean estTirable(Grille g, Coordonnee c) {
        if (! g.estDansGrille(c)) {
            return false;
        }

        EtatCase etat = g.getCase(c).getEtat();
        return etat != EtatCase.TIR_MANQUE
                && etat != EtatCase. NAV_TOUCHE
                && etat != EtatCase.NAV_COULE;
    }
}