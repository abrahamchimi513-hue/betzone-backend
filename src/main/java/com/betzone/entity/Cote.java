package com.betzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cotes", uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "issue"}))
@Getter
@Setter
@NoArgsConstructor
public class Cote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Issue issue;

    /** Strictement supérieure à 1. */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal valeur;
}
