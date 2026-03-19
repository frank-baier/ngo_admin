package com.ugandakinderhilfe.buchhaltung.bericht.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuvResponse {

    private LocalDate von;
    private LocalDate bis;
    private List<GuvPosition> ertraege;
    private List<GuvPosition> aufwendungen;
    private BigDecimal summeErtraege;
    private BigDecimal summeAufwendungen;
    private BigDecimal jahresergebnis;
    private boolean gewinn;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GuvPosition {
        private String kontoNummer;
        private String kontoName;
        private BigDecimal betrag;
        private List<GuvPosition> unterPositionen;
    }
}
