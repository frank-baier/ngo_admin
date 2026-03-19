package com.ugandakinderhilfe.spende;

import com.ugandakinderhilfe.buchhaltung.buchung.Buchung;
import com.ugandakinderhilfe.projekt.Projekt;
import com.ugandakinderhilfe.spender.Spender;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "spende")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Spende {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spender_id", nullable = false)
    private Spender spender;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal betrag;

    @Column(length = 3)
    @Builder.Default
    private String waehrung = "EUR";

    @Column(nullable = false)
    private LocalDate datum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Zahlungsart zahlungsart;

    @Column(length = 500)
    private String verwendungszweck;

    private String referenznummer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projekt_id")
    private Projekt projekt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buchung_id")
    private Buchung buchung;

    @Column(name = "quittung_erstellt")
    private boolean quittungErstellt = false;

    @Column(name = "quittung_datum")
    private LocalDate quittungDatum;

    @Column(name = "erstellt_am")
    private LocalDateTime erstelltAm;

    @Column(name = "aktualisiert_am")
    private LocalDateTime aktualisiertAm;

    @PrePersist
    protected void onCreate() {
        erstelltAm = LocalDateTime.now();
        aktualisiertAm = LocalDateTime.now();
        if (datum == null) {
            datum = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        aktualisiertAm = LocalDateTime.now();
    }

    public enum Zahlungsart {
        UEBERWEISUNG,
        LASTSCHRIFT,
        BAR,
        PAYPAL,
        KREDITKARTE,
        SONSTIGE
    }
}
