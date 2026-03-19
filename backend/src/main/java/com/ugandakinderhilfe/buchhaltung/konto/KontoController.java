package com.ugandakinderhilfe.buchhaltung.konto;

import com.ugandakinderhilfe.buchhaltung.konto.dto.KontoRequest;
import com.ugandakinderhilfe.buchhaltung.konto.dto.KontoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/buchhaltung/konten")
@RequiredArgsConstructor
@Tag(name = "Konten", description = "Kontenplanverwaltung")
public class KontoController {

    private final KontoService kontoService;

    @GetMapping
    @Operation(summary = "Alle Konten abrufen")
    public ResponseEntity<List<KontoResponse>> findAll(
            @RequestParam(required = false) String suche,
            @RequestParam(required = false) Konto.KontoTyp typ) {
        if (suche != null && !suche.isBlank()) {
            return ResponseEntity.ok(kontoService.suche(suche));
        }
        if (typ != null) {
            return ResponseEntity.ok(kontoService.findByTyp(typ));
        }
        return ResponseEntity.ok(kontoService.findAll());
    }

    @GetMapping("/bebuchbar")
    @Operation(summary = "Alle bebuchbaren Konten abrufen")
    public ResponseEntity<List<KontoResponse>> findBebuchbar() {
        return ResponseEntity.ok(kontoService.findBebuchbar());
    }

    @GetMapping("/hauptkonten")
    @Operation(summary = "Alle Hauptkonten (ohne Oberkonto) abrufen")
    public ResponseEntity<List<KontoResponse>> findHauptkonten() {
        return ResponseEntity.ok(kontoService.findHauptkonten());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Konto nach ID abrufen")
    public ResponseEntity<KontoResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(kontoService.findById(id));
    }

    @GetMapping("/nummer/{kontoNummer}")
    @Operation(summary = "Konto nach Kontonummer abrufen")
    public ResponseEntity<KontoResponse> findByKontoNummer(@PathVariable String kontoNummer) {
        return ResponseEntity.ok(kontoService.findByKontoNummer(kontoNummer));
    }

    @PostMapping
    @Operation(summary = "Neues Konto anlegen")
    public ResponseEntity<KontoResponse> create(@Valid @RequestBody KontoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kontoService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Konto aktualisieren")
    public ResponseEntity<KontoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody KontoRequest request) {
        return ResponseEntity.ok(kontoService.update(id, request));
    }

    @PostMapping("/{id}/deaktivieren")
    @Operation(summary = "Konto deaktivieren")
    public ResponseEntity<Void> deaktivieren(@PathVariable Long id) {
        kontoService.deaktivieren(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/aktivieren")
    @Operation(summary = "Konto aktivieren")
    public ResponseEntity<Void> aktivieren(@PathVariable Long id) {
        kontoService.aktivieren(id);
        return ResponseEntity.ok().build();
    }
}
