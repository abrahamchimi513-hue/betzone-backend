package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.CatalogueDto.EquipeResponse;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.entity.Utilisateur;
import com.betzone.service.FavoriService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
@Tag(name = "Favoris", description = "Équipes favorites du parieur")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class FavoriController {

    private final FavoriService favoriService;

    @Operation(summary = "Mes équipes favorites")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des favoris"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @GetMapping
    public List<EquipeResponse> lister(@AuthenticationPrincipal Utilisateur user) {
        return favoriService.lister(user.getId());
    }

    @Operation(summary = "Ajouter une équipe aux favoris", description = "Sans effet si l'équipe est déjà favorite.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des favoris mise à jour"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs"),
            @ApiResponse(responseCode = "404", description = "Équipe introuvable")})
    @PutMapping("/{equipeId}")
    public List<EquipeResponse> ajouter(@AuthenticationPrincipal Utilisateur user, @PathVariable Long equipeId) {
        return favoriService.ajouter(user.getId(), equipeId);
    }

    @Operation(summary = "Retirer une équipe des favoris")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des favoris mise à jour"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @DeleteMapping("/{equipeId}")
    public List<EquipeResponse> retirer(@AuthenticationPrincipal Utilisateur user, @PathVariable Long equipeId) {
        return favoriService.retirer(user.getId(), equipeId);
    }

    @Operation(summary = "Prochains matchs de mes équipes favorites")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Matchs à venir"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @GetMapping("/matches")
    public List<MatchResponse> prochainsMatchs(@AuthenticationPrincipal Utilisateur user) {
        return favoriService.prochainsMatchs(user.getId());
    }
}
