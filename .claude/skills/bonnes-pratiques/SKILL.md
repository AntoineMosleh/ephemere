---
name: bonnes-pratiques
description: Référentiel de craftsmanship d'Éphémère (clean code, SOLID, clean architecture appliquée avec pragmatisme, design patterns utiles au projet, tests propres, langage métier). À charger par dev-back, dev-front et relecteur avant d'écrire ou de relire du code.
---

# Bonnes pratiques de développement

Ce référentiel s'applique à **tout** le code d'Éphémère. Détails par technologie :
- back Java/Spring : [references/back-java.md](references/back-java.md) ;
- front Angular : [references/front-angular.md](references/front-angular.md).

Principe directeur : **le code le plus simple qui exprime clairement le métier et reste facile à changer.**
Les principes ci-dessous servent cet objectif. Ce ne sont pas des fins en soi.

## 1. Langage métier (ubiquitous language)

Le code est écrit **en anglais**, avec un vocabulaire métier unique, identique dans le contrat,
le back, le front et les tests :

| Français (SPEC) | Code | Remarque |
|---|---|---|
| Appel | `Call` | |
| Catégorie | `Category` | Suggestion ou texte libre, 50 caractères maximum |
| Public d'un appel | `Audience` | Jamais exposé sur le mur |
| Lanceur | `initiator` | |
| Rejoignant | `joiner` | |
| Mur | `Board` | |
| Discussion | `Conversation` | Module `chat` |
| Message | `Message` | |
| Prolongation | `Extension` | |
| Créneau (18h–2h) | `OpeningHours` | |
| Soirée | `Evening` | |
| Signalement | `Report` | |
| Suspension, bannissement | `Suspension`, `Ban` | |
| Filtre | `MessageFilter` | |
| Détresse | `Distress` | |

Un nouveau concept métier est d'abord ajouté à ce tableau, dans la même PR.

## 2. Clean code

- **Noms révélateurs d'intention :** `expiresAt`, `canBeJoinedBy(user)`, pas `d`, `flag`, `data`, `manager`, `helper`.
- **Fonctions courtes, une seule chose, un seul niveau d'abstraction.** Peu de paramètres (3 au plus) ;
  au-delà, un objet paramètre.
- **Pas d'argument booléen** qui change le comportement : deux méthodes nommées valent mieux.
- **Séparer commande et requête :** une méthode modifie un état *ou* renvoie une information, pas les deux.
- **Immutabilité par défaut :** objets valeur immuables, collections non modifiables exposées.
- **Pas de `null` qui circule :** `Optional` en retour, valeurs par défaut explicites, validation aux frontières.
- **Erreurs explicites :** exceptions métier nommées (`CallAlreadyJoinedException`) plutôt que des codes
  ou des `RuntimeException` génériques. Ne jamais avaler une exception.
