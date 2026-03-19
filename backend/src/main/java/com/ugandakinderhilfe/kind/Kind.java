package com.ugandakinderhilfe.kind;

import com.ugandakinderhilfe.patenschaft.Patenschaft;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "kind")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kind {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String vorname;

    @Column(nullable = false)
    private String nachname;

    @Column(name = "geburtsdatum")
    private LocalDate geburtsdatum;

    @Enumerated(EnumType.STRING)
    private Geschlecht geschlecht;

    private String dorf;

    private String schule;

    private String klasse;

    @Column(length = 500)
    private String fotoUrl;

    @Column(length = 1000)
    private String beschreibung;

    @Column(length = 500)
    private String gesundheitszustand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.AKTIV;

    @OneToMany(mappedBy = "kind", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Patenschaft> patenschaften = new ArrayList<>();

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

    public String getVollstaendigerName() {
        return vorname + " " + nachname;
    }

    public Integer getAlter() {
        if (geburtsdatum == null) {
            return null;
        }
        return Period.between(geburtsdatum, LocalDate.now()).getYears();
    }

    public boolean hatAktivePatenschaft() {
        return patenschaften.stream()
                .anyMatch(p -> p.getStatus() == Patenschaft.Status.AKTIV);
    }

    public enum Geschlecht {
        MAENNLICH,
        WEIBLICH
    }

    public enum Status {
        AKTIV,
        ABGESCHLOSSEN,
        AUSGESCHIEDEN
    }
}
