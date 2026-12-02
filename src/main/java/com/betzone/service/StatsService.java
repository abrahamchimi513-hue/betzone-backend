package com.betzone.service;

import com.betzone.dto.WalletDto.StatsResponse;
import com.betzone.entity.StatutMatch;
import com.betzone.entity.StatutPari;
import com.betzone.repository.MatchRepository;
import com.betzone.repository.PariRepository;
import com.betzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final UtilisateurRepository utilisateurRepository;
    private final PariRepository pariRepository;
    private final MatchRepository matchRepository;

    /** Total des mises hors paris annulés ; gains versés = paris au statut GAGNE. */
    @Transactional(readOnly = true)
    public StatsResponse calculer() {
        return new StatsResponse(
                utilisateurRepository.count(),
                pariRepository.count(),
                Objects.requireNonNullElse(pariRepository.totalMisesHors(StatutPari.ANNULE), BigDecimal.ZERO),
                Objects.requireNonNullElse(pariRepository.totalGainsPourStatut(StatutPari.GAGNE), BigDecimal.ZERO),
                matchRepository.countByStatutAndCoupEnvoiAfter(StatutMatch.PROGRAMME, LocalDateTime.now()));
    }
}
