package com.ugandakinderhilfe.projekt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjektResponse {

    private Long id;
    private String name;
    private String beschreibung;
    private BigDecimal budget;
    private BigDecimal gesamtspenden;
    private BigDecimal restbudget;
    private double fortschrittProzent;
    private LocalDate startDatum;
    private LocalDate endDatum;
    private String status;
    private String ort;
    private String verantwortlicher;
    private int anzahlSpenden;
    private LocalDateTime erstelltAm;
}
