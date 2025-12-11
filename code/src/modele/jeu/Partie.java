package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele. Observable;
import modele.Observateur;
import modele.arme.TypeArme;
import modele. joueur.Joueur;

public class Partie implements Observable {
    private List<Observateur> observateurs;

    private Joueur joueurHumain;
    private Joueur ordi;

    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo;

    // --- STATISTIQUES (E3) ---
    private int numeroTour = 0;
    private int tirsJoueurDansEau = 0;
    private int tirsOrdiDansEau = 0;

    // --- EFFET TORNADE (C4) ---
    private int malusTornadeJoueur = 0;
    private int malusTornadeOrdi = 0;

    public Partie(int tailleGrille) {
        this.observateurs = new ArrayList<>();
        this.joueurHumain = new Joueur("Joueur", tailleGrille);
        this.ordi = new Joueur("Ordinateur", tailleGrille);
        this.enCours = false;
    }

    // --- MÉTHODES DE JEU ---

    public void initialiserPartie() {
        joueurHumain.placerFlotteAleatoire();
        ordi.placerFlotteAleatoire();

        joueurHumain.placerPiegesAleatoire();
        ordi.placerPiegesAleatoire();

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;
        messageInfo = "La partie commence !  À vous de jouer.";

        notifierMiseAJourGrilles();
        notifierMiseAJourMessage(messageInfo);
        notifierMiseAJourStats();
    }

    public void demarrerPartie() {
        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;
        messageInfo = "La partie commence !  À vous de jouer.";

        notifierMiseAJourGrilles();
        notifierMiseAJourMessage(messageInfo);
        notifierMiseAJourStats();
    }

    public void jouerCoup(Coordonnee cible, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur adversaire = ordi;
        int tailleGrille = adversaire.getGrille().getTaille();

        // CORRECTION : Vérifier d'abord si la case INITIALE a déjà été touchée
        // (sauf si on est sous effet tornade, car la case finale sera différente)
        Case caseInitiale = adversaire.getGrille().getCase(cible);
        if (malusTornadeJoueur == 0 && caseInitiale != null && estCaseDejaTouchee(caseInitiale)) {
            messageInfo = "Case déjà visée ! Choisissez une autre case.";  // CORRECTION:  = au lieu de +=
            notifierMiseAJourMessage(messageInfo);
            return;
        }

        // EFFET TORNADE :  Modifier les coordonnées si le joueur est sous l'effet
        Coordonnee cibleFinale = cible;
        if (malusTornadeJoueur > 0) {
            cibleFinale = modifierCoordonnesTornade(cible, tailleGrille);
            malusTornadeJoueur--;
            messageInfo = "⚠️ TORNADE !  Tir dévié de " + cible + " vers " + cibleFinale;

            // CORRECTION : Si la case finale est déjà touchée, on tire quand même
            // (selon le README :  "le tir est considéré valide si la case initiale est valide")
            // Donc on ne bloque pas, le tir aura juste un résultat DEJA_TOUCHE
        } else {
            messageInfo = "";  // Reset du message si pas de tornade
        }

        // 1. Sélection de l'arme
        modele. arme.Arme arme = joueurHumain.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            messageInfo = "Plus de munitions pour cette arme ! ";
            notifierMiseAJourMessage(messageInfo);
            return;
        }

        // Vérification spéciale pour le Sonar
        if (armeSelectionnee == TypeArme. SONAR && !joueurHumain. aSousMarinVivant()) {
            messageInfo = "⚠️ Impossible d'utiliser le sonar : votre sous-marin est détruit ! ";
            notifierMiseAJourMessage(messageInfo);
            return;
        }

        // 2. Tir sur l'adversaire
        ResultatTir resultat = adversaire.subirTir(cibleFinale, arme);
        joueurHumain.consommerMunition(armeSelectionnee);

        // 3. Gérer les effets des pièges
        resultat = gererEffetPiege(resultat, cibleFinale, joueurHumain, adversaire);

        // 4. Mise à jour des statistiques
        if (resultat == ResultatTir.MANQUE) {
            tirsJoueurDansEau++;
        }

        // 5. Mise à jour du message
        if (messageInfo.isEmpty()) {
            messageInfo = "Tir en " + cibleFinale + " :  " + resultat;
        } else {
            messageInfo += " | Résultat : " + resultat;
        }

