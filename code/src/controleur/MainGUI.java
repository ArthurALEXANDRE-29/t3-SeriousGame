package controleur; // Attention au package si ton MainGUI est dans "controleur" ou à la racine

import modele.jeu.Partie;
import vue.FenetrePrincipale;

import javax.swing.*;

public class MainGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // 1. CRÉATION DU MODÈLE
            // On crée une partie de taille 10
            Partie partie = new Partie(10);
            partie.initialiserPartie(); // Place les bateaux aléatoirement

            // 2. CRÉATION DE LA VUE
            FenetrePrincipale fenetre = new FenetrePrincipale();
            fenetre.initialiserEcranJeu(
                    partie.getJoueurHumain().getGrille(),
                    partie.getOrdi().getGrille()
            );

            // 3. LIAISON OBSERVER (Le Modèle parle à la Vue)
            if (fenetre.getEcranJeu() != null) {
                partie.ajouterObservateur(fenetre.getEcranJeu());

                // 4. CRÉATION DU CONTRÔLEUR (La Vue parle au Modèle)
                new ControleurJeu(partie, fenetre.getEcranJeu());
            }

            // 5. AFFICHAGE
            fenetre.setVisible(true);
        });
    }
}