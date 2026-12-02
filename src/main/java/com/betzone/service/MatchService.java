package com.betzone.service;

import com.betzone.dto.Mapper;
import com.betzone.dto.MatchDto.CotesRequest;
import com.betzone.dto.MatchDto.MatchRequest;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.dto.PageResponse;
import com.betzone.entity.*;
import com.betzone.exception.*;
import com.betzone.repository.CompetitionRepository;
import com.betzone.repository.EquipeRepository;
import com.betzone.repository.MatchRepository;
import com.betzone.repository.PariRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final CompetitionRepository competitionRepository;
    private final EquipeRepository equipeRepository;
    private final PariRepository pariRepository;

    // ---------- Lecture ----------

    @Transactional(readOnly = true)
    public PageResponse<MatchResponse> rechercher(Long sportId, Long competitionId, LocalDate date,
                                                  StatutMatch statut, boolean aVenir, int page, int taille) {
        var spec = filtres(sportId, competitionId, date, statut, aVenir);
        var p = matchRepository.findAll(spec, PageRequest.of(page, taille, Sort.by("coupEnvoi")));
        return PageResponse.of(p.map(Mapper::match));
    }

    @Transactional(readOnly = true)
    public MatchResponse detail(Long id) {
        return Mapper.match(trouver(id));
    }

    private Specification<Match> filtres(Long sportId, Long competitionId, LocalDate date, StatutMatch statut, boolean aVenir) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            var comp = root.join("competition");
            if (statut != null) p.add(cb.equal(root.get("statut"), statut));
            if (aVenir) p.add(cb.greaterThan(root.get("coupEnvoi"), LocalDateTime.now()));
            if (sportId != null) p.add(cb.equal(comp.get("sport").get("id"), sportId));
            if (competitionId != null) p.add(cb.equal(comp.get("id"), competitionId));
            if (date != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("coupEnvoi"), date.atStartOfDay()));
                p.add(cb.lessThan(root.get("coupEnvoi"), date.plusDays(1).atStartOfDay()));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    // ---------- Administration ----------

    @Transactional
    public MatchResponse creer(MatchRequest r) {
        Match m = new Match();
        appliquer(m, r);
        for (Issue issue : Issue.values()) {
            Cote c = new Cote();
            c.setMatch(m);
            c.setIssue(issue);
            c.setValeur(valeur(r.coteDomicile(), r.coteNul(), r.coteExterieur(), issue));
            m.getCotes().add(c);
        }
        return Mapper.match(matchRepository.save(m));
    }

    @Transactional
    public MatchResponse modifier(Long id, MatchRequest r) {
        Match m = trouver(id);
        verifierModifiable(m);
        appliquer(m, r);
        majCotes(m, r.coteDomicile(), r.coteNul(), r.coteExterieur());
        return Mapper.match(m);
    }

    /** Les cotes se modifient tant que le match n'a pas commencé. Les paris déjà placés gardent leur cote figée (R6). */
    @Transactional
    public MatchResponse modifierCotes(Long id, CotesRequest r) {
        Match m = trouver(id);
        verifierModifiable(m);
        majCotes(m, r.coteDomicile(), r.coteNul(), r.coteExterieur());
        return Mapper.match(m);
    }

    /** R14 : un match qui a des paris ne se supprime pas, il s'annule. */
    @Transactional
    public void supprimer(Long id) {
        Match m = trouver(id);
        if (pariRepository.countByMatchId(id) > 0) {
            throw new MatchAvecParisException();
        }
        matchRepository.delete(m);
    }

    private void verifierModifiable(Match m) {
        if (m.getStatut() != StatutMatch.PROGRAMME) {
            throw new MatchDejaTermineException(); // R13
        }
        if (!m.getCoupEnvoi().isAfter(LocalDateTime.now())) {
            throw new MatchDejaCommenceException();
        }
    }

    /** R10 : deux équipes différentes, du même sport que la compétition. */
    private void appliquer(Match m, MatchRequest r) {
        Competition comp = competitionRepository.findById(r.competitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Compétition", r.competitionId()));
        Equipe dom = equipeRepository.findById(r.equipeDomicileId())
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", r.equipeDomicileId()));
        Equipe ext = equipeRepository.findById(r.equipeExterieurId())
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", r.equipeExterieurId()));
        if (dom.getId().equals(ext.getId())) {
            throw new RegleMetierException("Un match doit opposer deux équipes différentes.");
        }
        Long sportId = comp.getSport().getId();
        if (!dom.getSport().getId().equals(sportId) || !ext.getSport().getId().equals(sportId)) {
            throw new RegleMetierException("Les deux équipes doivent pratiquer le même sport que la compétition.");
        }
        m.setCompetition(comp);
        m.setEquipeDomicile(dom);
        m.setEquipeExterieur(ext);
        m.setCoupEnvoi(r.coupEnvoi());
    }

    private void majCotes(Match m, BigDecimal dom, BigDecimal nul, BigDecimal ext) {
        for (Cote c : m.getCotes()) {
            c.setValeur(valeur(dom, nul, ext, c.getIssue()));
        }
    }

    private BigDecimal valeur(BigDecimal dom, BigDecimal nul, BigDecimal ext, Issue issue) {
        BigDecimal v = switch (issue) {
            case VICTOIRE_DOMICILE -> dom;
            case NUL -> nul;
            case VICTOIRE_EXTERIEUR -> ext;
        };
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    Match trouver(Long id) {
        return matchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match", id));
    }
}
