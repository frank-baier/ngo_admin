package com.ugandakinderhilfe.buchhaltung.konto;

import com.ugandakinderhilfe.buchhaltung.konto.dto.KontoRequest;
import com.ugandakinderhilfe.buchhaltung.konto.dto.KontoResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KontoService {

    private final KontoRepository kontoRepository;

    public List<KontoResponse> findAll() {
        return kontoRepository.findByAktivTrueOrderByKontoNummerAsc().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<KontoResponse> findBebuchbar() {
        return kontoRepository.findByBebuchbarTrueAndAktivTrueOrderByKontoNummerAsc().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<KontoResponse> findByTyp(Konto.KontoTyp kontoTyp) {
        return kontoRepository.findByKontoTypOrderByKontoNummerAsc(kontoTyp).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<KontoResponse> findHauptkonten() {
        return kontoRepository.findHauptkonten().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public KontoResponse findById(Long id) {
        Konto konto = kontoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + id));
        return mapToResponse(konto);
    }

    public KontoResponse findByKontoNummer(String kontoNummer) {
        Konto konto = kontoRepository.findByKontoNummer(kontoNummer)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + kontoNummer));
        return mapToResponse(konto);
    }

    public List<KontoResponse> suche(String suchbegriff) {
        return kontoRepository.suche(suchbegriff).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public KontoResponse create(KontoRequest request) {
        if (kontoRepository.existsByKontoNummer(request.getKontoNummer())) {
            throw new IllegalArgumentException("Kontonummer bereits vergeben: " + request.getKontoNummer());
        }

        Konto oberkonto = null;
        if (request.getOberkontoId() != null) {
            oberkonto = kontoRepository.findById(request.getOberkontoId())
                    .orElseThrow(() -> new EntityNotFoundException("Oberkonto nicht gefunden: " + request.getOberkontoId()));
        }

        Konto konto = Konto.builder()
                .kontoNummer(request.getKontoNummer())
                .name(request.getName())
                .beschreibung(request.getBeschreibung())
                .kontoTyp(request.getKontoTyp())
                .oberkonto(oberkonto)
                .bebuchbar(request.isBebuchbar())
                .aktiv(true)
                .build();

        return mapToResponse(kontoRepository.save(konto));
    }

    @Transactional
    public KontoResponse update(Long id, KontoRequest request) {
        Konto konto = kontoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + id));

        if (!konto.getKontoNummer().equals(request.getKontoNummer()) &&
                kontoRepository.existsByKontoNummer(request.getKontoNummer())) {
            throw new IllegalArgumentException("Kontonummer bereits vergeben: " + request.getKontoNummer());
        }

        Konto oberkonto = null;
        if (request.getOberkontoId() != null) {
            oberkonto = kontoRepository.findById(request.getOberkontoId())
                    .orElseThrow(() -> new EntityNotFoundException("Oberkonto nicht gefunden: " + request.getOberkontoId()));
        }

        konto.setKontoNummer(request.getKontoNummer());
        konto.setName(request.getName());
        konto.setBeschreibung(request.getBeschreibung());
        konto.setKontoTyp(request.getKontoTyp());
        konto.setOberkonto(oberkonto);
        konto.setBebuchbar(request.isBebuchbar());

        return mapToResponse(kontoRepository.save(konto));
    }

    @Transactional
    public void deaktivieren(Long id) {
        Konto konto = kontoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + id));
        konto.setAktiv(false);
        kontoRepository.save(konto);
    }

    @Transactional
    public void aktivieren(Long id) {
        Konto konto = kontoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Konto nicht gefunden: " + id));
        konto.setAktiv(true);
        kontoRepository.save(konto);
    }

    private KontoResponse mapToResponse(Konto konto) {
        return KontoResponse.builder()
                .id(konto.getId())
                .kontoNummer(konto.getKontoNummer())
                .name(konto.getName())
                .beschreibung(konto.getBeschreibung())
                .kontoTyp(konto.getKontoTyp().name())
                .oberkontoId(konto.getOberkonto() != null ? konto.getOberkonto().getId() : null)
                .oberkontoName(konto.getOberkonto() != null ?
                        konto.getOberkonto().getKontoNummer() + " - " + konto.getOberkonto().getName() : null)
                .aktiv(konto.isAktiv())
                .bebuchbar(konto.isBebuchbar())
                .isBestandskonto(konto.isBestandskonto())
                .isErfolgskonto(konto.isErfolgskonto())
                .build();
    }
}
