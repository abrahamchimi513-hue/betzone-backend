package com.betzone.config;

import com.betzone.entity.*;
import com.betzone.repository.*;
import com.betzone.service.PortefeuilleService;
import com.betzone.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Données initiales : chargées une seule fois, au premier démarrage (base vide). */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;
    private final PortefeuilleService portefeuilleService;
    private final SportRepository sportRepository;
    private final CompetitionRepository competitionRepository;
    private final EquipeRepository equipeRepository;
    private final MatchRepository matchRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;
    @Value("${app.demo.password}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        log.info("Base vide : chargement des données initiales");
        utilisateurService.creerCompte("Admin", "BetZone", adminEmail, passwordEncoder.encode(adminPassword),
                Fournisseur.LOCAL, Role.ADMIN);
        Utilisateur demo = utilisateurService.creerCompte("Démo", "Parieur", "parieur@betzone.com",
                passwordEncoder.encode(demoPassword), Fournisseur.LOCAL, Role.PARIEUR);
        portefeuilleService.crediter(demo.getPortefeuille(), new BigDecimal("500"), TypeTransaction.DEPOT);

        Sport football = sport("Football");
        Sport basket = sport("Basketball");

        Competition championnat = competition("Championnat national", "Cameroun", football);
        Competition coupAfrique = competition("Coupe d'Afrique des clubs", "Afrique", football);
        Competition ligueBasket = competition("Ligue nationale de basket", "Cameroun", basket);

        List<Equipe> f = List.of(
                equipe("Lions de Douala", "Douala", football),
                equipe("Aigles de Yaoundé", "Yaoundé", football),
                equipe("Panthères de Garoua", "Garoua", football),
                equipe("Requins de Kribi", "Kribi", football),
                equipe("Étoiles de Bafoussam", "Bafoussam", football),
                equipe("Buffles de Bamenda", "Bamenda", football));
        List<Equipe> b = List.of(
                equipe("Dragons de Limbé", "Limbé", basket),
                equipe("Tigres de Maroua", "Maroua", basket));

        // 10 matchs programmés, répartis sur les 10 prochains jours
        match(championnat, f.get(0), f.get(1), 1, 18, "1.85", "3.30", "4.10");
        match(championnat, f.get(2), f.get(3), 1, 20, "2.10", "3.10", "3.40");
        match(championnat, f.get(4), f.get(5), 2, 16, "1.65", "3.60", "5.20");
        match(championnat, f.get(0), f.get(2), 4, 17, "2.40", "3.00", "2.95");
        match(championnat, f.get(1), f.get(3), 5, 19, "1.95", "3.25", "3.80");
        match(coupAfrique, f.get(3), f.get(0), 6, 18, "3.10", "3.20", "2.20");
        match(coupAfrique, f.get(5), f.get(1), 7, 15, "4.50", "3.70", "1.70");
        match(coupAfrique, f.get(2), f.get(4), 8, 20, "2.05", "3.15", "3.60");
        match(ligueBasket, b.get(0), b.get(1), 3, 19, "1.70", "12.00", "2.15");
        match(ligueBasket, b.get(1), b.get(0), 10, 19, "1.90", "11.00", "1.95");
    }

    private Sport sport(String nom) {
        Sport s = new Sport();
        s.setNom(nom);
        return sportRepository.save(s);
    }

    private Competition competition(String nom, String pays, Sport sport) {
        Competition c = new Competition();
        c.setNom(nom);
        c.setPays(pays);
        c.setSport(sport);
        return competitionRepository.save(c);
    }

    private Equipe equipe(String nom, String ville, Sport sport) {
        Equipe e = new Equipe();
        e.setNom(nom);
        e.setVille(ville);
        e.setSport(sport);
        return equipeRepository.save(e);
    }

    private void match(Competition comp, Equipe dom, Equipe ext, int jours, int heure, String c1, String cn, String c2) {
        Match m = new Match();
        m.setCompetition(comp);
        m.setEquipeDomicile(dom);
        m.setEquipeExterieur(ext);
        m.setCoupEnvoi(LocalDateTime.now().plusDays(jours).withHour(heure).withMinute(0).withSecond(0).withNano(0));
        m.setStatut(StatutMatch.PROGRAMME);
        ajouterCote(m, Issue.VICTOIRE_DOMICILE, c1);
        ajouterCote(m, Issue.NUL, cn);
        ajouterCote(m, Issue.VICTOIRE_EXTERIEUR, c2);
        matchRepository.save(m);
    }

    private void ajouterCote(Match m, Issue issue, String valeur) {
        Cote c = new Cote();
        c.setMatch(m);
        c.setIssue(issue);
        c.setValeur(new BigDecimal(valeur));
        m.getCotes().add(c);
    }
}