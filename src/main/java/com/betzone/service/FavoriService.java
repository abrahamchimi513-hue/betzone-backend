package com.betzone.service;

import com.betzone.dto.CatalogueDto.EquipeResponse;
import com.betzone.dto.Mapper;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.entity.Equipe;
import com.betzone.entity.Utilisateur;
import com.betzone.exception.ResourceNotFoundException;
import com.betzone.repository.EquipeRepository;
import com.betzone.repository.MatchRepository;
import com.betzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriService {

    private final UtilisateurRepository utilisateurRepository;
    private final EquipeRepository equipeRepository;
    private final MatchRepository matchRepository;

    @Transactional(readOnly = true)
    public List<EquipeResponse> lister(Long utilisateurId) {
        return utilisateur(utilisateurId).getEquipesFavorites().stream()
                .sorted(Comparator.comparing(Equipe::getNom)).map(Mapper::equipe).toList();
    }

    public List<EquipeResponse> ajouter(Long utilisateurId, Long equipeId) {
        Utilisateur u = utilisateur(utilisateurId);
        Equipe e = equipeRepository.findById(equipeId).orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));
        u.getEquipesFavorites().add(e);
        return lister(utilisateurId);
    }

    public List<EquipeResponse> retirer(Long utilisateurId, Long equipeId) {
        Utilisateur u = utilisateur(utilisateurId);
        u.getEquipesFavorites().removeIf(e -> e.getId().equals(equipeId));
        return lister(utilisateurId);
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> prochainsMatchs(Long utilisateurId) {
        var equipes = utilisateur(utilisateurId).getEquipesFavorites();
        if (equipes.isEmpty()) {
            return List.of();
        }
        return matchRepository.prochainsMatchsDesEquipes(LocalDateTime.now(), equipes).stream().map(Mapper::match).toList();
    }

    private Utilisateur utilisateur(Long id) {
        return utilisateurRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
