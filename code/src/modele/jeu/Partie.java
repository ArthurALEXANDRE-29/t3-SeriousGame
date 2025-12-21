package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import java.util. Random;

import modele. Coordonnee;
import modele. Observateur;
import modele.arme. Arme;
import modele.arme. Sonar;
import modele.arme. TypeArme;
import modele.joueur.Joueur;
import modele.joueur. StrategieIntelligente;

/**
 * Gère le déroulement d'une partie de bataille navale.
 * Coordonne les actions entre le joueur humain et l'ordinateur.
 *
 * @version 1.0
 */
public class Partie {

    // Constantes pour les emojis (Unicode)
    private static final String E_WARNING = "\u26A0";
    private static final String E_TORNADE = "\uD83C\uDF2A";
    private static final String E_TROU_NOIR = "\u26AB";
    private static final String E_SONAR = "\uD83D\uDCE1";
    private static final String E_BOMBE = "\uD83D\uDCA3";
    private static final String E_ILE = "\uD83C\uDFDD";
    private static final String E_ROBOT = "\uD83E\uDD16";

    // Probabilités pour l'IA
    private static final int PROBA_IA_BOMBE = 20;
    private static final int PROBA_IA_SONAR = 15;

    // Décalage tornade
    private static final int DECALAGE_TORNADE = 5;
    private static final int DUREE_MALUS_TORNADE = 3;

    private final List<Observateur> observateurs;
    private final Joueur joueurHumain;
    private final Joueur ordi;
    private final ConfigurationJeu config;
    private final Random random;

    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo;
    private int numeroTour;
    private int tirsJoueurDansEau;
    private int tirsOrdiDansEau;
    private int malusTornadeJoueur;
    private int malusTornadeOrdi;

    /**
     * Constructeur de la partie.
     *
     * @param config La configuration de la partie
     */
    public Partie(ConfigurationJeu config) {
        this.config = config;
        this. observateurs = new ArrayList<>();
        this.random = new Random();
        this.joueurHumain = new Joueur("Joueur", config.getTailleGrille());
        this.ordi = new Joueur("Ordinateur", config.getTailleGrille());
        this.ordi.setStrategie(new StrategieIntelligente());
        this.enCours = false;

        initialiserCompteurs();

        if (config.isModeIle()) {
            joueurHumain.configurerModeIle();
            ordi.configurerModeIle();
        }
    }

    /**
     * Initialise tous les compteurs à zéro.
     */
    private void initialiserCompteurs() {
        numeroTour = 0;
        tirsJoueurDansEau = 0;
        tirsOrdiDansEau = 0;
        malusTornadeJoueur = 0;
        malusTornadeOrdi = 0;
    }

    /**
     * Abonne un observateur aux notifications de la partie.
     *
     * @param o L'observateur à abonner
     */
    public void abonner(Observateur o) {
        if (! observateurs.contains(o)) {
            observateurs.add(o);
        }
    }

    /**
     * Force la mise à jour de toutes les vues.
     */
    public void forcerMiseAJourVues() {
        notifierGrilles();
        notifierStats();
        if (messageInfo != null) {
            notifierMessage(messageInfo);
        }
    }

    // ==================== NOTIFICATIONS ====================

    private void notifierGrilles() {
        observateurs.forEach(Observateur::miseAJourGrilles);
    }

    private void notifierMessage(String msg) {
        this.messageInfo = msg;
        observateurs.forEach(o -> o.miseAJourMessage(msg));
    }

    private void notifierStats() {
        int stockBombe = joueurHumain. getStock(TypeArme.BOMBE);
        int stockSonar = joueurHumain. getStock(TypeArme.SONAR);
        boolean sonarUtilisable = joueurHumain.aSousMarinVivant();

        observateurs.forEach(o -> o.miseAJourStats(
                numeroTour, tirsJoueurDansEau, tirsOrdiDansEau,
                malusTornadeJoueur, stockBombe, stockSonar, sonarUtilisable
        ));
    }

    private void notifierFin(String msg, boolean gagne) {
        observateurs.forEach(o -> o.finDePartie(msg, gagne));
    }

    // ==================== DÉMARRAGE ====================

    /**
     * Démarre la partie.
     */
    public void demarrerPartie() {
        // Placement du joueur humain si nécessaire
        if (joueurHumain. getNavires().isEmpty()) {
            joueurHumain.placerFlotteAleatoire(config);
            if (! config.isModeIle()) {
                joueurHumain. placerPiegesAleatoire();
            }
        }

        // Placement de l'ordinateur
        ordi.placerFlotteAleatoire(config);
        if (!config.isModeIle()) {
            ordi. placerPiegesAleatoire();
        }

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;

        messageInfo = "La partie commence !" + (config.isModeIle() ? " " + E_ILE + " Mode Île actif !" : "");
        notifierGrilles();
        notifierMessage(messageInfo);
        notifierStats();
    }

    // ==================== TOUR DU JOUEUR ====================

