package com.ugandakinderhilfe.patenschaft;

import com.ugandakinderhilfe.kind.Kind;
import com.ugandakinderhilfe.spender.Spender;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patenschaft")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patenschaft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spender_id", nullable = false)
    private Spender spender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kind_id", nullable = false)
    private Kind kind;

    @Column(name = "monatlich_betrag", nullable = false, precision = 10, scale = 2)
    private BigDecimal monatlichBetrag;

    @Column(name = "start_datum", nullable = false)
    private LocalDate startDatum;

    @Column(name = "end_datum")
    private LocalDate endDatum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.AKTIV;

    @Column(length = 500)
    private String bemerkungen;

    @Enumerated(EnumType.STRING)
    @Column(name = "zahlungsrhythmus")
    @Builder.Default
    private Zahlungsrhythmus zahlungsrhythmus = Zahlungsrhythmus.MONATLICH;

    @Column(name = "erstellt_am")
    private LocalDateTime erstelltAm;

    @Column(name = "aktualisiert_am")
    private LocalDateTime aktualisiertAm;

    @PrePersist
    protected void onCreate() {
        erstelltAm = LocalDateTime.now();
        aktualisiertAm = LocalDateTime.now();
        if (startDatum == null) {
            startDatum = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        aktualisiertAm = LocalDateTime.now();
    }

    public BigDecimal getJahresbetrag() {
        return switch (zahlungsrhythmus) {
            case MONATLICH -> monatlichBetrag.multiply(BigDecimal.valueOf(12));
            case QUARTALSWEISE -> monatlichBetrag.multiply(BigDecimal.valueOf(4));
            case HALBJAEHRLICH -> monatlichBetrag.multiply(BigDecimal.valueOf(2));
            case JAEHRLICH -> monatlichBetrag;
        };
    }

    public boolean isAktiv() {
        return status == Status.AKTIV &&
                (endDatum == null || endDatum.isAfter(LocalDate.now()));
    }

    public enum Status {
        AKTIV,
        PAUSIERT,
        BEENDET
    }

    public enum Zahlungsrhythmus {
        MONATLICH,
        QUARTALSWEISE,
        HALBJAEHRLICH,
        JAEHRLICH
    }
}
