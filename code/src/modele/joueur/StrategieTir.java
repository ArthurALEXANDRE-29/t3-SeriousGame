package modele.joueur;

import modele.Coordonnee;
import modele.jeu. Grille;
import modele.jeu.ResultatTir;

/**
 * Interface définissant une stratégie de tir pour l'IA.
 * Permet d'implémenter différents niveaux de difficulté via le pattern Strategy.
 *
 * <p>Implémentations disponibles :
 * <ul>
 *   <li>{@link StrategieAleatoire} : tirs complètement aléatoires (Niveau 1)</li>
 *   <li>{@link StrategieIntelligente} : mode chasse et cible (Niveau 2)</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public interface StrategieTir {

    /**
     * Choisit la prochaine case à cibler.
     *
     * @param grilleAdverse La grille de l'adversaire (pour savoir où on a déjà tiré)
     * @return Les coordonnées de la case à viser
     */
    Coordonnee choisirCible(Grille grilleAdverse);

    /**
     * Informe la stratégie du résultat du dernier tir.
     * Permet à l'IA d'apprendre et d'adapter sa stratégie.
     *
     * @param c Les coordonnées du tir effectué
     * @param resultat Le résultat obtenu
     */
    void retourTir(Coordonnee c, ResultatTir resultat);
}