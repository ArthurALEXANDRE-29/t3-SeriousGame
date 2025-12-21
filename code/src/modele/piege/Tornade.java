package modele.piege;

import modele.Coordonnee;

/**
 * Piège Tornade selon la règle C4.
 *
 * <p>Lorsque l'adversaire touche la tornade, ses 3 prochaines attaques
 * auront leurs coordonnées modifiées de manière imprévisible.</p>
 *
 * <p>Caractéristiques :
 * <ul>
 *   <li>L'adversaire n'est pas informé du décalage avant de tirer</li>
 *   <li>L'adversaire est informé de la case réellement touchée après le tir</li>
 *   <li>La tornade impacte aussi les fouilles sur l'île</li>
 *   <li>Chaque joueur possède une tornade à placer en début de partie</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 */
public class Tornade extends Piege {

    /** Nombre de tours pendant lesquels l'effet est actif */
    private static final int TOURS_EFFET = 3;

    /**
     * Constructeur du piège Tornade.
     *
     * @param coordonnee La position de la tornade sur la grille
     */
    public Tornade(Coordonnee coordonnee) {
        super(coordonnee);
    }

    /**
     * {@inheritDoc}
     *
     * @return "Tornade"
     */
    @Override
    public String getType() {
        return "Tornade";
    }

    /**
     * Déclenche l'effet de la tornade.
     * Les 3 prochains tirs de l'attaquant seront déviés.
     *
     * @return true pour signaler l'activation du malus
     */
    @Override
    public boolean declencher() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @return "Tornade"
     */
    @Override
    public String getNom() {
        return "Tornade";
    }

    /**
     * Calcule les nouvelles coordonnées après application de l'effet tornade.
     * Le décalage est de +5 sur chaque axe, avec un modulo pour rester dans la grille.
     *
     * @param originale Les coordonnées originales visées
     * @param tailleGrille La taille de la grille
     * @return Les coordonnées modifiées
     */
    public Coordonnee modifierCoordonnees(Coordonnee originale, int tailleGrille) {
        int newX = (originale.getX() + 5) % tailleGrille;
        int newY = (originale.getY() + 5) % tailleGrille;
        return new Coordonnee(newX, newY);
    }

    /**
     * Retourne le nombre de tours pendant lesquels l'effet est actif.
     *
     * @return Le nombre de tours d'effet (3 par défaut)
     */
    public int getToursEffet() {
        return TOURS_EFFET;
    }
}