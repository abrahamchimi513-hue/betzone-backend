package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.AuthDto.*;
import com.betzone.dto.Mapper;
import com.betzone.entity.Utilisateur;
import com.betzone.service.AuthService;
import com.betzone.service.AuthService.AuthResult;
import com.betzone.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription, connexion classique et connexion Google")
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

    @Operation(summary = "Inscription d'un parieur",
            description = "Crée un compte PARIEUR et son portefeuille avec 1000 crédits de bienvenue. Envoie un email de bienvenue.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte créé, jeton JWT renvoyé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé")})
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        AuthResult r = authService.inscrire(req);
        emailService.envoyerBienvenue(r.email(), r.prenom());
        return r.reponse();
    }

    @Operation(summary = "Connexion par email et mot de passe",
            description = "Renvoie un jeton JWT à utiliser dans l'en-tête Authorization (Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Connexion réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect"),
            @ApiResponse(responseCode = "403", description = "Compte bloqué")})
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.connecter(req).reponse();
    }

    @Operation(summary = "Connexion avec Google",
            description = "Reçoit l'ID token Google obtenu côté Angular. Crée un compte PARIEUR à la première connexion (jamais ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Connexion réussie"),
            @ApiResponse(responseCode = "401", description = "Jeton Google invalide"),
            @ApiResponse(responseCode = "403", description = "Compte bloqué"),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé par un compte classique"),
            @ApiResponse(responseCode = "503", description = "Connexion Google non configurée")})
    @PostMapping("/google")
    public AuthResponse google(@Valid @RequestBody GoogleLoginRequest req) {
        AuthResult r = authService.connecterGoogle(req);
        if (r.nouveau()) {
            emailService.envoyerBienvenue(r.email(), r.prenom());
        }
        return r.reponse();
    }

    @Operation(summary = "Utilisateur connecté", description = "Renvoie les informations de l'utilisateur du jeton.",
            security = @SecurityRequirement(name = OpenApiConfig.SCHEME))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur courant"),
            @ApiResponse(responseCode = "401", description = "Non connecté")})
    @GetMapping("/me")
    public UtilisateurResponse me(@AuthenticationPrincipal Utilisateur user) {
        return Mapper.utilisateur(user);
    }
}
