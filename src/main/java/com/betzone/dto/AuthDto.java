package com.betzone.dto;

import com.betzone.entity.Fournisseur;
import com.betzone.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDto {

    private AuthDto() {
    }

    @Schema(description = "Données d'inscription d'un parieur")
    public record RegisterRequest(
            @Schema(example = "Mballa") @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 80, message = "Le nom est trop long") String nom,
            @Schema(example = "Jean") @NotBlank(message = "Le prénom est obligatoire")
            @Size(max = 80, message = "Le prénom est trop long") String prenom,
            @Schema(example = "jean.mballa@example.com") @NotBlank(message = "L'email est obligatoire")
            @Email(message = "Format d'email invalide") String email,
            @Schema(example = "MotDePasse123") @NotBlank(message = "Le mot de passe est obligatoire")
            @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères") String motDePasse) {
    }

    @Schema(description = "Identifiants de connexion")
    public record LoginRequest(
            @Schema(example = "parieur@betzone.com") @NotBlank(message = "L'email est obligatoire")
            @Email(message = "Format d'email invalide") String email,
            @Schema(example = "Parieur@1234") @NotBlank(message = "Le mot de passe est obligatoire") String motDePasse) {
    }

    @Schema(description = "Jeton d'identité (ID token) fourni par Google Identity Services")
    public record GoogleLoginRequest(
            @Schema(example = "eyJhbGciOiJSUzI1NiIsImtpZCI6...") @NotBlank(message = "Le jeton Google est obligatoire")
            String idToken) {
    }

    @Schema(description = "Mise à jour du profil")
    public record ProfilRequest(
            @Schema(example = "Mballa") @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 80, message = "Le nom est trop long") String nom,
            @Schema(example = "Jean") @NotBlank(message = "Le prénom est obligatoire")
            @Size(max = 80, message = "Le prénom est trop long") String prenom) {
    }

    @Schema(description = "Utilisateur (le mot de passe n'est jamais renvoyé)")
    public record UtilisateurResponse(
            @Schema(example = "2") Long id,
            @Schema(example = "Mballa") String nom,
            @Schema(example = "Jean") String prenom,
            @Schema(example = "jean.mballa@example.com") String email,
            Role role,
            Fournisseur fournisseur,
            boolean actif,
            LocalDateTime dateInscription) {
    }

    @Schema(description = "Réponse d'authentification : jeton JWT et utilisateur")
    public record AuthResponse(
            @Schema(example = "eyJhbGciOiJIUzM4NCJ9...") String token,
            UtilisateurResponse utilisateur) {
    }
}
