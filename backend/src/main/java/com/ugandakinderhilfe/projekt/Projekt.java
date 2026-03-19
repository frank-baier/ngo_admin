package com.ugandakinderhilfe.projekt;

import com.ugandakinderhilfe.spende.Spende;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projekt")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projekt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String beschreibung;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(name = "start_datum")
    private LocalDate startDatum;

    @Column(name = "end_datum")
    private LocalDate endDatum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.GEPLANT;

    private String ort;

    @Column(length = 500)
    private String verantwortlicher;

    @OneToMany(mappedBy = "projekt", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Spende> spenden = new ArrayList<>();

    @Column(name = "erstellt_am")
    private LocalDateTime erstelltAm;

    @Column(name = "aktualisiert_am")
    private LocalDateTime aktualisiertAm;

    @PrePersist
    protected void onCreate() {
        erstelltAm = LocalDateTime.now();
        aktualisiertAm = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        aktualisiertAm = LocalDateTime.now();
    }

    public BigDecimal getGesamtspenden() {
        return spenden.stream()
                .map(Spende::getBetrag)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRestbudget() {
        if (budget == null) {
            return null;
        }
        return budget.subtract(getGesamtspenden());
    }

    public double getFortschrittProzent() {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return getGesamtspenden()
                .divide(budget, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }

    public enum Status {
        GEPLANT,
        LAUFEND,
        ABGESCHLOSSEN,
        ABGEBROCHEN
    }
}
