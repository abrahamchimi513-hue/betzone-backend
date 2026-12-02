package com.betzone.config;

import com.betzone.entity.*;
import com.betzone.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Championnats camerounais de football et de basketball (masculins et féminins).
 * Exécuté à chaque démarrage mais idempotent : ne crée que ce qui n'existe pas encore,
 * donc fonctionne aussi sur une base déjà remplie. Les noms de clubs sont modifiables
 * depuis l'administration (Catalogue).
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class CameroonDataInitializer implements CommandLineRunner {

    private final SportRepository sportRepository;
    private final CompetitionRepository competitionRepository;
    private final EquipeRepository equipeRepository;
    private final MatchRepository matchRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Sport football = sport("Football");
        Sport basket = sport("Basketball");

        // ---- Football masculin ----
        List<Equipe> eliteOne = equipes(football, "Coton Sport|Garoua", "Canon Yaoundé|Yaoundé", "Union Douala|Douala",
                "Fovu Club|Baham", "Colombe Sportive|Sangmélima", "Dynamo Douala|Douala", "PWD Bamenda|Bamenda",
                "Bamboutos FC|Mbouda");
        creerMatchs(competition("MTN Elite One", "Cameroun", football), eliteOne, 1, "1.90", "3.20", "3.90");

        List<Equipe> eliteTwo = equipes(football, "Victoria United|Limbé", "Panthère du Ndé|Bangangté",
                "Avion Académie|Yaoundé", "Yong Sport Académie|Bamenda", "Les Astres|Douala", "Eding Sport|Obala");
        creerMatchs(competition("MTN Elite Two", "Cameroun", football), eliteTwo, 2, "2.10", "3.00", "3.40");

        creerMatchs(competition("Coupe du Cameroun", "Cameroun", football), eliteOne, 3, "1.75", "3.40", "4.60");

        // ---- Football féminin ----
        List<Equipe> dames = equipes(football, "Louves Minproff|Yaoundé", "Lady Strikers|Yaoundé",
                "Colombe Sportive (F)|Sangmélima", "Awa FC|Yaoundé", "Amazones FA|Mfou", "Gazelles Douala|Douala");
        creerMatchs(competition("Elite One Dames", "Cameroun", football), dames, 2, "1.80", "3.50", "4.20");
        creerMatchs(competition("Elite Two Dames", "Cameroun", football), dames, 5, "2.20", "3.10", "3.20");

        // ---- CAN : sélections nationales ----
        List<Equipe> nationales = equipes(football, "Cameroun|Yaoundé", "Sénégal|Dakar", "Maroc|Rabat", "Nigeria|Abuja",
                "Côte d'Ivoire|Abidjan", "Égypte|Le Caire", "Algérie|Alger", "Ghana|Accra", "Mali|Bamako", "Tunisie|Tunis");
        creerMatchs(competition("CAN - Coupe d'Afrique des Nations", "Afrique", football), nationales, 1, "2.30", "3.10", "3.00");

        List<Equipe> nationalesF = equipes(football, "Cameroun (F)|Yaoundé", "Nigeria (F)|Abuja", "Afrique du Sud (F)|Pretoria",
                "Maroc (F)|Rabat", "Ghana (F)|Accra", "Zambie (F)|Lusaka");
        creerMatchs(competition("CAN Féminine", "Afrique", football), nationalesF, 3, "2.10", "3.20", "3.30");

        // ---- Basketball masculin ----
        List<Equipe> basketH = equipes(basket, "FAP Basket|Yaoundé", "Étoile Filante|Douala", "Ovinis Basket|Douala",
                "Bangangté Basket|Bangangté", "Cameroon Basketball Academy|Yaoundé", "Dragons Basket|Limbé");
        creerMatchs(competition("Elite Messieurs Basketball", "Cameroun", basket), basketH, 4, "1.75", "12.00", "2.05");

        // ---- Basketball féminin ----
        List<Equipe> basketF = equipes(basket, "FAP Basket Dames|Yaoundé", "Étoile Filante Dames|Douala",
                "Bafoussam Basket Dames|Bafoussam", "Lionnes Basket|Garoua", "Panthères Basket Dames|Maroua",
                "Océan Basket Dames|Kribi");
        creerMatchs(competition("Elite Dames Basketball", "Cameroun", basket), basketF, 6, "1.85", "11.00", "1.95");
    }

    private Sport sport(String nom) {
        return sportRepository.findAll().stream().filter(s -> s.getNom().equalsIgnoreCase(nom)).findFirst()
                .orElseGet(() -> {
                    Sport s = new Sport();
                    s.setNom(nom);
                    return sportRepository.save(s);
                });
    }

    /** Retourne la compétition (créée si absente) ; la liste de matchs n'est générée qu'à la création. */
    private Competition competition(String nom, String pays, Sport sport) {
        return competitionRepository.findAll().stream()
                .filter(c -> c.getNom().equalsIgnoreCase(nom) && c.getSport().getId().equals(sport.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Competition c = new Competition();
                    c.setNom(nom);
                    c.setPays(pays);
                    c.setSport(sport);
                    nouvelles.add(nom);
                    return competitionRepository.save(c);
                });
    }

    private final java.util.Set<String> nouvelles = new java.util.HashSet<>();

    private List<Equipe> equipes(Sport sport, String... nomVille) {
        List<Equipe> existantes = equipeRepository.findBySportIdOrderByNom(sport.getId());
        return java.util.Arrays.stream(nomVille).map(nv -> {
            String[] p = nv.split("\\|");
            return existantes.stream().filter(e -> e.getNom().equalsIgnoreCase(p[0])).findFirst().orElseGet(() -> {
                Equipe e = new Equipe();
                e.setNom(p[0]);
                e.setVille(p[1]);
                e.setSport(sport);
                return equipeRepository.save(e);
            });
        }).toList();
    }

    /** Crée 3 matchs à venir, uniquement si la compétition vient d'être créée (évite les doublons). */
    private void creerMatchs(Competition comp, List<Equipe> eq, int jours, String c1, String cn, String c2) {
        if (!nouvelles.remove(comp.getNom())) {
            return;
        }
        log.info("Championnat ajouté : {}", comp.getNom());
        int n = eq.size();
        for (int i = 0; i < 3; i++) {
            match(comp, eq.get((2 * i) % n), eq.get((2 * i + 1) % n), jours + i, 15 + i, c1, cn, c2);
        }
    }

    private void match(Competition comp, Equipe dom, Equipe ext, int jours, int heure, String c1, String cn, String c2) {
        Match m = new Match();
        m.setCompetition(comp);
        m.setEquipeDomicile(dom);
        m.setEquipeExterieur(ext);
        m.setCoupEnvoi(LocalDateTime.now().plusDays(jours).withHour(heure).withMinute(0).withSecond(0).withNano(0));
        m.setStatut(StatutMatch.PROGRAMME);
        cote(m, Issue.VICTOIRE_DOMICILE, c1);
        cote(m, Issue.NUL, cn);
        cote(m, Issue.VICTOIRE_EXTERIEUR, c2);
        matchRepository.save(m);
    }

    private void cote(Match m, Issue issue, String valeur) {
        Cote c = new Cote();
        c.setMatch(m);
        c.setIssue(issue);
        c.setValeur(new BigDecimal(valeur));
        m.getCotes().add(c);
    }
}