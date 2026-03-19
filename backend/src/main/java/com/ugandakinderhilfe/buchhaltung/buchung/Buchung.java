package com.ugandakinderhilfe.buchhaltung.buchung;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buchung")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Buchung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "buchungs_datum", nullable = false)
    private LocalDate buchungsDatum;

    @Column(name = "beleg_nummer", unique = true)
    private String belegNummer;

    @Column(nullable = false, length = 500)
    private String beschreibung;

    @OneToMany(mappedBy = "buchung", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<Buchungszeile> buchungszeilen = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.ERFASST;

    @Column(name = "erstellt_von")
    private String erstelltVon;

    @Column(name = "erstellt_am")
    private LocalDateTime erstelltAm;

    @Column(name = "aktualisiert_am")
    private LocalDateTime aktualisiertAm;

    @PrePersist
    protected void onCreate() {
        erstelltAm = LocalDateTime.now();
        aktualisiertAm = LocalDateTime.now();
        if (buchungsDatum == null) {
            buchungsDatum = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        aktualisiertAm = LocalDateTime.now();
    }

    public void addBuchungszeile(Buchungszeile zeile) {
        buchungszeilen.add(zeile);
        zeile.setBuchung(this);
    }

    public void removeBuchungszeile(Buchungszeile zeile) {
        buchungszeilen.remove(zeile);
        zeile.setBuchung(null);
    }

    public BigDecimal getSummeSoll() {
        return buchungszeilen.stream()
                .map(Buchungszeile::getSollBetrag)
                .filter(b -> b != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getSummeHaben() {
        return buchungszeilen.stream()
                .map(Buchungszeile::getHabenBetrag)
                .filter(b -> b != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean istAusgeglichen() {
        return getSummeSoll().compareTo(getSummeHaben()) == 0;
    }

    public enum Status {
        ERFASST,
        GEBUCHT,
        STORNIERT
    }
}
