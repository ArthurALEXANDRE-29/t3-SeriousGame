package modele;

/**
 * Interface pour le pattern Observer.
 * Utilise des méthodes par défaut pour que chaque observateur
 * n'implémente que ce dont il a besoin.
 */
public interface Observateur {

    /**
     * Appelé quand les grilles doivent être rafraîchies (après un tir)
     */
    default void miseAJourGrilles() {
        // Implémentation par défaut vide
    }

    /**
     * Appelé quand le message d'information change
     */
    default void miseAJourMessage(String message) {
        // Implémentation par défaut vide
    }

    /**
     * Appelé quand les statistiques changent (tour, tirs, etc.)
     */
    default void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade) {
        // Implémentation par défaut vide
    }

    /**
     * Appelé quand la partie se termine
     */
    default void finDePartie(String message, boolean victoire) {
        // Implémentation par défaut vide
    }
}