    /**
     * Joue un coup du joueur humain.
     *
     * @param cibleBrute La coordonnée ciblée
     * @param armeSelectionnee Le type d'arme utilisé
     */
    public void jouerCoup(Coordonnee cibleBrute, TypeArme armeSelectionnee) {
        if (! enCours || joueurCourant != joueurHumain) return;

        // Appliquer le malus tornade
        Coordonnee cibleReelle = appliquerMalusTornade(cibleBrute, malusTornadeJoueur > 0, true);

        // Vérifications mode île
        if (! verifierArmeAutorisee(armeSelectionnee, cibleReelle, ordi.getGrille())) {
            return;
        }

        // Sélection de l'arme
        Arme arme = joueurHumain.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            notifierMessage("Plus de munitions !");
            return;
        }

        // Vérification sonar
        if (armeSelectionnee == TypeArme.SONAR && !joueurHumain. aSousMarinVivant()) {
            notifierMessage("Impossible :  Sous-marin HS !");
            return;
        }

        // Exécution du tir
        if (arme instanceof Sonar) {
            executerSonar((Sonar) arme, cibleReelle, joueurHumain, ordi);
        } else {
            executerTir(arme, cibleReelle, joueurHumain, ordi, armeSelectionnee, true);
        }
    }

    /**
     * Applique le malus tornade à une coordonnée.
     *
     * @param cible La coordonnée originale
     * @param actif true si le malus est actif
     * @param estJoueur true si c'est le joueur humain
     * @return La coordonnée modifiée
     */
    private Coordonnee appliquerMalusTornade(Coordonnee cible, boolean actif, boolean estJoueur) {
        if (! actif) return cible;

        int taille = estJoueur ? ordi.getGrille().getTaille() : joueurHumain. getGrille().getTaille();
        int nx = (cible.getX() + DECALAGE_TORNADE) % taille;
        int ny = (cible.getY() + DECALAGE_TORNADE) % taille;

        if (estJoueur) {
            malusTornadeJoueur--;
        } else {
            malusTornadeOrdi--;
        }

        notifierMessage(E_TORNADE + " TORNADE !  Tir dévié vers (" + nx + "," + ny + ")");
        return new Coordonnee(nx, ny);
    }

    /**
     * Vérifie si l'arme est autorisée sur la cible (restrictions mode île).
     *
     * @param arme Le type d'arme
     * @param cible La coordonnée ciblée
     * @param grilleDefenseur La grille du défenseur
     * @return true si l'arme est autorisée
     */
    private boolean verifierArmeAutorisee(TypeArme arme, Coordonnee cible, Grille grilleDefenseur) {
        if (! config.isModeIle()) return true;

        boolean surIle = grilleDefenseur.estDansIle(cible);

        if (arme == TypeArme.BOMBE && surIle) {
            notifierMessage(E_WARNING + " Impossible d'utiliser la bombe sur l'île !");
            return false;
        }

        if (arme == TypeArme.SONAR && surIle) {
            notifierMessage(E_WARNING + " Impossible d'utiliser le sonar sur l'île !");
            return false;
        }

        return true;
    }

    /**
     * Exécute un tir sonar.
     */
    private void executerSonar(Sonar sonar, Coordonnee cible, Joueur attaquant, Joueur defenseur) {
        int detecte = sonar.sonder(defenseur.getGrille(), cible);
        notifierMessage(E_SONAR + " SONAR :  " + detecte + " échos détectés en " + cible);
        attaquant.consommerMunition(TypeArme.SONAR);
        notifierStats();
        passerTour();
    }

    /**
     * Exécute un tir normal (missile ou bombe).
     */
    private void executerTir(Arme arme, Coordonnee cible, Joueur attaquant, Joueur defenseur,
                             TypeArme typeArme, boolean estJoueur) {
        ResultatTir resultat = defenseur.subirTir(cible, arme);

        if (resultat == ResultatTir. DEJA_TOUCHE) {
            notifierMessage(E_WARNING + " Case déjà touchée !");
            return;
        }

        attaquant.consommerMunition(typeArme);
        traiterResultatTir(resultat, cible, attaquant, estJoueur);
        notifierGrilles();
        notifierStats();

        if (defenseur.aPerdu()) {
            terminerPartie(estJoueur);
        } else if (estJoueur) {
            passerTour();
        }
    }

    /**
     * Traite le résultat d'un tir.
     */
    private void traiterResultatTir(ResultatTir resultat, Coordonnee cible, Joueur attaquant, boolean estJoueur) {
        String prefix = estJoueur ? "" : E_ROBOT + " IA :  ";

        switch (resultat) {
            case PIEGE_TROU_NOIR:
                attaquant.getGrille().recevoirTir(cible);
                notifierMessage(prefix + E_TROU_NOIR + " TROU NOIR !  Le tir se retourne !");
                break;

            case PIEGE_TORNADE:
                if (estJoueur) {
                    malusTornadeJoueur = DUREE_MALUS_TORNADE;
                } else {
                    malusTornadeOrdi = DUREE_MALUS_TORNADE;
                }
                notifierMessage(prefix + E_TORNADE + " TORNADE ! Malus pour 3 tours.");
                break;

            case ILE_VIDE:
                notifierMessage(prefix + E_ILE + " Fouille de l'île :  Rien trouvé.");
                break;

            case ILE_ARME_BOMBE:
                attaquant.ajouterArme(TypeArme. BOMBE);
                notifierMessage(prefix + E_ILE + " " + E_BOMBE + " BOMBE trouvée !");
                break;

            case ILE_ARME_SONAR:
                attaquant.ajouterArme(TypeArme.SONAR);
                notifierMessage(prefix + E_ILE + " " + E_SONAR + " SONAR trouvé !");
                break;

            case MANQUE:
                if (estJoueur) {
                    tirsJoueurDansEau++;
                } else {
                    tirsOrdiDansEau++;
                }
                notifierMessage(prefix + "Tir en " + cible + " : À l'eau !");
                break;

            case TOUCHE:
                notifierMessage(prefix + "Tir en " + cible + " : Touché !");
                break;

            case COULE:
                notifierMessage(prefix + "Tir en " + cible + " : Coulé !");
                break;

            default:
                notifierMessage(prefix + "Tir en " + cible + " : " + resultat);
        }
    }

    // ==================== TOUR DE L'IA ====================

    /**
     * Passe au tour de l'IA puis revient au joueur.
     */
    private void passerTour() {
        joueurCourant = ordi;
        jouerTourIA();
        joueurCourant = joueurHumain;
        numeroTour++;
        notifierStats();

        if (joueurHumain. aPerdu()) {
            terminerPartie(false);
        }
    }

    /**
     * Joue le tour de l'IA.
     */
    private void jouerTourIA() {
        TypeArme armeChoisie = choisirArmeIA();
        Coordonnee cible = ordi.choisirCible(joueurHumain.getGrille());

        // Appliquer malus tornade
        if (malusTornadeOrdi > 0) {
            cible = appliquerMalusTornade(cible, true, false);
        }

        // Restrictions mode île
        if (config.isModeIle() && joueurHumain. getGrille().estDansIle(cible)) {
            if (armeChoisie == TypeArme.BOMBE || armeChoisie == TypeArme. SONAR) {
                armeChoisie = TypeArme. MISSILE;
            }
        }

        Arme arme = ordi.selectionnerArme(armeChoisie);
        if (arme == null || (armeChoisie == TypeArme.SONAR && !ordi. aSousMarinVivant())) {
            arme = ordi.selectionnerArme(TypeArme. MISSILE);
            armeChoisie = TypeArme. MISSILE;
        }

        // Exécution
        if (arme instanceof Sonar) {
            int detecte = ((Sonar) arme).sonder(joueurHumain. getGrille(), cible);
            notifierMessage(E_ROBOT + " " + E_SONAR + " IA utilise le SONAR : " + detecte + " échos !");
            ordi.consommerMunition(TypeArme.SONAR);
        } else {
            if (armeChoisie == TypeArme.BOMBE) {
                notifierMessage(E_ROBOT + " " + E_BOMBE + " IA utilise la BOMBE !");
            }
            ResultatTir res = joueurHumain. subirTir(cible, arme);
            ordi.retourTir(cible, res);
            if (armeChoisie != TypeArme. MISSILE) {
                ordi.consommerMunition(armeChoisie);
            }
            traiterResultatTir(res, cible, ordi, false);
        }

        notifierGrilles();
    }

    /**
     * Choisit une arme pour l'IA selon des probabilités.
     *
     * @return Le type d'arme choisi
     */
    private TypeArme choisirArmeIA() {
        if (ordi.getStock(TypeArme. BOMBE) > 0 && random.nextInt(100) < PROBA_IA_BOMBE) {
            return TypeArme.BOMBE;
        }
        if (ordi.getStock(TypeArme. SONAR) > 0 && ordi.aSousMarinVivant() && random.nextInt(100) < PROBA_IA_SONAR) {
            return TypeArme. SONAR;
        }
        return TypeArme.MISSILE;
    }

    /**
     * Termine la partie.
     *
     * @param victoireJoueur true si le joueur a gagné
     */
    private void terminerPartie(boolean victoireJoueur) {
        enCours = false;
        if (victoireJoueur) {
            notifierFin("VICTOIRE !  Vous avez gagné.", true);
        } else {
            notifierFin("DÉFAITE...  L'ordinateur a gagné.", false);
        }
    }

    // ==================== GETTERS ====================

    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public boolean estEnCours() { return enCours; }
    public int getNumeroTour() { return numeroTour; }
    public int getTirsJoueurDansEau() { return tirsJoueurDansEau; }
    public int getTirsOrdiDansEau() { return tirsOrdiDansEau; }
    public ConfigurationJeu getConfig() { return config; }
}