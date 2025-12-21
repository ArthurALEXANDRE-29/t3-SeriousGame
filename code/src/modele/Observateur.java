package modele;

public interface Observateur {
    void miseAJourGrilles();
    void miseAJourMessage(String message);

    // Ajout de 'boolean sonarUtilisable' à la fin
    void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade, int stockBombe, int stockSonar, boolean sonarUtilisable);

    void finDePartie(String message, boolean aGagne);
}