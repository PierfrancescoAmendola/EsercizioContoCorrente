# API REST per Banca Apple

Questo documento descrive le API REST disponibili per il sistema bancario Banca Apple.

## Configurazione

Le API sono basate su Spring Boot e richiedono:
- Java 17 o superiore
- PostgreSQL
- Maven

## Avvio del server

Per avviare il server API:

```bash
mvn spring-boot:run
```

Il server sarà disponibile all'indirizzo: http://localhost:8080

## Autenticazione

### Login

```
POST /api/auth/login
```

**Body della richiesta:**
```json
{
  "username": "utente",
  "password": "password"
}
```

**Risposta:**
```json
{
  "id": 1,
  "username": "utente",
  "email": "utente@esempio.com",
  "idPersona": 1,
  "token": "base64token"
}
```

### Registrazione

```
POST /api/auth/register
```

**Body della richiesta:**
```json
{
  "username": "nuovoutente",
  "password": "password",
  "email": "nuovoutente@esempio.com",
  "idPersona": 2
}
```

## API Conti Correnti

### Ottenere tutti i conti di un utente

```
GET /api/conti/persona/{idPersona}
```

### Ottenere i dettagli di un conto

```
GET /api/conti/{id}
```

### Effettuare un versamento

```
POST /api/conti/{id}/versamento?importo=100.00
```

### Effettuare un prelievo

```
POST /api/conti/{id}/prelievo?importo=50.00
```

### Effettuare un bonifico

```
POST /api/conti/{idMittente}/bonifico/{idDestinatario}?importo=25.00&causale=Regalo
```

## API Transazioni

### Ottenere le transazioni di un conto

```
GET /api/transazioni/conto/{idConto}
```

### Ottenere una transazione specifica

```
GET /api/transazioni/{id}
```

### Ottenere le transazioni per tipo

```
GET /api/transazioni/conto/{idConto}/tipo/{tipo}
```

Tipi disponibili: `VERSAMENTO`, `PRELIEVO`, `BONIFICO_ENTRATA`, `BONIFICO_USCITA`

### Ottenere le ultime N transazioni

```
GET /api/transazioni/conto/{idConto}/ultime?limit=5
```

### Esportare le transazioni in PDF

```
GET /api/transazioni/conto/{idConto}/export
```

## API Notifiche

### Ottenere le notifiche di un utente

```
GET /api/notifiche/persona/{idPersona}
```

### Ottenere una notifica specifica

```
GET /api/notifiche/{id}
```

### Segnare una notifica come letta

```
POST /api/notifiche/{id}/letta
```

### Segnare tutte le notifiche di un utente come lette

```
POST /api/notifiche/persona/{idPersona}/leggiTutte
```

### Eliminare una notifica

```
DELETE /api/notifiche/{id}
```

### Creare una notifica

```
POST /api/notifiche
```

**Body della richiesta:**
```json
{
  "titolo": "Nuova notifica",
  "messaggio": "Contenuto della notifica",
  "tipo": "GENERALE",
  "idPersona": 1
}
```

### Ottenere il conteggio delle notifiche non lette

```
GET /api/notifiche/persona/{idPersona}/conteggio
```

## Note importanti

- Tutte le richieste che richiedono autenticazione devono includere un header `Authorization` con il token ottenuto al login.
- I dati vengono inviati e ricevuti in formato JSON.
- In caso di errore, la risposta conterrà un messaggio esplicativo.