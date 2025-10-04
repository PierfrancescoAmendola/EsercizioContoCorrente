#!/bin/bash

echo "🧪 Test Sistema Banca Apple"
echo "============================"

# Test 1: Verifica Java
echo "1️⃣  Test Java..."
if java --version > /dev/null 2>&1; then
    echo "   ✅ Java installato e funzionante"
    java --version | head -1
else
    echo "   ❌ Java non trovato"
    exit 1
fi

# Test 2: Verifica Maven
echo ""
echo "2️⃣  Test Maven..."
if mvn --version > /dev/null 2>&1; then
    echo "   ✅ Maven installato e funzionante"
    mvn --version | head -1
else
    echo "   ❌ Maven non trovato"
    exit 1
fi

# Test 3: Compilazione
echo ""
echo "3️⃣  Test Compilazione..."
if mvn clean compile -q > /dev/null 2>&1; then
    echo "   ✅ Compilazione completata con successo"
else
    echo "   ❌ Errore nella compilazione"
    echo "   Eseguire: mvn clean compile"
    exit 1
fi

# Test 4: Verifica struttura files
echo ""
echo "4️⃣  Test Struttura Files..."
files_to_check=(
    "src/main/java/com/bancaapple/BancaAppleApplication.java"
    "src/main/java/com/bancaapple/gui/LoginView.java"
    "src/main/java/com/bancaapple/controller/MainController.java"
    "src/main/java/com/bancaapple/config/DatabaseConfig.java"
    "src/main/resources/css/apple-style.css"
    "src/main/resources/db/schema.sql"
    "pom.xml"
)

all_files_exist=true
for file in "${files_to_check[@]}"; do
    if [[ -f "$file" ]]; then
        echo "   ✅ $file"
    else
        echo "   ❌ $file (mancante)"
        all_files_exist=false
    fi
done

if [[ "$all_files_exist" == false ]]; then
    echo "   ⚠️  Alcuni file sono mancanti"
    exit 1
fi

# Test 5: Verifica dipendenze Maven
echo ""
echo "5️⃣  Test Dipendenze..."
if mvn dependency:resolve -q > /dev/null 2>&1; then
    echo "   ✅ Tutte le dipendenze risolte correttamente"
else
    echo "   ❌ Errore nelle dipendenze"
    echo "   Eseguire: mvn dependency:resolve"
    exit 1
fi

# Test 6: Verifica JavaFX
echo ""
echo "6️⃣  Test JavaFX..."
if mvn dependency:tree | grep -q "javafx-controls" > /dev/null 2>&1; then
    echo "   ✅ JavaFX configurato correttamente"
else
    echo "   ❌ JavaFX non configurato"
    exit 1
fi

# Test 7: Verifica Database H2
echo ""
echo "7️⃣  Test Database H2..."
if mvn dependency:tree | grep -q "h2" > /dev/null 2>&1; then
    echo "   ✅ Database H2 configurato"
else
    echo "   ❌ Database H2 non configurato"
    exit 1
fi

# Test 8: Verifica BCrypt
echo ""
echo "8️⃣  Test BCrypt..."
if mvn dependency:tree | grep -q "bcrypt" > /dev/null 2>&1; then
    echo "   ✅ BCrypt per password sicure configurato"
else
    echo "   ❌ BCrypt non configurato"
    exit 1
fi

echo ""
echo "🎉 TUTTI I TEST SUPERATI!"
echo "============================"
echo ""
echo "✨ Il sistema è pronto per l'uso!"
echo ""
echo "🚀 Per avviare l'applicazione:"
echo "   ./run.sh"
echo ""
echo "📚 Account di test:"
echo "   Username: mario.rossi     | Password: password123"
echo "   Username: giulia.bianchi  | Password: password123"
echo "   Username: admin           | Password: password123"
echo ""
echo "📖 Per maggiori informazioni:"
echo "   - README.md (panoramica generale)"
echo "   - DEPLOYMENT.md (guida deployment)"
echo ""
echo "🍎 Banca Apple - Sistema pronto!"
