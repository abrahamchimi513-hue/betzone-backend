package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.CatalogueDto.*;
import com.betzone.service.CatalogueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Réservé au rôle ADMIN")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class AdminCatalogueController {

    private final CatalogueService catalogueService;

    // ---------- Sports ----------

    @Operation(summary = "[ADMIN] Créer un sport")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Sport créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "409", description = "Sport déjà existant")})
    @PostMapping("/sports")
    @ResponseStatus(HttpStatus.CREATED)
    public SportResponse creerSport(@Valid @RequestBody SportRequest r) {
        return catalogueService.creerSport(r);
    }

    @Operation(summary = "[ADMIN] Modifier un sport")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Sport modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Sport introuvable"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")})
    @PutMapping("/sports/{id}")
    public SportResponse modifierSport(@PathVariable Long id, @Valid @RequestBody SportRequest r) {
        return catalogueService.modifierSport(id, r);
    }

    @Operation(summary = "[ADMIN] Supprimer un sport", description = "Impossible s'il est utilisé par des compétitions ou des équipes.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Sport supprimé"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Sport introuvable"),
            @ApiResponse(responseCode = "409", description = "Sport encore utilisé")})
    @DeleteMapping("/sports/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerSport(@PathVariable Long id) {
        catalogueService.supprimerSport(id);
    }

    // ---------- Compétitions ----------

    @Operation(summary = "[ADMIN] Créer une compétition")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Compétition créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Sport introuvable")})
    @PostMapping("/competitions")
    @ResponseStatus(HttpStatus.CREATED)
    public CompetitionResponse creerCompetition(@Valid @RequestBody CompetitionRequest r) {
        return catalogueService.creerCompetition(r);
    }

    @Operation(summary = "[ADMIN] Modifier une compétition")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Compétition modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Compétition ou sport introuvable")})
    @PutMapping("/competitions/{id}")
    public CompetitionResponse modifierCompetition(@PathVariable Long id, @Valid @RequestBody CompetitionRequest r) {
        return catalogueService.modifierCompetition(id, r);
    }

    @Operation(summary = "[ADMIN] Supprimer une compétition", description = "Impossible si elle contient des matchs.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Compétition supprimée"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Compétition introuvable"),
            @ApiResponse(responseCode = "409", description = "Compétition encore utilisée")})
    @DeleteMapping("/competitions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCompetition(@PathVariable Long id) {
        catalogueService.supprimerCompetition(id);
    }

    // ---------- Équipes ----------

    @Operation(summary = "[ADMIN] Créer une équipe")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Équipe créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Sport introuvable")})
    @PostMapping("/teams")
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeResponse creerEquipe(@Valid @RequestBody EquipeRequest r) {
        return catalogueService.creerEquipe(r);
    }

    @Operation(summary = "[ADMIN] Modifier une équipe")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipe modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Équipe ou sport introuvable")})
    @PutMapping("/teams/{id}")
    public EquipeResponse modifierEquipe(@PathVariable Long id, @Valid @RequestBody EquipeRequest r) {
        return catalogueService.modifierEquipe(id, r);
    }

    @Operation(summary = "[ADMIN] Supprimer une équipe", description = "Impossible si elle participe à un match.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Équipe supprimée"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Équipe introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipe encore utilisée")})
    @DeleteMapping("/teams/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEquipe(@PathVariable Long id) {
        catalogueService.supprimerEquipe(id);
    }
}
