package modele;

/**
 * Interface Observable pour le pattern Observer.
 */
public interface Observable {
    void ajouterObservateur(Observateur o);
    void supprimerObservateur(Observateur o);

    // Notifications spécifiques
    void notifierMiseAJourGrilles();
    void notifierMiseAJourMessage(String message);
    void notifierMiseAJourStats();
    void notifierFinDePartie(String message, boolean victoire);
}