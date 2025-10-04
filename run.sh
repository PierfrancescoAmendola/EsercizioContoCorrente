#!/bin/bash

# Script di avvio per Banca Apple
echo "🍎 Avvio Banca Apple - Sistema Bancario"
echo "========================================"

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

echo "🚀 Avvio dell'applicazione..."
echo ""
echo "📝 Account di test disponibili:"
echo "   Username: mario.rossi    | Password: password123"
echo "   Username: giulia.bianchi | Password: password123"
echo "   Username: admin          | Password: password123"
echo ""

# Avvia l'applicazione
mvn javafx:run

echo ""
echo "👋 Applicazione chiusa"
