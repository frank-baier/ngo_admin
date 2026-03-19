package com.ugandakinderhilfe.buchhaltung.bericht;

import com.ugandakinderhilfe.buchhaltung.bericht.dto.BilanzResponse;
import com.ugandakinderhilfe.buchhaltung.bericht.dto.GuvResponse;
import com.ugandakinderhilfe.buchhaltung.bericht.dto.KontobewegungResponse;
import com.ugandakinderhilfe.buchhaltung.buchung.BuchungszeileRepository;
import com.ugandakinderhilfe.buchhaltung.konto.Konto;
import com.ugandakinderhilfe.buchhaltung.konto.KontoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BerichtService {

    private final KontoRepository kontoRepository;
    private final BuchungszeileRepository buchungszeileRepository;

    /**
     * Erstellt eine Bilanz zum angegebenen Stichtag
     */
    public BilanzResponse erstelleBilanz(LocalDate stichtag) {
        List<BilanzResponse.BilanzPosition> aktiva = new ArrayList<>();
        List<BilanzResponse.BilanzPosition> passiva = new ArrayList<>();

        // Aktivkonten
        for (Konto konto : kontoRepository.findByKontoTypOrderByKontoNummerAsc(Konto.KontoTyp.AKTIV)) {
            if (konto.getOberkonto() == null) { // Nur Hauptkonten
                BigDecimal saldo = berechneSaldo(konto.getId(), stichtag, true);
                if (saldo.compareTo(BigDecimal.ZERO) != 0 || !kontoRepository.findUnterkonten(konto.getId()).isEmpty()) {
                    aktiva.add(erstelleBilanzPosition(konto, stichtag, true));
                }
            }
        }

        // Passivkonten
        for (Konto konto : kontoRepository.findByKontoTypOrderByKontoNummerAsc(Konto.KontoTyp.PASSIV)) {
            if (konto.getOberkonto() == null) {
                BigDecimal saldo = berechneSaldo(konto.getId(), stichtag, false);
                if (saldo.compareTo(BigDecimal.ZERO) != 0 || !kontoRepository.findUnterkonten(konto.getId()).isEmpty()) {
                    passiva.add(erstelleBilanzPosition(konto, stichtag, false));
                }
            }
        }

        BigDecimal summeAktiva = aktiva.stream()
                .map(BilanzResponse.BilanzPosition::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal summePassiva = passiva.stream()
                .map(BilanzResponse.BilanzPosition::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return BilanzResponse.builder()
                .stichtag(stichtag)
                .aktiva(aktiva)
                .passiva(passiva)
                .summeAktiva(summeAktiva)
                .summePassiva(summePassiva)
                .differenz(summeAktiva.subtract(summePassiva))
                .ausgeglichen(summeAktiva.compareTo(summePassiva) == 0)
                .build();
    }

    /**
     * Erstellt eine Gewinn- und Verlustrechnung (GuV) für den Zeitraum
     */
    public GuvResponse erstelleGuv(LocalDate von, LocalDate bis) {
        List<GuvResponse.GuvPosition> ertraege = new ArrayList<>();
        List<GuvResponse.GuvPosition> aufwendungen = new ArrayList<>();

        // Ertragskonten
        for (Konto konto : kontoRepository.findByKontoTypOrderByKontoNummerAsc(Konto.KontoTyp.ERTRAG)) {
            if (konto.getOberkonto() == null) {
                GuvResponse.GuvPosition position = erstelleGuvPosition(konto, von, bis, false);
                if (position.getBetrag().compareTo(BigDecimal.ZERO) != 0 ||
                        (position.getUnterPositionen() != null && !position.getUnterPositionen().isEmpty())) {
                    ertraege.add(position);
                }
            }
        }

        // Aufwandskonten
        for (Konto konto : kontoRepository.findByKontoTypOrderByKontoNummerAsc(Konto.KontoTyp.AUFWAND)) {
            if (konto.getOberkonto() == null) {
                GuvResponse.GuvPosition position = erstelleGuvPosition(konto, von, bis, true);
                if (position.getBetrag().compareTo(BigDecimal.ZERO) != 0 ||
                        (position.getUnterPositionen() != null && !position.getUnterPositionen().isEmpty())) {
                    aufwendungen.add(position);
                }
            }
        }

        BigDecimal summeErtraege = ertraege.stream()
                .map(GuvResponse.GuvPosition::getBetrag)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal summeAufwendungen = aufwendungen.stream()
                .map(GuvResponse.GuvPosition::getBetrag)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal jahresergebnis = summeErtraege.subtract(summeAufwendungen);

        return GuvResponse.builder()
                .von(von)
                .bis(bis)
                .ertraege(ertraege)
                .aufwendungen(aufwendungen)
                .summeErtraege(summeErtraege)
                .summeAufwendungen(summeAufwendungen)
                .jahresergebnis(jahresergebnis)
                .gewinn(jahresergebnis.compareTo(BigDecimal.ZERO) >= 0)
                .build();
    }

    /**
     * Erstellt eine Kontobewegungsübersicht
     */
    public KontobewegungResponse erstelleKontobewegung(Long kontoId, LocalDate von, LocalDate bis) {
        Konto konto = kontoRepository.findById(kontoId)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + kontoId));

        // Anfangssaldo (bis Vortag)
        LocalDate vortag = von.minusDays(1);
        BigDecimal anfangssaldo = buchungszeileRepository.saldoBis(kontoId, vortag);
        if (anfangssaldo == null) anfangssaldo = BigDecimal.ZERO;

        // Bewegungen im Zeitraum
        var buchungszeilen = buchungszeileRepository.findByKontoIdImZeitraum(kontoId, von, bis);

        BigDecimal summeSoll = BigDecimal.ZERO;
        BigDecimal summeHaben = BigDecimal.ZERO;
        BigDecimal laufenderSaldo = anfangssaldo;

        List<KontobewegungResponse.Bewegung> bewegungen = new ArrayList<>();

        for (var zeile : buchungszeilen) {
            BigDecimal soll = zeile.getSollBetrag() != null ? zeile.getSollBetrag() : BigDecimal.ZERO;
            BigDecimal haben = zeile.getHabenBetrag() != null ? zeile.getHabenBetrag() : BigDecimal.ZERO;

            summeSoll = summeSoll.add(soll);
            summeHaben = summeHaben.add(haben);
            laufenderSaldo = laufenderSaldo.add(soll).subtract(haben);

            bewegungen.add(KontobewegungResponse.Bewegung.builder()
                    .buchungId(zeile.getBuchung().getId())
                    .datum(zeile.getBuchung().getBuchungsDatum())
                    .belegNummer(zeile.getBuchung().getBelegNummer())
                    .beschreibung(zeile.getBuchungstext() != null ?
                            zeile.getBuchungstext() : zeile.getBuchung().getBeschreibung())
                    .sollBetrag(soll)
                    .habenBetrag(haben)
                    .saldo(laufenderSaldo)
                    .build());
        }

        return KontobewegungResponse.builder()
                .kontoId(kontoId)
                .kontoNummer(konto.getKontoNummer())
                .kontoName(konto.getName())
                .von(von)
                .bis(bis)
                .anfangssaldo(anfangssaldo)
                .endsaldo(laufenderSaldo)
                .summeSoll(summeSoll)
                .summeHaben(summeHaben)
                .bewegungen(bewegungen)
                .build();
    }

    private BilanzResponse.BilanzPosition erstelleBilanzPosition(Konto konto, LocalDate stichtag, boolean istAktiv) {
        List<BilanzResponse.BilanzPosition> unterPositionen = new ArrayList<>();

        for (Konto unterkonto : kontoRepository.findUnterkonten(konto.getId())) {
            BigDecimal unterSaldo = berechneSaldo(unterkonto.getId(), stichtag, istAktiv);
            if (unterSaldo.compareTo(BigDecimal.ZERO) != 0) {
                unterPositionen.add(BilanzResponse.BilanzPosition.builder()
                        .kontoNummer(unterkonto.getKontoNummer())
                        .kontoName(unterkonto.getName())
                        .saldo(unterSaldo)
                        .build());
            }
        }

        BigDecimal eigenSaldo = berechneSaldo(konto.getId(), stichtag, istAktiv);
        BigDecimal gesamtSaldo = eigenSaldo.add(
                unterPositionen.stream()
                        .map(BilanzResponse.BilanzPosition::getSaldo)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        return BilanzResponse.BilanzPosition.builder()
                .kontoNummer(konto.getKontoNummer())
                .kontoName(konto.getName())
                .saldo(gesamtSaldo)
                .unterPositionen(unterPositionen.isEmpty() ? null : unterPositionen)
                .build();
    }

    private GuvResponse.GuvPosition erstelleGuvPosition(Konto konto, LocalDate von, LocalDate bis, boolean istAufwand) {
        List<GuvResponse.GuvPosition> unterPositionen = new ArrayList<>();

        for (Konto unterkonto : kontoRepository.findUnterkonten(konto.getId())) {
            BigDecimal betrag = berechneBetragImZeitraum(unterkonto.getId(), von, bis, istAufwand);
            if (betrag.compareTo(BigDecimal.ZERO) != 0) {
                unterPositionen.add(GuvResponse.GuvPosition.builder()
                        .kontoNummer(unterkonto.getKontoNummer())
                        .kontoName(unterkonto.getName())
                        .betrag(betrag)
                        .build());
            }
        }

        BigDecimal eigenBetrag = berechneBetragImZeitraum(konto.getId(), von, bis, istAufwand);
        BigDecimal gesamtBetrag = eigenBetrag.add(
                unterPositionen.stream()
                        .map(GuvResponse.GuvPosition::getBetrag)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        return GuvResponse.GuvPosition.builder()
                .kontoNummer(konto.getKontoNummer())
                .kontoName(konto.getName())
                .betrag(gesamtBetrag)
                .unterPositionen(unterPositionen.isEmpty() ? null : unterPositionen)
                .build();
    }

    private BigDecimal berechneSaldo(Long kontoId, LocalDate bis, boolean istSollKonto) {
        BigDecimal saldo = buchungszeileRepository.saldoBis(kontoId, bis);
        if (saldo == null) return BigDecimal.ZERO;

        // Bei Haben-Konten (Passiv, Ertrag) ist der Saldo negiert
        return istSollKonto ? saldo : saldo.negate();
    }

    private BigDecimal berechneBetragImZeitraum(Long kontoId, LocalDate von, LocalDate bis, boolean istSollKonto) {
        BigDecimal soll = buchungszeileRepository.summeSollImZeitraum(kontoId, von, bis);
        BigDecimal haben = buchungszeileRepository.summeHabenImZeitraum(kontoId, von, bis);

        if (soll == null) soll = BigDecimal.ZERO;
        if (haben == null) haben = BigDecimal.ZERO;

        // Bei Aufwandskonten: Soll-Seite, bei Ertragskonten: Haben-Seite
        return istSollKonto ? soll.subtract(haben) : haben.subtract(soll);
    }
}
