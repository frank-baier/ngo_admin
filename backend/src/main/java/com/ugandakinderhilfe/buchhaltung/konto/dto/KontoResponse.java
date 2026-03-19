package com.ugandakinderhilfe.buchhaltung.konto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KontoResponse {

    private Long id;
    private String kontoNummer;
    private String name;
    private String beschreibung;
    private String kontoTyp;
    private Long oberkontoId;
    private String oberkontoName;
    private boolean aktiv;
    private boolean bebuchbar;
    private boolean isBestandskonto;
    private boolean isErfolgskonto;
}
