package com.ugandakinderhilfe.patenschaft.dto;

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
public class PatenschaftResponse {

    private Long id;
    private Long spenderId;
    private String spenderName;
    private Long kindId;
    private String kindName;
    private BigDecimal monatlichBetrag;
    private BigDecimal jahresbetrag;
    private LocalDate startDatum;
    private LocalDate endDatum;
    private String status;
    private String zahlungsrhythmus;
    private String bemerkungen;
    private LocalDateTime erstelltAm;
}
