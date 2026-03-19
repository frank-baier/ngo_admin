package com.ugandakinderhilfe.projekt;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjektRepository extends JpaRepository<Projekt, Long> {

    Page<Projekt> findByStatus(Projekt.Status status, Pageable pageable);

    List<Projekt> findByStatusOrderByStartDatumDesc(Projekt.Status status);

    @Query("SELECT p FROM Projekt p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(p.beschreibung) LIKE LOWER(CONCAT('%', :suchbegriff, '%'))")
    Page<Projekt> suche(@Param("suchbegriff") String suchbegriff, Pageable pageable);

    @Query("SELECT p FROM Projekt p LEFT JOIN FETCH p.spenden WHERE p.id = :id")
    Optional<Projekt> findByIdMitSpenden(@Param("id") Long id);

    @Query("SELECT COUNT(p) FROM Projekt p WHERE p.status = :status")
    long zaehleNachStatus(@Param("status") Projekt.Status status);

    List<Projekt> findByStatusIn(List<Projekt.Status> status);
}