        // 6. Vérification de victoire
        if (adversaire.aPerdu()) {
            enCours = false;
            messageInfo = "🎉 BRAVO ! Vous avez gagné !";
            notifierMiseAJourGrilles();
            notifierFinDePartie(messageInfo, true);
        } else {
            passerTour();
            notifierMiseAJourGrilles();
            notifierMiseAJourMessage(messageInfo);
            notifierMiseAJourStats();
        }
    }

    /**
     * Gère l'effet des pièges quand ils sont touchés
     */
    private ResultatTir gererEffetPiege(ResultatTir resultat, Coordonnee cible,
                                        Joueur tireur, Joueur victime) {
        if (resultat == ResultatTir.PIEGE_TROU_NOIR) {
            messageInfo += " | 🕳️ TROU NOIR ! Tir redirigé sur votre grille ! ";

            // Rediriger le tir sur la grille du tireur
            ResultatTir resultatRedirige = tireur.getGrille().recevoirTir(cible);
            messageInfo += " | Impact :  " + resultatRedirige;

            return resultatRedirige;
        }

        if (resultat == ResultatTir.PIEGE_TORNADE) {
            messageInfo += " | 🌪️ TORNADE ! Vos 3 prochains tirs seront déviés !";

            // Appliquer le malus au tireur
            if (tireur == joueurHumain) {
                malusTornadeJoueur = 3;
            } else {
                malusTornadeOrdi = 3;
            }

            return ResultatTir. MANQUE;
        }

        return resultat;
    }

    /**
     * Modifie les coordonnées selon l'effet tornade
     */
    private Coordonnee modifierCoordonnesTornade(Coordonnee originale, int tailleGrille) {
        int newX = (originale.getX() + 5) % tailleGrille;
        int newY = (originale.getY() + 5) % tailleGrille;
        return new Coordonnee(newX, newY);
    }

    /**
     * Vérifie si une case a déjà été touchée
     */
    private boolean estCaseDejaTouchee(Case c) {
        EtatCase etat = c.getEtat();
        return etat == EtatCase.TIR_MANQUE ||
                etat == EtatCase.NAV_TOUCHE ||
                etat == EtatCase.NAV_COULE;
    }

    private void passerTour() {
        joueurCourant = ordi;
        jouerTourIA();

        joueurCourant = joueurHumain;
        numeroTour++;

        if (joueurHumain.aPerdu()) {
            enCours = false;
            messageInfo = "💀 PERDU ! L'ordinateur a gagné. ";
            notifierFinDePartie(messageInfo, false);
        }
    }

    private void jouerTourIA() {
        int taille = joueurHumain.getGrille().getTaille();
        Coordonnee cible;

        // L'IA cherche une case non touchée
        int tentatives = 0;
        int maxTentatives = taille * taille;

        do {
            int x = (int) (Math.random() * taille);
            int y = (int) (Math.random() * taille);
            cible = new Coordonnee(x, y);
            tentatives++;

            if (tentatives > maxTentatives) {
                return;
            }
        } while (estCaseDejaTouchee(joueurHumain.getGrille().getCase(cible)));

        // EFFET TORNADE pour l'IA
        Coordonnee cibleFinale = cible;
        if (malusTornadeOrdi > 0) {
            cibleFinale = modifierCoordonnesTornade(cible, taille);
            malusTornadeOrdi--;
            messageInfo += " | 🌪️ L'IA est sous tornade ! ";
        }

        // L'IA utilise toujours le Missile Standard
        modele.arme.Arme armeIA = ordi.selectionnerArme(TypeArme.MISSILE);
        ResultatTir res = joueurHumain.subirTir(cibleFinale, armeIA);

        // Gérer les pièges pour l'IA aussi
        res = gererEffetPiege(res, cibleFinale, ordi, joueurHumain);

        // Mise à jour des statistiques IA
        if (res == ResultatTir.MANQUE) {
            tirsOrdiDansEau++;
        }

        messageInfo += " | IA tire en " + cibleFinale + " (" + res + ")";
    }

    // --- GETTERS STATISTIQUES ---
    public int getNumeroTour() { return numeroTour; }
    public int getTirsJoueurDansEau() { return tirsJoueurDansEau; }
    public int getTirsOrdiDansEau() { return tirsOrdiDansEau; }
    public int getMalusTornadeJoueur() { return malusTornadeJoueur; }
    public int getMalusTornadeOrdi() { return malusTornadeOrdi; }

    // --- GETTERS ---
    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public String getMessageInfo() { return messageInfo; }
    public boolean estEnCours() { return enCours; }

    // --- IMPLÉMENTATION OBSERVABLE ---

    @Override
    public void ajouterObservateur(Observateur o) {
        if (o != null && !observateurs.contains(o)) {
            observateurs.add(o);
        }
    }

    @Override
    public void supprimerObservateur(Observateur o) {
        observateurs.remove(o);
    }

    @Override
    public void notifierMiseAJourGrilles() {
        for (Observateur o : observateurs) {
            o.miseAJourGrilles();
        }
    }

    @Override
    public void notifierMiseAJourMessage(String message) {
        for (Observateur o : observateurs) {
            o.miseAJourMessage(message);
        }
    }

    @Override
    public void notifierMiseAJourStats() {
        for (Observateur o : observateurs) {
            o.miseAJourStats(numeroTour, tirsJoueurDansEau, tirsOrdiDansEau, malusTornadeJoueur);
        }
    }

    @Override
    public void notifierFinDePartie(String message, boolean victoire) {
        for (Observateur o : observateurs) {
            o.finDePartie(message, victoire);
        }
    }
}