package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.WalletDto.DepotRequest;
import com.betzone.dto.WalletDto.PortefeuilleResponse;
import com.betzone.entity.Utilisateur;
import com.betzone.service.PortefeuilleService;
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
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Tag(name = "Portefeuille", description = "Solde, transactions et dépôt de crédits virtuels (rôle PARIEUR)")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class PortefeuilleController {

    private final PortefeuilleService portefeuilleService;

    @Operation(summary = "Mon portefeuille", description = "Solde actuel et 100 dernières transactions.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Portefeuille"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @GetMapping
    public PortefeuilleResponse consulter(@AuthenticationPrincipal Utilisateur user) {
        return portefeuilleService.consulter(user.getId());
    }

    @Operation(summary = "Ajouter des crédits virtuels",
            description = "Dépôt fictif entre 1 et 10 000 crédits. Aucun paiement réel.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Dépôt enregistré"),
            @ApiResponse(responseCode = "400", description = "Montant invalide"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @PostMapping("/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    public PortefeuilleResponse deposer(@AuthenticationPrincipal Utilisateur user, @Valid @RequestBody DepotRequest req) {
        return portefeuilleService.deposer(user.getId(), req.montant());
    }
}