- **Loi de Déméter :** pas de `a.getB().getC().doSomething()`. Demander, ne pas fouiller (*Tell, don't ask*).
- **Commentaires :** ils expliquent le **pourquoi**, jamais le **quoi**. Un commentaire qui explique le quoi
  signale un nom ou une extraction manquants. Pas de code commenté.
- **Pas de nombres ni de chaînes magiques :** constantes nommées ou configuration (`45 min`, `30 min`, `18h`, `2h`).
- **Règle du boy-scout, limitée au périmètre :** on laisse le code touché plus propre, sans refactoriser hors du ticket.
- **KISS et YAGNI :** pas d'abstraction, de paramètre ou d'extension « pour plus tard ».
- **DRY avec discernement :** on factorise une **connaissance** dupliquée, pas deux bouts de code qui se ressemblent
  par hasard. Règle de trois avant d'extraire une abstraction.

## 3. SOLID, appliqué au projet

| Principe | Ce que ça veut dire ici | Signal d'alerte |
|---|---|---|
| **S** : responsabilité unique | Une classe a une seule raison de changer. `ConversationService` orchestre, `ExtensionPolicy` décide, `ConversationRepository` stocke. | Classe de plus de 200 lignes, nom en `Manager` ou `Utils`, méthode de plus de 20 lignes |
| **O** : ouvert/fermé | Ajouter une catégorie au filtre = ajouter une règle, sans modifier les autres. | `switch` ou `if/else` qui grossit à chaque nouveau cas |
| **L** : substitution de Liskov | Toute implémentation d'un port respecte son contrat (par exemple les adaptateurs d'envoi d'e-mail). | Implémentation qui lève `UnsupportedOperationException` ou ignore un paramètre |
| **I** : ségrégation des interfaces | Petites interfaces ciblées (`MagicLinkSender`), pas une interface fourre-tout. | Implémentations vides pour satisfaire une interface |
| **D** : inversion des dépendances | Le domaine dépend d'abstractions qu'il définit (`Clock`, `KeywordSource`, `MagicLinkSender`) ; l'infrastructure les implémente. | `import org.springframework…` ou un client technique dans une classe de domaine |

## 4. Clean architecture, avec pragmatisme (ADR 0001, décision A7)

Éphémère applique la **règle de dépendance** de la clean architecture **là où vivent les règles métier**,
et des couches simples ailleurs. C'est une décision validée : ne pas généraliser l'hexagonal à tout le projet.

**Modules à règles** (filtre, cycle de vie d'une discussion, créneau et expiration, sanctions) :

```
web / messaging  ──►  application (cas d'usage)  ──►  domain (pur)
        infrastructure (JPA, Redis, e-mail)  ──implémente──►  ports définis par domain/application
```

- `domain` : entités, objets valeur, politiques, événements. **Aucune dépendance** à Spring, JPA, Redis
  ou au web. Testable en millisecondes, sans contexte Spring.
- `application` : un cas d'usage = une classe ou une méthode clairement nommée
  (`RequestExtension`, `ReportConversation`). Orchestre le domaine et les ports, gère les transactions.
- `infrastructure` : adaptateurs (repositories, Redis, e-mail, horloge).
- Les dépendances pointent **toujours vers le domaine**.

**Modules CRUD simples** (profil, back-office de consultation) : `web` → `service` → `repository`,
sans ports artificiels.

**Dans tous les cas :**
- Les entités JPA ne sortent pas de leur module, et ne sont jamais exposées par l'API (DTO générés du contrat).
- Pas de logique métier dans les contrôleurs, les listeners STOMP ou les templates.
- Les modules communiquent par API publique ou par événements (Spring Modulith).

## 5. Design patterns utiles au projet

À utiliser **quand le problème se présente**, jamais par anticipation :

| Pattern | Où dans Éphémère |
|---|---|
| **Chain of Responsibility / Strategy** | Le filtre de messages : chaque règle (`ContactInfoRule`, `LinkRule`, `InsultRule`, `DistressRule`) implémente `FilterRule` ; le `MessageFilter` les compose. |
| **State** | Cycle de vie d'une discussion (`ACTIVE`, `EXTENSION_PENDING`, `ENDED`, `REPORTED`) : transitions autorisées centralisées, transition interdite = erreur métier. Une `enum` avec méthodes de transition suffit souvent. |
| **Value Object** | `Age`, `Department`, `Pseudonym`, `Topic`, `OpeningHours`, `Duration` métier : validation à la construction, immuables (`record`). |
| **Policy / Specification** | Règles de décision isolées et testables : `CanJoinCallPolicy`, `ExtensionPolicy`, `SuspensionPolicy`. |
| **Domain Events / Observer** | `ConversationEnded`, `ConversationReported`, `UserSuspended`, publiés par un module, écoutés par d'autres (Spring Modulith). |
| **Adapter (ports et adaptateurs)** | Envoi d'e-mail, source des mots-clés, stockage éphémère Redis. |
| **Factory** | Création d'une `Conversation` à partir d'un `Call` rejoint (invariants garantis à la création). |
| **Builder (tests)** | *Test data builders* (`aCall().openedAt(...).build()`) pour des tests lisibles. |

**Anti-patterns à refuser :** god class, service anémique qui contient toute la logique pendant que les
entités ne sont que des sacs de getters/setters (dans les modules à règles), singleton maison, héritage
pour réutiliser du code (préférer la composition), pattern ajouté sans problème à résoudre.

## 6. Tests propres

- **Structure Arrange / Act / Assert** (ou *Given / When / Then*), visible.
- **Un comportement par test**, nom qui décrit le comportement :
  `should_refuse_extension_when_only_one_participant_accepts`.
- **Tester le comportement, pas l'implémentation :** pas d'assertion sur des méthodes privées ou l'ordre des appels internes.
- **Mocks avec parcimonie :** on remplace les frontières (ports, horloge), pas les objets du domaine.
  Une `Clock` fixe plutôt qu'un mock de date.
- **Données de test via des builders**, pas de copier-coller de fixtures.
- Les tests sont du code de production : mêmes exigences de lisibilité.

## 7. Refactoring

- On ne refactorise **qu'au vert**, par petites étapes, en relançant les tests à chaque étape.
- Refactoring et changement de comportement ne se mélangent pas dans un même commit.
- Odeurs à traiter en priorité : duplication de connaissance, méthode longue, classe trop grosse,
  *feature envy*, obsession des primitives (un `String` pour un e-mail ou un département), longue liste de paramètres.
