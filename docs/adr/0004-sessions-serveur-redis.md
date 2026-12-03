# ADR 0004 : Lien magique et sessions côté serveur dans Redis

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** P2, A5, S7

## Contexte
Une suspension (dès le premier signalement) doit couper l'accès **immédiatement**, y compris
pendant une discussion. L'inscription doit être simple et sans mot de passe.

## Options
1. **Session côté serveur** dans Redis, cookie de session.
2. **JWT sans état**.

## Décision
- Connexion par **lien magique** envoyé par e-mail : jeton à usage unique, durée de vie courte,
  stocké sous forme d'empreinte.
- **Session côté serveur** stockée dans Redis (Spring Session), cookie `HttpOnly`, `Secure`,
  `SameSite=Strict`.
- Protection CSRF de Spring Security active.
- Compte modérateur : **second facteur** (code ou clé d'accès) en plus du lien magique (précisé le 2026-12-03).
- Une suspension ou un bannissement **invalide toutes les sessions** du compte et ferme ses connexions WebSocket.

## Conséquences
- (+) Révocation immédiate, modèle simple et éprouvé.
- (+) Aucun jeton exploitable stocké dans le navigateur.
- (−) L'authentification dépend de Redis, déjà requis par l'ADR 0003.
- (−) Les JWT sont écartés, y compris pour une future app Android (Capacitor peut conserver les cookies).
