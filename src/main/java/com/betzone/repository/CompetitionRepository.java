package com.betzone.repository;

import com.betzone.entity.Competition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {

    List<Competition> findBySportIdOrderByNom(Long sportId);

    List<Competition> findAllByOrderByNom();
}
