package com.ugandakinderhilfe.buchhaltung.buchung;

import com.ugandakinderhilfe.buchhaltung.buchung.dto.BuchungRequest;
import com.ugandakinderhilfe.buchhaltung.buchung.dto.BuchungResponse;
import com.ugandakinderhilfe.buchhaltung.konto.Konto;
import com.ugandakinderhilfe.buchhaltung.konto.KontoRepository;
import com.ugandakinderhilfe.spende.Spende;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BuchungService {

    private final BuchungRepository buchungRepository;
    private final KontoRepository kontoRepository;

    public Page<BuchungResponse> findAll(Pageable pageable) {
        return buchungRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<BuchungResponse> findByZeitraum(LocalDate von, LocalDate bis, Pageable pageable) {
        return buchungRepository.findByBuchungsDatumBetween(von, bis, pageable).map(this::mapToResponse);
    }

    public Page<BuchungResponse> suche(String suchbegriff, Pageable pageable) {
        return buchungRepository.suche(suchbegriff, pageable).map(this::mapToResponse);
    }

    public BuchungResponse findById(Long id) {
        Buchung buchung = buchungRepository.findByIdMitZeilen(id)
                .orElseThrow(() -> new EntityNotFoundException("Buchung nicht gefunden: " + id));
        return mapToResponse(buchung);
    }

    @Transactional
    public BuchungResponse create(BuchungRequest request) {
        String benutzer = SecurityContextHolder.getContext().getAuthentication().getName();

        Buchung buchung = Buchung.builder()
                .buchungsDatum(request.getBuchungsDatum() != null ? request.getBuchungsDatum() : LocalDate.now())
                .belegNummer(request.getBelegNummer() != null ? request.getBelegNummer() : generateBelegNummer())
                .beschreibung(request.getBeschreibung())
                .erstelltVon(benutzer)
                .status(Buchung.Status.ERFASST)
                .build();

        for (BuchungRequest.BuchungszeileRequest zeileRequest : request.getBuchungszeilen()) {
            Konto konto = findKonto(zeileRequest);

            Buchungszeile zeile = Buchungszeile.builder()
                    .konto(konto)
                    .sollBetrag(zeileRequest.getSollBetrag() != null ? zeileRequest.getSollBetrag() : BigDecimal.ZERO)
                    .habenBetrag(zeileRequest.getHabenBetrag() != null ? zeileRequest.getHabenBetrag() : BigDecimal.ZERO)
                    .buchungstext(zeileRequest.getBuchungstext())
                    .build();

            buchung.addBuchungszeile(zeile);
        }

        // Validierung: Soll = Haben
        if (!buchung.istAusgeglichen()) {
            throw new IllegalArgumentException(
                    "Buchung nicht ausgeglichen. Soll: " + buchung.getSummeSoll() +
                            ", Haben: " + buchung.getSummeHaben()
            );
        }

        return mapToResponse(buchungRepository.save(buchung));
    }

    @Transactional
    public BuchungResponse buchen(Long id) {
        Buchung buchung = buchungRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Buchung nicht gefunden: " + id));

        if (buchung.getStatus() != Buchung.Status.ERFASST) {
            throw new IllegalStateException("Buchung kann nicht mehr gebucht werden: " + buchung.getStatus());
        }

        if (!buchung.istAusgeglichen()) {
            throw new IllegalArgumentException("Buchung nicht ausgeglichen");
        }

        buchung.setStatus(Buchung.Status.GEBUCHT);
        return mapToResponse(buchungRepository.save(buchung));
    }

    @Transactional
    public BuchungResponse stornieren(Long id) {
        Buchung buchung = buchungRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Buchung nicht gefunden: " + id));

        buchung.setStatus(Buchung.Status.STORNIERT);
        return mapToResponse(buchungRepository.save(buchung));
    }

    /**
     * Erstellt automatisch eine Buchung für eine Spende
     * Bank an Spendeneinnahmen
     */
    @Transactional
    public Buchung erstelleSpendenbuchung(Spende spende) {
        // Bank-Konto (1001)
        Konto bankKonto = kontoRepository.findByKontoNummer("1001")
                .orElseGet(() -> kontoRepository.findByKontoNummer("1000")
                        .orElseThrow(() -> new EntityNotFoundException("Bank-Konto nicht gefunden")));

        // Spendeneinnahmen-Konto basierend auf Verwendungszweck
        String spendenKontoNummer = "4010"; // Standard: Einzelspenden
        if (spende.getProjekt() != null) {
            spendenKontoNummer = "4030"; // Projektspenden
        }

        Konto spendenKonto = kontoRepository.findByKontoNummer(spendenKontoNummer)
                .orElseGet(() -> kontoRepository.findByKontoNummer("4000")
                        .orElseThrow(() -> new EntityNotFoundException("Spendeneinnahmen-Konto nicht gefunden")));

        String beschreibung = "Spende von " + spende.getSpender().getVollstaendigerName();
        if (spende.getVerwendungszweck() != null) {
            beschreibung += " - " + spende.getVerwendungszweck();
        }

        Buchung buchung = Buchung.builder()
                .buchungsDatum(spende.getDatum())
                .belegNummer(generateBelegNummer())
                .beschreibung(beschreibung)
                .erstelltVon("SYSTEM")
                .status(Buchung.Status.GEBUCHT)
                .build();

        // Bank (Soll) - Vermögen nimmt zu
        Buchungszeile sollZeile = Buchungszeile.builder()
                .konto(bankKonto)
                .sollBetrag(spende.getBetrag())
                .habenBetrag(BigDecimal.ZERO)
                .buchungstext("Spendeneingang")
                .build();
        buchung.addBuchungszeile(sollZeile);

        // Spendeneinnahmen (Haben) - Ertrag
        Buchungszeile habenZeile = Buchungszeile.builder()
                .konto(spendenKonto)
                .sollBetrag(BigDecimal.ZERO)
                .habenBetrag(spende.getBetrag())
                .buchungstext("Spendeneinnahme")
                .build();
        buchung.addBuchungszeile(habenZeile);

        return buchungRepository.save(buchung);
    }

    public List<Integer> getAlleJahre() {
        return buchungRepository.findeAlleJahre();
    }

    private Konto findKonto(BuchungRequest.BuchungszeileRequest zeileRequest) {
        if (zeileRequest.getKontoId() != null) {
            return kontoRepository.findById(zeileRequest.getKontoId())
                    .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + zeileRequest.getKontoId()));
        } else if (zeileRequest.getKontoNummer() != null) {
            return kontoRepository.findByKontoNummer(zeileRequest.getKontoNummer())
                    .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + zeileRequest.getKontoNummer()));
        }
        throw new IllegalArgumentException("Konto-ID oder Kontonummer muss angegeben werden");
    }

    private String generateBelegNummer() {
        String prefix = String.valueOf(Year.now().getValue());
        Integer maxNummer = buchungRepository.findMaxBelegNummer(prefix);
        int nextNummer = (maxNummer != null ? maxNummer : 0) + 1;
        return prefix + String.format("%06d", nextNummer);
    }

    private BuchungResponse mapToResponse(Buchung buchung) {
        List<BuchungResponse.BuchungszeileResponse> zeilen = buchung.getBuchungszeilen().stream()
                .map(z -> BuchungResponse.BuchungszeileResponse.builder()
                        .id(z.getId())
                        .kontoId(z.getKonto().getId())
                        .kontoNummer(z.getKonto().getKontoNummer())
                        .kontoName(z.getKonto().getName())
                        .sollBetrag(z.getSollBetrag())
                        .habenBetrag(z.getHabenBetrag())
                        .buchungstext(z.getBuchungstext())
                        .build())
                .toList();

        return BuchungResponse.builder()
                .id(buchung.getId())
                .buchungsDatum(buchung.getBuchungsDatum())
                .belegNummer(buchung.getBelegNummer())
                .beschreibung(buchung.getBeschreibung())
                .status(buchung.getStatus().name())
                .summeSoll(buchung.getSummeSoll())
                .summeHaben(buchung.getSummeHaben())
                .ausgeglichen(buchung.istAusgeglichen())
                .buchungszeilen(zeilen)
                .erstelltVon(buchung.getErstelltVon())
                .erstelltAm(buchung.getErstelltAm())
                .build();
    }
}
