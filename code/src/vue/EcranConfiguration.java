package vue;

import javax.swing.*;
import java.awt.*;

/**
 * Écran de configuration de la partie.
 * Permet de choisir la taille de la grille, le nombre de navires et le mode île.
 *
 * @version 1.0
 */
public class EcranConfiguration extends JPanel {

    private static final int TAILLE_GRILLE_MIN = 6;
    private static final int TAILLE_GRILLE_MAX = 10;
    private static final int NB_NAVIRES_MIN = 0;
    private static final int NB_NAVIRES_MAX = 3;

    private final JSpinner spinnerTailleGrille;
    private final JCheckBox checkModeIle;
    private final JButton btnValider;
    private final JSpinner spinnerPorteAvion;
    private final JSpinner spinnerCroiseur;
    private final JSpinner spinnerContreTorpilleur;
    private final JSpinner spinnerSousMarin;
    private final JSpinner spinnerTorpilleur;

    /**
     * Constructeur de l'écran de configuration.
     */
    public EcranConfiguration() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = creerContraintes();

        // Titre
        ajouterTitre(gbc);

        // Taille de la grille
        spinnerTailleGrille = creerSpinner(TAILLE_GRILLE_MAX, TAILLE_GRILLE_MIN, TAILLE_GRILLE_MAX);
        ajouterLigneConfig(gbc, 1, "Taille de la grille :", spinnerTailleGrille);

        // Navires
        spinnerPorteAvion = creerSpinner(1, NB_NAVIRES_MIN, NB_NAVIRES_MAX);
        ajouterLigneConfig(gbc, 2, "Porte-avions (5 cases) :", spinnerPorteAvion);

        spinnerCroiseur = creerSpinner(1, NB_NAVIRES_MIN, NB_NAVIRES_MAX);
        ajouterLigneConfig(gbc, 3, "Croiseurs (4 cases) :", spinnerCroiseur);

        spinnerContreTorpilleur = creerSpinner(1, NB_NAVIRES_MIN, NB_NAVIRES_MAX);
        ajouterLigneConfig(gbc, 4, "Contre-torpilleurs (3 cases) :", spinnerContreTorpilleur);

        spinnerSousMarin = creerSpinner(1, NB_NAVIRES_MIN, NB_NAVIRES_MAX);
        ajouterLigneConfig(gbc, 5, "Sous-marins (3 cases) :", spinnerSousMarin);

        spinnerTorpilleur = creerSpinner(1, NB_NAVIRES_MIN, NB_NAVIRES_MAX);
        ajouterLigneConfig(gbc, 6, "Torpilleurs (2 cases) :", spinnerTorpilleur);

        // Mode île
        checkModeIle = new JCheckBox("Activer");
        checkModeIle. addActionListener(e -> onModeIleChange());
        ajouterLigneConfig(gbc, 7, "Mode Île :", checkModeIle);

        // Bouton valider
        btnValider = new JButton("Commencer la partie");
        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(btnValider, gbc);
    }

    /**
     * Crée les contraintes de base pour le GridBagLayout.
     */
    private GridBagConstraints creerContraintes() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc. fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    /**
     * Ajoute le titre de l'écran.
     */
    private void ajouterTitre(GridBagConstraints gbc) {
        JLabel titre = new JLabel("Configuration de la partie", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titre, gbc);
        gbc.gridwidth = 1;
    }

    /**
     * Crée un spinner numérique.
     */
    private JSpinner creerSpinner(int valeur, int min, int max) {
        return new JSpinner(new SpinnerNumberModel(valeur, min, max, 1));
    }

    /**
     * Ajoute une ligne de configuration (label + composant).
     */
    private void ajouterLigneConfig(GridBagConstraints gbc, int ligne, String label, JComponent composant) {
        gbc.gridy = ligne;
        gbc.gridx = 0;
        add(new JLabel(label), gbc);
        gbc. gridx = 1;
        add(composant, gbc);
    }

    /**
     * Appelé quand le mode île change.
     * Fixe la taille à 10 et grise le spinner.
     */
    private void onModeIleChange() {
        if (checkModeIle.isSelected()) {
            spinnerTailleGrille.setValue(TAILLE_GRILLE_MAX);
            spinnerTailleGrille.setEnabled(false);
        } else {
            spinnerTailleGrille.setEnabled(true);
        }
    }

    // ==================== GETTERS ====================

    public int getTailleGrille() { return (int) spinnerTailleGrille.getValue(); }
    public boolean isModeIle() { return checkModeIle.isSelected(); }
    public JButton getBtnValider() { return btnValider; }
    public int getNbPorteAvion() { return (int) spinnerPorteAvion.getValue(); }
    public int getNbCroiseur() { return (int) spinnerCroiseur.getValue(); }
    public int getNbContreTorpilleur() { return (int) spinnerContreTorpilleur. getValue(); }
    public int getNbSousMarin() { return (int) spinnerSousMarin.getValue(); }
    public int getNbTorpilleur() { return (int) spinnerTorpilleur.getValue(); }
}