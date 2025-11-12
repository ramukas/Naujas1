#!/bin/bash
# Viskas viename - paleidžia serverį ir aplikacijas

echo "Paleidžiame serverį..."

# Paleisti serverį fone
mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="8887" > server.log 2>&1 &
SERVER_PID=$!

echo "Serveris paleistas (PID: $SERVER_PID)"
echo "Laukiame 5 sekundes..."
sleep 5

# Patikrinti ar serveris veikia
if ps -p $SERVER_PID > /dev/null; then
    echo "✓ Serveris veikia!"
    echo ""
    echo "Dabar galite paleisti:"
    echo "  - Mokytoją: ./run-teacher.sh"
    echo "  - Mokinius: ./run-student.sh"
    echo ""
    echo "Serverio logai: server.log"
    echo "Sustabdyti serverį: kill $SERVER_PID"
    echo ""
    echo $SERVER_PID > server.pid
else
    echo "❌ Serveris nepasileido!"
    echo "Žiūrėkite server.log failą dėl klaidų"
    exit 1
fi
