package modele.navire;

import modele.Coordonnee;
import modele.jeu.ElementGrille;

/**
 * Classe abstraite représentant un navire dans le jeu.
 * Un navire occupe plusieurs cases de la grille et peut être touché puis coulé.
 *
 * <p>Chaque navire possède :
 * <ul>
 *   <li>Un type définissant sa taille</li>
 *   <li>Des points de vie (égaux à sa taille au départ)</li>
 *   <li>Une orientation (horizontale ou verticale)</li>
 *   <li>Une position de départ</li>
 * </ul>
 * </p>
 *
 * @version 1.0
 * @see TypeNavire
 */
public abstract class Navire extends ElementGrille {

    /** Type du navire (détermine sa taille) */
    private final TypeNavire type;

    /** Points de vie restants */
    private int pointsDeVie;

    /** Orientation du navire sur la grille */
    private boolean orientationVerticale;

    /**
     * Constructeur d'un navire.
     * Le navire n'est pas encore placé (coordonnée null).
     *
     * @param type Le type du navire
     */
    public Navire(TypeNavire type) {
        super(null);
        this.type = type;
        this.pointsDeVie = type.getTaille();
    }

    /**
     * Définit la position et l'orientation du navire sur la grille.
     *
     * @param c La coordonnée de départ (coin supérieur gauche)
     * @param vertical true pour une orientation verticale, false pour horizontale
     */
    public void setPosition(Coordonnee c, boolean vertical) {
        this.coordonnee = c;
        this.orientationVerticale = vertical;
    }

    /**
     * Inflige un point de dégât au navire.
     * Appelée lorsqu'une case du navire est touchée.
     */
    public void toucher() {
        if (pointsDeVie > 0) {
            pointsDeVie--;
        }
    }

    /**
     * Vérifie si le navire est coulé.
     * Un navire est coulé lorsqu'il n'a plus de points de vie.
     *
     * @return true si le navire est coulé
     */
    public boolean estCoule() {
        return pointsDeVie <= 0;
    }

    /**
     * Retourne la taille du navire.
     *
     * @return Le nombre de cases occupées
     */
    public int getTaille() {
        return type.getTaille();
    }

    /**
     * Vérifie si le navire est placé verticalement.
     *
     * @return true si le navire est vertical
     */
    public boolean isVertical() {
        return orientationVerticale;
    }

    /**
     * {@inheritDoc}
     *
     * @return Le nom du type de navire
     */
    @Override
    public String getType() {
        return type.name();
    }
}