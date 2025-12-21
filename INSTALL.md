# Installation - Bataille Navale

Guide d'installation simple pour compiler et lancer le jeu.

## Prérequis

**Java Development Kit (JDK) 17 ou supérieur**

- Téléchargement : https://adoptium.net/
- Vérification : ouvrez un terminal et tapez `java -version`

---

## Installation

### Linux
```bash
# 1. Cloner le projet
git clone https://github.com/cestlelheure/Bataille-Navale.git
cd Bataille-Navale

# 2. Rendre le script exécutable
chmod +x build.sh

# 3. Compiler
./build.sh

# 4. Jouer
java -jar BatailleNavale.jar
```

### Windows

1. **Cloner ou télécharger** le projet depuis GitHub
2. **Ouvrir** le dossier `Bataille-Navale`
3. **Double-cliquer** sur `build.bat`
4. **Double-cliquer** sur `BatailleNavale.jar` pour jouer

---

## Lancement rapide

Une fois le JAR créé :
```bash
java -jar BatailleNavale.jar
```

Ou double-cliquez simplement sur `BatailleNavale.jar`

---


## Structure du projet
```
Bataille-Navale/
├── code/                    # Code source Java
│   ├── model/              # Logique métier
│   ├── view/               # Interface graphique
│   └── controller/         # Contrôleurs
├── img/                    # Images du jeu
├── bin/                    # Fichiers compilés (généré)
├── build.sh                # Script compilation Linux
├── build.bat               # Script compilation Windows
├── BatailleNavale.jar      # JAR exécutable (généré)
├── README.md
└── INSTALL.md
```

---

## Contributeurs

- Arthur ALEXANDRE
- Andy PHAN

## Licence

Projet académique - Université de Strasbourg