#!/bin/bash

# Script di avvio per il server REST API

echo "🌐 Avvio Server REST API - Banca Apple"
echo "======================================="

# Verifica che Java sia installato
if ! command -v java &> /dev/null; then
    echo "❌ Java non è installato. Installare Java 17 o superiore."
    exit 1
fi

# Verifica che Maven sia installato
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven non è installato. Installare Maven per compilare il progetto."
    exit 1
fi

echo "✅ Java e Maven trovati"

# Compila il progetto se necessario
if [ ! -d "target/classes" ]; then
    echo "📦 Compilazione del progetto..."
    mvn clean compile
    if [ $? -ne 0 ]; then
        echo "❌ Errore nella compilazione"
        exit 1
    fi
fi

echo "🚀 Avvio del server REST API..."
echo ""

# Avvia il server REST
mvn exec:java -Dexec.mainClass="com.bancaapple.api.RestServerLauncher"

echo ""
echo "👋 Server REST API chiuso"