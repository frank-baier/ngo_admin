package com.ugandakinderhilfe.kind;

import com.ugandakinderhilfe.kind.dto.ExcelImportResult;
import com.ugandakinderhilfe.kind.dto.KindRequest;
import com.ugandakinderhilfe.kind.dto.KindResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/kinder")
@RequiredArgsConstructor
@Tag(name = "Kinder", description = "Kinderverwaltung")
public class KindController {

    private final KindService kindService;

    @GetMapping
    @Operation(summary = "Alle Kinder abrufen")
    public ResponseEntity<Page<KindResponse>> findAll(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String suche,
            @RequestParam(required = false) Kind.Status status) {

        if (suche != null && !suche.isBlank()) {
            return ResponseEntity.ok(kindService.suche(suche, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(kindService.findByStatus(status, pageable));
        }
        return ResponseEntity.ok(kindService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Kind nach ID abrufen")
    public ResponseEntity<KindResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(kindService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Neues Kind anlegen")
    public ResponseEntity<KindResponse> create(@Valid @RequestBody KindRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kindService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Kind aktualisieren")
    public ResponseEntity<KindResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody KindRequest request) {
        return ResponseEntity.ok(kindService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Kind als ausgeschieden markieren")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        kindService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Kinder aus Excel-Datei importieren")
    public ResponseEntity<ExcelImportResult> importFromExcel(
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(kindService.importFromExcel(file));
    }

    @GetMapping("/ohne-patenschaft")
    @Operation(summary = "Kinder ohne aktive Patenschaft")
    public ResponseEntity<List<KindResponse>> findOhnePatenschaft() {
        return ResponseEntity.ok(kindService.findOhnePatenschaft());
    }

    @GetMapping("/doerfer")
    @Operation(summary = "Alle Dörfer abrufen")
    public ResponseEntity<List<String>> getAlleDoerfer() {
        return ResponseEntity.ok(kindService.getAlleDoerfer());
    }

    @GetMapping("/schulen")
    @Operation(summary = "Alle Schulen abrufen")
    public ResponseEntity<List<String>> getAlleSchulen() {
        return ResponseEntity.ok(kindService.getAlleSchulen());
    }

    @GetMapping("/statistik")
    @Operation(summary = "Statistik über Kinder")
    public ResponseEntity<StatistikResponse> getStatistik() {
        return ResponseEntity.ok(StatistikResponse.builder()
                .anzahlAktiv(kindService.countByStatus(Kind.Status.AKTIV))
                .anzahlAbgeschlossen(kindService.countByStatus(Kind.Status.ABGESCHLOSSEN))
                .anzahlAusgeschieden(kindService.countByStatus(Kind.Status.AUSGESCHIEDEN))
                .build());
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class StatistikResponse {
        private long anzahlAktiv;
        private long anzahlAbgeschlossen;
        private long anzahlAusgeschieden;
    }
}
