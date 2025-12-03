package vue;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import modele.Coordonnee;
import modele.jeu.EtatCase;
import modele.jeu.Grille;
import modele.jeu.Case;

public class PanneauGrille extends JPanel {

    // --- DÉBUT DE L'INTERFACE FONCTIONNELLE ---
    public interface EcouteurClic {
        void onClic(int x, int y);
    }
    // --- FIN DE L'INTERFACE ---

    private Grille grille;
    private boolean cacheBateaux; // Si true, on cache les bateaux non touchés (Vue Adversaire)
    private int tailleCase = 30;  // Taille en pixels d'une case
    private EcouteurClic ecouteur; // La variable qui stockera le contrôleur branché

    public PanneauGrille(Grille grille, boolean cacheBateaux) {
        this.grille = grille;
        this.cacheBateaux = cacheBateaux;

        // Calcul de la taille idéale du panneau (NbCases * TailleCase)
        int cote = grille.getTaille() * tailleCase;
        this.setPreferredSize(new Dimension(cote + 1, cote + 1));
        this.setBackground(Color.WHITE);

        // --- GESTION DE LA SOURIS ---
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // 1. On convertit les pixels (ex: 45) en index de grille (ex: 1)
                int x = e.getX() / tailleCase;
                int y = e.getY() / tailleCase;

                // 2. On vérifie qu'on a cliqué DANS la grille et qu'un écouteur est branché
                if (ecouteur != null && estDansGrille(x, y)) {
                    // 3. On sonne l'alerte
                    ecouteur.onClic(x, y);
                }
            }
        });
    }

    /**
     * Méthode pour permettre au Contrôleur de se "brancher" sur ce panneau.
     */
    public void setEcouteurClic(EcouteurClic ecouteur) {
        this.ecouteur = ecouteur;
    }

    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille.getTaille() && y >= 0 && y < grille.getTaille();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Graphics2D permet un dessin plus fin
        Graphics2D g2d = (Graphics2D) g;

        // On parcourt toute la grille case par case
        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {

                // Récupération de l'état logique de la case
                Case laCase = grille.getCase(new Coordonnee(x, y));
                EtatCase etat = laCase.getEtat();

                // --- 1. CHOIX DE LA COULEUR ---
                Color couleur;

                switch (etat) {
                    case EAU:
                        couleur = new Color(173, 216, 230); // Bleu clair
                        break;
                    case NAV_INTACT:
                        // Si c'est l'adversaire (cacheBateaux = true), on dessine de l'eau
                        // Sinon (c'est nous), on dessine le bateau en gris
                        if (cacheBateaux) {
                            couleur = new Color(173, 216, 230);
                        } else {
                            couleur = Color.GRAY;
                        }
                        break;
                    case TIR_MANQUE:
                        couleur = Color.WHITE; // Plouf
                        break;
                    case NAV_TOUCHE:
                        couleur = Color.ORANGE; // Touché !
                        break;
                    case NAV_COULE:
                        couleur = Color.RED; // Coulé !
                        break;
                    case ILE:
                        couleur = new Color(34, 139, 34); // Vert Forêt (C5)
                        break;
                    default:
                        couleur = Color.BLACK;
                }

                // --- 2. DESSIN DU FOND ---
                g2d.setColor(couleur);
                g2d.fillRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // --- 3. DESSIN DE LA BORDURE ---
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x * tailleCase, y * tailleCase, tailleCase, tailleCase);

                // --- 4. EFFET VISUEL (CROIX) POUR LES TOUCHÉS/COULÉS ---
                if (etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE) {
                    g2d.setColor(Color.BLACK);
                    // Diagonale 1
                    g2d.drawLine(x*tailleCase, y*tailleCase, (x+1)*tailleCase, (y+1)*tailleCase);
                    // Diagonale 2
                    g2d.drawLine((x+1)*tailleCase, y*tailleCase, x*tailleCase, (y+1)*tailleCase);
                }
            }
        }
    }
}