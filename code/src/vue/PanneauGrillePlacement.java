package vue;

import javax. swing.*;
import java.awt.*;
import java.awt.event. MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import modele.Coordonnee;
import modele.jeu. EtatCase;
import modele.jeu.Grille;
import modele.jeu. Case;
import modele.navire.TypeNavire;

public class PanneauGrillePlacement extends JPanel {

    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    private Grille grille;
    private int tailleCase = 30;
    private EcouteurClic ecouteur;

    // Variables pour la prévisualisation
    private int previewX = -1;
    private int previewY = -1;
    private int previewTaille = 0;
    private boolean previewVertical = false;
    private boolean previewValide = false;

    public PanneauGrillePlacement(Grille grille) {
        this.grille = grille;

        int cote = grille.getTaille() * tailleCase;
        this.setPreferredSize(new Dimension(cote + 1, cote + 1));
        this.setBackground(Color.WHITE);

        // Gestion du clic
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX() / tailleCase;
                int y = e.getY() / tailleCase;

                if (ecouteur != null && estDansGrille(x, y)) {
                    ecouteur.onClic(x, y);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Effacer la prévisualisation quand la souris sort
                previewX = -1;
                previewY = -1;
                repaint();
            }
        });

        // Gestion du mouvement pour la prévisualisation
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int x = e.getX() / tailleCase;
                int y = e.getY() / tailleCase;

                if (estDansGrille(x, y)) {
                    previewX = x;
                    previewY = y;
                    mettreAJourPreviewValide();
                    repaint();
                }
            }
        });
    }

    public void setEcouteurClic(EcouteurClic ecouteur) {
        this.ecouteur = ecouteur;
    }

    /**
     * Configure la prévisualisation pour un type de navire
     */
    public void setPreview(int taille, boolean vertical) {
        this.previewTaille = taille;
        this.previewVertical = vertical;
        mettreAJourPreviewValide();
        repaint();
    }

    /**
     * Désactive la prévisualisation
     */
    public void clearPreview() {
        this.previewTaille = 0;
        this.previewX = -1;
        this. previewY = -1;
        repaint();
    }

    private void mettreAJourPreviewValide() {
        if (previewX < 0 || previewY < 0 || previewTaille <= 0) {
            previewValide = false;
            return;
        }
        previewValide = grille.peutPlacer(previewTaille, new Coordonnee(previewX, previewY), previewVertical);
    }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille.getTaille() && y >= 0 && y < grille.getTaille();
    }

    public void setGrille(Grille nouvelleGrille) {
        this.grille = nouvelleGrille;
        int cote = grille.getTaille() * tailleCase;
        this.setPreferredSize(new Dimension(cote + 1, cote + 1));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Dessiner la grille
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                Case laCase = grille. getCase(new Coordonnee(x, y));
                EtatCase etat = laCase. getEtat();

                Color couleur;
                switch (etat) {
                    case EAU:
                        couleur = new Color(173, 216, 230); // Bleu clair
                        break;
                    case NAV_INTACT:
                        couleur = new Color(128, 128, 128); // Gris (bateau)
                        break;
                    case NAV_TOUCHE:
                        couleur = new Color(255, 165, 0); // Orange
                        break;
                    case NAV_COULE:
                        couleur = new Color(139, 0, 0); // Rouge foncé
                        break;
                    case TIR_MANQUE:
                        couleur = new Color(255, 255, 255); // Blanc
                        break;
                    default:
                        couleur = new Color(173, 216, 230);
                }

                g2d.setColor(couleur);
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Bordure
                g2d.setColor(Color. DARK_GRAY);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);
            }
        }

        // Dessiner la prévisualisation
        if (previewX >= 0 && previewY >= 0 && previewTaille > 0) {
            Color previewColor = previewValide ?
                    new Color(0, 255, 0, 100) :  // Vert transparent si valide
                    new Color(255, 0, 0, 100);   // Rouge transparent si invalide

            g2d.setColor(previewColor);

            for (int i = 0; i < previewTaille; i++) {
                int px = previewVertical ? previewX :  previewX + i;
                int py = previewVertical ?  previewY + i : previewY;

                if (estDansGrille(px, py)) {
                    g2d.fillRect(px * tailleCase, py * tailleCase, tailleCase, tailleCase);
                }
            }

            // Bordure de prévisualisation
            g2d.setColor(previewValide ? Color.GREEN : Color. RED);
            g2d.setStroke(new BasicStroke(2));
            for (int i = 0; i < previewTaille; i++) {
                int px = previewVertical ? previewX : previewX + i;
                int py = previewVertical ? previewY + i : previewY;

                if (estDansGrille(px, py)) {
                    g2d.drawRect(px * tailleCase, py * tailleCase, tailleCase, tailleCase);
                }
            }
        }
    }
}