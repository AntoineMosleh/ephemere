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

**Règles de production :**
- Pas de déploiement entre **18h et 2h** (heure de Paris), sauf si l'entrée « correctif urgent » est cochée.
- Les secrets de production existent **uniquement** dans l'environnement GitHub `production`.
  Aucun agent n'y a accès.

## Conséquences
- (+) Le projet est une vitrine publique : tickets, PR, revues, ADR.
- (+) L'approbation de production est native et gratuite.
- (−) Le code est visible de tous. La sécurité ne repose jamais sur le secret du code.
