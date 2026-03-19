package com.ugandakinderhilfe.spender;

import com.ugandakinderhilfe.patenschaft.Patenschaft;
import com.ugandakinderhilfe.spende.Spende;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "spender")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Spender {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Anrede anrede;

    @Column(nullable = false)
    private String vorname;

    @Column(nullable = false)
    private String nachname;

    @Column(unique = true)
    private String email;

    private String telefon;

    private String strasse;

    private String hausnummer;

    private String plz;

    private String ort;

    @Column(length = 2)
    private String land;

    private String bemerkungen;

    @Column(nullable = false)
    private boolean aktiv = true;

    @OneToMany(mappedBy = "spender", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Spende> spenden = new ArrayList<>();

    @OneToMany(mappedBy = "spender", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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

    public String getVollstaendigeAdresse() {
        StringBuilder sb = new StringBuilder();
        if (strasse != null) {
            sb.append(strasse);
            if (hausnummer != null) {
                sb.append(" ").append(hausnummer);
            }
        }
        if (plz != null || ort != null) {
            if (sb.length() > 0) sb.append(", ");
            if (plz != null) sb.append(plz).append(" ");
            if (ort != null) sb.append(ort);
        }
        if (land != null) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(land);
        }
        return sb.toString();
    }

    public BigDecimal getGesamtspendensumme() {
        return spenden.stream()
                .map(Spende::getBetrag)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public enum Anrede {
        HERR,
        FRAU,
        FIRMA,
        FAMILIE
    }
}
