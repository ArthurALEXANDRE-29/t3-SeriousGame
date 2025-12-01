import modele.Coordonnee;
import modele.arme.MissileStandard;
import modele.joueur.Joueur;
import vue.FenetrePrincipale;
import vue.PanneauGrille;

import javax.swing.*;

public class MainGUI {
    public static void main(String[] args) {
        // Swing doit tourner dans son propre thread
        SwingUtilities.invokeLater(() -> {

            // 1. Initialisation des données (Comme dans MainTest)
            Joueur j1 = new Joueur("Humain", 10);
            Joueur j2 = new Joueur("Ordi", 10);

            j1.placerFlotteAleatoire();
            j2.placerFlotteAleatoire();

            // Simulation de quelques tirs pour voir les couleurs
            // On tire sur l'ordi (j2)
            j2.subirTir(new Coordonnee(0,0), new MissileStandard()); // Probablement dans l'eau
            j2.subirTir(new Coordonnee(5,5), new MissileStandard());

            // 2. Création de la Vue
            FenetrePrincipale fenetre = new FenetrePrincipale();

            // Panneau 1 : Ma grille (false = on ne cache PAS mes bateaux)
            PanneauGrille vueGrilleJoueur = new PanneauGrille(j1.getGrille(), false);

            // Panneau 2 : Grille ordi (true = on CACHE les bateaux, sauf si touchés)
            PanneauGrille vueGrilleOrdi = new PanneauGrille(j2.getGrille(), true);

            fenetre.afficherEcranJeu(vueGrilleJoueur, vueGrilleOrdi);
            fenetre.setVisible(true);
        });
    }
}