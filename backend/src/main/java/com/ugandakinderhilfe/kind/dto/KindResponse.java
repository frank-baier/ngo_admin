package com.ugandakinderhilfe.kind.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KindResponse {

    private Long id;
    private String vorname;
    private String nachname;
    private LocalDate geburtsdatum;
    private Integer alter;
    private String geschlecht;
    private String dorf;
    private String schule;
    private String klasse;
    private String fotoUrl;
    private String beschreibung;
    private String gesundheitszustand;
    private String status;
    private boolean hatPatenschaft;
    private String patenName;
    private LocalDateTime erstelltAm;
}
