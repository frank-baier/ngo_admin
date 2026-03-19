package com.ugandakinderhilfe.buchhaltung.buchung.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class BuchungRequest {

    private LocalDate buchungsDatum;

    private String belegNummer;

    @NotBlank(message = "Beschreibung ist erforderlich")
    private String beschreibung;

    @NotEmpty(message = "Mindestens eine Buchungszeile ist erforderlich")
    @Valid
    private List<BuchungszeileRequest> buchungszeilen;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BuchungszeileRequest {
        private Long kontoId;
        private String kontoNummer;
        private BigDecimal sollBetrag;
        private BigDecimal habenBetrag;
        private String buchungstext;
    }
}
