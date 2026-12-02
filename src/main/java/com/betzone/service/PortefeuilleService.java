package com.betzone.service;

import com.betzone.dto.Mapper;
import com.betzone.dto.WalletDto.PortefeuilleResponse;
import com.betzone.entity.Portefeuille;
import com.betzone.entity.Transaction;
import com.betzone.entity.TypeTransaction;
import com.betzone.exception.ResourceNotFoundException;
import com.betzone.exception.SoldeInsuffisantException;
import com.betzone.repository.PortefeuilleRepository;
import com.betzone.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PortefeuilleService {

    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactionRepository transactionRepository;

    /** Ajoute de l'argent virtuel et enregistre la transaction correspondante. */
    public void crediter(Portefeuille p, BigDecimal montant, TypeTransaction type) {
        montant = montant.setScale(2, RoundingMode.HALF_UP);
        p.setSolde(p.getSolde().add(montant));
        enregistrer(p, montant, type);
    }

    /** Retire de l'argent virtuel (R5). Le solde ne peut jamais devenir négatif. */
    public void debiter(Portefeuille p, BigDecimal montant, TypeTransaction type) {
        montant = montant.setScale(2, RoundingMode.HALF_UP);
        if (p.getSolde().compareTo(montant) < 0) {
            throw new SoldeInsuffisantException(p.getSolde(), montant);
        }
        p.setSolde(p.getSolde().subtract(montant));
        enregistrer(p, montant, type);
    }

    private void enregistrer(Portefeuille p, BigDecimal montant, TypeTransaction type) {
        Transaction t = new Transaction();
        t.setPortefeuille(p);
        t.setType(type);
        t.setMontant(montant);
        transactionRepository.save(t);
        portefeuilleRepository.save(p);
    }

    @Transactional
    public PortefeuilleResponse deposer(Long utilisateurId, BigDecimal montant) {
        Portefeuille p = portefeuilleRepository.findByUtilisateurIdForUpdate(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Portefeuille", utilisateurId));
        crediter(p, montant, TypeTransaction.DEPOT);
        portefeuilleRepository.flush();
        return construire(p);
    }

    @Transactional(readOnly = true)
    public PortefeuilleResponse consulter(Long utilisateurId) {
        Portefeuille p = portefeuilleRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Portefeuille", utilisateurId));
        return construire(p);
    }

    private PortefeuilleResponse construire(Portefeuille p) {
        var transactions = transactionRepository
                .findByPortefeuilleIdOrderByDateDescIdDesc(p.getId(), PageRequest.of(0, 100))
                .stream().map(Mapper::transaction).toList();
        return new PortefeuilleResponse(p.getSolde(), transactions);
    }
}
