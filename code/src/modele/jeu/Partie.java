package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import modele. Coordonnee;
import modele.Observateur;
import modele.arme. TypeArme;
import modele.joueur.Joueur;
import modele.joueur. StrategieIntelligente;

public class Partie {

    private List<Observateur> observateurs;
    private Joueur joueurHumain;
    private Joueur ordi;
    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo;
    private ConfigurationJeu config;
    private Random random;

    // CODES UNICODE SÛRS
    private static final String E_WARNING = "\u26A0";
    private static final String E_TORNADE = "\uD83C\uDF2A";
    private static final String E_TROU_NOIR = "\u26AB";
    private static final String E_SONAR = "\uD83D\uDCE1";
    private static final String E_BOMBE = "\uD83D\uDCA3";
    private static final String E_ILE = "\uD83C\uDFDD";
    private static final String E_ROBOT = "\uD83E\uDD16";

    private int numeroTour = 0;
    private int tirsJoueurDansEau = 0;
    private int tirsOrdiDansEau = 0;
    private int malusTornadeJoueur = 0;
    private int malusTornadeOrdi = 0;

    public Partie(ConfigurationJeu config) {
        this.config = config;
        this.observateurs = new ArrayList<>();
        this.random = new Random();
        this.joueurHumain = new Joueur("Joueur", config.getTailleGrille());
        this.ordi = new Joueur("Ordinateur", config.getTailleGrille());
        this.ordi.setStrategie(new StrategieIntelligente());
        this.enCours = false;

        // En mode île, configurer les joueurs
        if (config.isModeIle()) {
            joueurHumain.configurerModeIle();
            ordi.configurerModeIle();
        }
    }

    public void abonner(Observateur o) {
        if (! observateurs.contains(o)) observateurs.add(o);
    }

    public void forcerMiseAJourVues() {
        notifierGrilles();
        notifierStats();
        if (messageInfo != null) notifierMessage(messageInfo);
    }

    private void notifierGrilles() {
        for (Observateur o : observateurs) o.miseAJourGrilles();
    }

    private void notifierMessage(String msg) {
        this.messageInfo = msg;
        for (Observateur o :  observateurs) o.miseAJourMessage(msg);
    }

    private void notifierStats() {
        int stockBombe = joueurHumain. getStock(TypeArme.BOMBE);
        int stockSonar = joueurHumain. getStock(TypeArme.SONAR);
        boolean sonarUtilisable = joueurHumain. aSousMarinVivant();
        for (Observateur o : observateurs) {
            o.miseAJourStats(numeroTour, tirsJoueurDansEau, tirsOrdiDansEau, malusTornadeJoueur, stockBombe, stockSonar, sonarUtilisable);
        }
    }

    private void notifierFin(String msg, boolean gagne) {
        for (Observateur o : observateurs) o.finDePartie(msg, gagne);
    }

    public void demarrerPartie() {
        // Si la flotte du joueur humain est vide, on place aléatoirement
        if (joueurHumain.getNavires().isEmpty()) {
            joueurHumain.placerFlotteAleatoire(config);
            // En mode classique seulement, on place les pièges
            if (! config.isModeIle()) {
                joueurHumain.placerPiegesAleatoire();
            }
        }

        // L'ordi se prépare
        ordi.placerFlotteAleatoire(config);
        // En mode classique seulement, on place les pièges pour l'ordi
        if (! config.isModeIle()) {
            ordi.placerPiegesAleatoire();
        }

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;
        messageInfo = "La partie commence !" + (config.isModeIle() ? " " + E_ILE + " Mode Île actif !" : "");
        notifierGrilles();
        notifierMessage(messageInfo);
        notifierStats();
    }

