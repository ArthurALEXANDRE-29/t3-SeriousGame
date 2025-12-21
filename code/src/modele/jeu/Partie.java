package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele.Observateur;
import modele.arme.TypeArme;
import modele.joueur.Joueur;
import modele.joueur.StrategieIntelligente;

public class Partie {

    private List<Observateur> observateurs;
    private Joueur joueurHumain;
    private Joueur ordi;
    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo;
    private ConfigurationJeu config;

    private int numeroTour = 0;
    private int tirsJoueurDansEau = 0;
    private int tirsOrdiDansEau = 0;
    private int malusTornadeJoueur = 0;
    private int malusTornadeOrdi = 0;

    public Partie(ConfigurationJeu config) {
        this.config = config;
        this.observateurs = new ArrayList<>();
        this.joueurHumain = new Joueur("Joueur", config.getTailleGrille());
        this.ordi = new Joueur("Ordinateur", config.getTailleGrille());
        this.ordi.setStrategie(new StrategieIntelligente());
        this.enCours = false;
    }

    public void abonner(Observateur o) {
        if (!observateurs.contains(o)) observateurs.add(o);
    }

    // --- NOUVELLE MÉTHODE ---
    // Permet au contrôleur de demander une mise à jour immédiate de l'interface
    // (Utile au démarrage pour afficher les munitions avant le premier tir)
    public void forcerMiseAJourVues() {
        notifierGrilles();
        notifierStats();
        if (messageInfo != null) notifierMessage(messageInfo);
    }

    private void notifierGrilles() { for (Observateur o : observateurs) o.miseAJourGrilles(); }

    private void notifierMessage(String msg) {
        this.messageInfo = msg;
        for (Observateur o : observateurs) o.miseAJourMessage(msg);
    }

    private void notifierStats() {
        int stockBombe = joueurHumain.getStock(TypeArme.BOMBE);
        int stockSonar = joueurHumain.getStock(TypeArme.SONAR);
        boolean sonarUtilisable = joueurHumain.aSousMarinVivant();

        for (Observateur o : observateurs) {
            o.miseAJourStats(numeroTour, tirsJoueurDansEau, tirsOrdiDansEau, malusTornadeJoueur, stockBombe, stockSonar, sonarUtilisable);
        }
    }

    private void notifierFin(String msg, boolean gagne) { for (Observateur o : observateurs) o.finDePartie(msg, gagne); }

    public void demarrerPartie() {
        if (joueurHumain.getNavires().isEmpty()) joueurHumain.placerFlotteAleatoire(config);
        ordi.placerFlotteAleatoire(config);
        joueurHumain.placerPiegesAleatoire();
        ordi.placerPiegesAleatoire();

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;

        // Initialisation des messages
        messageInfo = "La partie commence ! À vous de jouer.";

        // Note : notifier ici ne suffit pas toujours car la vue n'est peut-être pas encore abonnée
        notifierGrilles();
        notifierMessage(messageInfo);
        notifierStats();
    }

    public void jouerCoup(Coordonnee cibleBrute, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur attaquant = joueurHumain;
        Joueur defenseur = ordi;
        int taille = defenseur.getGrille().getTaille();

        Coordonnee cibleReelle = cibleBrute;
        if (malusTornadeJoueur > 0) {
            int nx = (cibleBrute.getX() + 5) % taille;
            int ny = (cibleBrute.getY() + 5) % taille;
            cibleReelle = new Coordonnee(nx, ny);
            malusTornadeJoueur--;
            notifierMessage("⚠️ TORNADE ! Tir dévié vers " + cibleReelle);
        }

        modele.arme.Arme arme = attaquant.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            notifierMessage("Plus de munitions pour cette arme !");
            return;
        }

        if (armeSelectionnee == TypeArme.SONAR && !attaquant.aSousMarinVivant()) {
            notifierMessage("Impossible : Sous-marin détruit !");
            return;
        }

        ResultatTir resultat = defenseur.subirTir(cibleReelle, arme);

        if (resultat == ResultatTir.DEJA_TOUCHE) {
            notifierMessage("⚠️ Case déjà touchée !");
            return;
        }

        attaquant.consommerMunition(armeSelectionnee);

        if (resultat == ResultatTir.PIEGE_TROU_NOIR) {
            attaquant.getGrille().recevoirTir(cibleReelle);
            notifierMessage("TROU NOIR ! Le tir se retourne contre vous.");
        } else if (resultat == ResultatTir.PIEGE_TORNADE) {
            malusTornadeJoueur = 3;
            notifierMessage("TORNADE ! Vous êtes maudit pour 3 tours.");
        } else {
            if (resultat == ResultatTir.MANQUE) tirsJoueurDansEau++;
            notifierMessage("Tir en " + cibleReelle + " : " + resultat);
        }

        notifierGrilles();
        notifierStats();

        if (defenseur.aPerdu()) {
            enCours = false;
            notifierFin("VICTOIRE ! Vous avez gagné.", true);
        } else {
            passerTour();
        }
    }

    private void passerTour() {
        joueurCourant = ordi;
        jouerTourIA();
        joueurCourant = joueurHumain;
        numeroTour++;
        notifierStats();
        if (joueurHumain.aPerdu()) {
            enCours = false;
            notifierFin("DÉFAITE... L'ordinateur a gagné.", false);
        }
    }

    private void jouerTourIA() {
        Coordonnee c = ordi.choisirCible(joueurHumain.getGrille());
        if (malusTornadeOrdi > 0) {
            int t = joueurHumain.getGrille().getTaille();
            c = new Coordonnee((c.getX()+5)%t, (c.getY()+5)%t);
            malusTornadeOrdi--;
        }

        modele.arme.Arme arme = ordi.selectionnerArme(TypeArme.MISSILE);
        ResultatTir res = joueurHumain.subirTir(c, arme);

        ordi.retourTir(c, res);
        if (res == ResultatTir.PIEGE_TORNADE) malusTornadeOrdi = 3;
        if (res == ResultatTir.MANQUE) tirsOrdiDansEau++;

        notifierMessage("IA joue en " + c + " (" + res + ")");
        notifierGrilles();
    }

    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public boolean estEnCours() { return enCours; }
    public int getNumeroTour() { return numeroTour; }
    public int getTirsJoueurDansEau() { return tirsJoueurDansEau; }
    public int getTirsOrdiDansEau() { return tirsOrdiDansEau; }
    public ConfigurationJeu getConfig() { return config; }
}