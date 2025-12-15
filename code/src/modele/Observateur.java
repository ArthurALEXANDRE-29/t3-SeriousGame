package modele;

public interface Observateur {

    // 1. Pour redessiner les bateaux/tirs
    void miseAJourGrilles();

    // 2. Pour le texte en haut (Touché, Coulé...)
    void miseAJourMessage(String message);

    // 3. Pour les compteurs en bas (Tour 5, 2 ploufs...) -> NOUVEAU
    void miseAJourStats(int tour, int tirsJoueurEau, int tirsOrdiEau, int malusTornade);

    // 4. Pour la fin
    void finDePartie(String message, boolean victoire);
}