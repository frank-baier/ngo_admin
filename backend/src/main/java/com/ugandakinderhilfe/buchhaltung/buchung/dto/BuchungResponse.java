package com.ugandakinderhilfe.buchhaltung.buchung.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuchungResponse {

    private Long id;
    private LocalDate buchungsDatum;
    private String belegNummer;
    private String beschreibung;
    private String status;
    private BigDecimal summeSoll;
    private BigDecimal summeHaben;
    private boolean ausgeglichen;
    private List<BuchungszeileResponse> buchungszeilen;
    private String erstelltVon;
    private LocalDateTime erstelltAm;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BuchungszeileResponse {
        private Long id;
        private Long kontoId;
        private String kontoNummer;
        private String kontoName;
        private BigDecimal sollBetrag;
        private BigDecimal habenBetrag;
        private String buchungstext;
    }
}
