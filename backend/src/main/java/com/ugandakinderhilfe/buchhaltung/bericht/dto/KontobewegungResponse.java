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
public class KontobewegungResponse {

    private Long kontoId;
    private String kontoNummer;
    private String kontoName;
    private LocalDate von;
    private LocalDate bis;
    private BigDecimal anfangssaldo;
    private BigDecimal endsaldo;
    private BigDecimal summeSoll;
    private BigDecimal summeHaben;
    private List<Bewegung> bewegungen;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Bewegung {
        private Long buchungId;
        private LocalDate datum;
        private String belegNummer;
        private String beschreibung;
        private BigDecimal sollBetrag;
        private BigDecimal habenBetrag;
        private BigDecimal saldo;
    }
}
