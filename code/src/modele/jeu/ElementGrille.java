package modele.jeu;

import modele.Coordonnee;

/**
 * Classe abstraite parente de Navire et Piege.
 * Permet à une Case de contenir n'importe quel objet du jeu.
 */
public abstract class ElementGrille {
    protected Coordonnee coordonnee; // Position de l'élément (ou son point de départ)

    public ElementGrille(Coordonnee coordonnee) {
        this.coordonnee = coordonnee;
    }

    public Coordonnee getCoordonnee() {
        return coordonnee;
    }

    // Chaque élément doit pouvoir dire de quel type il est (ex: "Porte-Avion", "Tornade")
    public abstract String getType();
}