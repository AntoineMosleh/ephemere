---
name: prendre-ticket
description: Prend un ticket GitHub « Prêt » d'Éphémère et le réalise en TDD dans un worktree dédié, jusqu'à l'ouverture de la PR. À utiliser par dev-back et dev-front.
---

# Prendre un ticket

## 1. Choisir
- `gh issue list --label <back|front|contrat> --state open` et vérifier la colonne **Prêt** du projet.
- Prendre le ticket prioritaire **non bloqué** (ses dépendances sont fusionnées), en colonne **Prêt** du tableau
  [Éphémère](https://github.com/users/AntoineMosleh/projects/2) (`gh project item-list 2 --owner AntoineMosleh`).
- S'assigner le ticket (`gh issue edit <n> --add-assignee @me`) et le passer en **En cours**.

## 2. Isoler
- Partir de `main` à jour : `git fetch origin`.
- Créer le worktree et la branche :
  `git worktree add ../ephemere-<n> -b feat/<n>-<slug> origin/main`
  (`fix/` ou `chore/` selon le type).
- Travailler **uniquement** dans ce worktree.

Chaque cycle 🔴 → 🟢 → ⚪ est une petite itération : annoncer la phase avec son marqueur
(voir CLAUDE.md), la valider par les tests, puis dire ce qui a changé et ce qui vient ensuite.

## 3. Tests d'abord 🔴
0. Charger le skill `tdd`.
1. Relire les critères d'acceptation. Chaque critère donne au moins un test.
2. Écrire les tests et vérifier qu'ils **échouent pour la bonne raison**.
3. Pour une règle métier (filtre, cycle de vie, créneau et expiration, sanctions) :
   committer les tests seuls, par exemple `test(chat): extension requires both participants`.

## 4. Concevoir, brièvement 🔎
Avant de coder, en quelques lignes (à reprendre dans la description de la PR) :
- Quels concepts métier sont touchés ? Utiliser le langage métier du skill `bonnes-pratiques`.
- Où va chaque responsabilité ? Domaine pur, cas d'usage, infrastructure, web (back) ;
  conteneur, présentation, store, service de transport (front).
- Un pattern du référentiel répond-il à un problème **réel** de ce ticket ? Sinon, aucun.

## 5. Coder 🟢
- Charger `bonnes-pratiques` et la référence back ou front, puis les fiches utiles de
  `spring-boot-4` ou `angular-developer`.
- Code minimal pour passer au vert.
- Respecter CLAUDE.md : frontières de modules, `Clock` injectée, contrat généré, aucun contenu de message persisté.
- En cas de doute sur une API de Spring Boot 4.2, de Spring Modulith 2.2 ou d'Angular 22 : consulter la documentation officielle.
- Commits Conventional Commits, petits et lisibles.

## 6. Refactoriser au vert ⚪
Par petites étapes, en relançant les tests à chaque étape, et uniquement dans le périmètre du ticket :
- noms révélateurs d'intention, fonctions courtes à un seul niveau d'abstraction ;
- une responsabilité par classe ou composant (SRP), dépendances vers des abstractions (DIP) ;
- objets valeur à la place des primitives pour les concepts métier ;
- suppression des duplications de connaissance, du code mort, des nombres magiques ;
- retrait de toute abstraction devenue inutile (YAGNI).
Refactoring et changement de comportement dans des commits séparés (`refactor(...)`).

## 7. Vérifier localement
- Toute la suite de tests du périmètre touché, le test Spring Modulith et le linter.
- Playwright si un parcours critique est touché.
- Relire son propre diff **avec la checklist du skill `relire-pr`**, en particulier la section
  « Conception et clean code » : code mort, `TODO`, journaux de contenu, secrets, sur-ingénierie.

## 8. Ouvrir la PR
- `git push -u origin <branche>`, puis `gh pr create` avec :
  - titre au format Conventional Commits ;
  - `Closes #<n>` ;
  - résumé de ce qui a été fait ;
  - **choix de conception** : répartition des responsabilités, pattern utilisé et pourquoi (ou pourquoi aucun) ;
  - liste des tests ajoutés, avec le critère couvert par chacun ;
  - points d'attention pour le relecteur et l'humain ;
  - **« 📚 À retenir »** : 2 à 4 points sur les notions du ticket (techno, sécurité, pratique d'agent),
    et mise à jour de `docs/apprentissage/` si une notion nouvelle a été expliquée ;
  - captures d'écran pour un ticket front.
- Passer le ticket en **En revue**.

## 9. Après la revue
- Si le relecteur demande des changements : les traiter dans le même worktree, pousser, répondre à chaque commentaire.
- Ne jamais fusionner. Après la fusion par l'humain : `git worktree remove ../ephemere-<n>`.
