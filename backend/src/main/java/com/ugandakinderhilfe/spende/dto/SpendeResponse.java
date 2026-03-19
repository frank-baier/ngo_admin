package com.ugandakinderhilfe.spende.dto;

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
public class SpendeResponse {

    private Long id;
    private Long spenderId;
    private String spenderName;
    private BigDecimal betrag;
    private String waehrung;
    private LocalDate datum;
    private String zahlungsart;
    private String verwendungszweck;
    private String referenznummer;
    private Long projektId;
    private String projektName;
    private Long buchungId;
    private boolean quittungErstellt;
    private LocalDate quittungDatum;
    private LocalDateTime erstelltAm;
}
