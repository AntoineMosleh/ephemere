# ADR 0005 : Le contrat d'abord (OpenAPI et AsyncAPI)

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** A6, G4

## Contexte
Un agent back et un agent front travaillent en parallèle. Sans contrat partagé, le front attend le
back, et les deux dérivent.

## Options
1. **Le contrat d'abord** : on écrit le contrat, puis on génère le code.
2. **Le code d'abord** : on écrit les contrôleurs, puis on génère la documentation (springdoc).

## Décision
**Le contrat d'abord.**

- REST : `contracts/openapi.yaml`.
- WebSocket/STOMP : `contracts/asyncapi.yaml` (destinations, charges utiles, événements).
- Génération :
  - interfaces Java et DTO côté back (OpenAPI Generator, plugin Maven) ;
  - client TypeScript côté front.
- Le **dev back est propriétaire du contrat**. Une PR qui modifie le contrat :
  - est relue par le dev front ;
  - est **fusionnée avant** les tickets back et front qui en dépendent.
- La CI vérifie que l'implémentation respecte le contrat. Un code généré n'est jamais modifié à la main.

## Conséquences
- (+) Le back et le front avancent en parallèle dès la fusion du contrat.
- (+) Le relecteur dispose d'une référence objective.
- (−) Toute modification d'API passe par le contrat, avec un peu de configuration initiale.
