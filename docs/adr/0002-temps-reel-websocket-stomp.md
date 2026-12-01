# ADR 0002 : Temps réel par WebSocket et STOMP

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** A2

## Contexte
Une discussion échange des messages et des événements dans les deux sens : messages, indicateur
« est en train d'écrire », demande et acceptation de prolongation, fin, signalement, temps restant.

## Options
1. **WebSocket avec STOMP** (Spring Messaging).
2. **Server-Sent Events** pour recevoir, **HTTP POST** pour envoyer.

## Décision
**WebSocket et STOMP**, avec le *simple broker* en mémoire de Spring (une seule instance en V1).

- Authentification au handshake par le **cookie de session** (ADR 0004), vérifiée par Spring Security.
- Les destinations sont décrites dans le contrat **AsyncAPI** (ADR 0005).
- Un participant ne peut s'abonner qu'aux destinations de **sa** discussion. C'est vérifié côté serveur.
- Chaque message entrant passe par le **filtre de modération** (ADR 0008) avant d'être relayé.
- Le client Angular gère la **reconnexion** et récupère l'historique de la discussion en cours (stocké dans Redis, ADR 0003).
- Caddy relaie les connexions WebSocket nativement (ADR 0012).

## Conséquences
- (+) Canal unique et bidirectionnel, standard pour un chat, bien intégré à Spring Security.
- (−) La reconnexion et les déconnexions réseau sur mobile sont à gérer et à tester (Playwright).
- Passage à plusieurs instances possible plus tard via un relais de broker (Redis ou broker STOMP externe).
