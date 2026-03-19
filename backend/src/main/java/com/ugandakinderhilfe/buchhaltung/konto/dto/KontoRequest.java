package com.ugandakinderhilfe.buchhaltung.konto.dto;

import com.ugandakinderhilfe.buchhaltung.konto.Konto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KontoRequest {

    @NotBlank(message = "Kontonummer ist erforderlich")
    private String kontoNummer;

    @NotBlank(message = "Name ist erforderlich")
    private String name;

    private String beschreibung;

    @NotNull(message = "Kontotyp ist erforderlich")
    private Konto.KontoTyp kontoTyp;

    private Long oberkontoId;

    @Builder.Default
    private boolean bebuchbar = true;
}
