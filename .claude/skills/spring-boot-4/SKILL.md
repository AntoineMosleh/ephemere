---
name: spring-boot-4
description: Fiches techniques Spring Boot 4 pour Éphémère (Modulith, sécurité, Problem Details, Flyway, tests, OpenAPI, Redis). À charger par dev-back et relecteur quand le ticket touche l'un de ces sujets. Lire seulement la fiche utile.
---

# Spring Boot 4

**Priorité :** CLAUDE.md, les ADR et `bonnes-pratiques` l'emportent toujours sur ces fiches.
Textes d'origine externe, adaptés : voir [SOURCES](../SOURCES.md). Vérifiés par leur auteur sur Boot 4.1,
pas 4.2 : contrôler chaque API dans la documentation officielle.

| Sujet | Fiche |
|---|---|
| Modules, événements | [modulith](references/modulith.md) |
| Autorisations, revue de sécurité | [security-review](references/security-review.md) |
| Erreurs HTTP | [problem-details](references/problem-details.md) |
| Migrations | [flyway](references/flyway.md) |
| Tests | [testing](references/testing.md) |
| Génération depuis le contrat | [openapi](references/openapi.md) |
| Redis | [redis](references/redis.md) |

WebSocket/STOMP : pas encore de fiche. S'appuyer sur l'ADR 0002 et la documentation Spring.

## Règles Éphémère, plus strictes que les fiches
- **Un événement ne transporte que des identifiants et des faits techniques, jamais un contenu de message.**
  Le registre de Modulith peut écrire les événements en base.
- Aucune exception, aucun `detail` et aucun journal ne contient un texte d'utilisateur.
- Sessions côté serveur : ni JWT ni OAuth2 (ADR 0004). Pas de Lombok : `record` et constructeurs.
- Horloge injectée, PostgreSQL et Redis réels par Testcontainers, Redis sans persistance.
