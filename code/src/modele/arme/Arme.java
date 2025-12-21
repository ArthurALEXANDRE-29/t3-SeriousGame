package modele.arme;

import java.util.List;
import modele.Coordonnee;
import modele.jeu. Grille;
import modele.jeu.ResultatTir;

/**
 * Interface définissant le comportement d'une arme.
 * Chaque arme peut avoir une zone d'impact différente et un effet spécifique.
 *
 * <p>Implémentations disponibles :
 * <ul>
 *   <li>{@link MissileStandard} : tir sur une seule case</li>
 *   <li>{@link Bombe} : tir en croix sur 5 cases</li>
 *   <li>{@link Sonar} : détection sur 9 cases</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public interface Arme {

    /**
     * Calcule toutes les cases impactées par l'arme.
     *
     * @param cible La case ciblée par le joueur
     * @param tailleGrille La taille de la grille (pour les vérifications de bords)
     * @return La liste des coordonnées impactées
     */
    List<Coordonnee> getZoneImpact(Coordonnee cible, int tailleGrille);

    /**
     * Utilise l'arme sur la grille cible.
     *
     * @param g La grille sur laquelle tirer
     * @param cible Les coordonnées de la cible
     * @return Le résultat du tir (le meilleur résultat si plusieurs cases touchées)
     */
    ResultatTir utiliser(Grille g, Coordonnee cible);
}