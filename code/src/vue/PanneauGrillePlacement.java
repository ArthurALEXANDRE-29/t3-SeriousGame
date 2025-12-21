package vue;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.Case;
import modele.piege.Piege;

public class PanneauGrillePlacement extends JPanel {

    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    private Grille grille;
    private int tailleCase = 30;
    private EcouteurClic ecouteur;

    // Variables Preview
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
                previewX = -1;
                previewY = -1;
                repaint();
            }
        });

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

    public void setEcouteurClic(EcouteurClic ecouteur) { this.ecouteur = ecouteur; }

    public void setPreview(int taille, boolean vertical) {
        this.previewTaille = taille;
        this.previewVertical = vertical;
        mettreAJourPreviewValide();
        repaint();
    }

    public void clearPreview() {
        this.previewTaille = 0;
        this.previewX = -1;
        this.previewY = -1;
        repaint();
    }

    private void mettreAJourPreviewValide() {
        if (previewX < 0 || previewY < 0 || previewTaille <= 0) {
            previewValide = false;
            return;
        }
        // Pour les pièges (taille 1), la méthode peutPlacer fonctionne aussi
        previewValide = grille.peutPlacer(previewTaille, new Coordonnee(previewX, previewY), previewVertical);
    }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille.getTaille() && y >= 0 && y < grille.getTaille();
    }

    public void setGrille(Grille nouvelleGrille) {
        this.grille = nouvelleGrille;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                Case laCase = grille.getCase(new Coordonnee(x, y));
                EtatCase etat = laCase.getEtat();

                Color couleur;
                // Logique d'affichage
                if (etat == EtatCase.EAU) {
                    // Si c'est de l'eau, on regarde si un piège est caché
                    if (laCase.getContenu() instanceof Piege) {
                        couleur = new Color(138, 43, 226); // Violet pour les pièges
                    } else {
                        couleur = new Color(173, 216, 230); // Bleu clair
                    }
                } else if (etat == EtatCase.NAV_INTACT) {
                    couleur = Color.GRAY;
                } else if (etat == EtatCase.NAV_TOUCHE) {
                    couleur = Color.ORANGE;
                } else if (etat == EtatCase.NAV_COULE) {
                    couleur = Color.RED;
                } else if (etat == EtatCase.TIR_MANQUE) {
                    couleur = Color.WHITE;
                } else {
                    couleur = Color.BLACK;
                }

                g2d.setColor(couleur);
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);
                g2d.setColor(Color.DARK_GRAY);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Petit symbole pour les pièges
                if (laCase.getContenu() instanceof Piege) {
                    g2d.setColor(Color.WHITE);
                    g2d.drawString("?", x * tailleCase + 10, y * tailleCase + 20);
                }
            }
        }

        // Dessin de la prévisualisation
        if (previewX >= 0 && previewY >= 0 && previewTaille > 0) {
            Color previewColor = previewValide ? new Color(0, 255, 0, 100) : new Color(255, 0, 0, 100);
            g2d.setColor(previewColor);

            for (int i = 0; i < previewTaille; i++) {
                int px = previewVertical ? previewX : previewX + i;
                int py = previewVertical ? previewY + i : previewY;
                if (estDansGrille(px, py)) {
                    g2d.fillRect(px * tailleCase, py * tailleCase, tailleCase, tailleCase);
                    g2d.setColor(previewValide ? Color.GREEN : Color.RED);
                    g2d.drawRect(px * tailleCase, py * tailleCase, tailleCase, tailleCase);
                }
            }
        }
    }
}