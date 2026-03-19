package com.ugandakinderhilfe.projekt.dto;

import com.ugandakinderhilfe.projekt.Projekt;
import jakarta.validation.constraints.NotBlank;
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
public class ProjektRequest {

    @NotBlank(message = "Name ist erforderlich")
    private String name;

    private String beschreibung;

    private BigDecimal budget;

    private LocalDate startDatum;

    private LocalDate endDatum;

    private Projekt.Status status;

    private String ort;

    private String verantwortlicher;
}
