package modele;

/**
 * Interface pour le pattern Observer.
 */
public interface Observateur {
    /**
     * Méthode appelée automatiquement par le Sujet (Observable)
     * quand ses données ont changé.
     */
    void miseAJour();
}