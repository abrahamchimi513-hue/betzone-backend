package com.betzone.controller;

import com.betzone.config.OpenApiConfig;
import com.betzone.dto.MatchDto.CotesRequest;
import com.betzone.dto.MatchDto.MatchRequest;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.dto.MatchDto.ResultatRequest;
import com.betzone.dto.PageResponse;
import com.betzone.entity.StatutMatch;
import com.betzone.service.EmailService;
import com.betzone.service.MatchService;
import com.betzone.service.ReglementService;
import com.betzone.service.ReglementService.Reglement;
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
@RequestMapping("/api/admin/matches")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Réservé au rôle ADMIN")
@SecurityRequirement(name = OpenApiConfig.SCHEME)
public class AdminMatchController {

    private final MatchService matchService;
    private final ReglementService reglementService;
    private final EmailService emailService;

    @Operation(summary = "[ADMIN] Liste de tous les matchs", description = "Tous statuts confondus, filtrable par statut. Paginée.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de matchs"),
            @ApiResponse(responseCode = "401", description = "Non connecté"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs")})
    @GetMapping
    public PageResponse<MatchResponse> lister(@RequestParam(required = false) StatutMatch statut,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return matchService.rechercher(null, null, null, statut, false, Math.max(page, 0), Math.min(Math.max(size, 1), 50));
    }

    @Operation(summary = "[ADMIN] Créer un match avec ses trois cotes",
            description = "Deux équipes différentes, du même sport que la compétition. Cotes strictement supérieures à 1.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Match créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Compétition ou équipe introuvable"),
            @ApiResponse(responseCode = "422", description = "Équipes identiques ou sport incohérent")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchResponse creer(@Valid @RequestBody MatchRequest r) {
        return matchService.creer(r);
    }

    @Operation(summary = "[ADMIN] Modifier un match", description = "Impossible si le match est terminé, annulé ou commencé.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Match modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "422", description = "Match non modifiable ou règle métier violée")})
    @PutMapping("/{id}")
    public MatchResponse modifier(@PathVariable Long id, @Valid @RequestBody MatchRequest r) {
        return matchService.modifier(id, r);
    }

    @Operation(summary = "[ADMIN] Supprimer un match", description = "Impossible si des paris existent : il faut l'annuler.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Match supprimé"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "409", description = "Le match possède des paris")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        matchService.supprimer(id);
    }

    @Operation(summary = "[ADMIN] Modifier les trois cotes", description = "Tant que le match n'a pas commencé. Les paris déjà placés gardent leur cote figée.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Cotes modifiées"),
            @ApiResponse(responseCode = "400", description = "Cote invalide (doit être > 1)"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "422", description = "Match commencé, terminé ou annulé")})
    @PutMapping("/{id}/cotes")
    public MatchResponse modifierCotes(@PathVariable Long id, @Valid @RequestBody CotesRequest r) {
        return matchService.modifierCotes(id, r);
    }

    @Operation(summary = "[ADMIN] Saisir le résultat d'un match",
            description = "Passe le match à TERMINE, règle tous les paris en attente (gains crédités) et envoie les emails de résultat.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Match terminé et paris réglés"),
            @ApiResponse(responseCode = "400", description = "Score invalide"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "422", description = "Match déjà terminé ou annulé")})
    @PostMapping("/{id}/resultat")
    public MatchResponse saisirResultat(@PathVariable Long id, @Valid @RequestBody ResultatRequest r) {
        Reglement reglement = reglementService.saisirResultat(id, r);
        reglement.notifications().forEach(emailService::envoyerResultat);
        return reglement.match();
    }

    @Operation(summary = "[ADMIN] Annuler un match",
            description = "Passe le match à ANNULE, annule ses paris et rembourse les mises.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Match annulé et paris remboursés"),
            @ApiResponse(responseCode = "403", description = "Réservé aux administrateurs"),
            @ApiResponse(responseCode = "404", description = "Match introuvable"),
            @ApiResponse(responseCode = "422", description = "Match déjà terminé ou annulé")})
    @PostMapping("/{id}/annuler")
    public MatchResponse annuler(@PathVariable Long id) {
        Reglement reglement = reglementService.annuler(id);
        reglement.notifications().forEach(emailService::envoyerResultat);
        return reglement.match();
    }
}
