package com.betzone.service;

import com.betzone.dto.AuthDto.ProfilRequest;
import com.betzone.dto.AuthDto.UtilisateurResponse;
import com.betzone.dto.Mapper;
import com.betzone.dto.PageResponse;
import com.betzone.entity.*;
import com.betzone.exception.EmailDejaUtiliseException;
import com.betzone.exception.RegleMetierException;
import com.betzone.exception.ResourceNotFoundException;
import com.betzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    public static final BigDecimal BONUS_BIENVENUE = new BigDecimal("1000");

    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleService portefeuilleService;

    /**
     * Crée un compte avec son portefeuille (R1 : email unique ; R2 : bonus de 1000 crédits).
     * Un compte créé ici par inscription publique est toujours PARIEUR.
     */
    @Transactional
    public Utilisateur creerCompte(String nom, String prenom, String email, String motDePasseChiffre,
                                   Fournisseur fournisseur, Role role) {
        String emailNormalise = email.trim().toLowerCase();
        if (utilisateurRepository.existsByEmailIgnoreCase(emailNormalise)) {
            throw new EmailDejaUtiliseException(emailNormalise);
        }
        Utilisateur u = new Utilisateur();
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setEmail(emailNormalise);
        u.setMotDePasse(motDePasseChiffre);
        u.setFournisseur(fournisseur);
        u.setRole(role);

        Portefeuille p = new Portefeuille();
        p.setUtilisateur(u);
        u.setPortefeuille(p);
        utilisateurRepository.save(u);

        // R2 : bonus de bienvenue enregistré comme une transaction DEPOT, pour tout nouveau compte.
        portefeuilleService.crediter(p, BONUS_BIENVENUE, TypeTransaction.DEPOT);
        return u;
    }

    @Transactional
    public UtilisateurResponse modifierProfil(Long id, ProfilRequest req) {
        Utilisateur u = trouver(id);
        u.setNom(req.nom().trim());
        u.setPrenom(req.prenom().trim());
        return Mapper.utilisateur(u);
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse profil(Long id) {
        return Mapper.utilisateur(trouver(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<UtilisateurResponse> lister(int page, int taille) {
        var p = utilisateurRepository.findAll(PageRequest.of(page, taille, Sort.by("id")));
        return PageResponse.of(p.map(Mapper::utilisateur));
    }

    /** R15 : bloquer ou débloquer un compte. Un administrateur ne peut pas être bloqué. */
    @Transactional
    public UtilisateurResponse changerStatut(Long id, boolean actif) {
        Utilisateur u = trouver(id);
        if (u.getRole() == Role.ADMIN) {
            throw new RegleMetierException("Un compte administrateur ne peut pas être bloqué.");
        }
        u.setActif(actif);
        return Mapper.utilisateur(u);
    }

    private Utilisateur trouver(Long id) {
        return utilisateurRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
