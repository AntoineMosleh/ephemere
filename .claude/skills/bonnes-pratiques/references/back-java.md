# Bonnes pratiques back : Java 25 et Spring Boot 4

## Structure d'un module à règles (exemple `chat`)

```
fr.ephemere.chat
├── ChatApi.java                  API publique du module (seul point d'entrée pour les autres modules)
├── domain/                       pur Java, aucune annotation Spring/JPA
│   ├── Conversation.java         agrégat : invariants et transitions d'état
│   ├── ConversationStatus.java
│   ├── ExtensionPolicy.java
│   └── event/ConversationEnded.java
├── application/
│   ├── RequestExtension.java     cas d'usage
│   └── port/EphemeralMessageStore.java
├── infrastructure/
│   ├── redis/RedisEphemeralMessageStore.java
│   └── persistence/…
└── web/
    └── ConversationStompController.java
```

Un module CRUD simple garde `web/`, `service/`, `repository/`.

## Java moderne
- `record` pour les objets valeur, les DTO internes et les événements.
- `sealed` interfaces et `switch` avec *pattern matching* pour les résultats métier fermés
  (par exemple `FilterResult` = `Allowed | Blocked(reason) | AllowedWithDistressHint`).
- `var` seulement quand le type est évident à la lecture.
- `Optional` en retour uniquement, jamais en paramètre ni en champ.
- Collections immuables (`List.of`, `List.copyOf`) aux frontières.
- Virtual threads activés : pas de pool de threads maison, pas de `synchronized` autour d'une I/O
  (préférer `ReentrantLock` si un verrou est nécessaire).

## Spring
- **Injection par constructeur uniquement**, champs `final`. Jamais `@Autowired` sur un champ.
- Une classe `@Service` par cas d'usage ou par responsabilité claire, pas de `XxxService` fourre-tout.
- `@Transactional` sur la couche application, jamais sur le domaine ni le contrôleur.
- `@ConfigurationProperties` typées et validées (`@Validated`) pour les durées, le créneau et les limites.
  Jamais de `@Value` dispersés.
- Contrôleurs fins : ils traduisent (DTO ↔ commande), délèguent, et c'est tout.
- Gestion d'erreurs centralisée (`@RestControllerAdvice`) avec `ProblemDetail` (RFC 9457).
  Les messages d'erreur ne contiennent **jamais** de contenu de message utilisateur.
- Événements entre modules : `@ApplicationModuleListener` (Spring Modulith), pas d'appel direct à un service interne d'un autre module.
- Le temps : `Clock` injectée, fuseau `Europe/Paris` explicite pour le créneau.

## Persistance
- Entités JPA dans `infrastructure`, séparées du modèle de domaine dans les modules à règles
  (un mapper simple suffit). Dans les modules CRUD, l'entité peut servir de modèle.
- Pas d'`EAGER`, attention aux N+1 (requêtes dédiées, projections).
- Migrations Flyway versionnées, jamais modifiées une fois fusionnées.
- Redis : clés préfixées par module (`chat:conversation:{id}:messages`), TTL systématique, suppression explicite.

## Sécurité
- Valider toutes les entrées aux frontières (Bean Validation sur les DTO générés, et dans les objets valeur).
- Autorisation vérifiée côté serveur pour chaque requête et chaque destination STOMP.
- Aucun contenu de message dans les journaux : journaliser des identifiants et des événements, jamais des textes.

## Tests
- Domaine : tests unitaires purs, sans Spring.
- Application : tests avec ports remplacés par des doubles simples (faux en mémoire plutôt que mocks quand c'est plus lisible).
- Infrastructure et web : `@SpringBootTest` ou tranches (`@WebMvcTest`, `@DataJpaTest`) avec Testcontainers.
- Architecture : `ApplicationModules.of(EphemereApplication.class).verify()`.
