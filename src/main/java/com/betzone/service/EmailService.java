package com.betzone.service;

import com.betzone.dto.PariDto.PariResponse;
import com.betzone.entity.StatutPari;
import com.betzone.service.ReglementService.NotificationResultat;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Envoi d'emails HTML construits avec des modèles Thymeleaf.
 * Les méthodes sont asynchrones et n'échouent jamais : une erreur d'envoi est seulement consignée,
 * pour ne pas empêcher l'enregistrement d'un pari ou d'un règlement.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String expediteur;

    @Async
    public void envoyerBienvenue(String email, String prenom) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("prenom", prenom);
        vars.put("bonus", UtilisateurService.BONUS_BIENVENUE.toPlainString());
        envoyer(email, "Bienvenue sur BetZone !", "email/bienvenue", vars);
    }

    @Async
    public void envoyerConfirmationPari(String email, String prenom, PariResponse p) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("prenom", prenom);
        vars.put("match", p.equipeDomicile() + " - " + p.equipeExterieur());
        vars.put("competition", p.competition());
        vars.put("date", p.coupEnvoi().format(DATE));
        vars.put("issue", libelleIssue(p.issue().name(), p.equipeDomicile(), p.equipeExterieur()));
        vars.put("mise", p.mise().toPlainString());
        vars.put("cote", p.coteFigee().toPlainString());
        vars.put("gainPotentiel", p.gainPotentiel().toPlainString());
        envoyer(email, "Pari confirmé : " + p.equipeDomicile() + " - " + p.equipeExterieur(), "email/confirmation-pari", vars);
    }

    @Async
    public void envoyerResultat(NotificationResultat n) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("prenom", n.prenom());
        vars.put("match", n.match());
        vars.put("score", n.score());
        vars.put("statut", n.statut().name());
        vars.put("gagne", n.statut() == StatutPari.GAGNE);
        vars.put("perdu", n.statut() == StatutPari.PERDU);
        vars.put("annule", n.statut() == StatutPari.ANNULE);
        vars.put("mise", n.mise().toPlainString());
        vars.put("montant", n.montant().toPlainString());
        vars.put("nouveauSolde", n.nouveauSolde().toPlainString());
        envoyer(n.email(), "Résultat de votre pari : " + n.match(), "email/resultat-pari", vars);
    }

    private String libelleIssue(String issue, String domicile, String exterieur) {
        return switch (issue) {
            case "VICTOIRE_DOMICILE" -> "Victoire de " + domicile;
            case "VICTOIRE_EXTERIEUR" -> "Victoire de " + exterieur;
            default -> "Match nul";
        };
    }

    private void envoyer(String destinataire, String sujet, String modele, Map<String, Object> variables) {
        try {
            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender == null) {
                log.warn("Aucun serveur mail configuré : email « {} » non envoyé à {}", sujet, destinataire);
                return;
            }
            Context ctx = new Context(Locale.FRENCH);
            ctx.setVariables(variables);
            ctx.setVariable("titre", sujet);
            String html = templateEngine.process(modele, ctx);

            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(expediteur);
            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(html, true);
            sender.send(message);
        } catch (Exception e) {
            log.error("Échec d'envoi de l'email « {} » à {} : {}", sujet, destinataire, e.getMessage());
        }
    }
}
