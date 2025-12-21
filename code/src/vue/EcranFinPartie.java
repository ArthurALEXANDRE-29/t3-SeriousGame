package vue;

import javax.swing.*;
import java.awt.*;

/**
 * Écran affiché à la fin d'une partie.
 * Présente le résultat (victoire ou défaite), les statistiques de la partie
 * et propose de rejouer ou quitter.
 *
 * <p>Cet écran est géré par le {@link FenetrePrincipale} et affiché
 * automatiquement lorsque la partie se termine.</p>
 *
 * @version 1.0
 * @see FenetrePrincipale#afficherFinPartie(boolean, String)
 */
public class EcranFinPartie extends JPanel {

    /** Label affichant le résultat (Victoire/Défaite) */
    private JLabel lblResultat;

    /** Label affichant les statistiques de la partie */
    private JLabel lblStats;

    /** Bouton pour recommencer une nouvelle partie */
    private JButton btnRejouer;

    /** Bouton pour quitter l'application */
    private JButton btnQuitter;

    /**
     * Constructeur de l'écran de fin de partie.
     * Initialise les composants graphiques avec un layout centré.
     */
    public EcranFinPartie() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = creerContraintes();

        // Résultat (Victoire / Défaite)
        lblResultat = creerLabelResultat();
        gbc.gridx = 0;
        gbc. gridy = 0;
        gbc.gridwidth = 2;
        add(lblResultat, gbc);

        // Statistiques
        lblStats = creerLabelStats();
        gbc.gridy = 1;
        add(lblStats, gbc);

        // Boutons
        JPanel panelBoutons = creerPanelBoutons();
        gbc.gridy = 2;
        add(panelBoutons, gbc);
    }

    /**
     * Crée les contraintes de base pour le GridBagLayout.
     *
     * @return Les contraintes configurées
     */
    private GridBagConstraints creerContraintes() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    /**
     * Crée le label pour afficher le résultat.
     *
     * @return Le label configuré
     */
    private JLabel creerLabelResultat() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 32));
        return label;
    }

    /**
     * Crée le label pour afficher les statistiques.
     *
     * @return Le label configuré
     */
    private JLabel creerLabelStats() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font. PLAIN, 16));
        return label;
    }

    /**
     * Crée le panneau contenant les boutons Rejouer et Quitter.
     *
     * @return Le panneau avec les boutons
     */
    private JPanel creerPanelBoutons() {
        JPanel panel = new JPanel(new FlowLayout());
        btnRejouer = new JButton("Rejouer");
        btnQuitter = new JButton("Quitter");
        panel.add(btnRejouer);
        panel.add(btnQuitter);
        return panel;
    }

    /**
     * Affiche l'écran en mode victoire.
     * Configure le message de victoire avec une couleur verte
     * et affiche les statistiques de la partie.
     *
     * @param stats Les statistiques à afficher (format texte avec retours à la ligne)
     */
    public void afficherVictoire(String stats) {
        lblResultat.setText("🎉 VICTOIRE !");
        lblResultat.setForeground(new Color(0, 150, 0));
        afficherStats(stats);
    }

    /**
     * Affiche l'écran en mode défaite.
     * Configure le message de défaite avec une couleur rouge
     * et affiche les statistiques de la partie.
     *
     * @param stats Les statistiques à afficher (format texte avec retours à la ligne)
     */
    public void afficherDefaite(String stats) {
        lblResultat.setText("💀 DÉFAITE");
        lblResultat.setForeground(Color.RED);
        afficherStats(stats);
    }

    /**
     * Formate et affiche les statistiques dans le label.
     * Convertit les retours à la ligne en balises HTML pour l'affichage.
     *
     * @param stats Les statistiques en format texte
     */
    private void afficherStats(String stats) {
        String statsHtml = "<html><center>" + stats.replace("\n", "<br>") + "</center></html>";
        lblStats. setText(statsHtml);
    }

    /**
     * Retourne le bouton "Rejouer".
     * Permet au contrôleur d'y attacher un écouteur d'événements.
     *
     * @return Le bouton Rejouer
     */
    public JButton getBtnRejouer() {
        return btnRejouer;
    }

    /**
     * Retourne le bouton "Quitter".
     * Permet au contrôleur d'y attacher un écouteur d'événements.
     *
     * @return Le bouton Quitter
     */
    public JButton getBtnQuitter() {
        return btnQuitter;
    }
}