# ADR 0006 : Stack et versions

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** T1, T3, T4

## Contexte
Le porteur du projet est développeur Java/Spring confirmé. Il relit et valide le code produit par
des agents, et doit donc maîtriser la stack. Le projet part de zéro.

## Options
1. **Dernières versions stables.**
2. **Versions précédentes**, plus rodées.

## Décision
Dernières versions stables, relevées le 2026-12-01 :

| Brique | Version | Remarque |
|---|---|---|
| Java | **25 LTS** | Prochaine LTS : 29 (septembre 2027) |
| Spring Boot | **4.2.x** | 4.2.0 sortie le 2026-11-19 selon des sources secondaires. **À confirmer sur Maven Central** au premier ticket ; à défaut, 4.1.x |
| Spring Modulith | **2.2.x** | Compatible Boot 4.2 |
| Build | **Maven** (wrapper `mvnw`) | |
| Migrations | **Flyway** | |
| Angular | **22.x** | Angular Material, PWA (ADR 0007) |
| PostgreSQL | **19.x** | Sortie le 2026-11-19, maintenue 5 ans |
| Redis | **8.x** | Sans persistance (ADR 0003) |
| Tests | JUnit, AssertJ, Testcontainers, PIT, Playwright | ADR 0010 |
| Local | Docker Compose | |

Règle pour les agents (T4) : **consulter la documentation officielle de la version utilisée**
plutôt que de se fier à sa mémoire, en particulier pour Spring Boot 4, Spring Modulith 2 et Angular 22.

Les virtual threads de Java 25 sont activés (`spring.threads.virtual.enabled=true`).

## Conséquences
- (+) Aucune migration majeure à prévoir avant longtemps.
- (−) Les versions « .0 » sont récentes, et les agents connaissent moins bien leurs nouveautés.
- Les mises à jour de dépendances sont proposées automatiquement (ADR 0011).
