package com.betzone.repository;

import com.betzone.entity.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    List<Equipe> findBySportIdOrderByNom(Long sportId);

    List<Equipe> findAllByOrderByNom();
}
