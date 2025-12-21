package vue;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.Case;
import modele.piege.Piege;

public class PanneauGrille extends JPanel {

    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    private Grille grille;
    private boolean cacheBateaux;
    private int tailleCase = 30;
    private EcouteurClic ecouteur;

    public PanneauGrille(Grille grille, boolean cacheBateaux) {
        this.grille = grille;
        this.cacheBateaux = cacheBateaux;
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
        });
    }

    public void setEcouteurClic(EcouteurClic ecouteur) { this.ecouteur = ecouteur; }
    public void setGrille(Grille g) { this.grille = g; repaint(); }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille.getTaille() && y >= 0 && y < grille.getTaille();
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

                switch (etat) {
                    case EAU:
                        // --- CORRECTION : Afficher les pièges si c'est notre grille ---
                        if (!cacheBateaux && laCase.getContenu() instanceof Piege) {
                            couleur = new Color(138, 43, 226); // Violet Piège
                        } else {
                            couleur = new Color(173, 216, 230); // Eau
                        }
                        break;
                    case NAV_INTACT:
                        couleur = cacheBateaux ? new Color(173, 216, 230) : Color.GRAY;
                        break;
                    case TIR_MANQUE:
                        couleur = Color.WHITE;
                        break;
                    case NAV_TOUCHE:
                        couleur = Color.ORANGE;
                        break;
                    case NAV_COULE:
                        couleur = Color.RED;
                        break;
                    case ILE:
                        couleur = new Color(34, 139, 34);
                        break;
                    default:
                        couleur = Color.BLACK;
                }

                g2d.setColor(couleur);
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Croix pour les touches
                if (etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE) {
                    g2d.drawLine(x*tailleCase, y*tailleCase, (x+1)*tailleCase, (y+1)*tailleCase);
                    g2d.drawLine((x+1)*tailleCase, y*tailleCase, x*tailleCase, (y+1)*tailleCase);
                }

                // Petit symbole 'P' pour les pièges visibles
                if (!cacheBateaux && laCase.getContenu() instanceof Piege && etat == EtatCase.EAU) {
                    g2d.setColor(Color.WHITE);
                    g2d.drawString("P", x*tailleCase+10, y*tailleCase+20);
                }
            }
        }
    }
}