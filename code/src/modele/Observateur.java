package modele;

/**
 * Interface pour le pattern Observer.
 */
public interface Observateur {
    void miseAJourTir();
    void changementMessage(String nouveauMessage);
    void finDePartie(String messageFin, boolean joueurAGagne);
}