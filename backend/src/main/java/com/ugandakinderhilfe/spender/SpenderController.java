package com.ugandakinderhilfe.spender;

import com.ugandakinderhilfe.spender.dto.SpenderRequest;
import com.ugandakinderhilfe.spender.dto.SpenderResponse;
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

@RestController
@RequestMapping("/spender")
@RequiredArgsConstructor
@Tag(name = "Spender", description = "Spenderverwaltung")
public class SpenderController {

    private final SpenderService spenderService;

    @GetMapping
    @Operation(summary = "Alle Spender abrufen")
    public ResponseEntity<Page<SpenderResponse>> findAll(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String suche) {
        if (suche != null && !suche.isBlank()) {
            return ResponseEntity.ok(spenderService.suche(suche, pageable));
        }
        return ResponseEntity.ok(spenderService.findAll(pageable));
    }

    @GetMapping("/aktiv")
    @Operation(summary = "Alle aktiven Spender abrufen")
    public ResponseEntity<Page<SpenderResponse>> findAllAktive(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(spenderService.findAllAktive(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Spender nach ID abrufen")
    public ResponseEntity<SpenderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(spenderService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Neuen Spender anlegen")
    public ResponseEntity<SpenderResponse> create(@Valid @RequestBody SpenderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(spenderService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Spender aktualisieren")
    public ResponseEntity<SpenderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SpenderRequest request) {
        return ResponseEntity.ok(spenderService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Spender deaktivieren")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        spenderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/aktivieren")
    @Operation(summary = "Spender aktivieren")
    public ResponseEntity<Void> aktivieren(@PathVariable Long id) {
        spenderService.aktivieren(id);
        return ResponseEntity.ok().build();
    }
}
