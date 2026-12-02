# Modèle de données — BetZone

![Schéma](modele-de-donnees.png)

```mermaid
erDiagram
    UTILISATEUR ||--|| PORTEFEUILLE : possede
    PORTEFEUILLE ||--o{ TRANSACTION : enregistre
    SPORT ||--o{ COMPETITION : contient
    SPORT ||--o{ EQUIPE : regroupe
    COMPETITION ||--o{ MATCH : organise
    EQUIPE ||--o{ MATCH : "domicile"
    EQUIPE ||--o{ MATCH : "exterieur"
    MATCH ||--o{ COTE : "3 cotes (1, X, 2)"
    UTILISATEUR ||--o{ PARI : place
    COTE ||--o{ PARI : "cote choisie"
    UTILISATEUR }o--o{ EQUIPE : "favoris"

    UTILISATEUR { long id PK
      string nom
      string prenom
      string email UK
      string mot_de_passe
      enum role "PARIEUR | ADMIN"
      enum fournisseur "LOCAL | GOOGLE"
      boolean actif
      datetime date_inscription }
    PORTEFEUILLE { long id PK
      decimal solde "jamais negatif"
      long utilisateur_id FK }
    TRANSACTION { long id PK
      enum type "DEPOT | MISE | GAIN | REMBOURSEMENT"
      decimal montant
      datetime date
      long portefeuille_id FK }
    SPORT { long id PK
      string nom UK }
    COMPETITION { long id PK
      string nom
      string pays
      long sport_id FK }
    EQUIPE { long id PK
      string nom
      string ville
      string logo
      long sport_id FK }
    MATCH { long id PK
      datetime coup_envoi
      enum statut "PROGRAMME | TERMINE | ANNULE"
      int score_domicile
      int score_exterieur
      long competition_id FK
      long equipe_domicile_id FK
      long equipe_exterieur_id FK }
    COTE { long id PK
      enum issue "VICTOIRE_DOMICILE | NUL | VICTOIRE_EXTERIEUR"
      decimal valeur "> 1"
      long match_id FK }
    PARI { long id PK
      decimal mise "1 a 500"
      decimal cote_figee
      decimal gain_potentiel
      enum statut "EN_ATTENTE | GAGNE | PERDU | ANNULE"
      datetime date_pari
      long utilisateur_id FK
      long match_id FK
      long cote_id FK }
```

Contraintes d'unicité : `utilisateur.email`, `cote(match_id, issue)`, `pari(utilisateur_id, match_id)` (un seul pari par match).
La table des matchs s'appelle `matchs` en base (MATCH est un mot réservé SQL).
