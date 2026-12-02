package com.betzone.dto;

import com.betzone.entity.TypeTransaction;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class WalletDto {

    private WalletDto() {
    }

    @Schema(description = "Dépôt fictif de crédits virtuels")
    public record DepotRequest(
            @Schema(example = "500") @NotNull(message = "Le montant est obligatoire")
            @DecimalMin(value = "1", message = "Le dépôt minimum est de 1 crédit")
            @DecimalMax(value = "10000", message = "Le dépôt maximum est de 10 000 crédits") BigDecimal montant) {
    }

    public record TransactionResponse(Long id, TypeTransaction type, BigDecimal montant, LocalDateTime date) {
    }

    public record PortefeuilleResponse(BigDecimal solde, List<TransactionResponse> transactions) {
    }

    @Schema(description = "Statistiques du tableau de bord administrateur")
    public record StatsResponse(
            long nombreUtilisateurs,
            long nombreParis,
            BigDecimal totalMises,
            BigDecimal totalGainsVerses,
            long matchsAVenir) {
    }
}
