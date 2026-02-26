@echo off
setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo Compilation du projet...
javac -d bin -cp "lib/*" src/paie/*.java
if errorlevel 1 (
    echo.
    echo ERREUR: Compilation echouee!
    echo.
    pause
    exit /b 1
)

echo Lancement de l'application Paie Personnel...
echo Assurez-vous que MySQL est en cours d'execution.
echo.

REM Lancer la version Swing (compatible avec tous les environnements)
java -cp "bin;lib\*" paie.MainSwing

if errorlevel 1 (
    echo.
    echo ERREUR: L'application n'a pas pu demarrer!
    echo Verifiez l'erreur ci-dessus.
    echo.
)

pause
