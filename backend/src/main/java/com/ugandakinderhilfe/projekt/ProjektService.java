package com.ugandakinderhilfe.projekt;

import com.ugandakinderhilfe.projekt.dto.ProjektRequest;
import com.ugandakinderhilfe.projekt.dto.ProjektResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjektService {

    private final ProjektRepository projektRepository;

    public Page<ProjektResponse> findAll(Pageable pageable) {
        return projektRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<ProjektResponse> findByStatus(Projekt.Status status, Pageable pageable) {
        return projektRepository.findByStatus(status, pageable).map(this::mapToResponse);
    }

    public Page<ProjektResponse> suche(String suchbegriff, Pageable pageable) {
        return projektRepository.suche(suchbegriff, pageable).map(this::mapToResponse);
    }

    public ProjektResponse findById(Long id) {
        Projekt projekt = projektRepository.findByIdMitSpenden(id)
                .orElseThrow(() -> new EntityNotFoundException("Projekt nicht gefunden: " + id));
        return mapToResponse(projekt);
    }

    public List<ProjektResponse> findAktive() {
        return projektRepository.findByStatusIn(
                List.of(Projekt.Status.GEPLANT, Projekt.Status.LAUFEND)
        ).stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public ProjektResponse create(ProjektRequest request) {
        Projekt projekt = Projekt.builder()
                .name(request.getName())
                .beschreibung(request.getBeschreibung())
                .budget(request.getBudget())
                .startDatum(request.getStartDatum())
                .endDatum(request.getEndDatum())
                .status(request.getStatus() != null ? request.getStatus() : Projekt.Status.GEPLANT)
                .ort(request.getOrt())
                .verantwortlicher(request.getVerantwortlicher())
                .build();

        return mapToResponse(projektRepository.save(projekt));
    }

    @Transactional
    public ProjektResponse update(Long id, ProjektRequest request) {
        Projekt projekt = projektRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Projekt nicht gefunden: " + id));

        projekt.setName(request.getName());
        projekt.setBeschreibung(request.getBeschreibung());
        projekt.setBudget(request.getBudget());
        projekt.setStartDatum(request.getStartDatum());
        projekt.setEndDatum(request.getEndDatum());
        if (request.getStatus() != null) {
            projekt.setStatus(request.getStatus());
        }
        projekt.setOrt(request.getOrt());
        projekt.setVerantwortlicher(request.getVerantwortlicher());

        return mapToResponse(projektRepository.save(projekt));
    }

    @Transactional
    public void delete(Long id) {
        Projekt projekt = projektRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Projekt nicht gefunden: " + id));
        projekt.setStatus(Projekt.Status.ABGEBROCHEN);
        projektRepository.save(projekt);
    }

    public long countByStatus(Projekt.Status status) {
        return projektRepository.zaehleNachStatus(status);
    }

    private ProjektResponse mapToResponse(Projekt projekt) {
        BigDecimal gesamtspenden = projekt.getGesamtspenden();
        int anzahlSpenden = projekt.getSpenden() != null ? projekt.getSpenden().size() : 0;

        return ProjektResponse.builder()
                .id(projekt.getId())
                .name(projekt.getName())
                .beschreibung(projekt.getBeschreibung())
                .budget(projekt.getBudget())
                .gesamtspenden(gesamtspenden)
                .restbudget(projekt.getRestbudget())
                .fortschrittProzent(projekt.getFortschrittProzent())
                .startDatum(projekt.getStartDatum())
                .endDatum(projekt.getEndDatum())
                .status(projekt.getStatus().name())
                .ort(projekt.getOrt())
                .verantwortlicher(projekt.getVerantwortlicher())
                .anzahlSpenden(anzahlSpenden)
                .erstelltAm(projekt.getErstelltAm())
                .build();
    }
}
