package vue;

import javax.swing.*;
import java. awt.*;
import java.awt.event. MouseAdapter;
import java.awt.event. MouseEvent;

import modele.Coordonnee;
import modele.jeu.Case;
import modele.jeu.EtatCase;
import modele. jeu.Grille;
import modele.piege. Piege;

/**
 * Panneau d'affichage d'une grille de jeu.
 * Gère le rendu visuel et les clics de souris.
 *
 * @version 1.0
 */
public class PanneauGrille extends JPanel {

    /** Interface pour les événements de clic */
    public interface EcouteurClic {
        void onClic(int x, int y);
    }

    // Couleurs
    private static final Color COULEUR_EAU = new Color(173, 216, 230);
    private static final Color COULEUR_SABLE = new Color(210, 180, 140);
    private static final Color COULEUR_ILE_FOUILLE = new Color(180, 150, 110);
    private static final Color COULEUR_ILE_ARME = new Color(255, 215, 0);
    private static final Color COULEUR_PIEGE = new Color(138, 43, 226);
    private static final Color COULEUR_NAVIRE = Color. GRAY;
    private static final Color COULEUR_TOUCHE = Color. ORANGE;
    private static final Color COULEUR_COULE = Color.RED;
    private static final Color COULEUR_MANQUE = Color.WHITE;

    private static final int TAILLE_CASE = 30;

    // Constantes pour la zone île (4x4 au centre)
    private static final int ILE_DEBUT = 3;
    private static final int ILE_FIN = 6;
    private static final int TAILLE_GRILLE_ILE = 10;

    private Grille grille;
    private final boolean cacheBateaux;
    private boolean modeIle;
    private EcouteurClic ecouteur;

    /**
     * Constructeur du panneau.
     *
     * @param grille La grille à afficher
     * @param cacheBateaux true pour cacher les bateaux (grille adverse)
     */
    public PanneauGrille(Grille grille, boolean cacheBateaux) {
        this.grille = grille;
        this.cacheBateaux = cacheBateaux;
        this.modeIle = false;

        int cote = grille.getTaille() * TAILLE_CASE;
        setPreferredSize(new Dimension(cote + 1, cote + 1));
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClic(e.getX(), e.getY());
            }
        });
    }

    /**
     * Gère un clic de souris sur le panneau.
     *
     * @param mouseX Position X du clic
     * @param mouseY Position Y du clic
     */
    private void handleClic(int mouseX, int mouseY) {
        int x = mouseX / TAILLE_CASE;
        int y = mouseY / TAILLE_CASE;

        if (ecouteur != null && estDansGrille(x, y)) {
            ecouteur.onClic(x, y);
        }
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
        if (! modeIle || grille.getTaille() != TAILLE_GRILLE_ILE) {
            return false;
        }
        return x >= ILE_DEBUT && x <= ILE_FIN && y >= ILE_DEBUT && y <= ILE_FIN;
    }

    /**
     * Active ou désactive le mode île.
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
     * @param ecouteur L'écouteur à utiliser
     */
    public void setEcouteurClic(EcouteurClic ecouteur) {
        this.ecouteur = ecouteur;
    }

    /**
     * Met à jour la grille affichée.
     *
     * @param grille La nouvelle grille
     */
    public void setGrille(Grille grille) {
        this. grille = grille;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        for (int x = 0; x < grille.getTaille(); x++) {
            for (int y = 0; y < grille. getTaille(); y++) {
                dessinerCase(g2d, x, y);
            }
        }
    }

    /**
     * Dessine une case de la grille.
     *
     * @param g2d Le contexte graphique
     * @param x Coordonnée X
     * @param y Coordonnée Y
     */
    private void dessinerCase(Graphics2D g2d, int x, int y) {
        Case laCase = grille. getCase(new Coordonnee(x, y));
        EtatCase etat = laCase.getEtat();

        // Déterminer la couleur
        Color couleur = determinerCouleur(laCase, etat, x, y);

        // Dessiner le fond
        g2d.setColor(couleur);
        g2d.fillRect(x * TAILLE_CASE, y * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);

        // Dessiner la bordure
        g2d.setColor(Color.BLACK);
        g2d. drawRect(x * TAILLE_CASE, y * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);

        // Dessiner les symboles
        dessinerSymboles(g2d, laCase, etat, x, y);
    }

    /**
     * Détermine la couleur d'une case selon son état.
     */
    private Color determinerCouleur(Case laCase, EtatCase etat, int x, int y) {
        // États de l'île
        switch (etat) {
            case ILE:
                return COULEUR_SABLE;
            case ILE_FOUILLE_VIDE:
                return COULEUR_ILE_FOUILLE;
            case ILE_FOUILLE_ARME:
                return COULEUR_ILE_ARME;
            default:
                break;
        }

        // Fallback pour affichage île
        if (estDansIle(x, y)) {
            return COULEUR_SABLE;
        }

        // États normaux
        switch (etat) {
            case EAU:
                if (! cacheBateaux && laCase.getContenu() instanceof Piege) {
                    return COULEUR_PIEGE;
                }
                return COULEUR_EAU;
            case NAV_INTACT:
                return cacheBateaux ?  COULEUR_EAU : COULEUR_NAVIRE;
            case TIR_MANQUE:
                return COULEUR_MANQUE;
            case NAV_TOUCHE:
                return COULEUR_TOUCHE;
            case NAV_COULE:
                return COULEUR_COULE;
            default:
                return COULEUR_EAU;
        }
    }

    /**
     * Dessine les symboles sur une case (croix, lettres, etc.).
     */
    private void dessinerSymboles(Graphics2D g2d, Case laCase, EtatCase etat, int x, int y) {
        int centreX = x * TAILLE_CASE;
        int centreY = y * TAILLE_CASE;

        // Croix pour les navires touchés/coulés
        if (! estDansIle(x, y) && (etat == EtatCase.NAV_TOUCHE || etat == EtatCase.NAV_COULE)) {
            g2d. setColor(Color. BLACK);
            g2d.drawLine(centreX, centreY, centreX + TAILLE_CASE, centreY + TAILLE_CASE);
            g2d.drawLine(centreX + TAILLE_CASE, centreY, centreX, centreY + TAILLE_CASE);
        }

        // Symbole P pour les pièges
        if (! estDansIle(x, y) && ! cacheBateaux && laCase.getContenu() instanceof Piege && etat == EtatCase.EAU) {
            g2d. setColor(Color. WHITE);
            g2d.drawString("P", centreX + 10, centreY + 20);
        }

        // Étoile pour arme trouvée sur l'île
        if (etat == EtatCase.ILE_FOUILLE_ARME) {
            g2d.setColor(Color.BLACK);
            g2d.drawString("★", centreX + 8, centreY + 22);
        }

        // X pour île fouillée vide
        if (etat == EtatCase.ILE_FOUILLE_VIDE) {
            g2d. setColor(Color. DARK_GRAY);
            g2d. drawString("X", centreX + 10, centreY + 20);
        }
    }
}