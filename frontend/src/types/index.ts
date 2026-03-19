// Auth Types
export interface LoginRequest {
  email: string;
  passwort: string;
}

export interface RegisterRequest {
  email: string;
  passwort: string;
  vorname: string;
  nachname: string;
  rolle?: 'ADMIN' | 'BUCHHALTER' | 'MITARBEITER';
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  benutzer: Benutzer;
}

export interface Benutzer {
  id: number;
  email: string;
  vorname: string;
  nachname: string;
  rolle: string;
  aktiv: boolean;
}

// Spender Types
export interface Spender {
  id: number;
  anrede?: string;
  vorname: string;
  nachname: string;
  email?: string;
  telefon?: string;
  strasse?: string;
  hausnummer?: string;
  plz?: string;
  ort?: string;
  land?: string;
  bemerkungen?: string;
  aktiv: boolean;
  gesamtspendensumme: number;
  anzahlSpenden: number;
  anzahlPatenschaften: number;
  erstelltAm: string;
}

export interface SpenderRequest {
  anrede?: string;
  vorname: string;
  nachname: string;
  email?: string;
  telefon?: string;
  strasse?: string;
  hausnummer?: string;
  plz?: string;
  ort?: string;
  land?: string;
  bemerkungen?: string;
}

// Spende Types
export interface Spende {
  id: number;
  spenderId: number;
  spenderName: string;
  betrag: number;
  waehrung: string;
  datum: string;
  zahlungsart: string;
  verwendungszweck?: string;
  referenznummer?: string;
  projektId?: number;
  projektName?: string;
  buchungId?: number;
  quittungErstellt: boolean;
  quittungDatum?: string;
  erstelltAm: string;
}

export interface SpendeRequest {
  spenderId: number;
  betrag: number;
  waehrung?: string;
  datum?: string;
  zahlungsart: string;
  verwendungszweck?: string;
  referenznummer?: string;
  projektId?: number;
}

// Kind Types
export interface Kind {
  id: number;
  vorname: string;
  nachname: string;
  geburtsdatum?: string;
  alter?: number;
  geschlecht?: string;
  dorf?: string;
  schule?: string;
  klasse?: string;
  fotoUrl?: string;
  beschreibung?: string;
  gesundheitszustand?: string;
  status: string;
  hatPatenschaft: boolean;
  patenName?: string;
  erstelltAm: string;
}

export interface KindRequest {
  vorname: string;
  nachname: string;
  geburtsdatum?: string;
  geschlecht?: string;
  dorf?: string;
  schule?: string;
  klasse?: string;
  fotoUrl?: string;
  beschreibung?: string;
  gesundheitszustand?: string;
  status?: string;
}

export interface ExcelImportResult {
  importiert: number;
  fehler: number;
  fehlermeldungen: string[];
}

// Patenschaft Types
export interface Patenschaft {
  id: number;
  spenderId: number;
  spenderName: string;
  kindId: number;
  kindName: string;
  monatlichBetrag: number;
  jahresbetrag: number;
  startDatum: string;
  endDatum?: string;
  status: string;
  zahlungsrhythmus: string;
  bemerkungen?: string;
  erstelltAm: string;
}

export interface PatenschaftRequest {
  spenderId: number;
  kindId: number;
  monatlichBetrag: number;
  startDatum?: string;
  endDatum?: string;
  zahlungsrhythmus?: string;
  bemerkungen?: string;
}

// Projekt Types
export interface Projekt {
  id: number;
  name: string;
  beschreibung?: string;
  budget?: number;
  gesamtspenden: number;
  restbudget?: number;
  fortschrittProzent: number;
  startDatum?: string;
  endDatum?: string;
  status: string;
  ort?: string;
  verantwortlicher?: string;
  anzahlSpenden: number;
  erstelltAm: string;
}

export interface ProjektRequest {
  name: string;
  beschreibung?: string;
  budget?: number;
  startDatum?: string;
  endDatum?: string;
  status?: string;
  ort?: string;
  verantwortlicher?: string;
}

// Konto Types
export interface Konto {
  id: number;
  kontoNummer: string;
  name: string;
  beschreibung?: string;
  kontoTyp: string;
  oberkontoId?: number;
  oberkontoName?: string;
  aktiv: boolean;
  bebuchbar: boolean;
  isBestandskonto: boolean;
  isErfolgskonto: boolean;
}

export interface KontoRequest {
  kontoNummer: string;
  name: string;
  beschreibung?: string;
  kontoTyp: string;
  oberkontoId?: number;
  bebuchbar?: boolean;
}

// Buchung Types
export interface Buchung {
  id: number;
  buchungsDatum: string;
  belegNummer: string;
  beschreibung: string;
  status: string;
  summeSoll: number;
  summeHaben: number;
  ausgeglichen: boolean;
  buchungszeilen: Buchungszeile[];
  erstelltVon: string;
  erstelltAm: string;
}

export interface Buchungszeile {
  id: number;
  kontoId: number;
  kontoNummer: string;
  kontoName: string;
  sollBetrag: number;
  habenBetrag: number;
  buchungstext?: string;
}

export interface BuchungRequest {
  buchungsDatum?: string;
  belegNummer?: string;
  beschreibung: string;
  buchungszeilen: BuchungszeileRequest[];
}

export interface BuchungszeileRequest {
  kontoId?: number;
  kontoNummer?: string;
  sollBetrag?: number;
  habenBetrag?: number;
  buchungstext?: string;
}

// Bericht Types
export interface Bilanz {
  stichtag: string;
  aktiva: BilanzPosition[];
  passiva: BilanzPosition[];
  summeAktiva: number;
  summePassiva: number;
  differenz: number;
  ausgeglichen: boolean;
}

export interface BilanzPosition {
  kontoNummer: string;
  kontoName: string;
  saldo: number;
  unterPositionen?: BilanzPosition[];
}

export interface Guv {
  von: string;
  bis: string;
  ertraege: GuvPosition[];
  aufwendungen: GuvPosition[];
  summeErtraege: number;
  summeAufwendungen: number;
  jahresergebnis: number;
  gewinn: boolean;
}

export interface GuvPosition {
  kontoNummer: string;
  kontoName: string;
  betrag: number;
  unterPositionen?: GuvPosition[];
}

// Pagination
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}
