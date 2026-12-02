package com.betzone.service;

import com.betzone.dto.Mapper;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.dto.MatchDto.ResultatRequest;
import com.betzone.entity.*;
import com.betzone.exception.MatchDejaTermineException;
import com.betzone.exception.ResourceNotFoundException;
import com.betzone.repository.MatchRepository;
import com.betzone.repository.PariRepository;
import com.betzone.repository.PortefeuilleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Règlement des paris (R11) et annulation d'un match (R12).
 * Chaque méthode est transactionnelle : si une étape échoue, rien n'est enregistré (tout ou rien).
 */
@Service
@RequiredArgsConstructor
public class ReglementService {

    /** Données plates pour l'email de résultat (aucune entité, utilisable hors transaction). */
    public record NotificationResultat(String email, String prenom, String match, String score,
                                       StatutPari statut, BigDecimal mise, BigDecimal montant, BigDecimal nouveauSolde) {
    }

    public record Reglement(MatchResponse match, List<NotificationResultat> notifications) {
    }

    private final MatchRepository matchRepository;
    private final PariRepository pariRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final PortefeuilleService portefeuilleService;

    @Transactional
    public Reglement saisirResultat(Long matchId, ResultatRequest r) {
        Match m = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("Match", matchId));
        if (m.getStatut() != StatutMatch.PROGRAMME) {
            throw new MatchDejaTermineException(); // R13 : résultat jamais saisi deux fois
        }
        m.setScoreDomicile(r.scoreDomicile());
        m.setScoreExterieur(r.scoreExterieur());
        m.setStatut(StatutMatch.TERMINE);

        Issue gagnante = r.scoreDomicile() > r.scoreExterieur() ? Issue.VICTOIRE_DOMICILE
                : r.scoreDomicile() < r.scoreExterieur() ? Issue.VICTOIRE_EXTERIEUR : Issue.NUL;

        String libelle = m.getEquipeDomicile().getNom() + " - " + m.getEquipeExterieur().getNom();
        String score = r.scoreDomicile() + " - " + r.scoreExterieur();
        List<NotificationResultat> notifications = new ArrayList<>();

        for (Pari pari : pariRepository.findByMatchIdAndStatut(matchId, StatutPari.EN_ATTENTE)) {
            Portefeuille p = portefeuilleVerrouille(pari);
            BigDecimal montant;
            if (pari.getCote().getIssue() == gagnante) {
                pari.setStatut(StatutPari.GAGNE);
                montant = pari.getGainPotentiel();
                portefeuilleService.crediter(p, montant, TypeTransaction.GAIN);
            } else {
                pari.setStatut(StatutPari.PERDU);
                montant = BigDecimal.ZERO;
            }
            notifications.add(new NotificationResultat(pari.getUtilisateur().getEmail(), pari.getUtilisateur().getPrenom(),
                    libelle, score, pari.getStatut(), pari.getMise(), montant, p.getSolde()));
        }
        return new Reglement(Mapper.match(m), notifications);
    }

    @Transactional
    public Reglement annuler(Long matchId) {
        Match m = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("Match", matchId));
        if (m.getStatut() != StatutMatch.PROGRAMME) {
            throw new MatchDejaTermineException(); // R13
        }
        m.setStatut(StatutMatch.ANNULE);

        String libelle = m.getEquipeDomicile().getNom() + " - " + m.getEquipeExterieur().getNom();
        List<NotificationResultat> notifications = new ArrayList<>();

        for (Pari pari : pariRepository.findByMatchIdAndStatut(matchId, StatutPari.EN_ATTENTE)) {
            Portefeuille p = portefeuilleVerrouille(pari);
            pari.setStatut(StatutPari.ANNULE);
            portefeuilleService.crediter(p, pari.getMise(), TypeTransaction.REMBOURSEMENT);
            notifications.add(new NotificationResultat(pari.getUtilisateur().getEmail(), pari.getUtilisateur().getPrenom(),
                    libelle, "Match annulé", StatutPari.ANNULE, pari.getMise(), pari.getMise(), p.getSolde()));
        }
        return new Reglement(Mapper.match(m), notifications);
    }

    private Portefeuille portefeuilleVerrouille(Pari pari) {
        Long userId = pari.getUtilisateur().getId();
        return portefeuilleRepository.findByUtilisateurIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Portefeuille", userId));
    }
}
