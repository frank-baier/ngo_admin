package com.ugandakinderhilfe.spende.dto;

import com.ugandakinderhilfe.spende.Spende;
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
public class SpendeRequest {

    @NotNull(message = "Spender-ID ist erforderlich")
    private Long spenderId;

    @NotNull(message = "Betrag ist erforderlich")
    @Positive(message = "Betrag muss positiv sein")
    private BigDecimal betrag;

    private String waehrung;

    private LocalDate datum;

    @NotNull(message = "Zahlungsart ist erforderlich")
    private Spende.Zahlungsart zahlungsart;

    private String verwendungszweck;

    private String referenznummer;

    private Long projektId;
}
