package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele.Observateur;
import modele.jeu.ResultatTir;
import modele.arme.TypeArme;
import modele.joueur.Joueur;
import modele.jeu.Case;
import modele.jeu.EtatCase;

public class Partie {

    // Liste des observateurs
    private List<Observateur> observateurs;

    private Joueur joueurHumain;
    private Joueur ordi;
    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo;

    // --- STATISTIQUES ---
    private int numeroTour = 0;
    private int tirsJoueurDansEau = 0;
    private int tirsOrdiDansEau = 0;

    // --- MALUS (Tornade) ---
    private int malusTornadeJoueur = 0;
    private int malusTornadeOrdi = 0;

    public Partie(int tailleGrille) {
        this.observateurs = new ArrayList<>();
        this.joueurHumain = new Joueur("Joueur", tailleGrille);
        this.ordi = new Joueur("Ordinateur", tailleGrille);
        this.enCours = false;
    }

    // --- GESTION DES OBSERVATEURS ---

    public void abonner(Observateur o) {
        if (!observateurs.contains(o)) {
            observateurs.add(o);
        }
    }

    public void desabonner(Observateur o) {
        observateurs.remove(o);
    }

    // --- NOTIFICATIONS (Les 4 méthodes) ---

    private void notifierGrilles() {
        for (Observateur o : observateurs) o.miseAJourGrilles();
    }

    private void notifierMessage(String msg) {
        this.messageInfo = msg;
        for (Observateur o : observateurs) {
            o.miseAJourMessage(msg); // C'est ici qu'on appelle la bonne méthode
        }
    }

    private void notifierStats() {
        int stockBombe = joueurHumain.getStock(TypeArme.BOMBE);
        int stockSonar = joueurHumain.getStock(TypeArme.SONAR);

        for (Observateur o : observateurs) {
            o.miseAJourStats(numeroTour, tirsJoueurDansEau, tirsOrdiDansEau, malusTornadeJoueur, stockBombe, stockSonar);
        }
    }

    private void notifierFin(String msg, boolean gagne) {
        for (Observateur o : observateurs) o.finDePartie(msg, gagne);
    }

    // --- LOGIQUE DE JEU ---

    public void initialiserPartie() {
        joueurHumain.placerFlotteAleatoire();
        ordi.placerFlotteAleatoire();
        joueurHumain.placerPiegesAleatoire();
        ordi.placerPiegesAleatoire();

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;

        notifierGrilles();
        notifierMessage("La partie commence ! À vous de jouer.");
        notifierStats();
    }

    public void demarrerPartie() {
        initialiserPartie();
    }

    public void jouerCoup(Coordonnee cibleBrute, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur attaquant = joueurHumain;
        Joueur defenseur = ordi;
        int taille = defenseur.getGrille().getTaille();

        // 1. Gestion Tornade (Déviation)
        Coordonnee cibleReelle = cibleBrute;
        if (malusTornadeJoueur > 0) {
            int nx = (cibleBrute.getX() + 5) % taille;
            int ny = (cibleBrute.getY() + 5) % taille;
            cibleReelle = new Coordonnee(nx, ny);

            malusTornadeJoueur--;
            notifierMessage("⚠️ TORNADE !  Tir dévié vers " + cibleReelle);
        }

        // 2. Vérification Munitions
        modele.arme.Arme arme = attaquant. selectionnerArme(armeSelectionnee);
        if (arme == null) {
            notifierMessage("Plus de munitions pour cette arme !");
            return;
        }

        // Vérification Sonar
        if (armeSelectionnee == TypeArme.SONAR && !attaquant.aSousMarinVivant()) {
            notifierMessage("Impossible : Sous-marin détruit !");
            return;
        }

        // 3. Tir
        ResultatTir resultat = defenseur.subirTir(cibleReelle, arme);

        // NOUVEAU : Vérification si la case a déjà été touchée
        if (resultat == ResultatTir.DEJA_TOUCHE) {
            notifierMessage("⚠️ Case déjà touchée ! Choisissez une autre cible.");
            notifierGrilles();
            return; // On ne consomme pas de munition et on ne passe pas le tour
        }

        // Consommer la munition seulement si le tir est valide
        attaquant.consommerMunition(armeSelectionnee);

        // 4. Analyse du résultat (Pièges & Stats)
        if (resultat == ResultatTir. PIEGE_TROU_NOIR) {
            attaquant.getGrille().recevoirTir(cibleReelle);
            notifierMessage("TROU NOIR ! Le tir se retourne contre vous.");
        } else if (resultat == ResultatTir.PIEGE_TORNADE) {
            malusTornadeJoueur = 3;
            notifierMessage("TORNADE ! Vous êtes maudit pour 3 tours.");
        } else {
            // Stats : Tir dans l'eau ?
            if (resultat == ResultatTir.MANQUE) tirsJoueurDansEau++;
            notifierMessage("Tir en " + cibleReelle + " : " + resultat);
        }

        // 5. Mises à jour visuelles
        notifierGrilles();
        notifierStats();

        // 6. Fin de partie ou Tour suivant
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
        notifierStats(); // +1 tour

        if (joueurHumain.aPerdu()) {
            enCours = false;
            notifierFin("DÉFAITE... L'ordinateur a gagné.", false);
        }
    }

    private void jouerTourIA() {
        int t = joueurHumain.getGrille().getTaille();
        int x = (int)(Math.random() * t);
        int y = (int)(Math.random() * t);
        Coordonnee c = new Coordonnee(x, y);

        // Gestion Tornade IA
        if (malusTornadeOrdi > 0) {
            c = new Coordonnee((x+5)%t, (y+5)%t);
            malusTornadeOrdi--;
        }

        modele.arme.Arme arme = ordi.selectionnerArme(TypeArme.MISSILE);
        ResultatTir res = joueurHumain.subirTir(c, arme);

        if (res == ResultatTir.PIEGE_TORNADE) malusTornadeOrdi = 3;
        if (res == ResultatTir.MANQUE) tirsOrdiDansEau++;

        // On complète le message pour dire ce que l'IA a fait
        notifierMessage(messageInfo + " | IA joue en " + c + " (" + res + ")");
        notifierGrilles();
    }

    // Getters
    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public boolean estEnCours() { return enCours; }
    public String getMessageInfo() { return messageInfo; }

    public int getNumeroTour() { return numeroTour; }
    public int getTirsJoueurDansEau() { return tirsJoueurDansEau; }
    public int getTirsOrdiDansEau() { return tirsOrdiDansEau; }
}