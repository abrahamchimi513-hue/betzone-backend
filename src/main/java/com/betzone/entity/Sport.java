package com.betzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sports")
@Getter
@Setter
@NoArgsConstructor
public class Sport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nom;

    @OneToMany(mappedBy = "sport")
    private List<Competition> competitions = new ArrayList<>();

    @OneToMany(mappedBy = "sport")
    private List<Equipe> equipes = new ArrayList<>();
}
