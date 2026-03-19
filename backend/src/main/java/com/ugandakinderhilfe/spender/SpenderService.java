package com.ugandakinderhilfe.spender;

import com.ugandakinderhilfe.spender.dto.SpenderRequest;
import com.ugandakinderhilfe.spender.dto.SpenderResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SpenderService {

    private final SpenderRepository spenderRepository;

    public Page<SpenderResponse> findAll(Pageable pageable) {
        return spenderRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<SpenderResponse> findAllAktive(Pageable pageable) {
        return spenderRepository.findByAktivTrue(pageable).map(this::mapToResponse);
    }

    public Page<SpenderResponse> suche(String suchbegriff, Pageable pageable) {
        return spenderRepository.suche(suchbegriff, pageable).map(this::mapToResponse);
    }

    public SpenderResponse findById(Long id) {
        Spender spender = spenderRepository.findByIdMitSpenden(id)
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + id));
        return mapToResponse(spender);
    }

    @Transactional
    public SpenderResponse create(SpenderRequest request) {
        if (request.getEmail() != null && spenderRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("E-Mail-Adresse bereits vergeben");
        }

        Spender spender = Spender.builder()
                .anrede(request.getAnrede())
                .vorname(request.getVorname())
                .nachname(request.getNachname())
                .email(request.getEmail())
                .telefon(request.getTelefon())
                .strasse(request.getStrasse())
                .hausnummer(request.getHausnummer())
                .plz(request.getPlz())
                .ort(request.getOrt())
                .land(request.getLand() != null ? request.getLand() : "DE")
                .bemerkungen(request.getBemerkungen())
                .aktiv(true)
                .build();

        return mapToResponse(spenderRepository.save(spender));
    }

    @Transactional
    public SpenderResponse update(Long id, SpenderRequest request) {
        Spender spender = spenderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + id));

        if (request.getEmail() != null && !request.getEmail().equals(spender.getEmail())) {
            if (spenderRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("E-Mail-Adresse bereits vergeben");
            }
        }

        spender.setAnrede(request.getAnrede());
        spender.setVorname(request.getVorname());
        spender.setNachname(request.getNachname());
        spender.setEmail(request.getEmail());
        spender.setTelefon(request.getTelefon());
        spender.setStrasse(request.getStrasse());
        spender.setHausnummer(request.getHausnummer());
        spender.setPlz(request.getPlz());
        spender.setOrt(request.getOrt());
        spender.setLand(request.getLand());
        spender.setBemerkungen(request.getBemerkungen());

        return mapToResponse(spenderRepository.save(spender));
    }

    @Transactional
    public void delete(Long id) {
        Spender spender = spenderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + id));
        spender.setAktiv(false);
        spenderRepository.save(spender);
    }

    @Transactional
    public void aktivieren(Long id) {
        Spender spender = spenderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + id));
        spender.setAktiv(true);
        spenderRepository.save(spender);
    }

    private SpenderResponse mapToResponse(Spender spender) {
        BigDecimal summe = BigDecimal.ZERO;
        int anzahlSpenden = 0;
        int anzahlPatenschaften = 0;

        if (spender.getSpenden() != null) {
            summe = spender.getSpenden().stream()
                    .map(s -> s.getBetrag())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            anzahlSpenden = spender.getSpenden().size();
        }

        if (spender.getPatenschaften() != null) {
            anzahlPatenschaften = spender.getPatenschaften().size();
        }

        return SpenderResponse.builder()
                .id(spender.getId())
                .anrede(spender.getAnrede() != null ? spender.getAnrede().name() : null)
                .vorname(spender.getVorname())
                .nachname(spender.getNachname())
                .email(spender.getEmail())
                .telefon(spender.getTelefon())
                .strasse(spender.getStrasse())
                .hausnummer(spender.getHausnummer())
                .plz(spender.getPlz())
                .ort(spender.getOrt())
                .land(spender.getLand())
                .bemerkungen(spender.getBemerkungen())
                .aktiv(spender.isAktiv())
                .gesamtspendensumme(summe)
                .anzahlSpenden(anzahlSpenden)
                .anzahlPatenschaften(anzahlPatenschaften)
                .erstelltAm(spender.getErstelltAm())
                .build();
    }
}
