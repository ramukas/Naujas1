#!/bin/bash
# Sustabdyti serverį

if [ -f server.pid ]; then
    PID=$(cat server.pid)
    echo "Sustabdome serverį (PID: $PID)..."
    kill $PID 2>/dev/null
    rm server.pid
    echo "✓ Serveris sustabdytas"
else
    echo "server.pid failas nerastas"
    echo "Bandome rasti serverio procesą..."

    # Bandyti rasti pagal portą
    PID=$(lsof -ti:8887 2>/dev/null)
    if [ ! -z "$PID" ]; then
        echo "Rastas procesas porte 8887 (PID: $PID)"
        kill $PID
        echo "✓ Serveris sustabdytas"
    else
        echo "Serveris nerastas"
    fi
fi
