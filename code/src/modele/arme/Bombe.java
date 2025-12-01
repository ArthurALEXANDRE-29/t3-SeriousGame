package modele.arme;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

public class Bombe implements Arme {

    @Override
    public List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille) {
        List<Coordonnee> zone = new ArrayList<>();
        int x = cible.getX();
        int y = cible.getY();

        // Ajoute le centre
        ajouterSiValide(zone, x, y, tailleGrille);
        // Ajoute les 4 voisins (Haut, Bas, Gauche, Droite)
        ajouterSiValide(zone, x + 1, y, tailleGrille);
        ajouterSiValide(zone, x - 1, y, tailleGrille);
        ajouterSiValide(zone, x, y + 1, tailleGrille);
        ajouterSiValide(zone, x, y - 1, tailleGrille);

        return zone;
    }

    private void ajouterSiValide(List<Coordonnee> zone, int x, int y, int taille) {
        if (x >= 0 && x < taille && y >= 0 && y < taille) {
            zone.add(new Coordonnee(x, y));
        }
    }


    public ResultatTir utiliser(Grille g, Coordonnee cible) {
        List<Coordonnee> impact = getZoneImpact(cible, g.getTaille());
        ResultatTir meilleurResultat = ResultatTir.MANQUE;

        for (Coordonnee c : impact) {
            ResultatTir res = g.recevoirTir(c);

            // On garde le résultat le plus "fort" pour le retour
            // Priorité : COULE > TOUCHE > MANQUE
            if (res == ResultatTir.COULE) {
                meilleurResultat = ResultatTir.COULE;
            } else if (res == ResultatTir.TOUCHE && meilleurResultat != ResultatTir.COULE) {
                meilleurResultat = ResultatTir.TOUCHE;
            }
        }
        return meilleurResultat;
    }
}