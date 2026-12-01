# Registre des décisions

Décisions validées lors du cadrage du 2026-12-01. Les décisions structurantes sont détaillées
dans un ADR (colonne de droite). Toute nouvelle décision est ajoutée ici, avec sa date.

## Produit

| # | Décision | ADR |
|---|---|---|
| P1 | Mur d'appels : sujet, catégorie, âge (facultatif). Le sexe n'apparaît jamais sur le mur. Le détail n'est visible qu'une fois la discussion lancée. | — |
| P2 | Compte obligatoire avec un lien magique par e-mail. L'e-mail n'est jamais visible des autres. | 0004 |
| P3 | Manifeste : une alternative humaine aux IA confidentes. Juridiquement, un espace entre pairs, pas un service d'écoute. Dans le ton, une *safe place*. 3114 et 119 toujours accessibles. | — |
| P4 | Aucun message n'est envoyé à une IA ou à un tiers. Modération par filtre local. | 0008 |
| P5 | Discussion de 45 min, prolongeable de 30 min si les deux acceptent, sans plafond. | — |
| P6 | Strictement éphémère : aucun recontact. Texte et émojis uniquement. | — |
| P7 | Majorité déclarative (date de naissance et case de certification). | — |
| P8 | Aucune fermeture pour inactivité. Fin : un participant termine, temps écoulé sans prolongation acceptée, ou signalement. | — |
| P9 | À la fin, le lanceur choisit « Terminer et reproposer » ou « Terminer ». Un sujet reproposé n'est pas joignable par la même personne. | — |
| P10 | Créneau 18h–2h (heure de Paris). Appel expiré après 2 h ou à 2h du matin. Une discussion commencée peut dépasser 2h. | — |
| P11 | Une seule activité à la fois : un appel ouvert ou une discussion en cours. | — |

## Sécurité et RGPD

| # | Décision | ADR |
|---|---|---|
| S1 | Éditeur : particulier, éditeur non professionnel (anonymat LCEN via l'hébergeur). | 0009 |
| S2 | Messages protégés en transit (TLS) et gardés uniquement en mémoire (Redis sans persistance). Le chiffrement de bout en bout n'est pas exclu à terme. | 0003, 0009 |
| S3 | Journal d'identification minimal conservé 1 an, sans contenu de message. | 0009 |
| S4 | Données de compte minimales, suppression immédiate, purge après 12 mois d'inactivité, empreinte salée des e-mails bannis. | 0009 |
| S5 | Message interdit bloqué avant l'envoi. 3 blocages : fermeture et signalement automatique. | 0008 |
| S6 | Mots de détresse : encart 3114 pour l'auteur seulement, le message part. | 0008 |
| S7 | Suspension jusqu'à 2h dès le premier signalement. Décisions définitives prises par un humain. Garde-fous anti-abus. | 0008 |
| S8 | Signalement : fermeture, blocage, messages conservés chiffrés 30 jours maximum. | 0009 |
| S9 | Anti-robots auto-hébergé (de type ALTCHA) et limites de fréquence. Pas de CAPTCHA tiers. | 0008 |

## Architecture et stack

| # | Décision | ADR |
|---|---|---|
| A1 | Monolithe modulaire Spring Boot (modules `identity`, `calls`, `chat`, `moderation`, `admin`). | 0001 |
| A2 | Temps réel par WebSocket et STOMP. | 0002 |
| A3 | PostgreSQL pour ce qui dure, Redis pour l'éphémère. | 0003 |
| A4 | Pas de déploiement en production entre 18h et 2h, sauf correctif urgent validé. | 0011 |
| A5 | Sessions côté serveur dans Redis, cookie `HttpOnly`, `Secure`, `SameSite=Strict`. | 0004 |
| A6 | Contrat d'API écrit en premier (OpenAPI, et AsyncAPI pour le WebSocket), code généré. | 0005 |
| A7 | Clean architecture (domain / application / infrastructure / web) là où se trouvent les règles métier ; couches simples ailleurs. | 0001 |
| A9 | Référentiel de bonnes pratiques commun aux devs et au relecteur : clean code, SOLID, patterns justifiés, tests propres, langage métier en anglais (skill `bonnes-pratiques`). Ajouté le 2026-12-01. | 0001 |
| A8 | Front et API sous le même domaine, derrière le même proxy. | 0012 |
| T1 | Java 25 LTS, Spring Boot 4.2, Spring Modulith 2.2, Maven, Flyway. | 0006 |
| T2 | Angular 22, PWA mobile-first, sans store en V1. | 0007 |
| T3 | PostgreSQL 19, Redis 8. | 0006 |
| T4 | Les agents consultent la documentation de la version utilisée. | 0006 |

## Design

| # | Décision | ADR |
|---|---|---|
| D1 | Angular Material avec un thème entièrement personnalisé. | 0007 |
| D2 | Les maquettes d'abord, dans `docs/design/`. | — |
| D3 | Ambiance « veillée en forêt » : vert forêt profond, accent ambre, texte crème. Thème sombre par défaut. | — |

## Qualité et livraison

| # | Décision | ADR |
|---|---|---|
| Q1 | Tests puis code sur chaque ticket. Commit de test séparé sur les règles métier. | 0010 |
| Q2 | Playwright sur 4 ou 5 parcours critiques, sur chaque PR. | 0010 |
| Q3 | Couverture minimale sur les modules à règles et tests de mutation (PIT) sur le filtre et le cycle de vie. | 0010 |
| C1 | Trunk-based, une branche courte par ticket, squash merge après CI, relecteur et validation humaine. | 0011 |
| C2 | Dépôt GitHub public. Mots-clés du filtre et secrets hors du dépôt. | 0011 |
| C3 | Recette automatique à chaque fusion, production après approbation humaine dans GitHub. | 0011 |

## Hébergement

| # | Décision | ADR |
|---|---|---|
| H1 | E-mails de connexion via un service européen (Brevo envisagé), avec un DPA. | 0012 |
| H2 | Supervision minimale et sauvegarde chiffrée quotidienne avec restauration testée. | 0012 |
| H3 | VPS OVHcloud en France, production et recette sur la même machine, Docker Compose et Caddy. | 0012 |

## Agents

| # | Décision | ADR |
|---|---|---|
| G1 | Sessions Claude Code lancées à la main. Seul le relecteur est automatisé (GitHub Actions). | 0013 |
| G2 | L'humain fait passer les tickets de Backlog à Prêt. | 0013 |
| G3 | Le verdict du relecteur est un contrôle bloquant. L'humain reste seul à fusionner. | 0013 |
| G4 | Un dev back (propriétaire du contrat) et un dev front. | 0013 |
| G5 | Nom du projet : Éphémère. Packages `fr.ephemere`. | — |
