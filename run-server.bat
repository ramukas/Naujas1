@echo off
REM Paleisti serveri

echo Paleidziamas serveris porte 8887...
mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="8887"
pause
