package com.ugandakinderhilfe.kind;

import com.ugandakinderhilfe.kind.dto.ExcelImportResult;
import com.ugandakinderhilfe.kind.dto.KindRequest;
import com.ugandakinderhilfe.kind.dto.KindResponse;
import com.ugandakinderhilfe.patenschaft.Patenschaft;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KindService {

    private final KindRepository kindRepository;

    public Page<KindResponse> findAll(Pageable pageable) {
        return kindRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<KindResponse> findByStatus(Kind.Status status, Pageable pageable) {
        return kindRepository.findByStatus(status, pageable).map(this::mapToResponse);
    }

    public Page<KindResponse> suche(String suchbegriff, Pageable pageable) {
        return kindRepository.suche(suchbegriff, pageable).map(this::mapToResponse);
    }

    public KindResponse findById(Long id) {
        Kind kind = kindRepository.findByIdMitPatenschaften(id)
                .orElseThrow(() -> new EntityNotFoundException("Kind nicht gefunden: " + id));
        return mapToResponse(kind);
    }

    @Transactional
    public KindResponse create(KindRequest request) {
        Kind kind = Kind.builder()
                .vorname(request.getVorname())
                .nachname(request.getNachname())
                .geburtsdatum(request.getGeburtsdatum())
                .geschlecht(request.getGeschlecht())
                .dorf(request.getDorf())
                .schule(request.getSchule())
                .klasse(request.getKlasse())
                .fotoUrl(request.getFotoUrl())
                .beschreibung(request.getBeschreibung())
                .gesundheitszustand(request.getGesundheitszustand())
                .status(request.getStatus() != null ? request.getStatus() : Kind.Status.AKTIV)
                .build();

        return mapToResponse(kindRepository.save(kind));
    }

    @Transactional
    public KindResponse update(Long id, KindRequest request) {
        Kind kind = kindRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kind nicht gefunden: " + id));

        kind.setVorname(request.getVorname());
        kind.setNachname(request.getNachname());
        kind.setGeburtsdatum(request.getGeburtsdatum());
        kind.setGeschlecht(request.getGeschlecht());
        kind.setDorf(request.getDorf());
        kind.setSchule(request.getSchule());
        kind.setKlasse(request.getKlasse());
        kind.setFotoUrl(request.getFotoUrl());
        kind.setBeschreibung(request.getBeschreibung());
        kind.setGesundheitszustand(request.getGesundheitszustand());
        if (request.getStatus() != null) {
            kind.setStatus(request.getStatus());
        }

        return mapToResponse(kindRepository.save(kind));
    }

    @Transactional
    public void delete(Long id) {
        Kind kind = kindRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kind nicht gefunden: " + id));
        kind.setStatus(Kind.Status.AUSGESCHIEDEN);
        kindRepository.save(kind);
    }

    public List<KindResponse> findOhnePatenschaft() {
        return kindRepository.findeKinderOhnePatenschaft().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<String> getAlleDoerfer() {
        return kindRepository.findeAlleDoerfer();
    }

    public List<String> getAlleSchulen() {
        return kindRepository.findeAlleSchulen();
    }

    public long countByStatus(Kind.Status status) {
        return kindRepository.zaehleNachStatus(status);
    }

    /**
     * Imports children from an Excel file.
     * Expected columns (row 1 is header, skipped):
     * A=Vorname, B=Nachname, C=Geburtsdatum, D=Geschlecht (MAENNLICH/WEIBLICH or M/W),
     * E=Dorf, F=Schule, G=Klasse, H=Beschreibung
     */
    @Transactional
    public ExcelImportResult importFromExcel(MultipartFile file) throws IOException {
        List<String> fehlermeldungen = new ArrayList<>();
        int importiert = 0;

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) continue;

                String vorname = getCellString(row, 0);
                String nachname = getCellString(row, 1);

                if (vorname == null || vorname.isBlank()) {
                    fehlermeldungen.add("Zeile " + (i + 1) + ": Vorname fehlt");
                    continue;
                }
                if (nachname == null || nachname.isBlank()) {
                    fehlermeldungen.add("Zeile " + (i + 1) + ": Nachname fehlt");
                    continue;
                }

                LocalDate geburtsdatum = null;
                Cell datumCell = row.getCell(2);
                if (datumCell != null && datumCell.getCellType() != CellType.BLANK) {
                    try {
                        if (datumCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(datumCell)) {
                            geburtsdatum = datumCell.getLocalDateTimeCellValue().toLocalDate();
                        } else {
                            geburtsdatum = parseDate(getCellString(row, 2));
                        }
                    } catch (Exception e) {
                        fehlermeldungen.add("Zeile " + (i + 1) + ": Ungültiges Geburtsdatum '" + getCellString(row, 2) + "'");
                    }
                }

                Kind.Geschlecht geschlecht = parseGeschlecht(getCellString(row, 3));

                Kind kind = Kind.builder()
                        .vorname(vorname.trim())
                        .nachname(nachname.trim())
                        .geburtsdatum(geburtsdatum)
                        .geschlecht(geschlecht)
                        .dorf(getCellString(row, 4))
                        .schule(getCellString(row, 5))
                        .klasse(getCellString(row, 6))
                        .beschreibung(getCellString(row, 7))
                        .status(Kind.Status.AKTIV)
                        .build();

                kindRepository.save(kind);
                importiert++;
            }
        }

        return ExcelImportResult.builder()
                .importiert(importiert)
                .fehler(fehlermeldungen.size())
                .fehlermeldungen(fehlermeldungen)
                .build();
    }

    private String getCellString(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> NumberToTextConverter.toText(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private boolean isEmptyRow(Row row) {
        for (int c = 0; c < 8; c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("dd.MM.yyyy"),
                DateTimeFormatter.ofPattern("d.M.yyyy"),
                DateTimeFormatter.ISO_LOCAL_DATE
        );
        for (DateTimeFormatter fmt : formatters) {
            try {
                return LocalDate.parse(value.trim(), fmt);
            } catch (DateTimeParseException ignored) {}
        }
        throw new IllegalArgumentException("Unbekanntes Datumsformat: " + value);
    }

    private Kind.Geschlecht parseGeschlecht(String value) {
        if (value == null || value.isBlank()) return null;
        return switch (value.trim().toUpperCase()) {
            case "M", "MAENNLICH", "MÄNNLICH" -> Kind.Geschlecht.MAENNLICH;
            case "W", "WEIBLICH" -> Kind.Geschlecht.WEIBLICH;
            default -> null;
        };
    }

    private KindResponse mapToResponse(Kind kind) {
        String patenName = null;
        boolean hatPatenschaft = false;

        if (kind.getPatenschaften() != null) {
            var aktivePatenschaft = kind.getPatenschaften().stream()
                    .filter(p -> p.getStatus() == Patenschaft.Status.AKTIV)
                    .findFirst();

            if (aktivePatenschaft.isPresent()) {
                hatPatenschaft = true;
                patenName = aktivePatenschaft.get().getSpender().getVollstaendigerName();
            }
        }

        return KindResponse.builder()
                .id(kind.getId())
                .vorname(kind.getVorname())
                .nachname(kind.getNachname())
                .geburtsdatum(kind.getGeburtsdatum())
                .alter(kind.getAlter())
                .geschlecht(kind.getGeschlecht() != null ? kind.getGeschlecht().name() : null)
                .dorf(kind.getDorf())
                .schule(kind.getSchule())
                .klasse(kind.getKlasse())
                .fotoUrl(kind.getFotoUrl())
                .beschreibung(kind.getBeschreibung())
                .gesundheitszustand(kind.getGesundheitszustand())
                .status(kind.getStatus().name())
                .hatPatenschaft(hatPatenschaft)
                .patenName(patenName)
                .erstelltAm(kind.getErstelltAm())
                .build();
    }
}
