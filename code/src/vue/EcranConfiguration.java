package vue;

import javax.swing.*;
import java.awt.*;

public class EcranConfiguration extends JPanel {

    private JSpinner spinnerTailleGrille;
    private JCheckBox checkModeIle;
    private JButton btnValider;

    // Spinners pour le nombre de chaque type de bateau
    private JSpinner spinnerPorteAvion;
    private JSpinner spinnerCroiseur;
    private JSpinner spinnerContreTorpilleur;
    private JSpinner spinnerSousMarin;
    private JSpinner spinnerTorpilleur;

    public EcranConfiguration() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints. HORIZONTAL;

        // Titre
        JLabel titre = new JLabel("Configuration de la partie", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titre, gbc);

        // Taille de la grille (D1 Niveau 2)
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        add(new JLabel("Taille de la grille :  "), gbc);
        spinnerTailleGrille = new JSpinner(new SpinnerNumberModel(10, 6, 10, 1));
        gbc.gridx = 1;
        add(spinnerTailleGrille, gbc);

        // Nombre de bateaux (D2 Niveau 2)
        gbc.gridy = 2; gbc.gridx = 0;
        add(new JLabel("Porte-avions (5 cases) : "), gbc);
        spinnerPorteAvion = new JSpinner(new SpinnerNumberModel(1, 0, 3, 1));
        gbc.gridx = 1;
        add(spinnerPorteAvion, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        add(new JLabel("Croiseurs (4 cases) :"), gbc);
        spinnerCroiseur = new JSpinner(new SpinnerNumberModel(1, 0, 3, 1));
        gbc. gridx = 1;
        add(spinnerCroiseur, gbc);

        gbc. gridy = 4; gbc.gridx = 0;
        add(new JLabel("Contre-torpilleurs (3 cases) :"), gbc);
        spinnerContreTorpilleur = new JSpinner(new SpinnerNumberModel(1, 0, 3, 1));
        gbc. gridx = 1;
        add(spinnerContreTorpilleur, gbc);

        gbc.gridy = 5; gbc.gridx = 0;
        add(new JLabel("Sous-marins (3 cases) :"), gbc);
        spinnerSousMarin = new JSpinner(new SpinnerNumberModel(1, 0, 3, 1));
        gbc. gridx = 1;
        add(spinnerSousMarin, gbc);

        gbc. gridy = 6; gbc.gridx = 0;
        add(new JLabel("Torpilleurs (2 cases) :"), gbc);
        spinnerTorpilleur = new JSpinner(new SpinnerNumberModel(1, 0, 3, 1));
        gbc.gridx = 1;
        add(spinnerTorpilleur, gbc);

        // Mode île (D11)
        gbc. gridy = 7; gbc.gridx = 0;
        add(new JLabel("Mode Île : "), gbc);
        checkModeIle = new JCheckBox("Activer");
        gbc. gridx = 1;
        add(checkModeIle, gbc);

        // Listener pour griser/dégriser le spinner de taille quand mode île est coché
        checkModeIle.addActionListener(e -> {
            if (checkModeIle.isSelected()) {
                // Mode île activé :  fixer la taille à 10 et griser le spinner
                spinnerTailleGrille.setValue(10);
                spinnerTailleGrille.setEnabled(false);
            } else {
                // Mode île désactivé : réactiver le spinner
                spinnerTailleGrille.setEnabled(true);
            }
        });

        // Bouton valider
        btnValider = new JButton("Commencer la partie");
        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2;
        add(btnValider, gbc);
    }

    // --- GETTERS ---
    public int getTailleGrille() { return (int) spinnerTailleGrille.getValue(); }
    public boolean isModeIle() { return checkModeIle.isSelected(); }
    public JButton getBtnValider() { return btnValider; }

    public int getNbPorteAvion() { return (int) spinnerPorteAvion.getValue(); }
    public int getNbCroiseur() { return (int) spinnerCroiseur.getValue(); }
    public int getNbContreTorpilleur() { return (int) spinnerContreTorpilleur. getValue(); }
    public int getNbSousMarin() { return (int) spinnerSousMarin.getValue(); }
    public int getNbTorpilleur() { return (int) spinnerTorpilleur.getValue(); }
}