package modele.arme;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele.jeu.Grille;
import modele.jeu.Case;
import modele.jeu.ResultatTir;
import modele.navire.Navire;

public class Sonar implements Arme {

    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        List<Coordonnee> zone = new ArrayList<>();
        int cx = cible.getX();
        int cy = cible.getY();

        // Carré de 3x3 centré sur la cible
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
     * Le sonar ne tire pas (pas de dégâts).
     * Il retourne MANQUE car il ne modifie pas la grille.
     * Le résultat (le nombre trouvé) doit être récupéré via la méthode sonder().
     */
    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        int detecte = sonder(g, cible);
        // Pour le mode console (Niveau 1), on affiche le résultat ici
        System.out.println(">>> SONAR ACTIVÉ : " + detecte + " case(s) de navire détectée(s) dans la zone !");

        return ResultatTir.MANQUE;
    }

    /**
     * Méthode spécifique au Sonar pour récupérer le nombre de cases occupées.
     * Sera appelée par l'interface graphique plus tard.
     */
    public int sonder(Grille g, Coordonnee cible) {
        List<Coordonnee> zone = getZoneImpact(cible, g.getTaille());
        int compteur = 0;

        for (Coordonnee c : zone) {
            Case laCase = g.getCase(c);
            // Selon la règle C2 et C3 : le sonar détecte les Navires et les Trous Noirs
            // Ici on vérifie s'il y a un contenu (Navire ou Piège)
            if (laCase.getContenu() != null) {
                // Attention : Le sonar détecte-t-il les bateaux déjà coulés ?
                // Souvent oui, le métal est toujours là. Ici on compte tout contenu non null.
                compteur++;
            }
        }
        return compteur;
    }
}