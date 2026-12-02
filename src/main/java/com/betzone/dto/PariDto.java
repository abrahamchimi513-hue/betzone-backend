package com.betzone.dto;

import com.betzone.entity.Issue;
import com.betzone.entity.StatutPari;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class PariDto {

    private PariDto() {
    }

    @Schema(description = "Pari à placer")
    public record PariRequest(
            @Schema(example = "1") @NotNull(message = "Le match est obligatoire") Long matchId,
            @Schema(example = "VICTOIRE_DOMICILE") @NotNull(message = "L'issue est obligatoire") Issue issue,
            @Schema(example = "100") @NotNull(message = "La mise est obligatoire")
            @Positive(message = "La mise doit être positive") BigDecimal mise) {
    }

    public record PariResponse(
            Long id,
            Long matchId,
            String competition,
            String equipeDomicile,
            String equipeExterieur,
            LocalDateTime coupEnvoi,
            Integer scoreDomicile,
            Integer scoreExterieur,
            Issue issue,
            BigDecimal mise,
            BigDecimal coteFigee,
            BigDecimal gainPotentiel,
            StatutPari statut,
            LocalDateTime datePari,
            String utilisateurEmail) {
    }
}
