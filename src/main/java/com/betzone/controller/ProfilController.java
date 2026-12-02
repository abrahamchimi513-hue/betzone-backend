package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.AuthDto.ProfilRequest;
import com.betzone.dto.AuthDto.UtilisateurResponse;
import com.betzone.entity.Utilisateur;
import com.betzone.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Authentification")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class ProfilController {

    private final UtilisateurService utilisateurService;

    @Operation(summary = "Consulter mon profil")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Profil"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @GetMapping
    public UtilisateurResponse profil(@AuthenticationPrincipal Utilisateur user) {
        return utilisateurService.profil(user.getId());
    }

    @Operation(summary = "Modifier mon nom et mon prénom")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Profil mis à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @PutMapping
    public UtilisateurResponse modifier(@AuthenticationPrincipal Utilisateur user, @Valid @RequestBody ProfilRequest req) {
        return utilisateurService.modifierProfil(user.getId(), req);
    }
}
