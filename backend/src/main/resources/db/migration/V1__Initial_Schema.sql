-- V1__Initial_Schema.sql
-- Uganda Kinderhilfe - Initial Database Schema

-- Benutzer (Users)
CREATE TABLE benutzer (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    passwort VARCHAR(255) NOT NULL,
    vorname VARCHAR(100) NOT NULL,
    nachname VARCHAR(100) NOT NULL,
    rolle VARCHAR(50) NOT NULL,
    aktiv BOOLEAN NOT NULL DEFAULT TRUE,
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Spender (Donors)
CREATE TABLE spender (
    id BIGSERIAL PRIMARY KEY,
    anrede VARCHAR(20),
    vorname VARCHAR(100) NOT NULL,
    nachname VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE,
    telefon VARCHAR(50),
    strasse VARCHAR(200),
    hausnummer VARCHAR(20),
    plz VARCHAR(20),
    ort VARCHAR(100),
    land VARCHAR(2) DEFAULT 'DE',
    bemerkungen TEXT,
    aktiv BOOLEAN NOT NULL DEFAULT TRUE,
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Kind (Children)
CREATE TABLE kind (
    id BIGSERIAL PRIMARY KEY,
    vorname VARCHAR(100) NOT NULL,
    nachname VARCHAR(100) NOT NULL,
    geburtsdatum DATE,
    geschlecht VARCHAR(20),
    dorf VARCHAR(100),
    schule VARCHAR(200),
    klasse VARCHAR(50),
    foto_url VARCHAR(500),
    beschreibung TEXT,
    gesundheitszustand VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'AKTIV',
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Projekt (Projects)
CREATE TABLE projekt (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    beschreibung TEXT,
    budget DECIMAL(12, 2),
    start_datum DATE,
    end_datum DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'GEPLANT',
    ort VARCHAR(200),
    verantwortlicher VARCHAR(500),
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Konto (Chart of Accounts)
CREATE TABLE konto (
    id BIGSERIAL PRIMARY KEY,
    konto_nummer VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    beschreibung VARCHAR(500),
    konto_typ VARCHAR(50) NOT NULL,
    oberkonto_id BIGINT REFERENCES konto(id),
    aktiv BOOLEAN NOT NULL DEFAULT TRUE,
    bebuchbar BOOLEAN NOT NULL DEFAULT TRUE,
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Buchung (Journal Entries)
CREATE TABLE buchung (
    id BIGSERIAL PRIMARY KEY,
    buchungs_datum DATE NOT NULL,
    beleg_nummer VARCHAR(50) UNIQUE,
    beschreibung VARCHAR(500) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ERFASST',
    erstellt_von VARCHAR(100),
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Buchungszeile (Journal Entry Lines)
CREATE TABLE buchungszeile (
    id BIGSERIAL PRIMARY KEY,
    buchung_id BIGINT NOT NULL REFERENCES buchung(id) ON DELETE CASCADE,
    konto_id BIGINT NOT NULL REFERENCES konto(id),
    soll_betrag DECIMAL(12, 2) DEFAULT 0,
    haben_betrag DECIMAL(12, 2) DEFAULT 0,
    buchungstext VARCHAR(200)
);

-- Spende (Donations)
CREATE TABLE spende (
    id BIGSERIAL PRIMARY KEY,
    spender_id BIGINT NOT NULL REFERENCES spender(id),
    betrag DECIMAL(10, 2) NOT NULL,
    waehrung VARCHAR(3) DEFAULT 'EUR',
    datum DATE NOT NULL,
    zahlungsart VARCHAR(50) NOT NULL,
    verwendungszweck VARCHAR(500),
    referenznummer VARCHAR(100),
    projekt_id BIGINT REFERENCES projekt(id),
    buchung_id BIGINT REFERENCES buchung(id),
    quittung_erstellt BOOLEAN DEFAULT FALSE,
    quittung_datum DATE,
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Patenschaft (Sponsorships)
CREATE TABLE patenschaft (
    id BIGSERIAL PRIMARY KEY,
    spender_id BIGINT NOT NULL REFERENCES spender(id),
    kind_id BIGINT NOT NULL REFERENCES kind(id),
    monatlich_betrag DECIMAL(10, 2) NOT NULL,
    start_datum DATE NOT NULL,
    end_datum DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'AKTIV',
    bemerkungen VARCHAR(500),
    zahlungsrhythmus VARCHAR(50) DEFAULT 'MONATLICH',
    erstellt_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert_am TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indices for better query performance
CREATE INDEX idx_spender_email ON spender(email);
CREATE INDEX idx_spender_nachname ON spender(nachname);
CREATE INDEX idx_spende_datum ON spende(datum);
CREATE INDEX idx_spende_spender ON spende(spender_id);
CREATE INDEX idx_kind_status ON kind(status);
CREATE INDEX idx_patenschaft_status ON patenschaft(status);
CREATE INDEX idx_patenschaft_spender ON patenschaft(spender_id);
CREATE INDEX idx_patenschaft_kind ON patenschaft(kind_id);
CREATE INDEX idx_buchung_datum ON buchung(buchungs_datum);
CREATE INDEX idx_buchungszeile_konto ON buchungszeile(konto_id);
CREATE INDEX idx_konto_nummer ON konto(konto_nummer);
CREATE INDEX idx_konto_typ ON konto(konto_typ);
