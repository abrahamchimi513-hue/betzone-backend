package com.betzone.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class CatalogueDto {

    private CatalogueDto() {
    }

    public record SportRequest(
            @Schema(example = "Football") @NotBlank(message = "Le nom du sport est obligatoire")
            @Size(max = 80, message = "Nom trop long") String nom) {
    }

    public record SportResponse(@Schema(example = "1") Long id, @Schema(example = "Football") String nom) {
    }

    public record CompetitionRequest(
            @Schema(example = "Championnat national") @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 120, message = "Nom trop long") String nom,
            @Schema(example = "Cameroun") @Size(max = 80, message = "Pays trop long") String pays,
            @Schema(example = "1") @NotNull(message = "Le sport est obligatoire") Long sportId) {
    }

    public record CompetitionResponse(Long id, String nom, String pays, Long sportId, String sportNom) {
    }

    public record EquipeRequest(
            @Schema(example = "Lions de Douala") @NotBlank(message = "Le nom est obligatoire")
            @Size(max = 120, message = "Nom trop long") String nom,
            @Schema(example = "Douala") @Size(max = 80, message = "Ville trop longue") String ville,
            @Schema(example = "https://exemple.com/logo.png") @Size(max = 500, message = "Adresse trop longue") String logo,
            @Schema(example = "1") @NotNull(message = "Le sport est obligatoire") Long sportId) {
    }

    public record EquipeResponse(Long id, String nom, String ville, String logo, Long sportId, String sportNom) {
    }
}
