# 🚀 Guida al Deployment - Banca Apple

## 📋 Prerequisiti Sistema

### Software Richiesto
- **Java 17+** (OpenJDK o Oracle JDK)
- **Maven 3.6+** per la gestione delle dipendenze
- **Sistema Operativo**: Linux, Windows, macOS

### Verifica Installazione
```bash
java --version    # Deve mostrare versione 17+
mvn --version     # Deve mostrare versione 3.6+
```

## 🏗️ Compilazione e Build

### 1. Clone del Repository
```bash
git clone <repository-url>
cd sistema-bancario-apple
```

### 2. Compilazione
```bash
# Compilazione completa
mvn clean compile

# Compilazione con test (opzionale)
mvn clean test

# Creazione JAR eseguibile
mvn clean package
```

### 3. Avvio Rapido
```bash
# Usando lo script fornito (Linux/macOS)
./run.sh

# Oppure direttamente con Maven
mvn javafx:run
```

## 🗄️ Configurazione Database

### Database H2 Embedded
- **Tipo**: H2 Database (embedded)
- **File**: `./data/bancaapple.mv.db` (creato automaticamente)
- **URL**: `jdbc:h2:file:./data/bancaapple`
- **Schema**: Inizializzato automaticamente da `src/main/resources/db/schema.sql`

### Dati di Test Pre-caricati
```
Username: mario.rossi     | Password: password123
Username: giulia.bianchi  | Password: password123  
Username: admin           | Password: password123
```

### Reset Database
Per resettare il database, eliminare la cartella `data/`:
```bash
rm -rf data/
```
Il database verrà ricreato al prossimo avvio.

## 🎨 Configurazione UI

### Stile Apple
- **CSS**: `src/main/resources/css/apple-style.css`
- **Font**: SF Pro Display/Text (fallback: Helvetica, Arial)
- **Colori**: Palette ufficiale Apple
- **Icone**: Emoji Unicode per compatibilità universale

### Personalizzazione Tema
Modificare il file CSS per personalizzare:
- Colori primari e secondari
- Dimensioni font
- Spaziature e padding
- Effetti ombra e animazioni

## 📦 Packaging per Distribuzione

### JAR Eseguibile
```bash
mvn clean package

# Il JAR sarà in target/sistema-bancario-1.0.0.jar
java -jar target/sistema-bancario-1.0.0.jar
```

### Applicazione Nativa (jpackage)
```bash
# Creare installer nativo (Java 17+)
jpackage --input target/ \
         --name "Banca Apple" \
         --main-jar sistema-bancario-1.0.0.jar \
         --main-class com.bancaapple.BancaAppleApplication \
         --type app-image \
         --icon src/main/resources/images/icon.png
```

## 🔧 Configurazioni Avanzate

### Variabili d'Ambiente
```bash
# Database personalizzato
export DB_URL="jdbc:h2:file:./custom/path/bancaapple"
export DB_USER="custom_user"
export DB_PASSWORD="custom_password"

# Logging
export LOG_LEVEL="DEBUG"
export LOG_FILE="./logs/bancaapple.log"
```

### JVM Options
```bash
# Per performance migliori
java -Xmx1G -XX:+UseG1GC \
     -Dprism.vsync=false \
     -jar target/sistema-bancario-1.0.0.jar
```

### JavaFX Runtime
Se JavaFX non è incluso nel JDK:
```bash
# Scaricare JavaFX SDK separatamente
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/sistema-bancario-1.0.0.jar
```

## 🔒 Sicurezza in Produzione

### Password e Hash
- **BCrypt**: 12 rounds (configurabile in `PasswordUtil.java`)
- **Salt**: Generato automaticamente per ogni password
- **Validazione**: Lunghezza minima, complessità

### Database
- **Connessioni**: Pool gestito automaticamente
- **SQL Injection**: Prevenuto tramite PreparedStatement
- **Backup**: Copiare periodicamente la cartella `data/`

### Logging Sicuro
- Non loggare password in chiaro
- Mascherare dati sensibili (IBAN, numeri carta)
- Rotazione automatica dei log

## 📊 Monitoring e Maintenance

### Health Check
L'applicazione espone endpoint interni per:
- Stato database (`DatabaseConfig.testConnection()`)
- Memoria utilizzata
- Numero utenti attivi

### Backup Automatico
```bash
# Script di backup giornaliero
#!/bin/bash
DATE=$(date +%Y%m%d)
cp -r data/ backups/backup_$DATE/
```

### Aggiornamenti
1. Fare backup del database
2. Sostituire il JAR
3. Riavviare l'applicazione
4. Verificare integrità dati

## 🐛 Troubleshooting

### Errori Comuni

**"JavaFX runtime components are missing"**
```bash
# Installare JavaFX separatamente
sudo apt install openjfx  # Ubuntu/Debian
brew install openjdk@17   # macOS
```

**"Database locked"**
```bash
# Chiudere tutte le istanze dell'applicazione
pkill -f "sistema-bancario"
# Riavviare
```

**"OutOfMemoryError"**
```bash
# Aumentare memoria heap
java -Xmx2G -jar target/sistema-bancario-1.0.0.jar
```

### Log Files
- **Applicazione**: `./logs/bancaapple.log`
- **Database**: `./data/bancaapple.trace.db`
- **Sistema**: Console output

### Debug Mode
```bash
# Avvio in modalità debug
mvn javafx:run -Djavafx.args="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
```

## 📈 Performance Tuning

### Database
- **Indici**: Già ottimizzati per query frequenti
- **Pool Connessioni**: Configurato per uso medio
- **Cache**: H2 gestisce automaticamente

### UI
- **Animazioni**: Disabilitabili per hardware lento
- **Immagini**: Ottimizzate per caricamento rapido
- **Memory**: Garbage collection ottimizzato

### Network
- **Timeout**: Configurabili per connessioni lente
- **Retry**: Meccanismo automatico per operazioni critiche

## 📞 Supporto

### Log di Sistema
```bash
# Abilitare logging dettagliato
export JAVA_OPTS="-Djava.util.logging.level=FINE"
mvn javafx:run
```

### Informazioni Sistema
- **Versione Java**: `java --version`
- **Versione JavaFX**: Controllare dipendenze Maven
- **Sistema Operativo**: Automaticamente rilevato

---

**🍎 Banca Apple** - Sistema Bancario di Nuova Generazione
