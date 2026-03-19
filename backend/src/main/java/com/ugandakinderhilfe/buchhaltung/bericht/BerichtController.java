package com.ugandakinderhilfe.buchhaltung.bericht;

import com.ugandakinderhilfe.buchhaltung.bericht.dto.BilanzResponse;
import com.ugandakinderhilfe.buchhaltung.bericht.dto.GuvResponse;
import com.ugandakinderhilfe.buchhaltung.bericht.dto.KontobewegungResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/berichte")
@RequiredArgsConstructor
@Tag(name = "Berichte", description = "Finanzberichte")
public class BerichtController {

    private final BerichtService berichtService;

    @GetMapping("/bilanz")
    @Operation(summary = "Bilanz zum Stichtag erstellen")
    public ResponseEntity<BilanzResponse> erstelleBilanz(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate stichtag) {
        return ResponseEntity.ok(berichtService.erstelleBilanz(stichtag));
    }

    @GetMapping("/guv")
    @Operation(summary = "Gewinn- und Verlustrechnung erstellen")
    public ResponseEntity<GuvResponse> erstelleGuv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate von,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bis) {
        return ResponseEntity.ok(berichtService.erstelleGuv(von, bis));
    }

    @GetMapping("/kontobewegung/{kontoId}")
    @Operation(summary = "Kontobewegungen abrufen")
    public ResponseEntity<KontobewegungResponse> erstelleKontobewegung(
            @PathVariable Long kontoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate von,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bis) {
        return ResponseEntity.ok(berichtService.erstelleKontobewegung(kontoId, von, bis));
    }
}
