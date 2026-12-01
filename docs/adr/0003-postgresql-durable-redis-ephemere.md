# ADR 0003 : PostgreSQL pour ce qui dure, Redis pour l'éphémère

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** A3, S2, T3

## Contexte
La promesse publique est : « on ne garde jamais vos conversations ». Il faut pourtant permettre la
reconnexion en cours de discussion, figer les preuves en cas de signalement et survivre à un
redémarrage de l'application en pleine soirée.

## Options
1. **PostgreSQL seul**, messages dans la mémoire de la JVM.
2. **PostgreSQL et Redis**, messages dans Redis sans persistance.

## Décision
**PostgreSQL et Redis.**

| Stockage | Contenu |
|---|---|
| **PostgreSQL** | Comptes, appels, signalements, sanctions, journal d'identification, messages des discussions signalées (chiffrés, 30 jours maximum) |
| **Redis** | Messages et état des discussions en cours, sessions (ADR 0004), compteurs de limitation de fréquence |

Règles impératives :
- Redis tourne **sans aucune persistance sur disque** : `save ""` et `appendonly no`.
- Les clés d'une discussion portent une **expiration** de sécurité, et sont **supprimées explicitement** à la fin de la discussion.
- **Aucun contenu de message n'est jamais écrit dans PostgreSQL**, sauf la copie chiffrée d'une discussion signalée.
- **Aucun contenu de message n'est jamais écrit dans les journaux applicatifs.**
- Le schéma PostgreSQL évolue uniquement par migrations **Flyway**.

## Conséquences
- (+) Les discussions survivent à un redémarrage de l'application. Un correctif peut être déployé en pleine soirée.
- (+) La promesse « rien sur disque » est vérifiable dans la configuration.
- (−) Un redémarrage de **Redis** efface les discussions en cours. C'est accepté et cohérent avec l'éphémère.
- (−) Un conteneur de plus à exploiter.
