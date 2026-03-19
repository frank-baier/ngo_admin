package com.ugandakinderhilfe.kind;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KindRepository extends JpaRepository<Kind, Long> {

    Page<Kind> findByStatus(Kind.Status status, Pageable pageable);

    List<Kind> findByStatusOrderByNachnameAsc(Kind.Status status);

    @Query("SELECT k FROM Kind k WHERE " +
            "LOWER(k.vorname) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(k.nachname) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(k.dorf) LIKE LOWER(CONCAT('%', :suchbegriff, '%'))")
    Page<Kind> suche(@Param("suchbegriff") String suchbegriff, Pageable pageable);

    @Query("SELECT k FROM Kind k LEFT JOIN FETCH k.patenschaften WHERE k.id = :id")
    Optional<Kind> findByIdMitPatenschaften(@Param("id") Long id);

    List<Kind> findByDorfIgnoreCase(String dorf);

    List<Kind> findBySchuleIgnoreCase(String schule);

    @Query("SELECT k FROM Kind k WHERE k.status = 'AKTIV' AND " +
            "NOT EXISTS (SELECT p FROM Patenschaft p WHERE p.kind = k AND p.status = 'AKTIV')")
    List<Kind> findeKinderOhnePatenschaft();

    @Query("SELECT COUNT(k) FROM Kind k WHERE k.status = :status")
    long zaehleNachStatus(@Param("status") Kind.Status status);

    @Query("SELECT DISTINCT k.dorf FROM Kind k WHERE k.dorf IS NOT NULL ORDER BY k.dorf")
    List<String> findeAlleDoerfer();

    @Query("SELECT DISTINCT k.schule FROM Kind k WHERE k.schule IS NOT NULL ORDER BY k.schule")
    List<String> findeAlleSchulen();
}
