package com.ugandakinderhilfe.patenschaft;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatenschaftRepository extends JpaRepository<Patenschaft, Long> {

    Page<Patenschaft> findByStatus(Patenschaft.Status status, Pageable pageable);

    List<Patenschaft> findBySpenderId(Long spenderId);

    List<Patenschaft> findByKindId(Long kindId);

    Page<Patenschaft> findBySpenderIdAndStatus(Long spenderId, Patenschaft.Status status, Pageable pageable);

    @Query("SELECT p FROM Patenschaft p " +
            "LEFT JOIN FETCH p.spender " +
            "LEFT JOIN FETCH p.kind " +
            "WHERE p.id = :id")
    Optional<Patenschaft> findByIdMitDetails(@Param("id") Long id);

    @Query("SELECT p FROM Patenschaft p " +
            "LEFT JOIN FETCH p.spender " +
            "LEFT JOIN FETCH p.kind " +
            "WHERE p.status = :status")
    List<Patenschaft> findByStatusMitDetails(@Param("status") Patenschaft.Status status);

    @Query("SELECT COUNT(p) FROM Patenschaft p WHERE p.status = :status")
    long zaehleNachStatus(@Param("status") Patenschaft.Status status);

    @Query("SELECT SUM(p.monatlichBetrag) FROM Patenschaft p WHERE p.status = 'AKTIV'")
    BigDecimal summeMonatlichePatenschaften();

    @Query("SELECT p FROM Patenschaft p WHERE p.status = 'AKTIV' AND p.kind.id = :kindId")
    Optional<Patenschaft> findeAktivePatenschaftFuerKind(@Param("kindId") Long kindId);

    boolean existsBySpenderIdAndKindIdAndStatus(Long spenderId, Long kindId, Patenschaft.Status status);
}