    public void jouerCoup(Coordonnee cibleBrute, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur attaquant = joueurHumain;
        Joueur defenseur = ordi;
        int taille = defenseur.getGrille().getTaille();

        // Appliquer le malus tornade si actif
        Coordonnee cibleReelle = cibleBrute;
        if (malusTornadeJoueur > 0) {
            int nx = (cibleBrute.getX() + 5) % taille;
            int ny = (cibleBrute.getY() + 5) % taille;
            cibleReelle = new Coordonnee(nx, ny);
            malusTornadeJoueur--;
            notifierMessage(E_TORNADE + " TORNADE !  Tir dévié vers " + cibleReelle);
        }

        // En mode île, vérifications spéciales
        if (config.isModeIle()) {
            boolean cibleSurIle = defenseur.getGrille().estDansIle(cibleReelle);

            // On ne peut pas utiliser la bombe si une case touchée est sur l'île
            if (armeSelectionnee == TypeArme. BOMBE && cibleSurIle) {
                notifierMessage(E_WARNING + " Impossible d'utiliser la bombe sur l'île !");
                return;
            }

            // On ne peut pas utiliser le sonar sur l'île
            if (armeSelectionnee == TypeArme.SONAR && cibleSurIle) {
                notifierMessage(E_WARNING + " Impossible d'utiliser le sonar sur l'île !");
                return;
            }
        }

        modele.arme. Arme arme = attaquant.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            notifierMessage("Plus de munitions !");
            return;
        }
        if (armeSelectionnee == TypeArme.SONAR && ! attaquant.aSousMarinVivant()) {
            notifierMessage("Impossible :  Sous-marin HS !");
            return;
        }

        // --- Traitement SONAR ---
        if (arme instanceof modele.arme.Sonar) {
            int detecte = ((modele. arme.Sonar) arme).sonder(defenseur.getGrille(), cibleReelle);
            notifierMessage(E_SONAR + " SONAR : " + detecte + " échos détectés en " + cibleReelle);
            attaquant.consommerMunition(armeSelectionnee);
            notifierStats();
            passerTour();
            return;
        }

        // --- Tir Normal (Missile, Bombe) ---
        ResultatTir resultat = defenseur.subirTir(cibleReelle, arme);

        if (resultat == ResultatTir. DEJA_TOUCHE) {
            notifierMessage(E_WARNING + " Case déjà touchée !");
            return;
        }

        attaquant.consommerMunition(armeSelectionnee);

        // Traitement des résultats
        traiterResultatTir(resultat, cibleReelle, attaquant, true);

        notifierGrilles();
        notifierStats();

