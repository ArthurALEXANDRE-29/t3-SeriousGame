package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Représente une Grille de jeu avec un système de coordonnées et des cases.
 * La Grilleutilise un système de coordonnées où (0,0) est en haut à gauche.
 */
public class Grille{
    private int _taille;

    public Grille(int taille) {
        this._taille = taille;
    }

    public void placerNavire(int x, int y, Boolean vertical){

    }

    public boolean recevoirTir(int x, int y){
        return false;
    }

    /**
     * Vérifie si les coordonnées sont valides sur cette carte.
     *
     * @param x coordonnée x (colonne)
     * @param y coordonnée y (ligne)
     * @return true si les coordonnées sont dans les limites de la carte, false sinon
     */
    public boolean estDansGrille(int x, int y) {
        return (x < _taille && y < _taille);
    }
}