package com.betzone.repository;

import com.betzone.entity.Portefeuille;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PortefeuilleRepository extends JpaRepository<Portefeuille, Long> {

    Optional<Portefeuille> findByUtilisateurId(Long utilisateurId);

    /** Verrou pessimiste : évite deux débits simultanés sur le même solde. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Portefeuille p where p.utilisateur.id = :uid")
    Optional<Portefeuille> findByUtilisateurIdForUpdate(@Param("uid") Long utilisateurId);
}
