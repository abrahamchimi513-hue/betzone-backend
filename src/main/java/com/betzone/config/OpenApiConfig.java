package com.betzone.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public static final String SCHEME = "bearerAuth";

    @Bean
    public OpenAPI betzoneOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("BetZone API")
                        .description("API de gestion de paris sportifs en ligne. "
                                + "Toute l'application utilise une monnaie virtuelle (crédits) : aucun argent réel. "
                                + "Pour tester les endpoints protégés : connectez-vous via /api/auth/login, "
                                + "copiez le jeton renvoyé, puis cliquez sur « Authorize » et collez-le.")
                        .version("1.0.0")
                        .contact(new Contact().name("Équipe BetZone").email("contact@betzone.local")))
                .components(new Components().addSecuritySchemes(SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("Jeton JWT obtenu à la connexion (sans le préfixe « Bearer »).")))
                .tags(List.of(
                        new Tag().name("Authentification").description("Inscription, connexion classique et Google"),
                        new Tag().name("Matchs").description("Consultation publique des matchs, sports, compétitions et équipes"),
                        new Tag().name("Cotes").description("Cotes d'un match"),
                        new Tag().name("Paris").description("Placer un pari et consulter ses paris (PARIEUR)"),
                        new Tag().name("Portefeuille").description("Solde, transactions et dépôt de crédits virtuels (PARIEUR)"),
                        new Tag().name("Favoris").description("Équipes favorites (PARIEUR)"),
                        new Tag().name("Administration").description("Réservé au rôle ADMIN : catalogue, résultats, utilisateurs, statistiques")));
    }
}
