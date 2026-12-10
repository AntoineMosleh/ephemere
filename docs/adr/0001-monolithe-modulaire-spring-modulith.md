# ADR 0001 : Monolithe modulaire avec Spring Modulith

- **Statut :** accepté ; la section « Organisation interne » (A7) est remplacée par l'ADR 0016
- **Date :** 2026-12-01
- **Décisions liées :** A1, A7

## Contexte
Éphémère vise quelques dizaines d'utilisateurs simultanés. Le code est écrit par plusieurs agents IA
travaillant en parallèle, chacun dans son worktree. Il faut limiter les conflits et garder un
déploiement simple.

## Options
1. **Monolithe modulaire** : une seule application Spring Boot, découpée en modules aux frontières vérifiées.
2. **Microservices** : API, chat temps réel et modération séparés.

## Décision
**Monolithe modulaire**, vérifié par **Spring Modulith**.

Modules (packages de premier niveau sous `fr.ephemere`) :

| Module | Responsabilité |
|---|---|
| `identity` | Comptes, lien magique, profil facultatif, sessions, suppression de compte |
| `calls` | Appels, mur, créneau horaire, expiration, reproposition |
| `chat` | Discussions en temps réel, durée, prolongations, fin, messages éphémères |
| `moderation` | Filtre local, signalements, suspensions, sanctions |
| `admin` | Back-office de modération |
| `shared` | Types transverses minimaux (horloge, identifiants). À garder petit. |

Organisation interne (A7) : la **règle de dépendance** de la clean architecture s'applique
**uniquement là où se trouvent de vraies règles métier** :
- le filtre de modération (`moderation`) ;
- le cycle de vie d'une discussion : début, prolongation, fin, signalement (`chat`) ;
- le créneau horaire et l'expiration des appels (`calls`) ;
- les règles de sanction et les garde-fous anti-abus (`moderation`).

Ces parties sont organisées en `domain` (pur : sans Spring, JPA, Redis ni I/O), `application`
(cas d'usage et ports), `infrastructure` (adaptateurs) et `web`. Les dépendances pointent vers le domaine.

Les parties sans règle notable (profil, consultation du back-office) gardent des **couches simples**
(`web`, `service`, `repository`), sans ports artificiels. Une architecture hexagonale généralisée
a été écartée (trop de code de liaison pour un gain faible).

Les pratiques de code associées (clean code, SOLID, patterns) sont décrites dans le skill
`.claude/skills/bonnes-pratiques/`.

Les modules communiquent par **API publique** (package racine du module) ou par **événements**
applicatifs Spring Modulith. On n'accède jamais aux packages internes d'un autre module.

## Conséquences
- (+) Un seul déploiement, une seule base, une seule configuration.
- (+) Un test Spring Modulith (`ApplicationModules.verify()`) casse la CI si une frontière est violée.
- (+) Chaque module est un territoire clair pour les agents.
- (−) Une panne grave touche toute l'application. C'est acceptable à cette échelle.
- Si un jour le chat doit passer à l'échelle séparément, l'extraction du module `chat` reste possible.
