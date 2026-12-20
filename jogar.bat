@echo off
rem Abre o Minecraft com o mod usando o Java 24 do seu PC
set "JAVA_HOME=C:\Program Files\Java\jdk-24"
call "%~dp0gradlew.bat" runClient
pause
