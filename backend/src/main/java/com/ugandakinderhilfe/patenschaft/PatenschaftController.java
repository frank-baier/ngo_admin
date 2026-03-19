package com.ugandakinderhilfe.patenschaft;

import com.ugandakinderhilfe.patenschaft.dto.PatenschaftRequest;
import com.ugandakinderhilfe.patenschaft.dto.PatenschaftResponse;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/patenschaften")
@RequiredArgsConstructor
@Tag(name = "Patenschaften", description = "Patenschaftsverwaltung")
public class PatenschaftController {

    private final PatenschaftService patenschaftService;

    @GetMapping
    @Operation(summary = "Alle Patenschaften abrufen")
    public ResponseEntity<Page<PatenschaftResponse>> findAll(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) Patenschaft.Status status) {
        if (status != null) {
            return ResponseEntity.ok(patenschaftService.findByStatus(status, pageable));
        }
        return ResponseEntity.ok(patenschaftService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Patenschaft nach ID abrufen")
    public ResponseEntity<PatenschaftResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(patenschaftService.findById(id));
    }

    @GetMapping("/spender/{spenderId}")
    @Operation(summary = "Patenschaften eines Spenders abrufen")
    public ResponseEntity<List<PatenschaftResponse>> findBySpender(@PathVariable Long spenderId) {
        return ResponseEntity.ok(patenschaftService.findBySpender(spenderId));
    }

    @GetMapping("/kind/{kindId}")
    @Operation(summary = "Patenschaften eines Kindes abrufen")
    public ResponseEntity<List<PatenschaftResponse>> findByKind(@PathVariable Long kindId) {
        return ResponseEntity.ok(patenschaftService.findByKind(kindId));
    }

    @PostMapping
    @Operation(summary = "Neue Patenschaft anlegen")
    public ResponseEntity<PatenschaftResponse> create(@Valid @RequestBody PatenschaftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patenschaftService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Patenschaft aktualisieren")
    public ResponseEntity<PatenschaftResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PatenschaftRequest request) {
        return ResponseEntity.ok(patenschaftService.update(id, request));
    }

    @PostMapping("/{id}/beenden")
    @Operation(summary = "Patenschaft beenden")
    public ResponseEntity<Void> beenden(@PathVariable Long id) {
        patenschaftService.beenden(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/pausieren")
    @Operation(summary = "Patenschaft pausieren")
    public ResponseEntity<Void> pausieren(@PathVariable Long id) {
        patenschaftService.pausieren(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/aktivieren")
    @Operation(summary = "Patenschaft aktivieren")
    public ResponseEntity<Void> aktivieren(@PathVariable Long id) {
        patenschaftService.aktivieren(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistik")
    @Operation(summary = "Patenschaftsstatistik")
    public ResponseEntity<StatistikResponse> getStatistik() {
        return ResponseEntity.ok(StatistikResponse.builder()
                .anzahlAktiv(patenschaftService.countByStatus(Patenschaft.Status.AKTIV))
                .anzahlPausiert(patenschaftService.countByStatus(Patenschaft.Status.PAUSIERT))
                .anzahlBeendet(patenschaftService.countByStatus(Patenschaft.Status.BEENDET))
                .summeMonatlich(patenschaftService.getSummeMonatlich())
                .build());
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StatistikResponse {
        private long anzahlAktiv;
        private long anzahlPausiert;
        private long anzahlBeendet;
        private BigDecimal summeMonatlich;
    }
}
