package com.ugandakinderhilfe.spender;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpenderRepository extends JpaRepository<Spender, Long> {

    Optional<Spender> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Spender> findByAktivTrue(Pageable pageable);

    @Query("SELECT s FROM Spender s WHERE " +
            "LOWER(s.vorname) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(s.nachname) LIKE LOWER(CONCAT('%', :suchbegriff, '%')) OR " +
            "LOWER(s.email) LIKE LOWER(CONCAT('%', :suchbegriff, '%'))")
    Page<Spender> suche(@Param("suchbegriff") String suchbegriff, Pageable pageable);

    @Query("SELECT s FROM Spender s LEFT JOIN FETCH s.spenden WHERE s.id = :id")
    Optional<Spender> findByIdMitSpenden(@Param("id") Long id);

    @Query("SELECT s FROM Spender s LEFT JOIN FETCH s.patenschaften WHERE s.id = :id")
    Optional<Spender> findByIdMitPatenschaften(@Param("id") Long id);

    List<Spender> findByOrtIgnoreCase(String ort);
}
