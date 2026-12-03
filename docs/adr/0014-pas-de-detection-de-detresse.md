# ADR 0014 : Pas de détection de détresse ni d'orientation dans l'application

- **Statut :** accepté
- **Date :** 2026-12-03
- **Décisions liées :** P3, S6 (remplace la partie « Détresse » de l'ADR 0008)

## Contexte
Éphémère est un lieu de discussion. Les encarts, liens et pages d'aide prévus risquaient de le présenter
comme un service pour personnes en crise, et de lui prêter un rôle qu'il n'assume pas.

## Options
1. **Détecter la détresse et orienter** vers des numéros pendant la discussion.
2. **Un seul encart 3114 sur la page d'accueil**, rien ailleurs.

## Décision
**Un seul encart 3114 sur la page d'accueil.** Le filtre n'a pas de catégorie « détresse ». Aucun numéro ni
lien d'inquiétude n'apparaît sur le mur, en discussion, au signalement, à la fin ou dans le compte.

## Conséquences
- (+) Positionnement clair, interface plus simple, moins de faux positifs.
- (−) Une personne qui va mal pendant une discussion ne voit aucune ressource.
- (−) Une personne déjà connectée peut ne plus passer par l'accueil, et donc ne plus voir l'encart.
- À faire confirmer par le juriste lors de la relecture prévue avant ouverture.
