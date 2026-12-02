package com.betzone.exception;

import com.betzone.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gestion GLOBALE des exceptions : toutes les erreurs de l'API ont le même format (ApiError). */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private ResponseEntity<ApiError> reponse(HttpStatus status, String message, HttpServletRequest req, Map<String, String> errors) {
        ApiError body = new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, req.getRequestURI(), errors);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Les données envoyées sont invalides.", req, errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ApiError> requeteIllisible(Exception ex, HttpServletRequest req) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête mal formée : vérifiez le format des données envoyées.", req, null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> metier(BusinessException ex, HttpServletRequest req) {
        return reponse(ex.getStatus(), ex.getMessage(), req, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> accesRefuse(AccessDeniedException ex, HttpServletRequest req) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé : vos droits sont insuffisants.", req, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> authentification(AuthenticationException ex, HttpServletRequest req) {
        return reponse(HttpStatus.UNAUTHORIZED, "Authentification requise : veuillez vous connecter.", req, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integrite(DataIntegrityViolationException ex, HttpServletRequest req) {
        log.warn("Violation d'intégrité : {}", ex.getMostSpecificCause().getMessage());
        return reponse(HttpStatus.CONFLICT, "Opération impossible : cet élément est lié à d'autres données ou existe déjà.", req, null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> methodeNonSupportee(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return reponse(HttpStatus.METHOD_NOT_ALLOWED, "Méthode HTTP non supportée pour cette adresse.", req, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> introuvable(NoResourceFoundException ex, HttpServletRequest req) {
        return reponse(HttpStatus.NOT_FOUND, "Adresse introuvable.", req, null);
    }

    /** Filet de sécurité : jamais de détail technique côté client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inattendue(Exception ex, HttpServletRequest req) {
        log.error("Erreur inattendue sur {}", req.getRequestURI(), ex);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue. Veuillez réessayer plus tard.", req, null);
    }
}
