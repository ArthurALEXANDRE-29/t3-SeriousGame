package modele.joueur;

import modele.Coordonnee;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;

public interface StrategieTir {
    /**
     * Décide quelle case viser.
     * @param grilleAdverse La grille de l'ennemi (pour savoir où on a déjà tiré)
     */
    Coordonnee choisirCible(Grille grilleAdverse);

    /**
     * Permet à l'IA d'apprendre du résultat de son tir.
     */
    void retourTir(Coordonnee c, ResultatTir resultat);
}