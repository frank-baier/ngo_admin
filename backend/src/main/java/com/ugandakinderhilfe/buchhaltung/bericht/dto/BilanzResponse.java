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
public class BilanzResponse {

    private LocalDate stichtag;
    private List<BilanzPosition> aktiva;
    private List<BilanzPosition> passiva;
    private BigDecimal summeAktiva;
    private BigDecimal summePassiva;
    private BigDecimal differenz;
    private boolean ausgeglichen;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BilanzPosition {
        private String kontoNummer;
        private String kontoName;
        private BigDecimal saldo;
        private List<BilanzPosition> unterPositionen;
    }
}
