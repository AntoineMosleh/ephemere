# ADR 0008 : Modération locale, sans IA, et modération humaine

- **Statut :** accepté ; la détection de détresse est remplacée par l'ADR 0014
- **Date :** 2026-12-01
- **Décisions liées :** P4, S5, S6, S7, S9

## Contexte
Le manifeste d'Éphémère oppose le lien humain aux IA confidentes. Envoyer les messages à une IA ou
à un tiers serait contradictoire, et ferait sortir des données sensibles (RGPD, article 9).
La plateforme met pourtant en relation des inconnus : la modération doit être réelle et rapide.

## Options
1. **Analyse IA de chaque message en temps réel.**
2. **IA uniquement sur les signalements.**
3. **Filtre local sans IA, plus modération humaine.**

## Décision
**Filtre local sans IA, plus modération humaine.**

**Filtre** : domaine pur dans le module `moderation`, testé en TDD et par mutation (PIT).
- Catégories détectées : coordonnées (téléphone, e-mail, pseudos de réseaux sociaux, adresses),
  liens, insultes, contenu sexuel, **détresse**.
- Normalisation avant détection : casse, accents, caractères de substitution (`0` pour `o`, espaces insérés…).
- La liste des mots-clés est **chargée depuis la configuration**, **hors du dépôt public**.
  Le dépôt ne contient qu'une liste d'exemple pour les tests.
- **Portée (précisée le 2026-12-03) :** les messages et tous les textes du mur (sujet, description, catégorie libre).
- **Message interdit :** bloqué avant l'envoi, avec un motif affiché à l'auteur. Au 3e blocage dans
  une même discussion, celle-ci est fermée et un signalement automatique est créé.
  Au 3e texte du mur bloqué dans une même soirée, l'application est interdite pendant 1 jour (précisé le 2026-12-03).
- **Détresse :** le message part normalement, et un encart 3114 s'affiche pour l'auteur uniquement.

**Signalements et sanctions :**
- La personne signalée est suspendue jusqu'à 2h dès le premier signalement.
- Toute décision au-delà, hors interdiction automatique d'un jour, est **humaine** : avertissement, suspension de 7 jours, bannissement.
- Chaque décision est motivée (DSA).
- Garde-fous : 2 signalements maximum par compte et par soirée ; les signalements abusifs comptent
  comme des fautes pour leur auteur.

**Robots :** défi de calcul auto-hébergé (de type ALTCHA) à l'inscription et à la création d'un appel,
plus des limites de fréquence dans Redis.

## Conséquences
- (+) Aucune donnée de conversation ne sort du serveur.
- (+) Cohérent avec le manifeste, et défendable au regard du RGPD.
- (−) Faux positifs et contournements possibles : la liste de mots-clés est enrichie au fil de l'eau.
- (−) La modération repose sur un humain disponible. La suspension automatique jusqu'à 2h couvre l'intervalle.
- Une modération assistée par IA pourra être réévaluée, par un nouvel ADR, si un modèle local (hébergé sur le serveur) devient raisonnable.
