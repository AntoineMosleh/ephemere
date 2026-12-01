---
name: preparer-version
description: Prépare et lance une mise en production d'Éphémère (vérifications, version SemVer, changelog, notes de version, tag, workflow de production en attente d'approbation humaine). À utiliser par l'agent deployeur.
---

# Préparer une version

## 1. Vérifier les conditions
- Heure de Paris **en dehors de 18h–2h**. Sinon, s'arrêter, sauf demande explicite de correctif urgent par l'humain.
- `main` verte : `gh run list --branch main --limit 5`.
- La recette tourne sur le SHA à livrer, et son point de santé répond.
- Aucune migration Flyway destructrice non annoncée. Sinon, alerter l'humain.

## 2. Déterminer la version
- Lister les commits depuis le dernier tag : `git log <dernier-tag>..origin/main --oneline`.
- SemVer : `feat` donne une version mineure, `fix` un correctif, `!` ou `BREAKING CHANGE` une version majeure.

## 3. Rédiger
- Mettre à jour `CHANGELOG.md` (sections Ajouts, Corrections, Sécurité).
- Notes de version en français, orientées utilisateur, sans détail technique inutile.

## 4. Publier et lancer
- Ouvrir une PR `chore(release): vX.Y.Z` pour le changelog. L'humain la fusionne.
- Puis : `gh release create vX.Y.Z --notes-file <notes>`.
- Lancer le workflow de production avec l'image du SHA testé en recette.
- Prévenir l'humain que le déploiement **attend son approbation** sur l'environnement `production`.

## 5. Après le déploiement
- Vérifier le statut du workflow et le point de santé public.
- Compte rendu : version, SHA, heure, anomalies.
- En cas d'incident : proposer le redéploiement de l'image précédente. L'humain décide.
