# 🍎 Banca Apple - Sistema Bancario

Un sistema bancario moderno con interfaccia grafica elegante in stile Apple, sviluppato in Java con JavaFX.

## ✨ Caratteristiche

- **Interfaccia Utente Elegante**: Design moderno ispirato allo stile Apple
- **Architettura MVC**: Separazione pulita tra presentazione, business logic e persistenza
- **Database H2**: Persistenza dati con database embedded
- **Autenticazione Sicura**: Sistema di login con hash delle password (BCrypt)
- **Operazioni Bancarie Complete**: Versamenti, prelievi, gestione conti con carta
- **Pattern DAO**: Accesso ai dati strutturato e sicuro
- **Animazioni Fluide**: Transizioni e animazioni per migliorare l'esperienza utente

## 🏗️ Architettura

Il progetto segue un'architettura a strati ben definita:

```
src/main/java/com/bancaapple/
├── entity/           # Entità del dominio
├── dao/              # Data Access Objects
├── boundary/         # Servizi di business
├── controller/       # Controllers per logica applicativa
├── gui/              # Interfaccia grafica JavaFX
├── config/           # Configurazioni (Database, ecc.)
├── exception/        # Eccezioni personalizzate
└── util/             # Utilità (Password, ecc.)
```

## 🚀 Come Avviare

### Prerequisiti
- Java 17 o superiore
- Maven 3.6 o superiore

### Esecuzione

1. **Compila il progetto:**
   ```bash
   mvn clean compile
   ```

2. **Avvia l'applicazione:**
   ```bash
   mvn javafx:run
   ```

   Oppure:
   ```bash
   mvn clean javafx:run
   ```

### Account di Test

Il sistema viene inizializzato con alcuni account di test:

- **Username:** `mario.rossi` | **Password:** `password123`
- **Username:** `giulia.bianchi` | **Password:** `password123`
- **Username:** `admin` | **Password:** `password123`

## 💡 Funzionalità Principali

### 🔐 Autenticazione
- Registrazione nuovi utenti
- Login sicuro con hash delle password
- Gestione sessioni

### 👤 Gestione Profilo
- Completamento profilo con dati personali
- Validazione codice fiscale e CAP
- Informazioni di contatto

### 💳 Gestione Conti
- **Conto Standard**: Operazioni base (versamenti/prelievi)
- **Conto con Carta**: Include carta con limite mensile
- Creazione multipli conti per utente
- Visualizzazione saldi in tempo reale

### 💰 Operazioni Bancarie
- **Versamenti**: Fino a €1.000 per operazione
- **Prelievi**: Fino a €250 per operazione
- **Spese con Carta**: Gestione limite mensile
- Storico transazioni
- Calcolo patrimonio totale

## 🎨 Design System

Il design segue le linee guida Apple con:
- **Colori**: Palette ufficiale Apple (SF Blue, SF Green, ecc.)
- **Tipografia**: SF Pro Display/Text inspired
- **Componenti**: Cards, bottoni arrotondati, shadows sottili
- **Animazioni**: Fade in/out, slide transitions
- **Icone**: Emoji per semplicità e universalità

## 🗄️ Database

Il sistema utilizza H2 Database con le seguenti tabelle:
- `users` - Utenti e autenticazione
- `persone` - Dati anagrafici clienti
- `conti_correnti` - Conti correnti
- `carte` - Carte associate ai conti
- `transazioni` - Storico operazioni
- `sessioni` - Gestione sessioni utente

## 🔧 Tecnologie Utilizzate

- **Java 17**: Linguaggio principale
- **JavaFX 19**: Interfaccia grafica
- **H2 Database**: Database embedded
- **Maven**: Build tool
- **BCrypt**: Hash sicuro delle password
- **Jackson**: Serializzazione JSON (per future estensioni)

## 📱 Schermate Principali

1. **Login**: Accesso sicuro al sistema
2. **Registrazione**: Creazione nuovo account
3. **Setup Profilo**: Completamento dati anagrafici
4. **Dashboard**: Panoramica conti e patrimonio
5. **Operazioni**: Dialog per versamenti, prelievi, spese

## 🔒 Sicurezza

- Password hashate con BCrypt (12 rounds)
- Validazione input lato client e server
- Gestione sicura delle sessioni
- Prevenzione SQL injection tramite PreparedStatement

## 🚧 Sviluppi Futuri

- [ ] Bonifici tra conti
- [ ] Storico transazioni dettagliato
- [ ] Notifiche push
- [ ] Export dati PDF
- [ ] API REST per mobile
- [ ] Dark mode
- [ ] Multi-lingua

## 👨‍💻 Sviluppo

Il progetto è strutturato per essere facilmente estensibile:
- Pattern DAO per nuove entità
- Servizi modulari per nuove funzionalità
- Componenti GUI riutilizzabili
- CSS centralizzato per styling

## 📄 Licenza

Progetto educativo - Sistema Bancario Demo

---

**🍎 Banca Apple** - Il futuro del banking, oggi.
