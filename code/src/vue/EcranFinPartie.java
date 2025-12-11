package vue;

import javax. swing.*;
import java.awt.*;

public class EcranFinPartie extends JPanel {

    private JLabel lblResultat;
    private JLabel lblStats;
    private JButton btnRejouer;
    private JButton btnQuitter;

    public EcranFinPartie() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints. HORIZONTAL;

        // Résultat (Victoire / Défaite)
        lblResultat = new JLabel("", SwingConstants.CENTER);
        lblResultat.setFont(new Font("Arial", Font.BOLD, 32));
        gbc.gridx = 0; gbc.gridy = 0; gbc. gridwidth = 2;
        add(lblResultat, gbc);

        // Statistiques
        lblStats = new JLabel("", SwingConstants.CENTER);
        lblStats.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1;
        add(lblStats, gbc);

        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout());
        btnRejouer = new JButton("Rejouer");
        btnQuitter = new JButton("Quitter");
        panelBoutons.add(btnRejouer);
        panelBoutons.add(btnQuitter);
        gbc.gridy = 2;
        add(panelBoutons, gbc);
    }

    public void afficherVictoire(String stats) {
        lblResultat. setText("🎉 VICTOIRE !");
        lblResultat.setForeground(new Color(0, 150, 0));
        lblStats.setText("<html><center>" + stats. replace("\n", "<br>") + "</center></html>");
    }

    public void afficherDefaite(String stats) {
        lblResultat.setText("💀 DÉFAITE");
        lblResultat.setForeground(Color.RED);
        lblStats.setText("<html><center>" + stats.replace("\n", "<br>") + "</center></html>");
    }

    public JButton getBtnRejouer() { return btnRejouer; }
    public JButton getBtnQuitter() { return btnQuitter; }
}