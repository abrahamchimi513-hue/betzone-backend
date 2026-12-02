package com.betzone.service;

import com.betzone.dto.AuthDto.*;
import com.betzone.dto.Mapper;
import com.betzone.entity.Fournisseur;
import com.betzone.entity.Role;
import com.betzone.entity.Utilisateur;
import com.betzone.exception.CompteBloqueException;
import com.betzone.exception.DoublonException;
import com.betzone.exception.IdentifiantsInvalidesException;
import com.betzone.repository.UtilisateurRepository;
import com.betzone.security.GoogleTokenVerifier;
import com.betzone.security.GoogleTokenVerifier.GoogleProfile;
import com.betzone.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** Résultat d'une authentification : la réponse et un indicateur de création de compte (pour l'email de bienvenue). */
    public record AuthResult(AuthResponse reponse, boolean nouveau, String prenom, String email) {
    }

    private final UtilisateurService utilisateurService;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleTokenVerifier googleTokenVerifier;

    @Transactional
    public AuthResult inscrire(RegisterRequest req) {
        // Toute inscription publique donne le rôle PARIEUR, jamais ADMIN.
        Utilisateur u = utilisateurService.creerCompte(req.nom(), req.prenom(), req.email(),
                passwordEncoder.encode(req.motDePasse()), Fournisseur.LOCAL, Role.PARIEUR);
        return resultat(u, true);
    }

    @Transactional(readOnly = true)
    public AuthResult connecter(LoginRequest req) {
        Utilisateur u = utilisateurRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(IdentifiantsInvalidesException::new);
        boolean motDePasseOk = u.getMotDePasse() != null && passwordEncoder.matches(req.motDePasse(), u.getMotDePasse());
        if (!motDePasseOk) {
            throw new IdentifiantsInvalidesException();
        }
        if (!u.isActif()) {
            throw new CompteBloqueException();
        }
        return resultat(u, false);
    }

    /** Connexion Google : crée un compte PARIEUR à la première connexion. Un compte Google ne peut jamais être ADMIN. */
    @Transactional
    public AuthResult connecterGoogle(GoogleLoginRequest req) {
        GoogleProfile profil = googleTokenVerifier.verifier(req.idToken());
        var existant = utilisateurRepository.findByEmailIgnoreCase(profil.email());
        if (existant.isPresent()) {
            Utilisateur u = existant.get();
            if (u.getFournisseur() != Fournisseur.GOOGLE) {
                // R1 : l'email appartient déjà à un compte classique. On refuse avec un message clair.
                throw new DoublonException("Cet email correspond à un compte créé avec un mot de passe. "
                        + "Connectez-vous avec votre email et votre mot de passe.");
            }
            if (!u.isActif()) {
                throw new CompteBloqueException();
            }
            return resultat(u, false);
        }
        Utilisateur u = utilisateurService.creerCompte(profil.nom(), profil.prenom(), profil.email(),
                null, Fournisseur.GOOGLE, Role.PARIEUR);
        return resultat(u, true);
    }

    private AuthResult resultat(Utilisateur u, boolean nouveau) {
        AuthResponse reponse = new AuthResponse(jwtService.generer(u), Mapper.utilisateur(u));
        return new AuthResult(reponse, nouveau, u.getPrenom(), u.getEmail());
    }
}
