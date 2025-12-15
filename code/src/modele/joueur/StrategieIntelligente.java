package modele.joueur;

import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

import java.util.Stack;
import java.util.Random;

/**
 * IA Niveau 2 : Mode "Chasse et Cible".
 * - Tant qu'elle ne touche pas, elle tire au hasard.
 * - Dès qu'elle touche, elle empile les cases voisines (Haut, Bas, Gauche, Droite) pour les essayer.
 */
public class StrategieIntelligente implements StrategieTir {

    private Random rand = new Random();

    // Pile des cibles prioritaires (cases autour d'un navire touché)
    private Stack<Coordonnee> ciblesPrioritaires = new Stack<>();

    @Override
    public Coordonnee choisirCible(Grille grilleAdverse) {
        // 1. Si on a des cibles en mémoire (suite à une touche), on les essaie
        while (!ciblesPrioritaires.isEmpty()) {
            Coordonnee c = ciblesPrioritaires.pop();
            // On vérifie que la cible est valide et pas déjà tirée
            if (estTirable(grilleAdverse, c)) {
                return c;
            }
        }

        // 2. Sinon, tir aléatoire (Mode Chasse)
        int taille = grilleAdverse.getTaille();
        int x, y;
        Coordonnee c;
        do {
            x = rand.nextInt(taille);
            y = rand.nextInt(taille);
            c = new Coordonnee(x, y);
        } while (!estTirable(grilleAdverse, c));

        return c;
    }

    @Override
    public void retourTir(Coordonnee c, ResultatTir resultat) {
        // Si on a touché un navire, on ajoute les voisins à la liste des priorités
        if (resultat == ResultatTir.TOUCHE) {
            ajouterVoisins(c);
        }
        // Si on a coulé, on pourrait vider la pile si on est sûr d'avoir fini ce bateau,
        // mais pour l'instant on continue d'explorer la pile au cas où deux bateaux se touchent.
    }

    private void ajouterVoisins(Coordonnee c) {
        int x = c.getX();
        int y = c.getY();

        // On ajoute les 4 directions (l'ordre importe peu, ici : Haut, Bas, Gauche, Droite)
        ciblesPrioritaires.push(new Coordonnee(x, y - 1));
        ciblesPrioritaires.push(new Coordonnee(x, y + 1));
        ciblesPrioritaires.push(new Coordonnee(x - 1, y));
        ciblesPrioritaires.push(new Coordonnee(x + 1, y));
    }

    private boolean estTirable(Grille g, Coordonnee c) {
        if (!g.estDansGrille(c)) return false;

        EtatCase etat = g.getCase(c).getEtat();
        return etat != EtatCase.TIR_MANQUE &&
                etat != EtatCase.NAV_TOUCHE &&
                etat != EtatCase.NAV_COULE;
    }
}