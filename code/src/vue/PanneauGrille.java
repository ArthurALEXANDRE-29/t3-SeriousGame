package vue;

import javax.swing.*;
import java.awt.*;
import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.Case;

public class PanneauGrille extends JPanel {
    private Grille grille;
    private boolean cacheBateaux; // True pour la grille de l'adversaire (brouillard de guerre)
    private int tailleCase = 30;  // Taille en pixels d'une case

    public PanneauGrille(Grille grille, boolean cacheBateaux) {
        this.grille = grille;
        this.cacheBateaux = cacheBateaux;
        // On calcule la taille idéale du panneau
        int cote = grille.getTaille() * tailleCase;
        this.setPreferredSize(new Dimension(cote + 1, cote + 1));
        this.setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Pour un rendu plus propre
        Graphics2D g2d = (Graphics2D) g;

        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                // Récupération de l'état
                Case laCase = grille.getCase(new Coordonnee(x, y));
                EtatCase etat = laCase.getEtat();

                // Choix de la couleur selon l'état
                Color couleur = Color.CYAN; // Eau par défaut

                switch (etat) {
                    case EAU:
                        couleur = new Color(173, 216, 230); // Bleu clair
                        break;
                    case NAV_INTACT:
                        // Si on doit cacher les bateaux (adversaire), on dessine de l'eau
                        if (cacheBateaux) {
                            couleur = new Color(173, 216, 230);
                        } else {
                            couleur = Color.GRAY; // Gris pour nos bateaux
                        }
                        break;
                    case TIR_MANQUE:
                        couleur = Color.WHITE; // Tir dans l'eau
                        break;
                    case NAV_TOUCHE:
                        couleur = Color.ORANGE; // Touché
                        break;
                    case NAV_COULE:
                        couleur = Color.RED; // Coulé
                        break;
                    case ILE:
                        couleur = new Color(34, 139, 34); // Vert forêt
                        break;
                }

                // Dessin du rectangle plein
                g2d.setColor(couleur);
                // Attention : en Swing, y est souvent vers le bas, on respecte la grille (x, y)
                // x * tailleCase pour la position horizontale
                // y * tailleCase pour la position verticale
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Dessin de la bordure noire
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Petit effet visuel pour les touchés/coulés (une croix)
                if (etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE) {
                    g2d.setColor(Color.BLACK);
                    g2d.drawLine(x*tailleCase, y*tailleCase, (x+1)*tailleCase, (y+1)*tailleCase);
                    g2d.drawLine((x+1)*tailleCase, y*tailleCase, x*tailleCase, (y+1)*tailleCase);
                }
            }
        }
    }
}