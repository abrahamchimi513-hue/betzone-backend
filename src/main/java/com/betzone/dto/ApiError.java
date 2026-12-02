package com.betzone.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

/** Format unique de toutes les erreurs de l'API. */
@Schema(description = "Réponse d'erreur uniforme")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        @Schema(example = "2026-11-25T10:15:30") LocalDateTime timestamp,
        @Schema(example = "422") int status,
        @Schema(example = "Unprocessable Entity") String error,
        @Schema(example = "Solde insuffisant pour cette mise.") String message,
        @Schema(example = "/api/bets") String path,
        @Schema(description = "Détail par champ (erreurs de validation uniquement)") Map<String, String> errors) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, null);
    }
}
