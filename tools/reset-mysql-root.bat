@echo off
REM Remet le mot de passe de l'utilisateur MySQL "root" a VIDE
REM (c'est ce qu'attend le Backoffice dans DBConnection.java).
REM A lancer avec : clic droit -> "Executer en tant qu'administrateur".

net session >nul 2>&1 || (echo [ERREUR] Lance ce fichier en tant qu'administrateur. & pause & exit /b 1)

set "BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin"
set "INI=C:\ProgramData\MySQL\MySQL Server 8.0\my.ini"
set "INIT=%TEMP%\mysql-init.txt"

echo === Arret du service MYSQL80 ===
net stop MYSQL80

> "%INIT%" echo ALTER USER 'root'@'localhost' IDENTIFIED BY '';

echo === Demarrage temporaire de MySQL pour changer le mot de passe ===
start "mysqld-reset" /B "%BIN%\mysqld.exe" --defaults-file="%INI%" --init-file="%INIT%"
timeout /t 20 /nobreak >nul

echo === Arret du MySQL temporaire ===
"%BIN%\mysqladmin.exe" -u root shutdown
timeout /t 8 /nobreak >nul
del "%INIT%"

echo === Redemarrage du service MYSQL80 ===
net start MYSQL80

echo.
echo Termine. Le compte root n'a plus de mot de passe.
pause
