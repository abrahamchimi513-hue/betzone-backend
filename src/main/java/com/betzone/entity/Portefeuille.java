package com.betzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "portefeuilles")
@Getter
@Setter
@NoArgsConstructor
public class Portefeuille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal solde = BigDecimal.ZERO;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "portefeuille", cascade = CascadeType.ALL)
    private List<Transaction> transactions = new ArrayList<>();

    /** Garde-fou : un solde ne peut jamais être négatif. */
    @PrePersist
    @PreUpdate
    void verifierSolde() {
        if (solde == null || solde.signum() < 0) {
            throw new IllegalStateException("Le solde d'un portefeuille ne peut pas être négatif");
        }
    }
}
