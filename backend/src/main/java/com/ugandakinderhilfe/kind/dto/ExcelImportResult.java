package com.ugandakinderhilfe.kind.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ExcelImportResult {
    private int importiert;
    private int fehler;
    private List<String> fehlermeldungen;
}
