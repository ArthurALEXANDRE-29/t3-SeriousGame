package modele. jeu;

import modele.Coordonnee;

/**
 * Classe abstraite parente de tous les éléments pouvant être placés sur la grille.
 * Permet à une {@link Case} de contenir n'importe quel type d'élément (Navire, Piège).
 *
 * <p>Cette abstraction facilite l'extension du jeu avec de nouveaux types d'éléments. </p>
 *
 * @version 1.0
 * @see modele.navire.Navire
 * @see modele.piege.Piege
 */
public abstract class ElementGrille {

    /** Position de l'élément sur la grille (ou son point de départ pour les navires) */
    protected Coordonnee coordonnee;

    /**
     * Constructeur d'un élément de grille.
     *
     * @param coordonnee La position initiale de l'élément (peut être null si non placé)
     */
    public ElementGrille(Coordonnee coordonnee) {
        this.coordonnee = coordonnee;
    }

    /**
     * Retourne la position de l'élément.
     *
     * @return Les coordonnées de l'élément
     */
    public Coordonnee getCoordonnee() {
        return coordonnee;
    }

    /**
     * Retourne le type de l'élément sous forme de chaîne.
     * Utilisé pour l'affichage et l'identification.
     *
     * @return Le type de l'élément (ex: "Porte-Avion", "Tornade")
     */
    public abstract String getType();
}