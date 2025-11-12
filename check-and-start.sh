#!/bin/bash
# Patikrinimo ir paleidimo skriptas

echo "========================================="
echo "JavaFX Klasės Valdymo Sistema"
echo "========================================="
echo ""

# 1. Patikrinti Java
echo "1. Tikriname Java..."
if ! command -v java &> /dev/null; then
    echo "   ❌ Java nerasta! Įdiekite Java 17 arba naujesnę."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
echo "   ✓ Java versija: $JAVA_VERSION"

if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "   ❌ Java versija per sena. Reikia Java 17+."
    exit 1
fi

# 2. Patikrinti Maven
echo "2. Tikriname Maven..."
if ! command -v mvn &> /dev/null; then
    echo "   ❌ Maven nerastas! Įdiekite Maven 3.6+."
    exit 1
fi

MVN_VERSION=$(mvn -version | head -n 1)
echo "   ✓ $MVN_VERSION"

# 3. Patikrinti ar serveris veikia
echo "3. Tikriname ar serveris veikia porte 8887..."
if lsof -Pi :8887 -sTCP:LISTEN -t >/dev/null 2>&1 || netstat -an 2>/dev/null | grep -q ":8887.*LISTEN" ; then
    echo "   ✓ Serveris jau veikia!"
else
    echo "   ⚠ Serveris NEVEIKIA!"
    echo ""
    echo "   Paleiskite serverį naujame terminale:"
    echo "   ./run-server.sh"
    echo ""
fi

# 4. Patikrinti priklausomybes
echo "4. Tikriname Maven priklausomybes..."
if [ ! -d "target" ]; then
    echo "   ⚠ Projektas dar nesukompiliuotas."
    echo "   Bandome kompiliuoti..."
    mvn clean compile -q
    if [ $? -eq 0 ]; then
        echo "   ✓ Kompiliavimas sėkmingas!"
    else
        echo "   ❌ Kompiliavimo klaida!"
        echo ""
        echo "   Bandykite rankiniu būdu:"
        echo "   mvn clean install"
        exit 1
    fi
else
    echo "   ✓ Projektas sukompiliuotas"
fi

echo ""
echo "========================================="
echo "Sistema paruošta!"
echo "========================================="
echo ""
echo "Paleidimo tvarka:"
echo ""
echo "1. SERVERIS (naujas terminalas):"
echo "   ./run-server.sh"
echo ""
echo "2. MOKYTOJAS (naujas terminalas):"
echo "   ./run-teacher.sh"
echo ""
echo "3. MOKINYS (naujas terminalas, kiekvienam mokinių):"
echo "   ./run-student.sh"
echo ""
