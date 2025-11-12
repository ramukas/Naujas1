#!/bin/bash
# Paleisti viską vienu metu (naujiems languose)

echo "========================================="
echo "Paleidžiama visa sistema..."
echo "========================================="
echo ""

# Patikrinti ar yra gnome-terminal, xterm, ar kita
if command -v gnome-terminal &> /dev/null; then
    TERM_CMD="gnome-terminal --"
elif command -v xterm &> /dev/null; then
    TERM_CMD="xterm -e"
elif command -v konsole &> /dev/null; then
    TERM_CMD="konsole -e"
else
    echo "Nerasta terminalo programos!"
    echo "Paleiskite rankiniu būdu:"
    echo "  1. ./run-server.sh"
    echo "  2. ./run-teacher.sh"
    echo "  3. ./run-student.sh"
    exit 1
fi

echo "1. Paleidžiame serverį..."
$TERM_CMD bash -c './run-server.sh; read -p "Spauskite Enter..."' &
sleep 3

echo "2. Paleidžiame mokytojo aplikaciją..."
$TERM_CMD bash -c './run-teacher.sh; read -p "Spauskite Enter..."' &
sleep 2

echo "3. Paleidžiame mokinio aplikaciją..."
$TERM_CMD bash -c './run-student.sh; read -p "Spauskite Enter..."' &

echo ""
echo "✓ Visos aplikacijos paleistos!"
echo ""
echo "Jei reikia daugiau mokinių, paleiskite:"
echo "  ./run-student.sh"
echo ""
