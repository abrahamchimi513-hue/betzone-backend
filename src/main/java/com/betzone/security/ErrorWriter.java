package com.betzone.security;

import com.betzone.dto.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Écrit une erreur JSON au même format que l'API, depuis la couche filtres (hors contrôleurs). */
@Component
@RequiredArgsConstructor
public class ErrorWriter {

    private final ObjectMapper objectMapper;

    public void write(HttpServletRequest req, HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        ApiError body = ApiError.of(status, HttpStatus.valueOf(status).getReasonPhrase(), message, req.getRequestURI());
        objectMapper.writeValue(res.getWriter(), body);
    }
}
