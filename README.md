# BetZone — Backend (Spring Boot)

API REST de paris sportifs en **crédits virtuels uniquement** (aucun argent réel).

- Swagger : `https://VOTRE-BACKEND.onrender.com/swagger-ui.html` (local : http://localhost:8080/swagger-ui.html)
- Frontend : `https://VOTRE-FRONTEND.vercel.app`
- Modèle de données : [`docs/modele-de-donnees.png`](docs/modele-de-donnees.png) (version Mermaid : [`docs/modele-de-donnees.md`](docs/modele-de-donnees.md))

## Stack
Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security (JWT, rôles `PARIEUR` / `ADMIN`), MySQL, Thymeleaf (page d'accueil + e-mails HTML), springdoc-openapi, Lombok.

## Lancer en local
1. Installer Java 17, Maven et MySQL 8 (la base `betzone` est créée automatiquement).
2. Copier `.env.example` en variables d'environnement (voir ci-dessous). Les valeurs par défaut de `application.yml` suffisent pour un essai local avec MySQL `root` sans mot de passe.
3. `mvn spring-boot:run`
4. Ouvrir http://localhost:8080 (page d'accueil Thymeleaf) et http://localhost:8080/swagger-ui.html.

Les données de démonstration (sports, compétitions, équipes, 10 matchs avec 3 cotes) sont créées au premier démarrage.

## Variables d'environnement (noms uniquement)
| Variable | Rôle |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Connexion MySQL |
| `JWT_SECRET` | Clé de signature JWT (≥ 32 caractères, **obligatoire en production**) |
| `GOOGLE_CLIENT_ID` | Identifiant client OAuth Google |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP (e-mails ; sans SMTP, l'envoi est simplement ignoré) |
| `CORS_ALLOWED_ORIGINS` | URL(s) du frontend, séparées par des virgules |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `DEMO_PASSWORD` | Comptes de test créés au démarrage |
| `PORT` | Port HTTP (fourni par Render) |

Aucun secret n'est versionné : `.env` est dans `.gitignore`.

## Comptes de test
| Rôle | Email | Mot de passe (par défaut) |
|---|---|---|
| ADMIN | `admin@betzone.com` | `Admin@1234` |
| PARIEUR | `parieur@betzone.com` | `Parieur@1234` |

## Fonctionnalités
- Inscription / connexion e-mail + mot de passe, **connexion Google** (jeton ID vérifié côté serveur)
- Bonus de bienvenue de 1 000 crédits, dépôt fictif, historique des transactions
- Catalogue public : sports, compétitions, équipes, matchs filtrables et paginés, 3 cotes (1 / X / 2)
- Paris : mise 1–500, débit immédiat, cote figée, un seul pari par match, solde jamais négatif
- Favoris : équipes suivies et leurs prochains matchs
- Administration : CRUD catalogue et matchs, cotes, saisie du résultat (règlement automatique), annulation (remboursement), blocage d'utilisateurs, statistiques
- E-mails HTML Thymeleaf : bienvenue, confirmation de pari, résultat de pari (fragment partagé avec la page d'accueil)
- Gestion d'erreurs globale + locale, 4+ exceptions métier, format JSON uniforme `{timestamp,status,error,message,path,errors}`
- DTO partout, Swagger/OpenAPI documenté

## Déploiement
1. **Base MySQL** : créer une base gérée (Aiven, Railway, PlanetScale…) et noter l'URL JDBC.
2. **Render** (Web Service Docker, racine = ce dossier) : renseigner les variables du tableau ci-dessus, dont `CORS_ALLOWED_ORIGINS` = URL Vercel exacte (sans `/` final).
3. **Google Cloud Console** → Identifiants → ID client OAuth « Application Web » : ajouter en *origines JavaScript autorisées* l'URL Vercel et `http://localhost:4200`. Reporter l'ID client dans `GOOGLE_CLIENT_ID` (backend) et dans le frontend.
4. Vérifier Swagger, puis mettre l'URL du backend dans le frontend.
