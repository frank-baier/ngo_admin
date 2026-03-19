package com.ugandakinderhilfe.spende;

import com.ugandakinderhilfe.spende.dto.SpendeRequest;
import com.ugandakinderhilfe.spende.dto.SpendeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/spenden")
@RequiredArgsConstructor
@Tag(name = "Spenden", description = "Spendenverwaltung")
public class SpendeController {

    private final SpendeService spendeService;

    @GetMapping
    @Operation(summary = "Alle Spenden abrufen")
    public ResponseEntity<Page<SpendeResponse>> findAll(
            @PageableDefault(size = 20, sort = "datum") Pageable pageable,
            @RequestParam(required = false) Long spenderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate von,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bis) {

        if (spenderId != null) {
            return ResponseEntity.ok(spendeService.findBySpender(spenderId, pageable));
        }
        if (von != null && bis != null) {
            return ResponseEntity.ok(spendeService.findByZeitraum(von, bis, pageable));
        }
        return ResponseEntity.ok(spendeService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Spende nach ID abrufen")
    public ResponseEntity<SpendeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(spendeService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Neue Spende erfassen")
    public ResponseEntity<SpendeResponse> create(@Valid @RequestBody SpendeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(spendeService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Spende aktualisieren")
    public ResponseEntity<SpendeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SpendeRequest request) {
        return ResponseEntity.ok(spendeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Spende löschen")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        spendeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistik/summe")
    @Operation(summary = "Summe der Spenden im Zeitraum")
    public ResponseEntity<BigDecimal> getSumme(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate von,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bis) {
        return ResponseEntity.ok(spendeService.getSummeImZeitraum(von, bis));
    }

    @GetMapping("/statistik/jahr/{jahr}")
    @Operation(summary = "Jahresstatistik")
    public ResponseEntity<JahresstatistikResponse> getJahresstatistik(@PathVariable int jahr) {
        return ResponseEntity.ok(JahresstatistikResponse.builder()
                .jahr(jahr)
                .summe(spendeService.getSummeImJahr(jahr))
                .anzahl(spendeService.getAnzahlImJahr(jahr))
                .build());
    }

    @GetMapping("/statistik/jahre")
    @Operation(summary = "Alle verfügbaren Jahre")
    public ResponseEntity<List<Integer>> getAlleJahre() {
        return ResponseEntity.ok(spendeService.getAlleJahre());
    }

    @PostMapping("/{id}/quittung")
    @Operation(summary = "Quittung als erstellt markieren")
    public ResponseEntity<Void> markiereQuittungErstellt(@PathVariable Long id) {
        spendeService.markiereQuittungErstellt(id);
        return ResponseEntity.ok().build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class JahresstatistikResponse {
        private int jahr;
        private BigDecimal summe;
        private long anzahl;
    }
}
