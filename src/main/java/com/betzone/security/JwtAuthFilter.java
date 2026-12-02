package com.betzone.security;

import com.betzone.entity.Utilisateur;
import com.betzone.repository.UtilisateurRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;
    private final ErrorWriter errorWriter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String email = jwtService.extraireEmail(header.substring(7));
                Optional<Utilisateur> user = utilisateurRepository.findByEmailIgnoreCase(email);
                if (user.isPresent()) {
                    if (!user.get().isActif()) {
                        // R15 : un compte bloqué ne peut plus rien faire
                        errorWriter.write(request, response, 403, "Votre compte est bloqué. Contactez l'administrateur.");
                        return;
                    }
                    var auth = new UsernamePasswordAuthenticationToken(user.get(), null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.get().getRole().name())));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException | IllegalArgumentException e) {
                // Jeton invalide ou expiré : la requête reste anonyme, l'accès protégé donnera 401.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
