# ADR 0011 : Branches, dépôt public et chaîne CI/CD

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** C1, C2, C3, A4

## Contexte
Plusieurs agents travaillent en parallèle dans des worktrees. Le porteur du projet valide chaque
fusion et chaque mise en production. Sur GitHub, la validation humaine obligatoire avant un
déploiement (« required reviewers » d'un environnement) n'est disponible que pour les **dépôts
publics**, sauf avec l'offre Enterprise.

## Décision
**Branches :**
- *Trunk-based*. `main` est protégée et toujours déployable.
- Une branche courte par ticket : `feat/<n°>-<slug>`, `fix/<n°>-<slug>`, `chore/<n°>-<slug>`.
- Fusion par **squash** après : CI verte, verdict ✅ du relecteur (ADR 0013), **validation humaine**.
- Messages de commit au format **Conventional Commits**. Numérotation **SemVer**, changelog généré.

**Dépôt public** sur GitHub :
- La liste des mots-clés du filtre et tous les secrets restent **hors du dépôt**.
- Analyse de code (CodeQL), mises à jour de dépendances automatiques (Dependabot ou Renovate),
  détection de secrets activée.

**Pipeline (GitHub Actions) :**

| Étape | Déclencheur | Contenu |
|---|---|---|
| CI | Chaque PR | Build, tests, couverture, PIT ciblé, Modulith, contrat, Playwright |
| Relecteur | Chaque PR **interne au dépôt** | Revue automatique (ADR 0013) |
| Image | Fusion sur `main` | Image Docker publiée sur GHCR, taguée par SHA |
| Recette | Fusion sur `main` | Déploiement automatique sur l'environnement `staging` |
| Production | Lancement manuel (agent déployeur) | Promotion de **la même image**, après **approbation humaine** sur l'environnement `production` |

**Étapes de la CI** (précisé le 2026-12-04, avec le socle de sécurité de l'ADR 0015) :

| Étape | Outil | Bloquante |
|---|---|---|
| Build | Maven, Angular CLI | Oui |
| Tests unitaires | JUnit, Vitest | Oui |
| Tests d'intégration | Testcontainers (PostgreSQL, Redis) | Oui |
| Architecture et contrat | Spring Modulith, validation OpenAPI/AsyncAPI | Oui |
| Mutation et couverture | PIT, seuils ciblés (ADR 0010) | Oui |
| Bout en bout | Playwright | Oui |
| Analyse statique du code (SAST) | **CodeQL** (Java, TypeScript) | Oui |
| Analyse de configuration (IaC) | **KICS** (Checkmarx, open source) : Dockerfile, Compose, workflows | Oui si gravité haute |
| Dépendances (SCA) | Dependabot, Trivy | Oui si faille critique |
| Image Docker | Trivy, inventaire des composants (SBOM) | Oui si faille critique |
| Secrets | Détection GitHub avec blocage à l'envoi | Oui |
| Analyse dynamique (DAST) | OWASP ZAP en mode passif, sur la recette | Non au début |

Checkmarx One (SAST payant) a été écarté : CodeQL est gratuit pour un dépôt public et intégré à GitHub.

**Précisé le 2026-12-09 (décision C5) :** moins de jobs, pour moins de temps de machine et moins de contrôles à entretenir.
- Le lint, les tests unitaires et le build du front forment un seul job `front-verify`, comme `back-verify` côté back.
  Contrepartie acceptée : les étapes s'enchaînent, la première qui échoue arrête le job, et le journal dit laquelle.
- L'image de l'application est construite une seule fois par le job `app-image` du workflow Security : test de fumée,
  puis analyse Trivy et SBOM de cette même image. Le job reste dans le workflow qui tourne chaque semaine, pour que
  l'image soit réanalysée même sans changement de code.

**Règles de production :**
- Pas de déploiement entre **18h et 2h** (heure de Paris), sauf si l'entrée « correctif urgent » est cochée.
- Les secrets de production existent **uniquement** dans l'environnement GitHub `production`.
  Aucun agent n'y a accès.

## Conséquences
- (+) Le projet est une vitrine publique : tickets, PR, revues, ADR.
- (+) L'approbation de production est native et gratuite.
- (−) Le code est visible de tous. La sécurité ne repose jamais sur le secret du code.
