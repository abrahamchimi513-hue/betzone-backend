package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.ApiError;
import com.betzone.dto.PariDto.PariRequest;
import com.betzone.dto.PariDto.PariResponse;
import com.betzone.entity.StatutPari;
import com.betzone.entity.Utilisateur;
import com.betzone.exception.SoldeInsuffisantException;
import com.betzone.service.EmailService;
import com.betzone.service.PariService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bets")
@RequiredArgsConstructor
@Tag(name = "Paris", description = "Placer un pari et consulter ses paris (rôle PARIEUR)")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class PariController {

    private final PariService pariService;
    private final EmailService emailService;

    @Operation(summary = "Placer un pari",
            description = "Débite immédiatement la mise, fige la cote et calcule le gain potentiel. "
                    + "Règles : match programmé et futur, mise entre 1 et 500, solde suffisant, un seul pari par match.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pari enregistré"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs (ou compte bloqué)"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "409", description = "Pari déjà placé sur ce match"),
            @ApiResponse(responseCode = "422", description = "Solde insuffisant, match commencé ou mise hors limites")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PariResponse placer(@AuthenticationPrincipal Utilisateur user, @Valid @RequestBody PariRequest req) {
        PariResponse pari = pariService.placer(user.getId(), req);
        emailService.envoyerConfirmationPari(user.getEmail(), user.getPrenom(), pari);
        return pari;
    }

    @Operation(summary = "Mes paris", description = "Historique des paris de l'utilisateur, filtrable par statut.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des paris"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux parieurs")})
    @GetMapping("/me")
    public List<PariResponse> mesParis(@AuthenticationPrincipal Utilisateur user,
                                       @RequestParam(required = false) StatutPari statut) {
        return pariService.mesParis(user.getId(), statut);
    }

    /**
     * Gestion LOCALE des exceptions : propre à ce contrôleur.
     * Un solde insuffisant donne un message précis avec le solde et la mise demandée.
     */
    @ExceptionHandler(SoldeInsuffisantException.class)
    public ResponseEntity<ApiError> soldeInsuffisant(SoldeInsuffisantException ex, HttpServletRequest req) {
        String message = "Solde insuffisant : votre solde est de " + ex.getSolde().toPlainString()
                + " crédits et la mise demandée est de " + ex.getMise().toPlainString() + " crédits.";
        ApiError body = new ApiError(LocalDateTime.now(), 422, "Unprocessable Entity", message, req.getRequestURI(), null);
        return ResponseEntity.unprocessableEntity().body(body);
    }
}
