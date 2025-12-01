import modele.*;
import modele.jeu.Case;
import modele.jeu.Grille;
import modele.jeu.ResultatTir;
import modele.joueur.*;
import modele.arme.*;

public class main {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   TEST INTÉGRATION : JOUEUR & ARMES");
        System.out.println("=========================================\n");

        // 1. Création du Joueur
        int tailleGrille = 10;
        Joueur joueur = new Joueur("Amiral Codeur", tailleGrille);
        System.out.println("-> Joueur '" + joueur.getNom() + "' créé.");

        // 2. Placement automatique des bateaux
        System.out.println("-> Placement aléatoire de la flotte...");
        joueur.placerFlotteAleatoire();

        // 3. Affichage de la grille (Mode TRICHE pour voir les bateaux)
        System.out.println("\n[GRILLE INITIALE (Mode Triche activé)]");
        afficherGrille(joueur.getGrille(), true);

        System.out.println("\n=========================================");
        System.out.println("   DÉBUT DES TIRS DE TEST");
        System.out.println("=========================================\n");

        // --- TEST 1 : MISSILE STANDARD ---
        // On tire au centre (5,5)
        System.out.println("1. Tir de MISSILE en (5,5)");
        Arme missile = joueur.selectionnerArme(TypeArme.MISSILE);
        if (missile != null) {
            ResultatTir res = joueur.subirTir(new Coordonnee(5, 5), missile);
            System.out.println("   >>> Résultat : " + res);
        }

        // --- TEST 2 : BOMBE (Zone en croix) ---
        // On tire en (2,2) pour voir l'effet de zone
        System.out.println("\n2. Tir de BOMBE en (2,2)");
        Arme bombe = joueur.selectionnerArme(TypeArme.BOMBE);

        if (bombe != null) {
            ResultatTir res = joueur.subirTir(new Coordonnee(2, 2), bombe);
            System.out.println("   >>> Résultat global : " + res);
            joueur.consommerMunition(TypeArme.BOMBE); // On décrémente le stock
        } else {
            System.out.println("   >>> Pas de munition BOMBE !");
        }

        // --- TEST 3 : SONAR (Détection zone 3x3) ---
        // On sonde autour de (6,6)
        System.out.println("\n3. Activation SONAR en (6,6)");
        Arme sonar = joueur.selectionnerArme(TypeArme.SONAR);

        if (sonar != null) {
            // Note: Pour le sonar, le résultat visuel est affiché dans la console par la méthode utiliser()
            joueur.subirTir(new Coordonnee(6, 6), sonar);
            joueur.consommerMunition(TypeArme.SONAR);
        } else {
            System.out.println("   >>> Pas de munition SONAR !");
        }

        // 4. Affichage final (Mode JEU : on cache les bateaux non touchés)
        System.out.println("\n=========================================");
        System.out.println("[GRILLE FINALE (Vue Adversaire)]");
        afficherGrille(joueur.getGrille(), false);
    }

    /**
     * Affiche la grille dans la console.
     * @param g La grille à afficher
     * @param modeTriche Si true, affiche les bateaux intacts (B). Sinon, affiche de l'eau (.).
     */
    public static void afficherGrille(Grille g, boolean modeTriche) {
        System.out.print("   ");
        for(int x = 0; x < g.getTaille(); x++) System.out.print(x + " ");
        System.out.println();

        for (int y = 0; y < g.getTaille(); y++) {
            System.out.print(y + " |");
            for (int x = 0; x < g.getTaille(); x++) {
                Case c = g.getCase(new Coordonnee(x, y));
                String symbole = ". ";

                switch (c.getEtat()) {
                    case EAU:
                        symbole = modeTriche ? "~ " : ". ";
                        break;
                    case NAV_INTACT:
                        symbole = modeTriche ? "B " : ". "; // Caché si pas triche
                        break;
                    case TIR_MANQUE:
                        symbole = "o ";
                        break;
                    case NAV_TOUCHE:
                        symbole = "X "; // Rouge en imagination
                        break;
                    case NAV_COULE:
                        symbole = "# "; // Gros dégât
                        break;
                }
                System.out.print(symbole);
            }
            System.out.println("|");
        }
    }
}