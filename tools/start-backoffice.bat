@echo off
REM Lance le Backoffice Doc Mystere (Tomcat 10.1, port 8081) et relie l'emulateur au PC.
REM Prerequis : service MySQL "MYSQL80" demarre, emulateur Android ouvert.

set "JAVA_HOME=C:\java\jdk-21.0.9"
set "CATALINA_HOME=%~dp0apache-tomcat-10.1.52"

"C:\Users\alaoui\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse tcp:8081 tcp:8081

echo Backoffice : http://localhost:8081/docmystere-backoffice/
echo (Fermer cette fenetre arrete le serveur)
call "%CATALINA_HOME%\bin\catalina.bat" run
