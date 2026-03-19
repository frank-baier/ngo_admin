package com.ugandakinderhilfe.spende;

import com.ugandakinderhilfe.buchhaltung.buchung.BuchungService;
import com.ugandakinderhilfe.projekt.Projekt;
import com.ugandakinderhilfe.projekt.ProjektRepository;
import com.ugandakinderhilfe.spende.dto.SpendeRequest;
import com.ugandakinderhilfe.spende.dto.SpendeResponse;
import com.ugandakinderhilfe.spender.Spender;
import com.ugandakinderhilfe.spender.SpenderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SpendeService {

    private final SpendeRepository spendeRepository;
    private final SpenderRepository spenderRepository;
    private final ProjektRepository projektRepository;
    private final BuchungService buchungService;

    public Page<SpendeResponse> findAll(Pageable pageable) {
        return spendeRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<SpendeResponse> findBySpender(Long spenderId, Pageable pageable) {
        return spendeRepository.findBySpenderId(spenderId, pageable).map(this::mapToResponse);
    }

    public Page<SpendeResponse> findByZeitraum(LocalDate von, LocalDate bis, Pageable pageable) {
        return spendeRepository.findByDatumBetween(von, bis, pageable).map(this::mapToResponse);
    }

    public SpendeResponse findById(Long id) {
        Spende spende = spendeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spende nicht gefunden: " + id));
        return mapToResponse(spende);
    }

    @Transactional
    public SpendeResponse create(SpendeRequest request) {
        Spender spender = spenderRepository.findById(request.getSpenderId())
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + request.getSpenderId()));

        Projekt projekt = null;
        if (request.getProjektId() != null) {
            projekt = projektRepository.findById(request.getProjektId())
                    .orElseThrow(() -> new EntityNotFoundException("Projekt nicht gefunden: " + request.getProjektId()));
        }

        Spende spende = Spende.builder()
                .spender(spender)
                .betrag(request.getBetrag())
                .waehrung(request.getWaehrung() != null ? request.getWaehrung() : "EUR")
                .datum(request.getDatum() != null ? request.getDatum() : LocalDate.now())
                .zahlungsart(request.getZahlungsart())
                .verwendungszweck(request.getVerwendungszweck())
                .referenznummer(request.getReferenznummer())
                .projekt(projekt)
                .build();

        spende = spendeRepository.save(spende);

        // Automatisch Buchung erstellen
        var buchung = buchungService.erstelleSpendenbuchung(spende);
        spende.setBuchung(buchung);
        spende = spendeRepository.save(spende);

        return mapToResponse(spende);
    }

    @Transactional
    public SpendeResponse update(Long id, SpendeRequest request) {
        Spende spende = spendeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spende nicht gefunden: " + id));

        Spender spender = spenderRepository.findById(request.getSpenderId())
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + request.getSpenderId()));

        Projekt projekt = null;
        if (request.getProjektId() != null) {
            projekt = projektRepository.findById(request.getProjektId())
                    .orElseThrow(() -> new EntityNotFoundException("Projekt nicht gefunden: " + request.getProjektId()));
        }

        spende.setSpender(spender);
        spende.setBetrag(request.getBetrag());
        spende.setWaehrung(request.getWaehrung() != null ? request.getWaehrung() : "EUR");
        spende.setDatum(request.getDatum() != null ? request.getDatum() : spende.getDatum());
        spende.setZahlungsart(request.getZahlungsart());
        spende.setVerwendungszweck(request.getVerwendungszweck());
        spende.setReferenznummer(request.getReferenznummer());
        spende.setProjekt(projekt);

        return mapToResponse(spendeRepository.save(spende));
    }

    @Transactional
    public void delete(Long id) {
        if (!spendeRepository.existsById(id)) {
            throw new EntityNotFoundException("Spende nicht gefunden: " + id);
        }
        spendeRepository.deleteById(id);
    }

    public BigDecimal getSummeImJahr(int jahr) {
        BigDecimal summe = spendeRepository.summeImJahr(jahr);
        return summe != null ? summe : BigDecimal.ZERO;
    }

    public BigDecimal getSummeImZeitraum(LocalDate von, LocalDate bis) {
        BigDecimal summe = spendeRepository.summeImZeitraum(von, bis);
        return summe != null ? summe : BigDecimal.ZERO;
    }

    public long getAnzahlImJahr(int jahr) {
        return spendeRepository.anzahlImJahr(jahr);
    }

    public List<Integer> getAlleJahre() {
        return spendeRepository.findeAlleJahre();
    }

    @Transactional
    public void markiereQuittungErstellt(Long id) {
        Spende spende = spendeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spende nicht gefunden: " + id));
        spende.setQuittungErstellt(true);
        spende.setQuittungDatum(LocalDate.now());
        spendeRepository.save(spende);
    }

    private SpendeResponse mapToResponse(Spende spende) {
        return SpendeResponse.builder()
                .id(spende.getId())
                .spenderId(spende.getSpender().getId())
                .spenderName(spende.getSpender().getVollstaendigerName())
                .betrag(spende.getBetrag())
                .waehrung(spende.getWaehrung())
                .datum(spende.getDatum())
                .zahlungsart(spende.getZahlungsart().name())
                .verwendungszweck(spende.getVerwendungszweck())
                .referenznummer(spende.getReferenznummer())
                .projektId(spende.getProjekt() != null ? spende.getProjekt().getId() : null)
                .projektName(spende.getProjekt() != null ? spende.getProjekt().getName() : null)
                .buchungId(spende.getBuchung() != null ? spende.getBuchung().getId() : null)
                .quittungErstellt(spende.isQuittungErstellt())
                .quittungDatum(spende.getQuittungDatum())
                .erstelltAm(spende.getErstelltAm())
                .build();
    }
}
