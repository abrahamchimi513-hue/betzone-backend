package com.betzone.service;

import com.betzone.dto.CatalogueDto.*;
import com.betzone.dto.Mapper;
import com.betzone.entity.Competition;
import com.betzone.entity.Equipe;
import com.betzone.entity.Sport;
import com.betzone.exception.DoublonException;
import com.betzone.exception.ResourceNotFoundException;
import com.betzone.repository.CompetitionRepository;
import com.betzone.repository.EquipeRepository;
import com.betzone.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogueService {

    private final SportRepository sportRepository;
    private final CompetitionRepository competitionRepository;
    private final EquipeRepository equipeRepository;

    // ---------- Sports ----------

    @Transactional(readOnly = true)
    public List<SportResponse> sports() {
        return sportRepository.findAll(Sort.by("nom")).stream().map(Mapper::sport).toList();
    }

    public SportResponse creerSport(SportRequest r) {
        if (sportRepository.existsByNomIgnoreCase(r.nom().trim())) {
            throw new DoublonException("Le sport « " + r.nom().trim() + " » existe déjà.");
        }
        Sport s = new Sport();
        s.setNom(r.nom().trim());
        return Mapper.sport(sportRepository.save(s));
    }

    public SportResponse modifierSport(Long id, SportRequest r) {
        Sport s = sport(id);
        if (sportRepository.existsByNomIgnoreCaseAndIdNot(r.nom().trim(), id)) {
            throw new DoublonException("Le sport « " + r.nom().trim() + " » existe déjà.");
        }
        s.setNom(r.nom().trim());
        return Mapper.sport(s);
    }

    public void supprimerSport(Long id) {
        sportRepository.delete(sport(id));
        sportRepository.flush(); // une contrainte de clé étrangère remonte en 409 (gestion globale)
    }

    // ---------- Compétitions ----------

    @Transactional(readOnly = true)
    public List<CompetitionResponse> competitions(Long sportId) {
        var liste = sportId == null ? competitionRepository.findAllByOrderByNom() : competitionRepository.findBySportIdOrderByNom(sportId);
        return liste.stream().map(Mapper::competition).toList();
    }

    public CompetitionResponse creerCompetition(CompetitionRequest r) {
        Competition c = new Competition();
        remplir(c, r);
        return Mapper.competition(competitionRepository.save(c));
    }

    public CompetitionResponse modifierCompetition(Long id, CompetitionRequest r) {
        Competition c = competition(id);
        remplir(c, r);
        return Mapper.competition(c);
    }

    public void supprimerCompetition(Long id) {
        competitionRepository.delete(competition(id));
        competitionRepository.flush();
    }

    private void remplir(Competition c, CompetitionRequest r) {
        c.setNom(r.nom().trim());
        c.setPays(r.pays());
        c.setSport(sport(r.sportId()));
    }

    // ---------- Équipes ----------

    @Transactional(readOnly = true)
    public List<EquipeResponse> equipes(Long sportId) {
        var liste = sportId == null ? equipeRepository.findAllByOrderByNom() : equipeRepository.findBySportIdOrderByNom(sportId);
        return liste.stream().map(Mapper::equipe).toList();
    }

    public EquipeResponse creerEquipe(EquipeRequest r) {
        Equipe e = new Equipe();
        remplir(e, r);
        return Mapper.equipe(equipeRepository.save(e));
    }

    public EquipeResponse modifierEquipe(Long id, EquipeRequest r) {
        Equipe e = equipe(id);
        remplir(e, r);
        return Mapper.equipe(e);
    }

    public void supprimerEquipe(Long id) {
        equipeRepository.delete(equipe(id));
        equipeRepository.flush();
    }

    private void remplir(Equipe e, EquipeRequest r) {
        e.setNom(r.nom().trim());
        e.setVille(r.ville());
        e.setLogo(r.logo() == null || r.logo().isBlank() ? null : r.logo().trim());
        e.setSport(sport(r.sportId()));
    }

    // ---------- Accès internes ----------

    private Sport sport(Long id) {
        return sportRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sport", id));
    }

    private Competition competition(Long id) {
        return competitionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Compétition", id));
    }

    private Equipe equipe(Long id) {
        return equipeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Équipe", id));
    }
}
