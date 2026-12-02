package com.betzone.dto;

import com.betzone.dto.CatalogueDto.EquipeResponse;
import com.betzone.entity.Issue;
import com.betzone.entity.StatutMatch;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class MatchDto {

    private MatchDto() {
    }

    @Schema(description = "Création ou modification d'un match, avec ses trois cotes")
    public record MatchRequest(
            @Schema(example = "1") @NotNull(message = "La compétition est obligatoire") Long competitionId,
            @Schema(example = "1") @NotNull(message = "L'équipe à domicile est obligatoire") Long equipeDomicileId,
            @Schema(example = "2") @NotNull(message = "L'équipe à l'extérieur est obligatoire") Long equipeExterieurId,
            @Schema(example = "2027-01-15T18:00:00") @NotNull(message = "Le coup d'envoi est obligatoire")
            @Future(message = "Le coup d'envoi doit être dans le futur") LocalDateTime coupEnvoi,
            @Schema(example = "1.85") @NotNull(message = "La cote domicile est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteDomicile,
            @Schema(example = "3.20") @NotNull(message = "La cote du nul est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteNul,
            @Schema(example = "4.10") @NotNull(message = "La cote extérieur est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteExterieur) {
    }

    @Schema(description = "Les trois cotes d'un match")
    public record CotesRequest(
            @Schema(example = "1.90") @NotNull(message = "La cote domicile est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteDomicile,
            @Schema(example = "3.10") @NotNull(message = "La cote du nul est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteNul,
            @Schema(example = "4.00") @NotNull(message = "La cote extérieur est obligatoire")
            @DecimalMin(value = "1.00", inclusive = false, message = "La cote doit être strictement supérieure à 1") BigDecimal coteExterieur) {
    }

    @Schema(description = "Score final d'un match")
    public record ResultatRequest(
            @Schema(example = "2") @NotNull(message = "Le score à domicile est obligatoire")
            @Min(value = 0, message = "Le score ne peut pas être négatif") Integer scoreDomicile,
            @Schema(example = "1") @NotNull(message = "Le score à l'extérieur est obligatoire")
            @Min(value = 0, message = "Le score ne peut pas être négatif") Integer scoreExterieur) {
    }

    public record CoteResponse(Long id, Issue issue, BigDecimal valeur) {
    }

    public record MatchResponse(
            Long id,
            LocalDateTime coupEnvoi,
            StatutMatch statut,
            Integer scoreDomicile,
            Integer scoreExterieur,
            Long competitionId,
            String competition,
            Long sportId,
            String sport,
            EquipeResponse equipeDomicile,
            EquipeResponse equipeExterieur,
            List<CoteResponse> cotes) {
    }
}
