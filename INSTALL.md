# Installation et lancement - Bataille Navale

## Prérequis

- **Java JDK 17** ou supérieur
- **IDE** :  IntelliJ IDEA (recommandé) ou Eclipse

## Compilation

### Avec IntelliJ IDEA

1. Ouvrir le projet dans IntelliJ
2. Aller dans `File > Project Structure > Project`
3. Vérifier que le SDK est configuré (Java 17+)
4. Cliquer sur `Build > Build Project`

### En ligne de commande

```bash
cd code/src
javac -d ../out controleur/MainGUI.java
```

## Lancement

### Avec IntelliJ IDEA

1. Ouvrir la classe `controleur/MainGUI.java`
2. Cliquer sur le bouton ▶️ (Run) à côté de la méthode `main`

### En ligne de commande

```bash
cd code/out
java controleur.MainGUI
```

## Structure du projet

```
code/
├── src/
│   ├── controleur/     # Contrôleurs MVC
│   │   ├── MainGUI. java
│   │   └── ControleurJeu.java
│   ├── modele/         # Modèle MVC
│   │   ├── jeu/        # Logique de jeu
│   │   ├── joueur/     # Joueur et inventaire
│   │   ├── navire/     # Types de navires
│   │   ├── arme/       # Armes (Missile, Bombe, Sonar)
│   │   └── piege/      # Pièges (TrouNoir, Tornade)
│   └── vue/            # Vue MVC (Swing)
│       ├── FenetrePrincipale. java
│       ├── EcranConfiguration.java
│       ├── EcranJeu.java
│       └── EcranFinPartie.java
└── UML/                # Diagrammes PlantUML
```

## Fonctionnalités implémentées

- ✅ Grille paramétrable (6x6 à 10x10)
- ✅ 5 types de navires
- ✅ Placement aléatoire des bateaux
- ✅ Armes :  Missile, Bombe, Sonar
- ✅ Pièges :  Trou Noir, Tornade
- ✅ Détection de fin de partie
- ✅ Possibilité de rejouer

## Auteurs

- ALEXANDRE Arthur (@a.alexandre )
- PHAN Andy (@andy.phan)