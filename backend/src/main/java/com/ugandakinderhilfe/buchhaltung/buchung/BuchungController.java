package com.ugandakinderhilfe.buchhaltung.buchung;

import com.ugandakinderhilfe.buchhaltung.buchung.dto.BuchungRequest;
import com.ugandakinderhilfe.buchhaltung.buchung.dto.BuchungResponse;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/buchhaltung/buchungen")
@RequiredArgsConstructor
@Tag(name = "Buchungen", description = "Buchungsverwaltung")
public class BuchungController {

    private final BuchungService buchungService;

    @GetMapping
    @Operation(summary = "Alle Buchungen abrufen")
    public ResponseEntity<Page<BuchungResponse>> findAll(
            @PageableDefault(size = 20, sort = "buchungsDatum") Pageable pageable,
            @RequestParam(required = false) String suche,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate von,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bis) {

        if (suche != null && !suche.isBlank()) {
            return ResponseEntity.ok(buchungService.suche(suche, pageable));
        }
        if (von != null && bis != null) {
            return ResponseEntity.ok(buchungService.findByZeitraum(von, bis, pageable));
        }
        return ResponseEntity.ok(buchungService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buchung nach ID abrufen")
    public ResponseEntity<BuchungResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(buchungService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Neue Buchung erfassen")
    public ResponseEntity<BuchungResponse> create(@Valid @RequestBody BuchungRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buchungService.create(request));
    }

    @PostMapping("/{id}/buchen")
    @Operation(summary = "Buchung festschreiben")
    public ResponseEntity<BuchungResponse> buchen(@PathVariable Long id) {
        return ResponseEntity.ok(buchungService.buchen(id));
    }

    @PostMapping("/{id}/stornieren")
    @Operation(summary = "Buchung stornieren")
    public ResponseEntity<BuchungResponse> stornieren(@PathVariable Long id) {
        return ResponseEntity.ok(buchungService.stornieren(id));
    }

    @GetMapping("/jahre")
    @Operation(summary = "Alle Jahre mit Buchungen")
    public ResponseEntity<List<Integer>> getAlleJahre() {
        return ResponseEntity.ok(buchungService.getAlleJahre());
    }
}
