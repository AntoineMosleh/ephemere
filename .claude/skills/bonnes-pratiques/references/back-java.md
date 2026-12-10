# Bonnes pratiques back : Java 25 et Spring Boot 4

## Structure d'un module (exemple `chat`)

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

Tous les modules métier ont cette structure (ADR 0016) ; un module simple a seulement moins de classes. `shared` en est exclu.

## Java moderne (versions 21 à 25)
Employer ce que le langage offre quand cela rend le code plus court ou plus sûr, jamais pour le plaisir
(règle 8 de CLAUDE.md). Avant d'utiliser une API récente, vérifier la documentation officielle (règle 6).
- `record` pour les objets valeur, les DTO internes et les événements.
- `sealed` interfaces, `switch` exhaustif et *record patterns* (21) pour les résultats et états métier fermés
  (par exemple `FilterResult` = `Allowed | Blocked(reason)`). Pas de `default` qui masquerait un cas oublié.
- Collections séquencées (21) : `getFirst()`, `getLast()`, `reversed()` plutôt que des indices.
- Variable inutilisée `_` (22) dans un `catch`, un `switch` ou une lambda dont la valeur n'est pas lue.
- *Gatherers* de flux (24) pour les transformations avec état (fenêtres, regroupements) au lieu de boucles manuelles.
- `ScopedValue` (25) à la place de `ThreadLocal` pour transmettre un contexte : il convient aux threads virtuels.
- Corps de constructeur flexible (25) : valider les arguments avant l'appel à `super(...)` ou `this(...)`.
- Commentaires de documentation en Markdown (`///`, 23) pour les nouveaux commentaires.
- **Interdit sans accord de l'humain** : toute fonctionnalité en préversion (`--enable-preview`), par exemple la
  concurrence structurée (`StructuredTaskScope`) : elle peut changer ou disparaître d'une version à l'autre.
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
- Gestion d'erreurs centralisée (`@RestControllerAdvice`) avec `ProblemDetail` (RFC 9457) : voir « Gestion des erreurs ».
- Événements entre modules : `@ApplicationModuleListener` (Spring Modulith), pas d'appel direct à un service interne d'un autre module.
- Le temps : `Clock` injectée, fuseau `Europe/Paris` explicite pour le créneau.

## Gestion des erreurs
Chaque erreur a le bon code HTTP et se comprend sans lire le code (consigne de l'humain, 2026-12-10).
- Une exception métier par cas, nommée par ce qui s'est passé (`ActivityAlreadyOpen`, `ExtensionAlreadyAccepted`),
  jamais `RuntimeException` ni `Exception` brutes. Elle vit dans le `domain` ou l'`application` du module,
  sans dépendance à Spring ni au web.
- Le web traduit : un `@RestControllerAdvice` convertit chaque exception en `ProblemDetail`. Le contrôleur ne
  fait pas de `try/catch`. Le gestionnaire global de `shared.web` garde le 500 générique.
- Code HTTP juste, par exemple : 400 requête mal formée ou invalide (avec la liste des champs en cause) ; 401 non
  authentifié ; 403 interdit (compte suspendu, rôle insuffisant) ; 404 ressource absente **ou privée d'un autre** (un non-participant à une discussion reçoit 404, jamais 403, pour ne pas révéler qu'elle existe) ;
  409 conflit d'état (activité déjà ouverte, discussion déjà terminée) ; 422 règle métier non respectée (hors
  créneau, texte bloqué par le filtre) ; 429 limite de fréquence (avec `Retry-After`) ; 503 indisponibilité momentanée.
- Corps explicite : `type` (URI stable, décrite dans `contracts/openapi.yaml`), `title` court, `detail` en
  français qui dit **ce qui s'est passé et quoi faire**. Les erreurs possibles de chaque opération sont déclarées
  dans le contrat (contrat d'abord).
- **Explicite pour le client (4xx), opaque pour le serveur (5xx).** Une erreur 5xx répond un message générique ;
  le détail va dans le journal seulement, et jamais un contenu de message, ni dans la réponse ni dans le journal (règle 1). Jamais dans une réponse : contenu de message, pile d'appels, nom de
  classe, requête SQL. Un lien magique répond pareil que l'e-mail existe ou non.
- Jamais de `catch` vide. Une seule journalisation par erreur, au traducteur, pas à chaque couche.
- Un test par exception : code HTTP, `type`, et absence de détail interne.

## Persistance
- Entités JPA dans `infrastructure`, séparées du modèle de domaine dans tous les modules métier
  (un mapper simple suffit).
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
