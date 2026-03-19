package com.ugandakinderhilfe.buchhaltung.buchung;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BuchungszeileRepository extends JpaRepository<Buchungszeile, Long> {

    List<Buchungszeile> findByKontoId(Long kontoId);

    @Query("SELECT bz FROM Buchungszeile bz " +
            "JOIN bz.buchung b " +
            "WHERE bz.konto.id = :kontoId " +
            "AND b.buchungsDatum BETWEEN :von AND :bis " +
            "AND b.status = 'GEBUCHT' " +
            "ORDER BY b.buchungsDatum")
    List<Buchungszeile> findByKontoIdImZeitraum(
            @Param("kontoId") Long kontoId,
            @Param("von") LocalDate von,
            @Param("bis") LocalDate bis);

    @Query("SELECT COALESCE(SUM(bz.sollBetrag), 0) FROM Buchungszeile bz " +
            "JOIN bz.buchung b " +
            "WHERE bz.konto.id = :kontoId " +
            "AND b.buchungsDatum BETWEEN :von AND :bis " +
            "AND b.status = 'GEBUCHT'")
    BigDecimal summeSollImZeitraum(
            @Param("kontoId") Long kontoId,
            @Param("von") LocalDate von,
            @Param("bis") LocalDate bis);

    @Query("SELECT COALESCE(SUM(bz.habenBetrag), 0) FROM Buchungszeile bz " +
            "JOIN bz.buchung b " +
            "WHERE bz.konto.id = :kontoId " +
            "AND b.buchungsDatum BETWEEN :von AND :bis " +
            "AND b.status = 'GEBUCHT'")
    BigDecimal summeHabenImZeitraum(
            @Param("kontoId") Long kontoId,
            @Param("von") LocalDate von,
            @Param("bis") LocalDate bis);

    @Query("SELECT COALESCE(SUM(bz.sollBetrag), 0) - COALESCE(SUM(bz.habenBetrag), 0) " +
            "FROM Buchungszeile bz " +
            "JOIN bz.buchung b " +
            "WHERE bz.konto.id = :kontoId " +
            "AND b.buchungsDatum <= :bis " +
            "AND b.status = 'GEBUCHT'")
    BigDecimal saldoBis(
            @Param("kontoId") Long kontoId,
            @Param("bis") LocalDate bis);
}
