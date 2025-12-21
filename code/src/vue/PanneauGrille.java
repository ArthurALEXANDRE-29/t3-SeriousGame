package vue;

import javax.swing.*;
import java. awt.*;
import java.awt.event. MouseAdapter;
import java.awt.event.MouseEvent;
import modele. Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele. jeu.Case;
import modele.piege.Piege;

public class PanneauGrille extends JPanel {

    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    private Grille grille;
    private boolean cacheBateaux;
    private int tailleCase = 30;
    private EcouteurClic ecouteur;
    private boolean modeIle = false;

    // Couleur sable pour l'île
    private static final Color COULEUR_SABLE = new Color(210, 180, 140);
    private static final Color COULEUR_ILE_FOUILLE_VIDE = new Color(180, 150, 110);
    private static final Color COULEUR_ILE_FOUILLE_ARME = new Color(255, 215, 0); // Or

    public PanneauGrille(Grille grille, boolean cacheBateaux) {
        this. grille = grille;
        this. cacheBateaux = cacheBateaux;
        int cote = grille.getTaille() * tailleCase;
        this.setPreferredSize(new Dimension(cote + 1, cote + 1));
        this.setBackground(Color.WHITE);

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX() / tailleCase;
                int y = e. getY() / tailleCase;
                if (ecouteur != null && estDansGrille(x, y)) {
                    ecouteur. onClic(x, y);
                }
            }
        });
    }

    public void setModeIle(boolean modeIle) {
        this. modeIle = modeIle;
        repaint();
    }

    public void setEcouteurClic(EcouteurClic ecouteur) { this.ecouteur = ecouteur; }
    public void setGrille(Grille g) { this.grille = g; repaint(); }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille. getTaille() && y >= 0 && y < grille. getTaille();
    }

    /**
     * Vérifie si une case est dans la zone île (4x4 au centre pour une grille 10x10)
     */
    private boolean estDansIle(int x, int y) {
        if (! modeIle || grille.getTaille() != 10) return false;
        return x >= 3 && x <= 6 && y >= 3 && y <= 6;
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

                // Gestion des états de l'île
                if (etat == EtatCase.ILE) {
                    couleur = COULEUR_SABLE;
                } else if (etat == EtatCase.ILE_FOUILLE_VIDE) {
                    couleur = COULEUR_ILE_FOUILLE_VIDE;
                } else if (etat == EtatCase. ILE_FOUILLE_ARME) {
                    couleur = COULEUR_ILE_FOUILLE_ARME;
                } else if (estDansIle(x, y)) {
                    // Fallback pour affichage île si l'état n'est pas encore ILE
                    couleur = COULEUR_SABLE;
                } else {
                    switch (etat) {
                        case EAU:
                            if (! cacheBateaux && laCase.getContenu() instanceof Piege) {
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
                            couleur = Color. ORANGE;
                            break;
                        case NAV_COULE:
                            couleur = Color.RED;
                            break;
                        default:
                            couleur = new Color(173, 216, 230);
                    }
                }

                g2d. setColor(couleur);
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // Croix pour les touches (seulement si pas dans l'île)
                if (!estDansIle(x, y) && (etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE)) {
                    g2d.drawLine(x * tailleCase, y * tailleCase, (x + 1) * tailleCase, (y + 1) * tailleCase);
                    g2d.drawLine((x + 1) * tailleCase, y * tailleCase, x * tailleCase, (y + 1) * tailleCase);
                }

                // Petit symbole 'P' pour les pièges visibles
                if (! estDansIle(x, y) && ! cacheBateaux && laCase.getContenu() instanceof Piege && etat == EtatCase.EAU) {
                    g2d.setColor(Color.WHITE);
                    g2d.drawString("P", x * tailleCase + 10, y * tailleCase + 20);
                }

                // Symbole pour les cases de l'île fouillées avec arme
                if (etat == EtatCase.ILE_FOUILLE_ARME) {
                    g2d.setColor(Color.BLACK);
                    g2d.drawString("★", x * tailleCase + 8, y * tailleCase + 22);
                }

                // Symbole X pour les cases de l'île fouillées vides
                if (etat == EtatCase.ILE_FOUILLE_VIDE) {
                    g2d.setColor(Color. DARK_GRAY);
                    g2d.drawString("X", x * tailleCase + 10, y * tailleCase + 20);
                }
            }
        }
    }
}