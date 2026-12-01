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
| Front | Lanceur par défaut d'Angular 22 (à confirmer au premier ticket front) | Composants, services |
| Bout en bout | **Playwright** | Parcours critiques |

**Parcours Playwright** (sur chaque PR) :
1. inscription et première connexion ;
2. lancement d'un appel, apparition sur le mur ;
3. **deux navigateurs qui discutent en temps réel** ;
4. prolongation acceptée, puis fin et reproposition ;
5. signalement, fermeture et suspension.

**Seuils bloquants en CI :**
- Couverture de lignes minimale sur les modules à règles métier (valeur initiale proposée : 80 %, ajustable).
- **Tests de mutation PIT** sur le filtre de modération et le cycle de vie des discussions (seuil de mutants tués à fixer au premier ticket concerné).
- Il est **interdit** de supprimer ou d'affaiblir un test existant sans justification explicite dans la PR.

**Garantie de confidentialité testée :** un test vérifie qu'à la fin d'une discussion non signalée,
aucune clé Redis ne subsiste et aucune ligne de contenu n'existe en base.

## Conséquences
- (+) Les tests expriment la règle avant la solution. Le relecteur voit l'intention.
- (−) Plus lent. L'analyse de mutation est limitée aux modules critiques.
