package com.betzone.controller;

import com.betzone.dto.CatalogueDto.CompetitionResponse;
import com.betzone.dto.CatalogueDto.EquipeResponse;
import com.betzone.dto.CatalogueDto.SportResponse;
import com.betzone.dto.MatchDto.CoteResponse;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.dto.PageResponse;
import com.betzone.entity.StatutMatch;
import com.betzone.service.CatalogueService;
import com.betzone.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Consultation publique : accessible aux visiteurs, parieurs et administrateurs. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final CatalogueService catalogueService;

    @Tag(name = "Matchs")
    @Operation(summary = "Liste des matchs à venir",
            description = "Matchs programmés dont le coup d'envoi est dans le futur, avec leurs trois cotes. Filtres par sport, compétition et date. Résultats paginés.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de matchs"),
            @ApiResponse(responseCode = "400", description = "Paramètre invalide")})
    @GetMapping("/matches")
    public PageResponse<MatchResponse> matchs(
            @Parameter(description = "Identifiant du sport") @RequestParam(required = false) Long sportId,
            @Parameter(description = "Identifiant de la compétition") @RequestParam(required = false) Long competitionId,
            @Parameter(description = "Date du match (AAAA-MM-JJ)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return matchService.rechercher(sportId, competitionId, date, StatutMatch.PROGRAMME, true,
                Math.max(page, 0), Math.min(Math.max(size, 1), 50));
    }

    @Tag(name = "Matchs")
    @Operation(summary = "Détail d'un match", description = "Informations complètes d'un match, quel que soit son statut.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Match trouvé"),
            @ApiResponse(responseCode = "404", description = "Match introuvable")})
    @GetMapping("/matches/{id}")
    public MatchResponse match(@PathVariable Long id) {
        return matchService.detail(id);
    }

    @Tag(name = "Cotes")
    @Operation(summary = "Cotes d'un match", description = "Les trois cotes (victoire domicile, nul, victoire extérieur).")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des trois cotes"),
            @ApiResponse(responseCode = "404", description = "Match introuvable")})
    @GetMapping("/matches/{id}/cotes")
    public List<CoteResponse> cotes(@PathVariable Long id) {
        return matchService.detail(id).cotes();
    }

    @Tag(name = "Matchs")
    @Operation(summary = "Liste des sports")
    @ApiResponse(responseCode = "200", description = "Tous les sports")
    @GetMapping("/sports")
    public List<SportResponse> sports() {
        return catalogueService.sports();
    }

    @Tag(name = "Matchs")
    @Operation(summary = "Liste des compétitions", description = "Filtrable par sport.")
    @ApiResponse(responseCode = "200", description = "Compétitions")
    @GetMapping("/competitions")
    public List<CompetitionResponse> competitions(@RequestParam(required = false) Long sportId) {
        return catalogueService.competitions(sportId);
    }

    @Tag(name = "Matchs")
    @Operation(summary = "Liste des équipes", description = "Filtrable par sport.")
    @ApiResponse(responseCode = "200", description = "Équipes")
    @GetMapping("/teams")
    public List<EquipeResponse> equipes(@RequestParam(required = false) Long sportId) {
        return catalogueService.equipes(sportId);
    }
}
