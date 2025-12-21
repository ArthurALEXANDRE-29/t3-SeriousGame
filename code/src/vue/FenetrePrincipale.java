package vue;

import javax.swing.*;
import java.awt.*;
import modele.jeu.Grille;
import modele.jeu.ConfigurationJeu;

public class FenetrePrincipale extends JFrame {

    private EcranConfiguration ecranConfiguration;
    private EcranPlacement ecranPlacement;
    private EcranJeu ecranJeu;
    private EcranFinPartie ecranFinPartie;

    private CardLayout cardLayout;
    private JPanel conteneurPrincipal;

    public static final String ECRAN_CONFIGURATION = "CONFIGURATION";
    public static final String ECRAN_PLACEMENT = "PLACEMENT";
    public static final String ECRAN_JEU = "JEU";
    public static final String ECRAN_FIN = "FIN";

    public FenetrePrincipale() {
        this.setTitle("Bataille Navale - Projet A31");
        this.setSize(1150, 750);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        conteneurPrincipal = new JPanel(cardLayout);

        ecranConfiguration = new EcranConfiguration();
        conteneurPrincipal.add(ecranConfiguration, ECRAN_CONFIGURATION);

        ecranFinPartie = new EcranFinPartie();
        conteneurPrincipal. add(ecranFinPartie, ECRAN_FIN);

        this.setContentPane(conteneurPrincipal);
        afficherEcran(ECRAN_CONFIGURATION);
    }

    public void initialiserEcranPlacement(Grille grilleJoueur, ConfigurationJeu config) {
        this.ecranPlacement = new EcranPlacement(grilleJoueur, config);
        conteneurPrincipal.add(ecranPlacement, ECRAN_PLACEMENT);
        this.revalidate();
        this.repaint();
    }

    public void mettreAJourEcranPlacement(Grille nouvelleGrille) {
        if (ecranPlacement != null) {
            ecranPlacement.setGrille(nouvelleGrille);
        }
    }

    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire, boolean modeIle) {
        this.ecranJeu = new EcranJeu(gJoueur, gAdversaire, modeIle);
        conteneurPrincipal.add(ecranJeu. getMainPanel(), ECRAN_JEU);
        this.revalidate();
        this.repaint();
    }

    // Méthode de compatibilité
    public void initialiserEcranJeu(Grille gJoueur, Grille gAdversaire) {
        initialiserEcranJeu(gJoueur, gAdversaire, false);
    }

    public void afficherEcran(String nomEcran) {
        cardLayout.show(conteneurPrincipal, nomEcran);
    }

    public void afficherFinPartie(boolean victoire, String stats) {
        if (victoire) {
            ecranFinPartie.afficherVictoire(stats);
        } else {
            ecranFinPartie.afficherDefaite(stats);
        }
        afficherEcran(ECRAN_FIN);
    }

    public EcranConfiguration getEcranConfiguration() { return ecranConfiguration; }
    public EcranPlacement getEcranPlacement() { return ecranPlacement; }
    public EcranJeu getEcranJeu() { return ecranJeu; }
    public EcranFinPartie getEcranFinPartie() { return ecranFinPartie; }
}