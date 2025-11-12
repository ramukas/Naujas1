#!/bin/bash
# Paleisti serverį

echo "Paleidžiamas serveris porte 8887..."
mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="8887"
