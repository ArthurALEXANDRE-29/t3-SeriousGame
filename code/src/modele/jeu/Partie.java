package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import modele. Coordonnee;
import modele.Observable;
import modele.Observateur;
import modele.arme.TypeArme;
import modele.joueur.Joueur;
import modele.piege.Tornade;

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

    /**
     * Démarre la partie (appelé après le placement des bateaux)
     */
    public void demarrerPartie() {
        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;
        messageInfo = "La partie commence !  À vous de jouer.";
        notifierObservateurs();
    }

    public void initialiserPartie() {
        joueurHumain.placerFlotteAleatoire();
        ordi.placerFlotteAleatoire();

        joueurHumain.placerPiegesAleatoire();
        ordi.placerPiegesAleatoire();

        joueurCourant = joueurHumain;
        enCours = true;
        numeroTour = 1;
        messageInfo = "La partie commence !  À vous de jouer.";

        notifierObservateurs();
    }

    public void jouerCoup(Coordonnee cible, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur adversaire = ordi;
        int tailleGrille = adversaire.getGrille().getTaille();

        // EFFET TORNADE :  Modifier les coordonnées si le joueur est sous l'effet
        Coordonnee cibleFinale = cible;
        if (malusTornadeJoueur > 0) {
            cibleFinale = modifierCoordonnesTornade(cible, tailleGrille);
            malusTornadeJoueur--;
            messageInfo = "⚠️ TORNADE !  Tir dévié de " + cible + " vers " + cibleFinale + " | ";
        }

        // Vérifier si la case a déjà été touchée
        Case caseVisee = adversaire.getGrille().getCase(cibleFinale);
        if (caseVisee != null && estCaseDejaTouchee(caseVisee)) {
            messageInfo += "Case déjà visée !  Choisissez une autre case.";
            notifierChangementMessage(messageInfo);
            return;
        }

        // 1. Sélection de l'arme
        modele.arme. Arme arme = joueurHumain.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            messageInfo = "Plus de munitions pour cette arme ! ";
            notifierChangementMessage(messageInfo);
            return;
        }

        // Vérification spéciale pour le Sonar
        if (armeSelectionnee == TypeArme.SONAR && !joueurHumain.aSousMarinVivant()) {
            messageInfo = "⚠️ Impossible d'utiliser le sonar :  votre sous-marin est détruit !";
            notifierChangementMessage(messageInfo);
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
        if (! messageInfo.contains("TORNADE")) {
            messageInfo = "";
        }
        messageInfo += "Tir en " + cibleFinale + " :  " + resultat;

        // 6. Vérification de victoire
        if (adversaire.aPerdu()) {
            enCours = false;
            messageInfo = "🎉 BRAVO ! Vous avez gagné !";
            notifierFinDePartie(messageInfo, true);
        } else {
            passerTour();
            notifierObservateurs();
        }
    }

    /**
     * Gère l'effet des pièges quand ils sont touchés
     */
    private ResultatTir gererEffetPiege(ResultatTir resultat, Coordonnee cible,
                                        Joueur tireur, Joueur victime) {
        if (resultat == ResultatTir.PIEGE_TROU_NOIR) {
            messageInfo += " 🕳️ TROU NOIR ! Le tir est redirigé sur votre grille !  | ";

            // Rediriger le tir sur la grille du tireur
            ResultatTir resultatRedirige = tireur.getGrille().recevoirTir(cible);
            messageInfo += "Impact sur votre grille : " + resultatRedirige;

            return resultatRedirige;
        }

        if (resultat == ResultatTir. PIEGE_TORNADE) {
            messageInfo += " 🌪️ TORNADE !  Vos 3 prochains tirs seront déviés ! | ";

            // Appliquer le malus au tireur
            if (tireur == joueurHumain) {
                malusTornadeJoueur = 3;
            } else {
                malusTornadeOrdi = 3;
            }

            return ResultatTir.MANQUE;
        }

        return resultat;
    }

    /**
     * Modifie les coordonnées selon l'effet tornade
     */
    private Coordonnee modifierCoordonnesTornade(Coordonnee originale, int tailleGrille) {
        // Décalage de 5 cases (comme indiqué dans le README)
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
            messageInfo += " | 🌪️ L'IA est sous l'effet de la tornade ! ";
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

        messageInfo += " | L'IA a tiré en " + cibleFinale + " (" + res + ")";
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
    public void notifierObservateurs() {
        for (Observateur o : observateurs) {
            o.miseAJourTir();
        }
    }

    private void notifierChangementMessage(String message) {
        for (Observateur o : observateurs) {
            o.changementMessage(message);
        }
    }

    private void notifierFinDePartie(String message, boolean joueurAGagne) {
        for (Observateur o : observateurs) {
            o.finDePartie(message, joueurAGagne);
        }
    }
}