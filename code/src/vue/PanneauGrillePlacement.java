package vue;

import javax. swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt. event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import modele.Coordonnee;
import modele.jeu.Case;
import modele.jeu.EtatCase;
import modele. jeu. Grille;
import modele.piege.Piege;

/**
 * Panneau de grille spécialisé pour l'écran de placement.
 * Affiche une prévisualisation du placement des navires.
 *
 * @version 1.0
 */
public class PanneauGrillePlacement extends JPanel {

    /** Interface pour les événements de clic */
    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    // Couleurs
    private static final Color COULEUR_EAU = new Color(173, 216, 230);
    private static final Color COULEUR_SABLE = new Color(210, 180, 140);
    private static final Color COULEUR_PIEGE = new Color(138, 43, 226);
    private static final Color COULEUR_NAVIRE = Color. GRAY;
    private static final Color COULEUR_PREVIEW_VALIDE = new Color(0, 255, 0, 100);
    private static final Color COULEUR_PREVIEW_INVALIDE = new Color(255, 0, 0, 100);

    private static final int TAILLE_CASE = 30;
    private static final int ILE_DEBUT = 3;
    private static final int ILE_FIN = 6;
    private static final int TAILLE_GRILLE_ILE = 10;

    private Grille grille;
    private boolean modeIle;
    private EcouteurClic ecouteur;

    // Variables pour la prévisualisation
    private int previewX = -1;
    private int previewY = -1;
    private int previewTaille = 0;
    private boolean previewVertical = false;
    private boolean previewValide = false;

    /**
     * Constructeur du panneau de placement.
     *
     * @param grille La grille du joueur
     */
    public PanneauGrillePlacement(Grille grille) {
        this.grille = grille;
        this.modeIle = false;

        int cote = grille.getTaille() * TAILLE_CASE;
        setPreferredSize(new Dimension(cote + 1, cote + 1));
        setBackground(Color. WHITE);

        configurerEcouteurs();
    }

