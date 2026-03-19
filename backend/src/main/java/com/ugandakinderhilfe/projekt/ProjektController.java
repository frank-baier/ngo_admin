package com.ugandakinderhilfe.projekt;

import com.ugandakinderhilfe.projekt.dto.ProjektRequest;
import com.ugandakinderhilfe.projekt.dto.ProjektResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projekte")
@RequiredArgsConstructor
@Tag(name = "Projekte", description = "Projektverwaltung")
public class ProjektController {

    private final ProjektService projektService;

    @GetMapping
    @Operation(summary = "Alle Projekte abrufen")
    public ResponseEntity<Page<ProjektResponse>> findAll(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String suche,
            @RequestParam(required = false) Projekt.Status status) {

        if (suche != null && !suche.isBlank()) {
            return ResponseEntity.ok(projektService.suche(suche, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(projektService.findByStatus(status, pageable));
        }
        return ResponseEntity.ok(projektService.findAll(pageable));
    }

    @GetMapping("/aktiv")
    @Operation(summary = "Alle aktiven Projekte abrufen")
    public ResponseEntity<List<ProjektResponse>> findAktive() {
        return ResponseEntity.ok(projektService.findAktive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Projekt nach ID abrufen")
    public ResponseEntity<ProjektResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(projektService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Neues Projekt anlegen")
    public ResponseEntity<ProjektResponse> create(@Valid @RequestBody ProjektRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projektService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Projekt aktualisieren")
    public ResponseEntity<ProjektResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjektRequest request) {
        return ResponseEntity.ok(projektService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Projekt abbrechen")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projektService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistik")
    @Operation(summary = "Projektstatistik")
    public ResponseEntity<StatistikResponse> getStatistik() {
        return ResponseEntity.ok(StatistikResponse.builder()
                .anzahlGeplant(projektService.countByStatus(Projekt.Status.GEPLANT))
                .anzahlLaufend(projektService.countByStatus(Projekt.Status.LAUFEND))
                .anzahlAbgeschlossen(projektService.countByStatus(Projekt.Status.ABGESCHLOSSEN))
                .anzahlAbgebrochen(projektService.countByStatus(Projekt.Status.ABGEBROCHEN))
                .build());
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StatistikResponse {
        private long anzahlGeplant;
        private long anzahlLaufend;
        private long anzahlAbgeschlossen;
        private long anzahlAbgebrochen;
    }
}
