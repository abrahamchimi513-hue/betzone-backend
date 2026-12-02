package com.betzone.repository;

import com.betzone.entity.Equipe;
import com.betzone.entity.Match;
import com.betzone.entity.StatutMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {

    long countByStatutAndCoupEnvoiAfter(StatutMatch statut, LocalDateTime date);

    @Query("select m from Match m where m.statut = com.betzone.entity.StatutMatch.PROGRAMME "
            + "and m.coupEnvoi > :now and (m.equipeDomicile in :equipes or m.equipeExterieur in :equipes) "
            + "order by m.coupEnvoi")
    List<Match> prochainsMatchsDesEquipes(@Param("now") LocalDateTime now,
                                          @Param("equipes") Collection<Equipe> equipes);
}