    /**
     * Configure les écouteurs de souris.
     */
    private void configurerEcouteurs() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClic(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                resetPreview();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseMove(e. getX(), e.getY());
            }
        });
    }

    /**
     * Gère un clic sur le panneau.
     */
    private void handleClic(int mouseX, int mouseY) {
        int x = mouseX / TAILLE_CASE;
        int y = mouseY / TAILLE_CASE;

        if (ecouteur != null && estDansGrille(x, y)) {
            ecouteur. onClic(x, y);
        }
    }

    /**
     * Gère le mouvement de la souris pour la prévisualisation.
     */
    private void handleMouseMove(int mouseX, int mouseY) {
        int x = mouseX / TAILLE_CASE;
        int y = mouseY / TAILLE_CASE;

        if (estDansGrille(x, y)) {
            previewX = x;
            previewY = y;
            mettreAJourPreviewValide();
            repaint();
        }
    }

    /**
     * Réinitialise la prévisualisation.
     */
    private void resetPreview() {
        previewX = -1;
        previewY = -1;
        repaint();
    }

    /**
     * Vérifie si des coordonnées sont dans la grille.
     */
    private boolean estDansGrille(int x, int y) {
        return x >= 0 && x < grille.getTaille() && y >= 0 && y < grille.getTaille();
    }

    /**
     * Vérifie si une case est dans la zone île.
     */
    private boolean estDansIle(int x, int y) {
        if (!modeIle || grille. getTaille() != TAILLE_GRILLE_ILE) {
            return false;
        }
        return x >= ILE_DEBUT && x <= ILE_FIN && y >= ILE_DEBUT && y <= ILE_FIN;
    }

    /**
     * Vérifie si un placement chevauche l'île.
     *
     * @param startX Position X de départ
     * @param startY Position Y de départ
     * @param taille Taille de l'élément
     * @param vertical true si placement vertical
     * @return true si le placement chevauche l'île
     */
    private boolean chevaucheIle(int startX, int startY, int taille, boolean vertical) {
        for (int i = 0; i < taille; i++) {
            int x = vertical ? startX :  startX + i;
            int y = vertical ? startY + i : startY;
            if (estDansIle(x, y)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Met à jour la validité de la prévisualisation.
     */
    private void mettreAJourPreviewValide() {
        if (previewX < 0 || previewY < 0 || previewTaille <= 0) {
            previewValide = false;
            return;
        }

        // Vérifier chevauchement avec l'île
        if (modeIle && chevaucheIle(previewX, previewY, previewTaille, previewVertical)) {
            previewValide = false;
            return;
        }

        previewValide = grille.peutPlacer(previewTaille, new Coordonnee(previewX, previewY), previewVertical);
    }

    /**
     * Active le mode île.
     *
     * @param modeIle true pour activer
     */
    public void setModeIle(boolean modeIle) {
        this.modeIle = modeIle;
        repaint();
    }

    /**
     * Définit l'écouteur de clics.
     *
     * @param ecouteur L'écouteur
     */
    public void setEcouteurClic(EcouteurClic ecouteur) {
        this.ecouteur = ecouteur;
    }

    /**
     * Configure la prévisualisation.
     *
     * @param taille Taille de l'élément à prévisualiser
     * @param vertical true si vertical
     */
    public void setPreview(int taille, boolean vertical) {
        this.previewTaille = taille;
        this.previewVertical = vertical;
        mettreAJourPreviewValide();
        repaint();
    }

    /**
     * Efface la prévisualisation.
     */
    public void clearPreview() {
        this.previewTaille = 0;
        this.previewX = -1;
        this.previewY = -1;
        repaint();
    }

    /**
     * Met à jour la grille affichée.
     *
     * @param nouvelleGrille La nouvelle grille
     */
    public void setGrille(Grille nouvelleGrille) {
        this.grille = nouvelleGrille;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Dessiner les cases
        for (int x = 0; x < grille. getTaille(); x++) {
            for (int y = 0; y < grille.getTaille(); y++) {
                dessinerCase(g2d, x, y);
            }
        }

        // Dessiner la prévisualisation
        dessinerPreview(g2d);
    }

    /**
     * Dessine une case.
     */
    private void dessinerCase(Graphics2D g2d, int x, int y) {
        Case laCase = grille.getCase(new Coordonnee(x, y));
        EtatCase etat = laCase. getEtat();

        // Déterminer la couleur
        Color couleur = determinerCouleur(laCase, etat, x, y);

        // Dessiner le fond
        g2d.setColor(couleur);
        g2d. fillRect(x * TAILLE_CASE, y * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);

        // Dessiner la bordure
        g2d. setColor(Color. DARK_GRAY);
        g2d. drawRect(x * TAILLE_CASE, y * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);

        // Symbole pour les pièges
        if (!estDansIle(x, y) && laCase.getContenu() instanceof Piege) {
            g2d.setColor(Color.WHITE);
            g2d.drawString("? ", x * TAILLE_CASE + 10, y * TAILLE_CASE + 20);
        }
    }

    /**
     * Détermine la couleur d'une case.
     */
    private Color determinerCouleur(Case laCase, EtatCase etat, int x, int y) {
        // Île
        if (estDansIle(x, y) || etat == EtatCase.ILE) {
            return COULEUR_SABLE;
        }

        // Autres états
        switch (etat) {
            case EAU:
                if (laCase.getContenu() instanceof Piege) {
                    return COULEUR_PIEGE;
                }
                return COULEUR_EAU;
            case NAV_INTACT:
                return COULEUR_NAVIRE;
            case NAV_TOUCHE:
                return Color.ORANGE;
            case NAV_COULE:
                return Color.RED;
            case TIR_MANQUE:
                return Color.WHITE;
            default:
                return COULEUR_EAU;
        }
    }

    /**
     * Dessine la prévisualisation du placement.
     */
    private void dessinerPreview(Graphics2D g2d) {
        if (previewX < 0 || previewY < 0 || previewTaille <= 0) {
            return;
        }

        Color couleur = previewValide ?  COULEUR_PREVIEW_VALIDE :  COULEUR_PREVIEW_INVALIDE;
        Color bordure = previewValide ? Color.GREEN : Color.RED;

        for (int i = 0; i < previewTaille; i++) {
            int px = previewVertical ? previewX :  previewX + i;
            int py = previewVertical ? previewY + i : previewY;

            if (estDansGrille(px, py)) {
                g2d.setColor(couleur);
                g2d. fillRect(px * TAILLE_CASE, py * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);
                g2d.setColor(bordure);
                g2d.drawRect(px * TAILLE_CASE, py * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);
            }
        }
    }
}