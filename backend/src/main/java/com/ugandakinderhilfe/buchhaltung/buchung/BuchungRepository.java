package com.ugandakinderhilfe.buchhaltung.buchung;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BuchungRepository extends JpaRepository<Buchung, Long> {

    Page<Buchung> findByBuchungsDatumBetween(LocalDate von, LocalDate bis, Pageable pageable);

    List<Buchung> findByBuchungsDatumBetweenOrderByBuchungsDatumDesc(LocalDate von, LocalDate bis);

    Optional<Buchung> findByBelegNummer(String belegNummer);

    boolean existsByBelegNummer(String belegNummer);

    Page<Buchung> findByStatus(Buchung.Status status, Pageable pageable);

    @Query("SELECT b FROM Buchung b " +
            "LEFT JOIN FETCH b.buchungszeilen bz " +
            "LEFT JOIN FETCH bz.konto " +
            "WHERE b.id = :id")
    Optional<Buchung> findByIdMitZeilen(@Param("id") Long id);

    @Query("SELECT b FROM Buchung b WHERE " +
            "LOWER(b.beschreibung) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(b.belegNummer) LIKE LOWER(CONCAT('%', :suchbegriff, '%'))")
    Page<Buchung> suche(@Param("suchbegriff") String suchbegriff, Pageable pageable);

    @Query("SELECT MAX(CAST(SUBSTRING(b.belegNummer, 1, LENGTH(b.belegNummer)) AS integer)) " +
            "FROM Buchung b WHERE b.belegNummer LIKE :prefix%")
    Integer findMaxBelegNummer(@Param("prefix") String prefix);

    @Query("SELECT DISTINCT YEAR(b.buchungsDatum) FROM Buchung b ORDER BY YEAR(b.buchungsDatum) DESC")
    List<Integer> findeAlleJahre();
}
