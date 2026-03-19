package com.ugandakinderhilfe.patenschaft;

import com.ugandakinderhilfe.kind.Kind;
import com.ugandakinderhilfe.kind.KindRepository;
import com.ugandakinderhilfe.patenschaft.dto.PatenschaftRequest;
import com.ugandakinderhilfe.patenschaft.dto.PatenschaftResponse;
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
public class PatenschaftService {

    private final PatenschaftRepository patenschaftRepository;
    private final SpenderRepository spenderRepository;
    private final KindRepository kindRepository;

    public Page<PatenschaftResponse> findAll(Pageable pageable) {
        return patenschaftRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<PatenschaftResponse> findByStatus(Patenschaft.Status status, Pageable pageable) {
        return patenschaftRepository.findByStatus(status, pageable).map(this::mapToResponse);
    }

    public PatenschaftResponse findById(Long id) {
        Patenschaft patenschaft = patenschaftRepository.findByIdMitDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Patenschaft nicht gefunden: " + id));
        return mapToResponse(patenschaft);
    }

    public List<PatenschaftResponse> findBySpender(Long spenderId) {
        return patenschaftRepository.findBySpenderId(spenderId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PatenschaftResponse> findByKind(Long kindId) {
        return patenschaftRepository.findByKindId(kindId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PatenschaftResponse create(PatenschaftRequest request) {
        Spender spender = spenderRepository.findById(request.getSpenderId())
                .orElseThrow(() -> new EntityNotFoundException("Spender nicht gefunden: " + request.getSpenderId()));

        Kind kind = kindRepository.findById(request.getKindId())
                .orElseThrow(() -> new EntityNotFoundException("Kind nicht gefunden: " + request.getKindId()));

        // Prüfen, ob das Kind bereits eine aktive Patenschaft hat
        if (patenschaftRepository.findeAktivePatenschaftFuerKind(kind.getId()).isPresent()) {
            throw new IllegalStateException("Das Kind hat bereits eine aktive Patenschaft");
        }

        Patenschaft patenschaft = Patenschaft.builder()
                .spender(spender)
                .kind(kind)
                .monatlichBetrag(request.getMonatlichBetrag())
                .startDatum(request.getStartDatum() != null ? request.getStartDatum() : LocalDate.now())
                .endDatum(request.getEndDatum())
                .zahlungsrhythmus(request.getZahlungsrhythmus() != null ?
                        request.getZahlungsrhythmus() : Patenschaft.Zahlungsrhythmus.MONATLICH)
                .bemerkungen(request.getBemerkungen())
                .status(Patenschaft.Status.AKTIV)
                .build();

        return mapToResponse(patenschaftRepository.save(patenschaft));
    }

    @Transactional
    public PatenschaftResponse update(Long id, PatenschaftRequest request) {
        Patenschaft patenschaft = patenschaftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patenschaft nicht gefunden: " + id));

        patenschaft.setMonatlichBetrag(request.getMonatlichBetrag());
        patenschaft.setEndDatum(request.getEndDatum());
        patenschaft.setZahlungsrhythmus(request.getZahlungsrhythmus() != null ?
                request.getZahlungsrhythmus() : patenschaft.getZahlungsrhythmus());
        patenschaft.setBemerkungen(request.getBemerkungen());

        return mapToResponse(patenschaftRepository.save(patenschaft));
    }

    @Transactional
    public void beenden(Long id) {
        Patenschaft patenschaft = patenschaftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patenschaft nicht gefunden: " + id));
        patenschaft.setStatus(Patenschaft.Status.BEENDET);
        patenschaft.setEndDatum(LocalDate.now());
        patenschaftRepository.save(patenschaft);
    }

    @Transactional
    public void pausieren(Long id) {
        Patenschaft patenschaft = patenschaftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patenschaft nicht gefunden: " + id));
        patenschaft.setStatus(Patenschaft.Status.PAUSIERT);
        patenschaftRepository.save(patenschaft);
    }

    @Transactional
    public void aktivieren(Long id) {
        Patenschaft patenschaft = patenschaftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patenschaft nicht gefunden: " + id));
        patenschaft.setStatus(Patenschaft.Status.AKTIV);
        patenschaftRepository.save(patenschaft);
    }

    public BigDecimal getSummeMonatlich() {
        BigDecimal summe = patenschaftRepository.summeMonatlichePatenschaften();
        return summe != null ? summe : BigDecimal.ZERO;
    }

    public long countByStatus(Patenschaft.Status status) {
        return patenschaftRepository.zaehleNachStatus(status);
    }

    private PatenschaftResponse mapToResponse(Patenschaft patenschaft) {
        return PatenschaftResponse.builder()
                .id(patenschaft.getId())
                .spenderId(patenschaft.getSpender().getId())
                .spenderName(patenschaft.getSpender().getVollstaendigerName())
                .kindId(patenschaft.getKind().getId())
                .kindName(patenschaft.getKind().getVollstaendigerName())
                .monatlichBetrag(patenschaft.getMonatlichBetrag())
                .jahresbetrag(patenschaft.getJahresbetrag())
                .startDatum(patenschaft.getStartDatum())
                .endDatum(patenschaft.getEndDatum())
                .status(patenschaft.getStatus().name())
                .zahlungsrhythmus(patenschaft.getZahlungsrhythmus().name())
                .bemerkungen(patenschaft.getBemerkungen())
                .erstelltAm(patenschaft.getErstelltAm())
                .build();
    }
}
