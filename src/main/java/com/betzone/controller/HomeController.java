package com.betzone.controller;

import com.betzone.entity.StatutMatch;
import com.betzone.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

/** Page d'accueil du backend rendue avec Thymeleaf (réutilise le fragment commun des emails). */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MatchRepository matchRepository;

    @Value("${app.name}")
    private String appName;

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("appName", appName);
        model.addAttribute("nbMatchs", matchRepository.countByStatutAndCoupEnvoiAfter(StatutMatch.PROGRAMME, LocalDateTime.now()));
        model.addAttribute("swaggerUrl", "/swagger-ui.html");
        return "accueil";
    }
}
