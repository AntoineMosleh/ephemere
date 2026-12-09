# Registre des décisions

Décisions validées lors du cadrage du 2026-12-01. Les décisions structurantes sont détaillées
dans un ADR (colonne de droite). Toute nouvelle décision est ajoutée ici, avec sa date.

## Produit

| # | Décision | ADR |
|---|---|---|
| P1 | Mur d'appels : sujet, catégorie, âge (facultatif). Le sexe n'apparaît jamais sur le mur. Le détail n'est visible qu'une fois la discussion lancée. Révisée le 2026-12-03 : le lanceur choisit son public (tout le monde, ou les personnes du même sexe que lui s'il a renseigné le sien ; sexe choisi à la création du compte : homme, femme, ne souhaite pas le dire ; non modifiable, correction sur demande traitée par le modérateur ; affiché en discussion seulement si la personne coche la case) ; seules les personnes concernées voient l'appel. | — |
| P2 | Compte obligatoire avec un lien magique par e-mail. L'e-mail n'est jamais visible des autres. | 0004 |
| P3 | Manifeste : une alternative humaine aux IA confidentes. Juridiquement, un espace entre pairs, pas un service d'écoute. Dans le ton, une *safe place*. Révisée le 2026-12-03 : seul l'encart 3114 de la page d'accueil est conservé. | — |
| P4 | Aucun message n'est envoyé à une IA ou à un tiers. Modération par filtre local. | 0008 |
| P5 | Discussion de 45 min, prolongeable de 30 min si les deux acceptent, sans plafond. Précisée le 2026-12-03 : encart non bloquant à 5 min de la fin, pas de pop-up, refus non attribué. | — |
| P6 | Strictement éphémère : aucun recontact. Texte et émojis uniquement. | — |
| P7 | Majorité déclarative (date de naissance et case de certification). | — |
| P8 | Aucune fermeture pour inactivité. Fin : un participant termine, temps écoulé sans prolongation acceptée, ou signalement. | — |
| P9 | À la fin, le lanceur choisit « Terminer et reproposer » ou « Terminer ». Un sujet reproposé n'est pas joignable par la même personne. | — |
| P10 | Créneau 18h–2h (heure de Paris). Une discussion commencée peut dépasser 2h. Révisée le 2026-12-04 : plus d'expiration après 2 h, un appel reste jusqu'à 2h du matin ; le mur indique qu'une discussion peut continuer après 2h. | — |
| P11 | Une seule activité à la fois : un appel ouvert ou une discussion en cours. | — |
| P12 | Catégorie d'un appel : une suggestion ou un texte libre de 50 caractères maximum. Ajoutée le 2026-12-03. | — |
| P14 | Notification « Me prévenir à l'ouverture », désactivable dans le compte. Ajoutée le 2026-12-03. | — |
| P13 | Pseudo : animal, ou personnage connu de film ou de série, suivi d'un adjectif, pris dans des listes versionnées dans le dépôt. Révisée le 2026-12-10 : **tiré au hasard** à chaque création d'appel et à chaque jonction ; la personne ne choisit pas son pseudo et ne saisit aucun texte libre ; le pseudo du rejoignant est différent de celui du lanceur. Risque signalé et accepté : noms potentiellement protégés (droit d'auteur, marques), à faire relire avec les CGU. Ajoutée le 2026-12-03. | — |
| P15 | Profil à l'inscription en environ 30 secondes : date de naissance, certification des 18 ans, CGU, sexe ; département facultatif. Case « afficher mon sexe » conservée. Décidée le 2026-12-10. | — |
| P16 | Le pseudo n'apparaît jamais sur le mur. La personne ne peut ni changer son pseudo, ni en tirer un autre. Décidée le 2026-12-10. | — |

## Sécurité et RGPD

| # | Décision | ADR |
|---|---|---|
| S1 | Éditeur : particulier, éditeur non professionnel (anonymat LCEN via l'hébergeur). | 0009 |
| S2 | Messages protégés en transit (TLS) et gardés uniquement en mémoire (Redis sans persistance). Le chiffrement de bout en bout n'est pas exclu à terme. | 0003, 0009 |
| S3 | Journal d'identification minimal conservé 1 an, sans contenu de message. | 0009 |
| S4 | Données de compte minimales, suppression immédiate, purge après 12 mois d'inactivité, empreinte salée des e-mails bannis, et des comptes supprimés pendant une sanction jusqu'à la fin de celle-ci (2026-12-03). | 0009 |
| S5 | Message interdit bloqué avant l'envoi. Étendue le 2026-12-03 à tous les textes du mur : 3 blocages sur le mur dans la même soirée interdisent l'application pendant 1 jour ; en discussion, suspension jusqu'à 2h. 3 blocages : fermeture et signalement automatique. | 0008 |
| S6 | Retirée le 2026-12-03 : ni détection de détresse, ni orientation vers un numéro dans l'application, hors encart d'accueil. | 0014 |
| S7 | Suspension jusqu'à 2h dès le premier signalement. Décisions définitives prises par un humain. Garde-fous anti-abus. | 0008 |
| S8 | Signalement : fermeture, blocage, messages conservés chiffrés 30 jours maximum. | 0009 |
| S9 | Anti-robots auto-hébergé (de type ALTCHA) et limites de fréquence. Pas de CAPTCHA tiers. | 0008 |
| S10 | Back-office : lien magique et second facteur, consultations journalisées sans contenu. Ajoutée le 2026-12-03. | 0004 |
| S11 | Socle de sécurité aligné sur OWASP ASVS niveau 2 (version à confirmer). Acceptée le 2026-12-04. | 0015 |

**À faire avant l'ouverture au public** (ne bloque pas le développement) :
- choisir les mots et motifs du filtre, au moment où l'on code le filtre (liste d'exemple dans le dépôt, vraie liste hors du dépôt) ;
- analyse d'impact (AIPD), probablement obligatoire : données sensibles possibles et décisions automatiques ;
- politique de confidentialité, CGU et mentions légales ;
- registre des traitements ;
- contrat de traitement (DPA) avec le service d'e-mails ;
- liste exacte des données de connexion à conserver (Légifrance) ;
- obligations DSA formalisées (point de contact, motivation, traitement des signalements) ;
- relecture juridique de l'ensemble, et relecture des noms de personnages (P13).

## Architecture et stack

| # | Décision | ADR |
|---|---|---|
| A1 | Monolithe modulaire Spring Boot (modules `identity`, `calls`, `chat`, `moderation`, `admin`). | 0001 |
| A2 | Temps réel par WebSocket et STOMP. | 0002 |
| A3 | PostgreSQL pour ce qui dure, Redis pour l'éphémère. | 0003 |
| A4 | Pas de déploiement en production entre 18h et 2h, sauf correctif urgent validé. | 0011 |
| A5 | Sessions côté serveur dans Redis, cookie `HttpOnly`, `Secure`, `SameSite=Strict`. | 0004 |
| A6 | Contrat d'API écrit en premier (OpenAPI, et AsyncAPI pour le WebSocket), code généré. | 0005 |
| A7 | Architecture hexagonale (domain / application / infrastructure / web) dans tous les modules métier ; `shared` reste minimal ; un port seulement pour une vraie dépendance sortante. Révisée le 2026-12-10 (d'abord : seulement là où se trouvent les règles métier, couches simples ailleurs). | 0016 (remplace en partie 0001) |
| A9 | Référentiel de bonnes pratiques commun aux devs et au relecteur : clean code, SOLID, patterns justifiés, tests propres, langage métier en anglais (skill `bonnes-pratiques`). Ajouté le 2026-12-01. | 0001 |
| A8 | Front et API sous le même domaine, derrière le même proxy. | 0012 |
| T1 | Java 25 LTS, Spring Boot 4.2, Spring Modulith 2.2, Maven, Flyway. | 0006 |
| T2 | Angular 22, PWA mobile-first, sans store en V1. | 0007 |
| T3 | PostgreSQL 19, Redis 8. | 0006 |
| T4 | Les agents consultent la documentation de la version utilisée. | 0006 |
| A10 | Un événement ne transporte que des identifiants et des faits techniques, jamais un contenu de message. Ajoutée le 2026-12-03. | 0001 |
| A11 | Angular : noms sans suffixe de rôle. Ajoutée le 2026-12-03. | — |
| G6 | L'humain est l'orchestrateur et l'architecte : les agents proposent, il décide. Les agents expliquent leurs pratiques et les technologies (journal `docs/apprentissage/`). Ajoutée le 2026-12-04. | 0013 |
| G7 | Modèles : Opus 5.5 pour Onix, Porygon et Alakazam ; Haiku 5.5 pour Lokhlass et Dracolosse. Déclarés dans les personas ; `--model claude-opus-5-5` pour Alakazam en CI. Ajoutée le 2026-12-05. | 0013 |
| G8 | Noms des agents (2026-12-10) : 🌊 Lokhlass (PO), 🪨 Onix (back), 💠 Porygon (front), 🔮 Alakazam (relecteur), 🐉 Dracolosse (livraison). Le contrôle obligatoire s'appelle « Revue Alakazam » (workflow `alakazam-review.yml`). | 0013 |
| A12 | Skills externes copiés, relus et figés, jamais installés ; nos règles priment. Ajoutée le 2026-12-03. | 0013 |

## Design

| # | Décision | ADR |
|---|---|---|
| D1 | Angular Material avec un thème entièrement personnalisé. | 0007 |
| D2 | Les maquettes d'abord, dans `docs/design/`. | — |
| D3 | Ambiance « veillée », **palette Prune** (décidée le 2026-12-05, Forêt abandonnée) : fond `#170E1C`, accent corail `#F19A83`, champs et bulles de l'autre lavande `#A69BD8`, mes bulles `#69435F`, rose poudré `#C77B91`. Style « gravure », appels en fragments de papier, flamme animée et extinction. Titres IM Fell English, texte Alegreya Sans. Thème sombre uniquement. Jetons : `docs/design/tokens.md`. | — |

## Qualité et livraison

| # | Décision | ADR |
|---|---|---|
| Q1 | Tests puis code sur chaque ticket. Commit de test séparé sur les règles métier. | 0010 |
| Q2 | Playwright sur 4 ou 5 parcours critiques, sur chaque PR. | 0010 |
| Q3 | Couverture minimale sur le `domain` de tous les modules métier et tests de mutation (PIT) sur le filtre et le cycle de vie. | 0010 |
| Q4 | Tests unitaires du front avec Vitest et jsdom (builder `@angular/build:unit-test`), lanceur par défaut d'Angular 22. Acté le 2026-12-09. | 0010 |
| C1 | Trunk-based, une branche courte par ticket, squash merge après CI, relecteur et validation humaine. | 0011 |
| C2 | Dépôt GitHub public. Mots-clés du filtre et secrets hors du dépôt. | 0011 |
| C3 | Recette automatique à chaque fusion, production après approbation humaine dans GitHub. | 0011 |
| C4 | CI en étapes : build, tests unitaires et d'intégration, architecture et contrat, mutation, bout en bout, SAST **CodeQL**, IaC **KICS**, dépendances et image (Trivy), secrets, DAST ZAP. Ajoutée le 2026-12-04. | 0011 |

| C5 | Moins de jobs de CI : lint, tests et build du front dans un seul job `front-verify` ; l'image de l'application est construite une seule fois (`app-image` : test de fumée puis Trivy). 14 jobs deviennent 11, 13 contrôles requis deviennent 10. Ajoutée le 2026-12-09. | 0011 |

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