        if (defenseur.aPerdu()) {
            enCours = false;
            notifierFin("VICTOIRE !  Vous avez gagné.", true);
        } else {
            passerTour();
        }
    }

    /**
     * Traite le résultat d'un tir (pour joueur ou IA)
     */
    private void traiterResultatTir(ResultatTir resultat, Coordonnee cible, Joueur attaquant, boolean estJoueurHumain) {
        String prefix = estJoueurHumain ? "" : E_ROBOT + " IA :  ";

        switch (resultat) {
            case PIEGE_TROU_NOIR:
                attaquant.getGrille().recevoirTir(cible);
                notifierMessage(prefix + E_TROU_NOIR + " TROU NOIR ! Le tir se retourne !");
                break;
            case PIEGE_TORNADE:
                if (estJoueurHumain) {
                    malusTornadeJoueur = 3;
                } else {
                    malusTornadeOrdi = 3;
                }
                notifierMessage(prefix + E_TORNADE + " TORNADE ! Malus pour 3 tours.");
                break;
            case ILE_VIDE:
                notifierMessage(prefix + E_ILE + " Fouille de l'île en " + cible + " :  Rien trouvé.");
                break;
            case ILE_ARME_BOMBE:
                attaquant.ajouterArme(TypeArme.BOMBE);
                notifierMessage(prefix + E_ILE + " " + E_BOMBE + " TROUVÉ ! " + (estJoueurHumain ? "Vous avez" : "L'IA a") + " récupéré une BOMBE !");
                break;
            case ILE_ARME_SONAR:
                attaquant.ajouterArme(TypeArme.SONAR);
                notifierMessage(prefix + E_ILE + " " + E_SONAR + " TROUVÉ ! " + (estJoueurHumain ?  "Vous avez" : "L'IA a") + " récupéré un SONAR !");
                break;
            case MANQUE:
                if (estJoueurHumain) {
                    tirsJoueurDansEau++;
                } else {
                    tirsOrdiDansEau++;
                }
                notifierMessage(prefix + "Tir en " + cible + " : " + resultat);
                break;
            default:
                notifierMessage(prefix + "Tir en " + cible + " : " + resultat);
                break;
        }
    }

    private void passerTour() {
        joueurCourant = ordi;
        jouerTourIA();
        joueurCourant = joueurHumain;
        numeroTour++;
        notifierStats();
        if (joueurHumain. aPerdu()) {
            enCours = false;
            notifierFin("DÉFAITE...  L'ordi a gagné.", false);
        }
    }

    private void jouerTourIA() {
        // L'IA choisit quelle arme utiliser
        TypeArme armeChoisie = choisirArmeIA();

        Coordonnee c = ordi.choisirCible(joueurHumain. getGrille());

        // Appliquer le malus tornade si actif
        if (malusTornadeOrdi > 0) {
            int t = joueurHumain. getGrille().getTaille();
            c = new Coordonnee((c.getX() + 5) % t, (c. getY() + 5) % t);
            malusTornadeOrdi--;
            notifierMessage(E_ROBOT + " " + E_TORNADE + " Tir IA dévié par la tornade !");
        }

        // Vérifications pour le mode île
        if (config.isModeIle()) {
            boolean cibleSurIle = joueurHumain. getGrille().estDansIle(c);
            // Si l'IA veut utiliser bombe/sonar sur l'île, elle repasse au missile
            if ((armeChoisie == TypeArme. BOMBE || armeChoisie == TypeArme. SONAR) && cibleSurIle) {
                armeChoisie = TypeArme. MISSILE;
            }
        }

        modele.arme. Arme arme = ordi.selectionnerArme(armeChoisie);

        // Si l'arme n'est pas disponible, fallback sur missile
        if (arme == null) {
            arme = ordi.selectionnerArme(TypeArme.MISSILE);
            armeChoisie = TypeArme. MISSILE;
        }

        // Vérification sonar (besoin d'un sous-marin vivant)
        if (armeChoisie == TypeArme.SONAR && !ordi.aSousMarinVivant()) {
            arme = ordi.selectionnerArme(TypeArme. MISSILE);
            armeChoisie = TypeArme.MISSILE;
        }

        // Traitement du sonar pour l'IA
        if (arme instanceof modele.arme. Sonar) {
            int detecte = ((modele.arme.Sonar) arme).sonder(joueurHumain.getGrille(), c);
            notifierMessage(E_ROBOT + " " + E_SONAR + " IA utilise le SONAR en " + c + " : " + detecte + " échos !");
            ordi.consommerMunition(TypeArme.SONAR);
            notifierGrilles();
            return;
        }

        // Tir normal
        ResultatTir res = joueurHumain. subirTir(c, arme);
        ordi.retourTir(c, res);

        // Consommer la munition si ce n'est pas un missile
        if (armeChoisie != TypeArme.MISSILE) {
            ordi.consommerMunition(armeChoisie);
        }

        // Log de l'arme utilisée
        if (armeChoisie == TypeArme.BOMBE) {
            notifierMessage(E_ROBOT + " " + E_BOMBE + " IA utilise la BOMBE en " + c + " !");
        }

        // Traiter le résultat
        traiterResultatTir(res, c, ordi, false);

        notifierGrilles();
    }

    /**
     * L'IA choisit intelligemment quelle arme utiliser
     */
    private TypeArme choisirArmeIA() {
        // Probabilité d'utiliser une arme spéciale si disponible
        // L'IA utilise ses armes de manière stratégique

        int stockBombe = ordi.getStock(TypeArme. BOMBE);
        int stockSonar = ordi.getStock(TypeArme.SONAR);
        boolean sousMarinVivant = ordi. aSousMarinVivant();

        // En mode île, l'IA peut aussi fouiller l'île adverse
        // Mais elle utilise toujours le missile pour ça

        // 20% de chance d'utiliser la bombe si disponible
        if (stockBombe > 0 && random.nextInt(100) < 20) {
            return TypeArme. BOMBE;
        }

        // 15% de chance d'utiliser le sonar si disponible et sous-marin vivant
        if (stockSonar > 0 && sousMarinVivant && random.nextInt(100) < 15) {
            return TypeArme.SONAR;
        }

        // Sinon, missile standard
        return TypeArme.MISSILE;
    }

    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public boolean estEnCours() { return enCours; }
    public int getNumeroTour() { return numeroTour; }
    public int getTirsJoueurDansEau() { return tirsJoueurDansEau; }
    public int getTirsOrdiDansEau() { return tirsOrdiDansEau; }
    public ConfigurationJeu getConfig() { return config; }
}