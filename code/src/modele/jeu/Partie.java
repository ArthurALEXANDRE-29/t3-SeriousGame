package modele.jeu;

import java.util.ArrayList;
import java.util.List;
import modele.Coordonnee;
import modele.Observable;
import modele.Observateur;
import modele.arme.TypeArme;
import modele.joueur.Joueur;

public class Partie implements Observable {
    // Liste des observateurs (l'écran de jeu)
    private List<Observateur> observateurs;

    // Les deux joueurs
    private Joueur joueurHumain;
    private Joueur ordi;

    // État de la partie
    private Joueur joueurCourant;
    private boolean enCours;
    private String messageInfo; // Message à afficher (ex: "Touché !")

    // --- CONSTRUCTEUR (C'est lui qui manquait !) ---
    public Partie(int tailleGrille) {
        this.observateurs = new ArrayList<>();
        // On crée les deux joueurs avec la taille demandée
        this.joueurHumain = new Joueur("Joueur", tailleGrille);
        this.ordi = new Joueur("Ordinateur", tailleGrille);
        this.enCours = false;
    }

    // --- MÉTHODES DE JEU ---

    public void initialiserPartie() {
        // Placement automatique des bateaux pour commencer simple (Niveau 2)
        joueurHumain.placerFlotteAleatoire();
        ordi.placerFlotteAleatoire();

        // Le joueur commence toujours
        joueurCourant = joueurHumain;
        enCours = true;
        messageInfo = "La partie commence ! À vous de jouer.";

        notifierObservateurs();
    }

    public void jouerCoup(Coordonnee cible, TypeArme armeSelectionnee) {
        if (!enCours || joueurCourant != joueurHumain) return;

        Joueur adversaire = ordi;

        // 1. Sélection de l'arme
        modele.arme.Arme arme = joueurHumain.selectionnerArme(armeSelectionnee);
        if (arme == null) {
            messageInfo = "Plus de munitions pour cette arme !";
            notifierObservateurs();
            return;
        }

        // 2. Tir sur l'adversaire
        ResultatTir resultat = adversaire.subirTir(cible, arme);
        joueurHumain.consommerMunition(armeSelectionnee); // On décrémente le stock

        // 3. Mise à jour du message
        messageInfo = "Tir en " + cible + " : " + resultat;

        // 4. Vérification de victoire
        if (adversaire.aPerdu()) {
            enCours = false;
            messageInfo = "BRAVO ! Vous avez gagné !";
        } else {
            // Tour de l'IA
            passerTour();
        }

        notifierObservateurs();
    }

    private void passerTour() {
        joueurCourant = ordi;
        jouerTourIA(); // L'IA joue tout de suite

        // On repasse la main au joueur
        joueurCourant = joueurHumain;

        if (joueurHumain.aPerdu()) {
            enCours = false;
            messageInfo = "PERDU ! L'ordinateur a gagné.";
        }
    }

    private void jouerTourIA() {
        // IA simpliste : tir aléatoire
        int taille = joueurHumain.getGrille().getTaille();
        int x = (int)(Math.random() * taille);
        int y = (int)(Math.random() * taille);
        Coordonnee cible = new Coordonnee(x, y);

        // L'IA utilise toujours le Missile Standard
        modele.arme.Arme armeIA = ordi.selectionnerArme(TypeArme.MISSILE);
        ResultatTir res = joueurHumain.subirTir(cible, armeIA);

        messageInfo += " | L'IA a tiré en " + cible + " (" + res + ")";
    }

    // --- GETTERS (Ils manquaient aussi) ---

    public Joueur getJoueurHumain() { return joueurHumain; }
    public Joueur getOrdi() { return ordi; }
    public String getMessageInfo() { return messageInfo; }
    public boolean estEnCours() { return enCours; }

    // --- IMPLÉMENTATION OBSERVABLE ---

    @Override
    public void ajouterObservateur(Observateur o) {
        observateurs.add(o);
    }

    @Override
    public void supprimerObservateur(Observateur o) {
        observateurs.remove(o);
    }

    @Override
    public void notifierObservateurs() {
        for (Observateur o : observateurs) {
            o.miseAJour();
        }
    }
}