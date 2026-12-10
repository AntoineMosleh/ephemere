# ADR 0013 : Organisation des agents IA

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** G1, G2, G3, G4

## Contexte
Le projet est construit par des agents Claude Code, sous le contrôle d'un humain qui valide les
décisions, les tickets, les fusions et les mises en production. Les agents doivent pouvoir
travailler en parallèle sur des branches différentes.

## Décision
**Rôles** (personas dans `.claude/agents/`) :

| Agent | Nom | Rôle | Lancement | Modèle |
|---|---|---|---|---|
| `po` | 🌊 **Lokhlass** | Écrit les tickets GitHub dans le Backlog | Session manuelle | Haiku 5.5 |
| `dev-back` | 🪨 **Onix** | Développe les tickets back, **propriétaire du contrat d'API** | Session manuelle, worktree dédié | Opus 5.5 |
| `dev-front` | 💠 **Porygon** | Développe les tickets front | Session manuelle, worktree dédié | Opus 5.5 |
| `relecteur` | 🔮 **Alakazam** | Relit chaque PR, avec un contexte vierge | **Automatique** (GitHub Actions), ou manuel en local | Opus 5.5 |
| `deployeur` | 🐉 **Dracolosse** | Prépare la version et lance le déploiement | Session manuelle | Haiku 5.5 |

**Modèles** (décidé le 2026-12-05) : Opus 5.5 pour le code et la relecture, qui portent la qualité et la sécurité ;
Haiku 5.5 pour les tickets et la livraison, relus ou approuvés par l'humain. Le modèle est déclaré dans l'en-tête
de chaque persona (`model: opus` ou `model: haiku`). Il s'applique quand l'agent est lancé **comme sous-agent** ;
dans une session ouverte à la main, choisir le même modèle dans l'application. Pour Alakazam dans GitHub Actions,
le workflow fixe le modèle avec l'option `--model claude-opus-5-5`.

Chaque agent signe ses tickets, PR, revues et comptes rendus (par exemple `— 🔮 Alakazam (relecteur)`),
pour qu'on sache qui a fait quoi dans l'historique public du dépôt.

**Procédures** (skills dans `.claude/skills/`) : `ecrire-ticket`, `prendre-ticket`, `relire-pr`,
`preparer-version`, `rediger-adr`, et le référentiel `bonnes-pratiques` (clean code, SOLID,
clean architecture pragmatique, design patterns, tests propres), commun aux développeurs et au relecteur.

**Flux d'un ticket** (tableau GitHub Projects [Éphémère](https://github.com/users/AntoineMosleh/projects/2), champ « Status ») :

```
Backlog ──(validation humaine)──► Prêt ──► En cours ──► En revue ──► Terminé
  PO écrit                         dev prend   PR ouverte   CI ✅ + relecteur ✅
                                                            + validation humaine + squash merge
```

**Règles :**
- Seul l'humain fait passer un ticket de Backlog à Prêt (G2) et fusionne une PR (G3).
- Le **verdict du relecteur** (« approuvé » ou « changements demandés ») est un **contrôle bloquant**.
  En cas de refus, l'humain relance la session du développeur concerné.
- Les tickets portent une étiquette de module et de rôle (`back`, `front`, `contrat`).
  Un ticket de contrat est fusionné avant les tickets qui en dépendent.
- Un développeur = un worktree = une branche = un ticket à la fois.
- **Relecteur automatisé :**
  - [claude-code-action](https://github.com/anthropics/claude-code-action), authentifié par le jeton
    d'abonnement (`claude setup-token`, secret `CLAUDE_CODE_OAUTH_TOKEN`) ;
  - déclenché sur `pull_request`, **uniquement pour les branches du dépôt** (jamais depuis un fork,
    jamais via `pull_request_target`) ;
  - permissions en **lecture** sur le code, écriture limitée aux commentaires et revues ;
    aucun secret de production.
- Démarrage : PO, dev back et relecteur. Le dev front démarre dès que le contrat initial et les
  maquettes sont validés. Le déployeur intervient à la première mise en ligne.

## Conséquences
- (+) Parallélisme réel grâce aux worktrees et au contrat d'abord.
- (+) L'humain garde la main sur les points de décision, sans relire ce que la CI et le relecteur ont déjà vérifié.
- (−) L'orchestration reste manuelle : rien n'avance quand l'humain est absent. C'est voulu en V1.
- Le workflow GitHub du relecteur est un **ticket d'infrastructure** à réaliser en premier.
