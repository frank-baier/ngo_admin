package com.ugandakinderhilfe.kind.dto;

import com.ugandakinderhilfe.kind.Kind;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KindRequest {

    @NotBlank(message = "Vorname ist erforderlich")
    private String vorname;

    @NotBlank(message = "Nachname ist erforderlich")
    private String nachname;

    private LocalDate geburtsdatum;

    private Kind.Geschlecht geschlecht;

    private String dorf;

    private String schule;

    private String klasse;

    private String fotoUrl;

    private String beschreibung;

    private String gesundheitszustand;

    private Kind.Status status;
}
