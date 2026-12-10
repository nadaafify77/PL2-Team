@echo off
cd /d "%~dp0"

if not exist out mkdir out

javac -d out src\*.java
if errorlevel 1 goto buildError

java -cp out Main
goto end

:buildError
echo.
echo Build failed. Check that a JDK is installed and javac is on the PATH.
pause

:end
