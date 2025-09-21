-- Schema per Sistema Bancario Apple Style
-- Database H2 per persistenza dati

-- Tabella Utenti (per login e autenticazione)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Tabella Persone (clienti della banca)
CREATE TABLE IF NOT EXISTS persone (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    codice_fiscale VARCHAR(16) UNIQUE NOT NULL,
    cap VARCHAR(5) NOT NULL,
    indirizzo VARCHAR(200),
    telefono VARCHAR(20),
    data_nascita DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Tabella Conti Correnti
CREATE TABLE IF NOT EXISTS conti_correnti (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    iban VARCHAR(34) UNIQUE NOT NULL,
    persona_id BIGINT NOT NULL,
    saldo DECIMAL(15,2) DEFAULT 0.00,
    tipo_conto VARCHAR(20) DEFAULT 'STANDARD',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (persona_id) REFERENCES persone(id) ON DELETE CASCADE
);

-- Tabella Carte (per ContoCorrenteConCarta)
CREATE TABLE IF NOT EXISTS carte (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conto_id BIGINT NOT NULL,
    numero_carta VARCHAR(19) UNIQUE NOT NULL,
    saldo_mensile DECIMAL(10,2) DEFAULT 1500.00,
    limite_mensile DECIMAL(10,2) DEFAULT 1500.00,
    pin_hash VARCHAR(255),
    data_scadenza DATE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (conto_id) REFERENCES conti_correnti(id) ON DELETE CASCADE
);

-- Tabella Transazioni
CREATE TABLE IF NOT EXISTS transazioni (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conto_id BIGINT NOT NULL,
    tipo_transazione VARCHAR(20) NOT NULL, -- VERSAMENTO, PRELIEVO, BONIFICO, SPESA_CARTA
    importo DECIMAL(15,2) NOT NULL,
    descrizione VARCHAR(500),
    data_transazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    conto_destinatario VARCHAR(34), -- per bonifici
    stato VARCHAR(20) DEFAULT 'COMPLETATA', -- COMPLETATA, FALLITA, IN_ATTESA
    FOREIGN KEY (conto_id) REFERENCES conti_correnti(id) ON DELETE CASCADE
);

-- Tabella Sessioni (per gestire login)
CREATE TABLE IF NOT EXISTS sessioni (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    session_token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Indici per performance
CREATE INDEX IF NOT EXISTS idx_persone_codice_fiscale ON persone(codice_fiscale);
CREATE INDEX IF NOT EXISTS idx_conti_iban ON conti_correnti(iban);
CREATE INDEX IF NOT EXISTS idx_carte_numero ON carte(numero_carta);
CREATE INDEX IF NOT EXISTS idx_transazioni_conto_data ON transazioni(conto_id, data_transazione DESC);
CREATE INDEX IF NOT EXISTS idx_sessioni_token ON sessioni(session_token);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

-- Dati di esempio per testing
INSERT INTO users (username, password_hash, email) VALUES 
('mario.rossi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM7lbdxOoRaaOTy.3Rw6', 'mario.rossi@email.com'), -- password: password123
('giulia.bianchi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM7lbdxOoRaaOTy.3Rw6', 'giulia.bianchi@email.com'), -- password: password123
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM7lbdxOoRaaOTy.3Rw6', 'admin@bancaapple.com'); -- password: password123

INSERT INTO persone (user_id, nome, cognome, codice_fiscale, cap, indirizzo, telefono, data_nascita) VALUES
(1, 'Mario', 'Rossi', 'RSSMRA80A01H501Z', '00100', 'Via Roma 123, Roma', '+39 333 1234567', '1980-01-01'),
(2, 'Giulia', 'Bianchi', 'BNCGLI85B15H501Y', '20100', 'Via Milano 456, Milano', '+39 333 7654321', '1985-02-15');

INSERT INTO conti_correnti (iban, persona_id, saldo, tipo_conto) VALUES
('IT60 X054 2811 1010 0000 0123 456', 1, 1500.00, 'STANDARD'),
('IT60 X054 2811 1010 0000 0789 012', 1, 2500.00, 'CON_CARTA'),
('IT60 X054 2811 1010 0000 0345 678', 2, 3200.00, 'STANDARD');

INSERT INTO carte (conto_id, numero_carta, saldo_mensile, pin_hash, data_scadenza) VALUES
(2, '1234 5678 9012 3456', 1200.00, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM7lbdxOoRaaOTy.3Rw6', '2027-12-31'); -- pin: 1234