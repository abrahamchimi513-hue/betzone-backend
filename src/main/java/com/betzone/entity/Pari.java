package com.betzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** R8 : un seul pari par match et par utilisateur (contrainte d'unicité en base). */
@Entity
@Table(name = "paris", uniqueConstraints = @UniqueConstraint(columnNames = {"utilisateur_id", "match_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Pari {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    /** Copie du match de la cote, utilisée pour la contrainte d'unicité et les requêtes. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cote_id", nullable = false)
    private Cote cote;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal mise;

    /** Valeur de la cote au moment du pari (R6). */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal coteFigee;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal gainPotentiel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutPari statut = StatutPari.EN_ATTENTE;

    @Column(nullable = false)
    private LocalDateTime datePari = LocalDateTime.now();
}
