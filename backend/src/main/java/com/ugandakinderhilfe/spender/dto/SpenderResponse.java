package com.ugandakinderhilfe.spender.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpenderResponse {

    private Long id;
    private String anrede;
    private String vorname;
    private String nachname;
    private String email;
    private String telefon;
    private String strasse;
    private String hausnummer;
    private String plz;
    private String ort;
    private String land;
    private String bemerkungen;
    private boolean aktiv;
    private BigDecimal gesamtspendensumme;
    private int anzahlSpenden;
    private int anzahlPatenschaften;
    private LocalDateTime erstelltAm;
}
