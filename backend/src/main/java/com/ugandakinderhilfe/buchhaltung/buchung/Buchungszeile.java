package com.ugandakinderhilfe.buchhaltung.buchung;

import com.ugandakinderhilfe.buchhaltung.konto.Konto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "buchungszeile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Buchungszeile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buchung_id", nullable = false)
    private Buchung buchung;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "konto_id", nullable = false)
    private Konto konto;

    @Column(name = "soll_betrag", precision = 12, scale = 2)
    private BigDecimal sollBetrag;

    @Column(name = "haben_betrag", precision = 12, scale = 2)
    private BigDecimal habenBetrag;

    @Column(length = 200)
    private String buchungstext;

    public Buchungszeile(Konto konto, BigDecimal sollBetrag, BigDecimal habenBetrag) {
        this.konto = konto;
        this.sollBetrag = sollBetrag != null ? sollBetrag : BigDecimal.ZERO;
        this.habenBetrag = habenBetrag != null ? habenBetrag : BigDecimal.ZERO;
    }

    public boolean isSollBuchung() {
        return sollBetrag != null && sollBetrag.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isHabenBuchung() {
        return habenBetrag != null && habenBetrag.compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal getBetrag() {
        if (isSollBuchung()) {
            return sollBetrag;
        } else if (isHabenBuchung()) {
            return habenBetrag;
        }
        return BigDecimal.ZERO;
    }
}
