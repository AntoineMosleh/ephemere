# ADR 0010 : Stratégie de tests

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** Q1, Q2, Q3

## Contexte
Le code est écrit par des agents IA. Ils ont tendance à écrire des tests qui confirment leur propre
code, voire à affaiblir un test pour le faire passer. Les tests sont le principal filet de sécurité.

## Décision
**Tests puis code, sur chaque ticket :**
1. On prend le ticket.
2. On écrit les tests correspondant aux critères d'acceptation.
3. On vérifie qu'ils échouent.
4. On code jusqu'à ce qu'ils passent.
5. On refactorise.

Sur les **règles métier** (filtre, cycle de vie d'une discussion, créneau et expiration, sanctions),
le test qui échoue fait l'objet d'un **commit séparé, avant le code** (`test: …`).

**Niveaux :**

| Niveau | Outils | Portée |
|---|---|---|
| Unitaire | JUnit, AssertJ | Domaine pur, services |
| Intégration | Spring Boot Test, **Testcontainers** (vrais PostgreSQL et Redis) | Repositories, WebSocket, sécurité |
| Architecture | Spring Modulith (`verify()`) | Frontières entre modules |
| Contrat | Validation OpenAPI et AsyncAPI | API conforme au contrat |
| Front | **Vitest**, avec **jsdom** pour simuler le DOM, via le builder `@angular/build:unit-test` : lanceur par défaut d'Angular 22, confirmé sur Angular 22.3 ([Testing, angular.dev](https://angular.dev/guide/testing), consulté le 2026-12-09) | Composants, services |
| Bout en bout | **Playwright** | Parcours critiques |

**Parcours Playwright** (sur chaque PR) :
1. inscription et première connexion ;
2. lancement d'un appel, apparition sur le mur ;
3. **deux navigateurs qui discutent en temps réel** ;
4. prolongation acceptée, puis fin et reproposition ;
5. signalement, fermeture et suspension.

**Seuils bloquants en CI :**
- Couverture de lignes minimale sur le `domain` de tous les modules métier (valeur initiale proposée : 80 %, ajustable ; précisé le 2026-12-10, ADR 0016).
- **Tests de mutation PIT** sur le filtre de modération et le cycle de vie des discussions (seuil de mutants tués à fixer au premier ticket concerné).
- Il est **interdit** de supprimer ou d'affaiblir un test existant sans justification explicite dans la PR.

**Garantie de confidentialité testée :** un test vérifie qu'à la fin d'une discussion non signalée,
aucune clé Redis ne subsiste et aucune ligne de contenu n'existe en base.

> **Note du 2026-12-09 :** la ligne « Front » du tableau des niveaux, marquée « à confirmer au premier ticket front »,
> nomme désormais le lanceur retenu (Vitest et jsdom), confirmé pendant le ticket n° 9 et acté par le ticket n° 19.
> Le reste de l'ADR est inchangé et son statut reste « accepté ».

## Conséquences
- (+) Les tests expriment la règle avant la solution. Le relecteur voit l'intention.
- (−) Plus lent. L'analyse de mutation est limitée aux modules critiques.
