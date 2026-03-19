package com.ugandakinderhilfe.spende;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SpendeRepository extends JpaRepository<Spende, Long> {

    Page<Spende> findBySpenderId(Long spenderId, Pageable pageable);

    List<Spende> findBySpenderIdOrderByDatumDesc(Long spenderId);

    Page<Spende> findByDatumBetween(LocalDate von, LocalDate bis, Pageable pageable);

    List<Spende> findByDatumBetweenOrderByDatumDesc(LocalDate von, LocalDate bis);

    @Query("SELECT SUM(s.betrag) FROM Spende s WHERE s.datum BETWEEN :von AND :bis")
    BigDecimal summeImZeitraum(@Param("von") LocalDate von, @Param("bis") LocalDate bis);

    @Query("SELECT SUM(s.betrag) FROM Spende s WHERE YEAR(s.datum) = :jahr")
    BigDecimal summeImJahr(@Param("jahr") int jahr);

    @Query("SELECT COUNT(s) FROM Spende s WHERE YEAR(s.datum) = :jahr")
    long anzahlImJahr(@Param("jahr") int jahr);

    @Query("SELECT s FROM Spende s WHERE s.quittungErstellt = false AND s.datum BETWEEN :von AND :bis")
    List<Spende> findeOhneQuittung(@Param("von") LocalDate von, @Param("bis") LocalDate bis);

    Page<Spende> findByProjektId(Long projektId, Pageable pageable);

    @Query("SELECT SUM(s.betrag) FROM Spende s WHERE s.projekt.id = :projektId")
    BigDecimal summeFuerProjekt(@Param("projektId") Long projektId);

    @Query("SELECT DISTINCT YEAR(s.datum) FROM Spende s ORDER BY YEAR(s.datum) DESC")
    List<Integer> findeAlleJahre();
}
