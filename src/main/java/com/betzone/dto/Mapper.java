package com.betzone.dto;

import com.betzone.dto.AuthDto.UtilisateurResponse;
import com.betzone.dto.CatalogueDto.*;
import com.betzone.dto.MatchDto.CoteResponse;
import com.betzone.dto.MatchDto.MatchResponse;
import com.betzone.dto.PariDto.PariResponse;
import com.betzone.dto.WalletDto.TransactionResponse;
import com.betzone.entity.*;

import java.util.Comparator;

/** Conversion entités vers DTO. À appeler dans une transaction (chargement des relations). */
public final class Mapper {

    private Mapper() {
    }

    public static UtilisateurResponse utilisateur(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getRole(), u.getFournisseur(), u.isActif(), u.getDateInscription());
    }

    public static SportResponse sport(Sport s) {
        return new SportResponse(s.getId(), s.getNom());
    }

    public static CompetitionResponse competition(Competition c) {
        return new CompetitionResponse(c.getId(), c.getNom(), c.getPays(), c.getSport().getId(), c.getSport().getNom());
    }

    public static EquipeResponse equipe(Equipe e) {
        return new EquipeResponse(e.getId(), e.getNom(), e.getVille(), e.getLogo(), e.getSport().getId(), e.getSport().getNom());
    }

    public static MatchResponse match(Match m) {
        var cotes = m.getCotes().stream()
                .sorted(Comparator.comparing(Cote::getIssue))
                .map(c -> new CoteResponse(c.getId(), c.getIssue(), c.getValeur()))
                .toList();
        Competition comp = m.getCompetition();
        return new MatchResponse(m.getId(), m.getCoupEnvoi(), m.getStatut(), m.getScoreDomicile(), m.getScoreExterieur(),
                comp.getId(), comp.getNom(), comp.getSport().getId(), comp.getSport().getNom(),
                equipe(m.getEquipeDomicile()), equipe(m.getEquipeExterieur()), cotes);
    }

    public static PariResponse pari(Pari p) {
        Match m = p.getMatch();
        return new PariResponse(p.getId(), m.getId(), m.getCompetition().getNom(),
                m.getEquipeDomicile().getNom(), m.getEquipeExterieur().getNom(), m.getCoupEnvoi(),
                m.getScoreDomicile(), m.getScoreExterieur(), p.getCote().getIssue(),
                p.getMise(), p.getCoteFigee(), p.getGainPotentiel(), p.getStatut(), p.getDatePari(),
                p.getUtilisateur().getEmail());
    }

    public static TransactionResponse transaction(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getMontant(), t.getDate());
    }
}
