#!/bin/bash

echo "========================================="
echo "  Bataille Navale - Compilation"
echo "========================================="
echo ""

# Vérifier Java
if ! command -v javac &> /dev/null; then
    echo "❌ JDK non trouvé."
    echo "   Installez Java : sudo apt install openjdk-17-jdk"
    exit 1
fi

echo "✓ Java détecté"
echo ""

# Compilation
echo "Compilation..."
mkdir -p bin
find code -name "*.java" -print | xargs javac -d bin -cp code 2>&1

if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation"
    exit 1
fi

# Créer le JAR
echo "Création du JAR..."
echo "MainGUI-Class: Main" > manifest.txt
jar cfm BatailleNavale.jar manifest.txt -C bin . 2>/dev/null
rm manifest.txt

echo ""
echo "========================================="
echo "✓ Compilation réussie !"
echo "========================================="
echo ""
echo "Pour jouer : java -jar BatailleNavale.jar"
echo ""