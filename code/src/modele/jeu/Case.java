package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Représente une case sur la carte du jeu.
 * Une case est définie par ses coordonnées (x, y) et peut contenir des éléments de jeu.
 * Elle peut également être marquée comme obstacle, empêchant le passage des éléments mobiles.
 */
public class Case {
    /**
     * Coordonnée x de la case
     */
    private int _x;
    /**
     * Coordonnée y de la case
     */
    private int _y;

    /**
     * Constructeur pour créer une case non-obstacle avec des coordonnées spécifiques.
     *
     * @param x la coordonnée x de la case
     * @param y la coordonnée y de la case
     */
    public Case(int x, int y) {
        this._x = x;
        this._y = y;
    }
}