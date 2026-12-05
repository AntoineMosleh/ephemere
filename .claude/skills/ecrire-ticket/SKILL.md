---
name: ecrire-ticket
description: Rédige un ticket GitHub Éphémère complet (user story, critères Étant donné/Quand/Alors, module, rôle, tests attendus, dépendances) et le crée dans la colonne Backlog. À utiliser par le PO pour toute nouvelle fonctionnalité ou correction.
---

# Écrire un ticket

## 1. Préparer
- Relis la section concernée de `SPEC.md`, les ADR liés et la maquette (`docs/design/`) s'il s'agit d'interface.
- Vérifie qu'aucun ticket ouvert ne couvre déjà le besoin : `gh issue list --search "<mots-clés>"`.
- Si le besoin touche l'API, prévois **d'abord un ticket `contrat`**.

## 2. Rédiger avec ce modèle

```markdown
## User story
En tant que <rôle>, je veux <action> afin de <bénéfice>.

## Contexte
<Lien vers la section de SPEC.md, les ADR et la maquette.>

## Critères d'acceptation
- [ ] **Étant donné** <contexte> **quand** <action> **alors** <résultat observable>
- [ ] … (inclure les cas limites : créneau 18h–2h, expiration, une seule activité, suspension…)

## Tests attendus
- Unitaires : <règles à couvrir>
- Intégration : <ce qui touche PostgreSQL, Redis ou le WebSocket>
- Playwright : <parcours concerné, le cas échéant>

## Confidentialité et sécurité
<Données manipulées. Confirmer qu'aucun contenu de message n'est persisté ni journalisé.>

## Notions abordées
<Technologies ou pratiques que ce ticket fera découvrir à l'humain (pour la section « 📚 À retenir »).>

## Hors périmètre
<Ce que ce ticket ne fait pas.>

## Dépendances
Bloqué par #<n> (le cas échéant).

## Questions pour l'humain
<Uniquement si la SPEC est muette ou ambiguë. Sinon, supprimer la section.>
```

## 3. Créer
- Titre court à l'impératif : `[chat] Demander une prolongation de 30 minutes`.
- Jalon : le lot du ticket, `--milestone "Lot 1 — Fondations"`, `"Lot 2 — Cœur de la veillée"` ou
  `"Lot 3 — Sûreté et ouverture"`. On n'écrit que les tickets du lot en cours, sauf demande de l'humain.
- Étiquettes : un module (`identity`, `calls`, `chat`, `moderation`, `admin`, `infra`), un rôle
  (`contrat`, `back`, `front`) et un type (`feature`, `bug`, `chore`).
- Créer avec `gh issue create`, puis l'ajouter au tableau [Éphémère](https://github.com/users/AntoineMosleh/projects/2) :
  `gh project item-add 2 --owner AntoineMosleh --url <url du ticket>`, et régler son statut sur **Backlog**
  (`gh project item-edit`, champ « Status »).
- **Ne jamais** le passer en « Prêt ».

## 4. Rendre compte
Liste les tickets créés (numéro, titre, dépendances) et les questions ouvertes pour l'humain.
