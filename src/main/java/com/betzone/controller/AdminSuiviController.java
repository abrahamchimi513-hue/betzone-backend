package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.AuthDto.UtilisateurResponse;
import com.betzone.dto.PageResponse;
import com.betzone.dto.PariDto.PariResponse;
import com.betzone.dto.WalletDto.StatsResponse;
import com.betzone.entity.StatutPari;
import com.betzone.service.PariService;
import com.betzone.service.StatsService;
import com.betzone.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Réservé au rôle ADMIN")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class AdminSuiviController {

    private final UtilisateurService utilisateurService;
    private final PariService pariService;
    private final StatsService statsService;

    @Operation(summary = "[ADMIN] Liste des utilisateurs", description = "Paginée.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page d'utilisateurs"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs")})
    @GetMapping("/users")
    public PageResponse<UtilisateurResponse> utilisateurs(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return utilisateurService.lister(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
    }

    @Operation(summary = "[ADMIN] Bloquer un utilisateur", description = "Le compte ne pourra plus se connecter ni parier.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Utilisateur bloqué"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable"),
            @ApiResponse(responseCode = "422", description = "Un administrateur ne peut pas être bloqué")})
    @PatchMapping("/users/{id}/block")
    public UtilisateurResponse bloquer(@PathVariable Long id) {
        return utilisateurService.changerStatut(id, false);
    }

    @Operation(summary = "[ADMIN] Débloquer un utilisateur")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Utilisateur débloqué"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")})
    @PatchMapping("/users/{id}/unblock")
    public UtilisateurResponse debloquer(@PathVariable Long id) {
        return utilisateurService.changerStatut(id, true);
    }

    @Operation(summary = "[ADMIN] Liste de tous les paris", description = "Filtrable par statut et par utilisateur. Paginée.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de paris"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs")})
    @GetMapping("/bets")
    public PageResponse<PariResponse> paris(@RequestParam(required = false) StatutPari statut,
                                            @RequestParam(required = false) Long utilisateurId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return pariService.tous(statut, utilisateurId, Math.max(page, 0), Math.min(Math.max(size, 1), 50));
    }

    @Operation(summary = "[ADMIN] Tableau de bord",
            description = "Nombre d'utilisateurs, nombre de paris, total des mises, gains versés et matchs à venir.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Statistiques"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs")})
    @GetMapping("/stats")
    public StatsResponse stats() {
        return statsService.calculer();
    }
}
