# Uganda Kinderhilfe - Spendenverwaltung & Buchhaltung

Ein umfassendes Verwaltungssystem für die NGO Uganda Kinderhilfe zur Verwaltung von Spenden, Kinderpatenschaften und doppelter Buchführung.

## Technologie-Stack

- **Backend:** Spring Boot 3.2 mit Java 21
- **Frontend:** React 18 mit TypeScript, Vite, Tailwind CSS
- **Datenbank:** PostgreSQL 16
- **Auth:** JWT mit Spring Security

## Schnellstart

### Voraussetzungen

- Docker und Docker Compose
- Java 21 (für Entwicklung)
- Node.js 20+ (für Entwicklung)
- Maven 3.9+ (für Entwicklung)

### Mit Docker starten

```bash
# PostgreSQL für Entwicklung starten
cd docker
docker-compose -f docker-compose.dev.yml up -d

# Backend starten
cd ../backend
mvn spring-boot:run

# Frontend starten (neues Terminal)
cd ../frontend
npm install
npm run dev
```

### Zugriff

- **Frontend:** http://localhost:5173
- **Backend API:** http://localhost:8080/api
- **Swagger UI:** http://localhost:8080/api/swagger-ui.html

### Standard-Login

- **E-Mail:** admin@uganda-kinderhilfe.org
- **Passwort:** admin123

## Projektstruktur

```
uganda-kinderhilfe/
├── backend/                  # Spring Boot Backend
│   ├── src/main/java/
│   │   └── com/ugandakinderhilfe/
│   │       ├── auth/         # Authentifizierung
│   │       ├── spender/      # Spenderverwaltung
│   │       ├── spende/       # Spendenverwaltung
│   │       ├── kind/         # Kinderverwaltung
│   │       ├── patenschaft/  # Patenschaften
│   │       ├── projekt/      # Projekte
│   │       └── buchhaltung/  # Buchhaltung
│   └── src/main/resources/
│       └── db/migration/     # Flyway Migrationen
├── frontend/                 # React Frontend
│   └── src/
│       ├── api/              # API Client
│       ├── components/       # UI Komponenten
│       ├── pages/            # Seiten
│       └── types/            # TypeScript Typen
└── docker/                   # Docker Konfiguration
```

## Features

### Spendenverwaltung
- Erfassung von Einzelspenden und Daueraufträgen
- Zuordnung zu Spendern und Projekten
- Automatische Buchung in der Buchhaltung
- Spendenquittungen

### Kinderpatenschaften
- Verwaltung der betreuten Kinder
- Zuordnung von Paten zu Kindern
- Verschiedene Zahlungsrhythmen

### Doppelte Buchführung
- Vollständiger Kontenplan (SKR-ähnlich)
- Automatische Buchungssätze bei Spendeneingang
- Bilanz und GuV

## API Endpoints

| Bereich | Endpoint | Beschreibung |
|---------|----------|--------------|
| Auth | `/api/auth/*` | Anmeldung, Registrierung |
| Spender | `/api/spender/*` | Spenderverwaltung |
| Spenden | `/api/spenden/*` | Spendenverwaltung |
| Kinder | `/api/kinder/*` | Kinderverwaltung |
| Patenschaften | `/api/patenschaften/*` | Patenschaftsverwaltung |
| Projekte | `/api/projekte/*` | Projektverwaltung |
| Konten | `/api/buchhaltung/konten/*` | Kontenplan |
| Buchungen | `/api/buchhaltung/buchungen/*` | Buchungssätze |
| Berichte | `/api/berichte/*` | Bilanz, GuV |

## Lizenz

MIT
# ngo_admin
