package com.betzone.repository;

import com.betzone.entity.Pari;
import com.betzone.entity.StatutPari;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PariRepository extends JpaRepository<Pari, Long>, JpaSpecificationExecutor<Pari> {

    boolean existsByUtilisateurIdAndMatchId(Long utilisateurId, Long matchId);

    long countByMatchId(Long matchId);

    List<Pari> findByUtilisateurIdOrderByDatePariDesc(Long utilisateurId);

    List<Pari> findByUtilisateurIdAndStatutOrderByDatePariDesc(Long utilisateurId, StatutPari statut);

    List<Pari> findByMatchIdAndStatut(Long matchId, StatutPari statut);

    /** Retourne null s'il n'y a aucun pari : le service remplace alors par zéro. */
    @Query("select sum(p.mise) from Pari p where p.statut <> :exclu")
    BigDecimal totalMisesHors(@Param("exclu") StatutPari exclu);

    @Query("select sum(p.gainPotentiel) from Pari p where p.statut = :statut")
    BigDecimal totalGainsPourStatut(@Param("statut") StatutPari statut);
}
