# Éphémère

> Parle à un humain. Pas à une IA.

Éphémère est une application de discussion **éphémère et anonyme** entre deux inconnus.
Une personne lance un sujet (une actualité, quelque chose de personnel, ou juste l'envie de parler),
un vrai humain la rejoint, et ils discutent le temps d'une veillée. Puis la conversation disparaît.

Dans un monde où les IA deviennent nos confidentes, Éphémère défend une idée simple :
rien ne remplace l'avis, le vécu et l'écoute d'un autre être humain.

## Principes
- **Humain :** aucune IA dans les conversations, aucune donnée de conversation envoyée à un tiers.
- **Éphémère :** les messages vivent en mémoire et disparaissent à la fin de la discussion.
- **Anonyme :** seuls l'âge, le sexe et le département s'affichent, et seulement si tu le souhaites.
- **Sûr :** filtre local, signalement, modération humaine, numéros d'aide toujours accessibles (3114).
- **Le soir :** ouvert de 18h à 2h.

## Statut
🧭 Phase de cadrage terminée. Développement à venir.

## Documentation
- [Spécification produit](SPEC.md)
- [Registre des décisions](docs/decisions.md)
- [Décisions d'architecture (ADR)](docs/adr/)
- [Conventions pour les agents](CLAUDE.md)

## Stack
Java 25 · Spring Boot 4.2 · Spring Modulith · WebSocket/STOMP · PostgreSQL · Redis · Angular 22 (PWA) · Docker · GitHub Actions

## Construit par des agents, sous contrôle humain
Ce projet est développé par une équipe d'agents IA (Claude Code), qui travaillent en parallèle
dans des worktrees git :

| | Agent | Rôle |
|---|---|---|
| 🧭 | **Orée** | Product Owner : rédige les tickets |
| 🌳 | **Racine** | Développeur back-end (Java/Spring) et gardien du contrat d'API |
| 🍃 | **Canopée** | Développeur front-end (Angular) |
| 🦉 | **Hulotte** | Relecteur automatique, au regard neuf, sur chaque PR |
| 🔥 | **Braise** | Livraison : versions et mises en production |

Un humain valide chaque ticket, chaque fusion et chaque mise en production.

*L'IA au service du lien humain, pas à sa place.*
