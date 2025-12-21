package modele;

/**
 * Interface définissant le patron Observateur pour le pattern MVC. 
 * Permet aux vues de s'abonner aux changements du modèle et d'être notifiées
 * lors des mises à jour de l'état du jeu.
 *
 * @version 1.0
 */
public interface Observateur {

    /**
     * Appelée lorsque les grilles de jeu ont été modifiées. 
     * Permet à la vue de rafraîchir l'affichage des grilles.
     */
    void miseAJourGrilles();

    /**
     * Appelée lorsqu'un nouveau message doit être affiché.
     *
     * @param message Le message à afficher (résultat de tir, événement, etc.)
     */
    void miseAJourMessage(String message);

    /**
     * Appelée lorsque les statistiques de la partie ont changé.
     * Permet de mettre à jour l'affichage des compteurs et des stocks d'armes.
     *
     * @param tour Le numéro du tour actuel
     * @param tirsJoueurEau Le nombre de tirs du joueur tombés dans l'eau
     * @param tirsOrdiEau Le nombre de tirs de l'ordinateur tombés dans l'eau
     * @param malusTornade Le nombre de tours restants sous l'effet de la tornade
     * @param stockBombe Le stock de bombes du joueur
     * @param stockSonar Le stock de sonars du joueur
     * @param sonarUtilisable true si le sonar peut être utilisé (sous-marin vivant)
     */
    void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau,
                        int malusTornade, int stockBombe, int stockSonar,
                        boolean sonarUtilisable);

    /**
     * Appelée lorsque la partie est terminée.
     *
     * @param message Le message de fin (victoire ou défaite)
     * @param aGagne true si le joueur observé a gagné
     */
    void finDePartie(String message, boolean aGagne);
}