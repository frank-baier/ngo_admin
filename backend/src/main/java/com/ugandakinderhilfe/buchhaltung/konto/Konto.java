package com.ugandakinderhilfe.buchhaltung.konto;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "konto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Konto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "konto_nummer", nullable = false, unique = true)
    private String kontoNummer;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String beschreibung;

    @Enumerated(EnumType.STRING)
    @Column(name = "konto_typ", nullable = false)
    private KontoTyp kontoTyp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oberkonto_id")
    private Konto oberkonto;

    @OneToMany(mappedBy = "oberkonto", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Konto> unterkonten = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private boolean aktiv = true;

    @Column(nullable = false)
    @Builder.Default
    private boolean bebuchbar = true;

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

    public boolean isBestandskonto() {
        return kontoTyp == KontoTyp.AKTIV || kontoTyp == KontoTyp.PASSIV;
    }

    public boolean isErfolgskonto() {
        return kontoTyp == KontoTyp.ERTRAG || kontoTyp == KontoTyp.AUFWAND;
    }

    public boolean isSollKonto() {
        return kontoTyp == KontoTyp.AKTIV || kontoTyp == KontoTyp.AUFWAND;
    }

    public boolean isHabenKonto() {
        return kontoTyp == KontoTyp.PASSIV || kontoTyp == KontoTyp.ERTRAG;
    }

    public enum KontoTyp {
        AKTIV,      // Vermögen (Soll-Konto)
        PASSIV,     // Schulden & Eigenkapital (Haben-Konto)
        ERTRAG,     // Einnahmen (Haben-Konto)
        AUFWAND     // Ausgaben (Soll-Konto)
    }
}
