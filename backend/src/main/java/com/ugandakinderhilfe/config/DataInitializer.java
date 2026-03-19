package com.ugandakinderhilfe.config;

import com.ugandakinderhilfe.auth.Benutzer;
import com.ugandakinderhilfe.auth.BenutzerRepository;
import com.ugandakinderhilfe.buchhaltung.konto.Konto;
import com.ugandakinderhilfe.buchhaltung.konto.KontoRepository;
import com.ugandakinderhilfe.kind.Kind;
import com.ugandakinderhilfe.kind.KindRepository;
import com.ugandakinderhilfe.projekt.Projekt;
import com.ugandakinderhilfe.projekt.ProjektRepository;
import com.ugandakinderhilfe.spender.Spender;
import com.ugandakinderhilfe.spender.SpenderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final BenutzerRepository benutzerRepository;
    private final KontoRepository kontoRepository;
    private final SpenderRepository spenderRepository;
    private final KindRepository kindRepository;
    private final ProjektRepository projektRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (benutzerRepository.count() == 0) {
            log.info("Initialisiere Datenbank mit Beispieldaten...");
            initKonten();
            initBenutzer();
            initSpender();
            initKinder();
            initProjekte();
            log.info("Datenbankinitialisierung abgeschlossen.");
        }
    }

    private void initBenutzer() {
        benutzerRepository.save(Benutzer.builder()
                .email("admin@uganda-kinderhilfe.org")
                .passwort(passwordEncoder.encode("admin123"))
                .vorname("Admin")
                .nachname("Administrator")
                .rolle(Benutzer.Rolle.ADMIN)
                .aktiv(true)
                .build());

        benutzerRepository.save(Benutzer.builder()
                .email("buchhalter@uganda-kinderhilfe.org")
                .passwort(passwordEncoder.encode("buchhalter123"))
                .vorname("Maria")
                .nachname("Muster")
                .rolle(Benutzer.Rolle.BUCHHALTER)
                .aktiv(true)
                .build());

        log.info("Benutzer erstellt");
    }

    private void initKonten() {
        // Aktivkonten
        kontoRepository.save(Konto.builder().kontoNummer("1000").name("Bank").kontoTyp(Konto.KontoTyp.AKTIV).bebuchbar(false).build());
        kontoRepository.save(Konto.builder().kontoNummer("1001").name("Girokonto Hauptbank").kontoTyp(Konto.KontoTyp.AKTIV).build());
        kontoRepository.save(Konto.builder().kontoNummer("1100").name("Kasse").kontoTyp(Konto.KontoTyp.AKTIV).build());

        // Passivkonten
        kontoRepository.save(Konto.builder().kontoNummer("2000").name("Verbindlichkeiten").kontoTyp(Konto.KontoTyp.PASSIV).build());
        kontoRepository.save(Konto.builder().kontoNummer("3000").name("Eigenkapital").kontoTyp(Konto.KontoTyp.PASSIV).build());

        // Ertragskonten
        kontoRepository.save(Konto.builder().kontoNummer("4000").name("Spendeneinnahmen").kontoTyp(Konto.KontoTyp.ERTRAG).bebuchbar(false).build());
        kontoRepository.save(Konto.builder().kontoNummer("4010").name("Einzelspenden").kontoTyp(Konto.KontoTyp.ERTRAG).build());
        kontoRepository.save(Konto.builder().kontoNummer("4020").name("Patenschaftsbeiträge").kontoTyp(Konto.KontoTyp.ERTRAG).build());
        kontoRepository.save(Konto.builder().kontoNummer("4030").name("Projektspenden").kontoTyp(Konto.KontoTyp.ERTRAG).build());

        // Aufwandskonten
        kontoRepository.save(Konto.builder().kontoNummer("5000").name("Projektausgaben").kontoTyp(Konto.KontoTyp.AUFWAND).bebuchbar(false).build());
        kontoRepository.save(Konto.builder().kontoNummer("5010").name("Schulgebühren").kontoTyp(Konto.KontoTyp.AUFWAND).build());
        kontoRepository.save(Konto.builder().kontoNummer("5020").name("Schulmaterialien").kontoTyp(Konto.KontoTyp.AUFWAND).build());
        kontoRepository.save(Konto.builder().kontoNummer("5100").name("Verwaltungskosten").kontoTyp(Konto.KontoTyp.AUFWAND).build());

        log.info("Kontenplan erstellt");
    }

    private void initSpender() {
        spenderRepository.save(Spender.builder()
                .anrede(Spender.Anrede.HERR)
                .vorname("Max")
                .nachname("Mustermann")
                .email("max@example.com")
                .telefon("+49 123 456789")
                .strasse("Musterstraße")
                .hausnummer("1")
                .plz("12345")
                .ort("Berlin")
                .land("DE")
                .aktiv(true)
                .build());

        spenderRepository.save(Spender.builder()
                .anrede(Spender.Anrede.FRAU)
                .vorname("Erika")
                .nachname("Musterfrau")
                .email("erika@example.com")
                .strasse("Beispielweg")
                .hausnummer("42")
                .plz("80331")
                .ort("München")
                .land("DE")
                .aktiv(true)
                .build());

        spenderRepository.save(Spender.builder()
                .anrede(Spender.Anrede.FIRMA)
                .vorname("Hilfswerk")
                .nachname("GmbH")
                .email("kontakt@hilfswerk.de")
                .ort("Hamburg")
                .land("DE")
                .aktiv(true)
                .build());

        log.info("Spender erstellt");
    }

    private void initKinder() {
        kindRepository.save(Kind.builder()
                .vorname("Sarah")
                .nachname("Nakato")
                .geburtsdatum(LocalDate.of(2015, 3, 15))
                .geschlecht(Kind.Geschlecht.WEIBLICH)
                .dorf("Kampala")
                .schule("St. Mary's Primary School")
                .klasse("P4")
                .status(Kind.Status.AKTIV)
                .beschreibung("Sarah ist eine fleißige Schülerin.")
                .build());

        kindRepository.save(Kind.builder()
                .vorname("David")
                .nachname("Okello")
                .geburtsdatum(LocalDate.of(2014, 7, 22))
                .geschlecht(Kind.Geschlecht.MAENNLICH)
                .dorf("Jinja")
                .schule("Hope Primary School")
                .klasse("P5")
                .status(Kind.Status.AKTIV)
                .build());

        kindRepository.save(Kind.builder()
                .vorname("Grace")
                .nachname("Auma")
                .geburtsdatum(LocalDate.of(2016, 1, 10))
                .geschlecht(Kind.Geschlecht.WEIBLICH)
                .dorf("Gulu")
                .schule("Sunshine Academy")
                .klasse("P3")
                .status(Kind.Status.AKTIV)
                .build());

        log.info("Kinder erstellt");
    }

    private void initProjekte() {
        projektRepository.save(Projekt.builder()
                .name("Schulbau Kampala")
                .beschreibung("Bau einer neuen Grundschule in Kampala mit 6 Klassenräumen")
                .budget(BigDecimal.valueOf(50000))
                .startDatum(LocalDate.of(2024, 1, 1))
                .status(Projekt.Status.LAUFEND)
                .ort("Kampala")
                .verantwortlicher("Peter Müller")
                .build());

        projektRepository.save(Projekt.builder()
                .name("Brunnen Jinja")
                .beschreibung("Bau eines Trinkwasserbrunnens")
                .budget(BigDecimal.valueOf(5000))
                .startDatum(LocalDate.of(2024, 6, 1))
                .status(Projekt.Status.GEPLANT)
                .ort("Jinja")
                .verantwortlicher("Anna Schmidt")
                .build());

        log.info("Projekte erstellt");
    }
}
