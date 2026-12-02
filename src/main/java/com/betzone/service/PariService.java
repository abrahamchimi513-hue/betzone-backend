package com.betzone.service;

import com.betzone.dto.Mapper;
import com.betzone.dto.PageResponse;
import com.betzone.dto.PariDto.PariRequest;
import com.betzone.dto.PariDto.PariResponse;
import com.betzone.entity.*;
import com.betzone.exception.*;
import com.betzone.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PariService {

    public static final BigDecimal MISE_MIN = new BigDecimal("1");
    public static final BigDecimal MISE_MAX = new BigDecimal("500");

    private final PariRepository pariRepository;
    private final MatchRepository matchRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final PortefeuilleService portefeuilleService;

    /** Place un pari en appliquant R3 à R8 et R15/R16. Tout est enregistré ensemble ou rien. */
    @Transactional
    public PariResponse placer(Long utilisateurId, PariRequest req) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", utilisateurId));
        if (u.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Un administrateur ne peut pas placer de pari."); // R16
        }
        if (!u.isActif()) {
            throw new CompteBloqueException(); // R15
        }
        Match m = matchRepository.findById(req.matchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match", req.matchId()));

        // R3 : match programmé et coup d'envoi dans le futur
        if (m.getStatut() != StatutMatch.PROGRAMME || !m.getCoupEnvoi().isAfter(LocalDateTime.now())) {
            throw new MatchDejaCommenceException();
        }
        // R4 : mise entre 1 et 500 crédits
        if (req.mise().compareTo(MISE_MIN) < 0 || req.mise().compareTo(MISE_MAX) > 0) {
            throw new MiseInvalideException("La mise doit être comprise entre 1 et 500 crédits.");
        }
        // R8 : un seul pari par match
        if (pariRepository.existsByUtilisateurIdAndMatchId(utilisateurId, m.getId())) {
            throw new PariDejaPlaceException();
        }
        Cote cote = m.getCotes().stream().filter(c -> c.getIssue() == req.issue()).findFirst()
                .orElseThrow(() -> new RegleMetierException("Aucune cote disponible pour cette issue."));

        BigDecimal mise = req.mise().setScale(2, RoundingMode.HALF_UP);
        Portefeuille p = portefeuilleRepository.findByUtilisateurIdForUpdate(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Portefeuille", utilisateurId));

        // R4 (solde) et R5 : débit immédiat (SoldeInsuffisantException si le solde ne suffit pas)
        portefeuilleService.debiter(p, mise, TypeTransaction.MISE);

        Pari pari = new Pari();
        pari.setUtilisateur(u);
        pari.setMatch(m);
        pari.setCote(cote);
        pari.setMise(mise);
        pari.setCoteFigee(cote.getValeur());                                         // R6
        pari.setGainPotentiel(mise.multiply(cote.getValeur()).setScale(2, RoundingMode.HALF_UP)); // R7
        pari.setStatut(StatutPari.EN_ATTENTE);
        return Mapper.pari(pariRepository.save(pari));
    }

    @Transactional(readOnly = true)
    public List<PariResponse> mesParis(Long utilisateurId, StatutPari statut) {
        var liste = statut == null
                ? pariRepository.findByUtilisateurIdOrderByDatePariDesc(utilisateurId)
                : pariRepository.findByUtilisateurIdAndStatutOrderByDatePariDesc(utilisateurId, statut);
        return liste.stream().map(Mapper::pari).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PariResponse> tous(StatutPari statut, Long utilisateurId, int page, int taille) {
        Specification<Pari> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (statut != null) p.add(cb.equal(root.get("statut"), statut));
            if (utilisateurId != null) p.add(cb.equal(root.get("utilisateur").get("id"), utilisateurId));
            return cb.and(p.toArray(new Predicate[0]));
        };
        var res = pariRepository.findAll(spec, PageRequest.of(page, taille, Sort.by(Sort.Direction.DESC, "datePari")));
        return PageResponse.of(res.map(Mapper::pari));
    }
}
