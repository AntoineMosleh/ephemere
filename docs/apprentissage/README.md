# Journal d'apprentissage

Ce projet sert aussi à apprendre l'orchestration d'agents IA et les technologies d'Éphémère.
Chaque agent consulte ce journal avant d'expliquer une notion, et y ajoute toute notion nouvelle qu'il explique
(règle « mentor » de CLAUDE.md). Une ligne par notion : courte définition, où elle a été expliquée.

## Orchestration d'agents IA

| Notion | En une phrase | Expliquée |
|---|---|---|
| Persona / sous-agent | Un agent spécialisé, défini dans `.claude/agents/`, avec son rôle, ses outils et ses limites. | Cadrage (2026-12-01) |
| Skill | Une procédure ou un référentiel que l'agent charge quand la tâche le demande (`.claude/skills/`). | Cadrage |
| CLAUDE.md | Les règles chargées dans chaque session de chaque agent. | Cadrage |
| Worktree git | Une copie de travail séparée sur sa propre branche, pour que plusieurs agents codent en parallèle. | Cadrage |
| Relecteur au contexte vierge | Un agent qui découvre le code sans avoir participé à son écriture, donc sans biais. | Cadrage |

## Méthode et architecture

| Notion | En une phrase | Expliquée |
|---|---|---|
| ADR | Une fiche qui consigne une décision structurante, ses options et ses conséquences. | Cadrage |
| Contrat d'abord (OpenAPI) | On écrit l'API d'abord, puis on génère le code back et front. | Cadrage |
| TDD, tests de mutation | Le test avant le code ; la mutation vérifie que les tests détectent vraiment les erreurs. | Cadrage |
| PWA | Un site installable sur l'écran d'accueil, qui se comporte comme une application. | Cadrage |

## Technologies

| Notion | En une phrase | Expliquée |
|---|---|---|
| SAST (CodeQL) | Analyse le code sans l'exécuter pour y trouver des failles. | PR n° 3 (2026-12-04) |
| DAST (OWASP ZAP) | Attaque l'application en fonctionnement, comme le ferait un pirate. | PR n° 3 |
| SCA (Dependabot, Trivy) | Repère les failles connues dans les bibliothèques utilisées. | PR n° 3 |
| IaC (KICS) | Vérifie la configuration : Dockerfile, Compose, workflows. | PR n° 3 |
| Spring Modulith | Chaque sous-package direct de `fr.ephemere` est un module ; `verify()` échoue si un module touche l'interne d'un autre. | PR du ticket n° 7 |
| Wrapper Maven (`mvnw`) | Script versionné qui télécharge la version exacte de Maven : même build partout, sans installation. | PR du ticket n° 7 |
| Threads virtuels | Threads légers gérés par la JVM (Java 21+), adaptés aux nombreuses connexions qui attendent. | PR du ticket n° 7 |
| Actuator | Points techniques de Spring Boot (santé, métriques…) ; seul `health` est ouvert, tout le reste est refusé. | PR du ticket n° 7 |
| Journaux structurés (ECS) | Chaque ligne de journal est un objet JSON au schéma Elastic Common Schema, lisible par les outils. | PR du ticket n° 7 |
| *(à compléter au fil des tickets : WebSocket, STOMP, TLS, sessions, Redis, Flyway…)* | | |
