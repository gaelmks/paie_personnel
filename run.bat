@echo off
setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

REM Compilation
echo Compilation du projet...
javac -d bin -cp "lib/*" src/paie/*.java
if errorlevel 1 (
    echo Erreur de compilation!
    pause
    exit /b 1
)

echo OK
REM Lancement
echo Lancement de l'application...
java --module-path lib --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp "bin;lib\*" paie.Main
if errorlevel 1 (
    echo.
    echo ERREUR: L'application n'a pas pu demarrer!
    echo Assurez-vous que MySQL est en cours d'execution.
    echo.
)
pause
