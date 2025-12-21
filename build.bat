@echo off
chcp 65001 >nul
echo =========================================
echo   Bataille Navale - Compilation
echo =========================================
echo.

:: Vérifier Java
javac -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ❌ JDK non trouvé.
    echo    Installez Java : https://openjdk.org/
    pause
    exit /b 1
)

echo ✓ Java détecté
echo.

:: Compilation
echo Compilation...
if not exist bin mkdir bin

:: Récupère tous les fichiers .java dans le dossier code
dir /s /B code\*.java > sources.txt


javac -d bin -sourcepath code/src @sources.txt 2>&1
set COMPILE_ERROR=%ERRORLEVEL%
del sources.txt

if %COMPILE_ERROR% NEQ 0 (
    echo ❌ Erreur de compilation
    pause
    exit /b 1
)


echo Création du JAR...
echo Main-Class: controleur.MainGUI> manifest.txt
jar cfm BatailleNavale.jar manifest.txt -C bin . >nul 2>&1
del manifest.txt

echo.
echo =========================================
echo ✓ Compilation réussie !
echo =========================================
echo.
echo Pour jouer : java -jar BatailleNavale.jar
echo Ou double-cliquez sur BatailleNavale.jar
echo.
pause
