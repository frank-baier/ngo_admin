package com.ugandakinderhilfe.buchhaltung.konto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KontoRepository extends JpaRepository<Konto, Long> {

    Optional<Konto> findByKontoNummer(String kontoNummer);

    boolean existsByKontoNummer(String kontoNummer);

    List<Konto> findByKontoTypOrderByKontoNummerAsc(Konto.KontoTyp kontoTyp);

    List<Konto> findByAktivTrueOrderByKontoNummerAsc();

    List<Konto> findByBebuchbarTrueAndAktivTrueOrderByKontoNummerAsc();

    @Query("SELECT k FROM Konto k WHERE k.oberkonto IS NULL ORDER BY k.kontoNummer")
    List<Konto> findHauptkonten();

    @Query("SELECT k FROM Konto k WHERE k.oberkonto.id = :oberkontoId ORDER BY k.kontoNummer")
    List<Konto> findUnterkonten(@Param("oberkontoId") Long oberkontoId);

    @Query("SELECT k FROM Konto k WHERE k.kontoTyp IN :typen AND k.aktiv = true ORDER BY k.kontoNummer")
    List<Konto> findByKontoTypen(@Param("typen") List<Konto.KontoTyp> typen);

    @Query("SELECT k FROM Konto k WHERE " +
            "LOWER(k.kontoNummer) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(k.name) LIKE LOWER(CONCAT('%', :suchbegriff, '%'))")
    List<Konto> suche(@Param("suchbegriff") String suchbegriff);
}
