package com.ugandakinderhilfe.patenschaft.dto;

import com.ugandakinderhilfe.patenschaft.Patenschaft;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatenschaftRequest {

    @NotNull(message = "Spender-ID ist erforderlich")
    private Long spenderId;

    @NotNull(message = "Kind-ID ist erforderlich")
    private Long kindId;

    @NotNull(message = "Monatlicher Betrag ist erforderlich")
    @Positive(message = "Betrag muss positiv sein")
    private BigDecimal monatlichBetrag;

    private LocalDate startDatum;

    private LocalDate endDatum;

    private Patenschaft.Zahlungsrhythmus zahlungsrhythmus;

    private String bemerkungen;
}
