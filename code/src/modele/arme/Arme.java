package modele.arme;

import java.util.List;
import modele.Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

public interface Arme {
    // Calcule toutes les cases touchées par l'arme (ex: la croix pour la bombe)
    List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille);

    // Utilise l'arme sur la grille
    ResultatTir utiliser(Grille g, Coordonnee cible);
}