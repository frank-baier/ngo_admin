-- V2__Initial_Data.sql
-- Standard Chart of Accounts (Kontenrahmen) for NGO

-- Aktivkonten (Assets)
INSERT INTO konto (konto_nummer, name, beschreibung, konto_typ, bebuchbar) VALUES
('1000', 'Bank', 'Bankkonten', 'AKTIV', TRUE),
('1001', 'Girokonto Hauptbank', 'Hauptgirokonto', 'AKTIV', TRUE),
('1002', 'Sparkonto', 'Rücklagenkonto', 'AKTIV', TRUE),
('1100', 'Kasse', 'Barkasse', 'AKTIV', TRUE),
('1200', 'Forderungen', 'Offene Forderungen', 'AKTIV', TRUE),
('1300', 'Vorräte', 'Sachspenden und Materialien', 'AKTIV', TRUE);

-- Passivkonten (Liabilities & Equity)
INSERT INTO konto (konto_nummer, name, beschreibung, konto_typ, bebuchbar) VALUES
('2000', 'Verbindlichkeiten', 'Offene Rechnungen', 'PASSIV', TRUE),
('2100', 'Sonstige Verbindlichkeiten', 'Sonstige Schulden', 'PASSIV', TRUE),
('3000', 'Eigenkapital', 'Vereinsvermögen', 'PASSIV', TRUE),
('3100', 'Rücklagen', 'Zweckgebundene Rücklagen', 'PASSIV', TRUE),
('3200', 'Jahresergebnis', 'Ergebnis des Geschäftsjahres', 'PASSIV', TRUE);

-- Ertragskonten (Revenue)
INSERT INTO konto (konto_nummer, name, beschreibung, konto_typ, bebuchbar) VALUES
('4000', 'Spendeneinnahmen', 'Allgemeine Spenden', 'ERTRAG', TRUE),
('4010', 'Einzelspenden', 'Einmalige Spenden', 'ERTRAG', TRUE),
('4020', 'Patenschaftsbeiträge', 'Monatliche Patenschaften', 'ERTRAG', TRUE),
('4030', 'Projektspenden', 'Zweckgebundene Projektspenden', 'ERTRAG', TRUE),
('4100', 'Mitgliedsbeiträge', 'Vereinsmitgliedsbeiträge', 'ERTRAG', TRUE),
('4200', 'Fördermittel', 'Öffentliche Fördermittel', 'ERTRAG', TRUE),
('4300', 'Zinserträge', 'Bankzinsen', 'ERTRAG', TRUE),
('4900', 'Sonstige Erträge', 'Sonstige Einnahmen', 'ERTRAG', TRUE);

-- Aufwandskonten (Expenses)
INSERT INTO konto (konto_nummer, name, beschreibung, konto_typ, bebuchbar) VALUES
('5000', 'Projektausgaben', 'Direkte Projektkosten', 'AUFWAND', TRUE),
('5010', 'Schulgebühren', 'Schulkosten für Kinder', 'AUFWAND', TRUE),
('5020', 'Schulmaterialien', 'Bücher, Hefte, etc.', 'AUFWAND', TRUE),
('5030', 'Kleidung', 'Schuluniformen und Kleidung', 'AUFWAND', TRUE),
('5040', 'Medizinische Versorgung', 'Arztkosten, Medikamente', 'AUFWAND', TRUE),
('5050', 'Ernährung', 'Lebensmittel und Mahlzeiten', 'AUFWAND', TRUE),
('5060', 'Unterkunft', 'Wohnkosten', 'AUFWAND', TRUE),
('5100', 'Verwaltungskosten', 'Allgemeine Verwaltung', 'AUFWAND', TRUE),
('5110', 'Büromaterial', 'Bürobedarf', 'AUFWAND', TRUE),
('5120', 'Porto und Versand', 'Postgebühren', 'AUFWAND', TRUE),
('5130', 'Telefon und Internet', 'Kommunikationskosten', 'AUFWAND', TRUE),
('5140', 'Bankgebühren', 'Kontoführungsgebühren', 'AUFWAND', TRUE),
('5200', 'Personalkosten', 'Gehälter und Löhne', 'AUFWAND', TRUE),
('5210', 'Löhne Uganda', 'Lokale Mitarbeiter in Uganda', 'AUFWAND', TRUE),
('5220', 'Sozialabgaben', 'Sozialversicherungsbeiträge', 'AUFWAND', TRUE),
('5300', 'Reisekosten', 'Projektbesuche', 'AUFWAND', TRUE),
('5400', 'Öffentlichkeitsarbeit', 'Marketing und PR', 'AUFWAND', TRUE),
('5500', 'Raumkosten', 'Miete und Nebenkosten', 'AUFWAND', TRUE),
('5900', 'Sonstige Aufwendungen', 'Sonstige Ausgaben', 'AUFWAND', TRUE);

-- Set up account hierarchy
UPDATE konto SET oberkonto_id = (SELECT id FROM konto WHERE konto_nummer = '1000') WHERE konto_nummer IN ('1001', '1002');
UPDATE konto SET oberkonto_id = (SELECT id FROM konto WHERE konto_nummer = '4000') WHERE konto_nummer IN ('4010', '4020', '4030');
UPDATE konto SET oberkonto_id = (SELECT id FROM konto WHERE konto_nummer = '5000') WHERE konto_nummer IN ('5010', '5020', '5030', '5040', '5050', '5060');
UPDATE konto SET oberkonto_id = (SELECT id FROM konto WHERE konto_nummer = '5100') WHERE konto_nummer IN ('5110', '5120', '5130', '5140');
UPDATE konto SET oberkonto_id = (SELECT id FROM konto WHERE konto_nummer = '5200') WHERE konto_nummer IN ('5210', '5220');

-- Create initial admin user (password: admin123 - BCrypt encoded)
INSERT INTO benutzer (email, passwort, vorname, nachname, rolle, aktiv) VALUES
('admin@uganda-kinderhilfe.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGe7lkVkKkIj7GRv.e.y5E2zzVH2', 'Admin', 'Administrator', 'ADMIN', TRUE);

-- Sample project
INSERT INTO projekt (name, beschreibung, budget, start_datum, status, ort, verantwortlicher) VALUES
('Schulbau Kampala', 'Bau einer neuen Grundschule in Kampala', 50000.00, '2024-01-01', 'LAUFEND', 'Kampala', 'Peter Müller');
