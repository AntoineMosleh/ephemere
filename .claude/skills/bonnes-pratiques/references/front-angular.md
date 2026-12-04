# Bonnes pratiques front : Angular 22

## Organisation

```
src/app/
├── core/            services transverses : session, WebSocket, notifications, intercepteurs
├── shared/          composants de présentation réutilisables, pipes, directives
├── features/
│   ├── board/       mur d'appels
│   ├── call/        création d'un appel
│   ├── conversation/
│   ├── account/
│   └── admin/
└── api/             client généré depuis le contrat (ne jamais modifier)
```

Noms de fichiers et de classes **sans suffixe de rôle** (`call-board.ts`, classe `CallBoard`), sauf `.model.ts` et `.spec.ts`.

Une feature n'importe pas une autre feature. Ce qui est partagé va dans `shared/` ou `core/`.

## Composants
- **Standalone**, `ChangeDetectionStrategy.OnPush`, et **signals** pour l'état
  (`signal`, `computed`, `input()`, `output()`).
- **Conteneur / présentation :** un composant conteneur (page) récupère les données et gère les actions ;
  les composants de présentation reçoivent des entrées et émettent des événements, sans service injecté.
- Aucune logique dans les templates : pas d'appel de méthode coûteux, des `computed` à la place.
- Nouveau flux de contrôle (`@if`, `@for` avec `track`, `@switch`).
- Un composant = une responsabilité. Au-delà d'environ 150 lignes de TypeScript, découper.

## État et services
- L'état d'une feature vit dans un **service avec signals** (store léger), exposé en lecture seule
  (`asReadonly()`), modifié par des méthodes nommées par intention (`requestExtension()`).
- Pas de bibliothèque de gestion d'état tant que les signals suffisent (YAGNI).
- RxJS pour les flux asynchrones (WebSocket, HTTP), converti en signals à la frontière (`toSignal`).
  Pas d'abonnement manuel sans désabonnement (`takeUntilDestroyed`).
- Injection avec `inject()`.

## Principes appliqués
- **S :** un service par responsabilité (`ConversationSocket` ≠ `ConversationStore` ≠ `NotificationService`).
- **D :** les composants dépendent de services abstraits par leur API publique ; le transport (STOMP) reste dans `core/`.
- **Adapter :** le client généré est enveloppé par un service de feature si une transformation est nécessaire ;
  les composants ne manipulent jamais directement des détails de transport.

## Typage et qualité
- TypeScript `strict`, aucun `any` (utiliser `unknown` puis affiner).
- Types issus du contrat généré ; types d'affichage dérivés si besoin, jamais redéfinis à la main.
- ESLint (règles Angular) sans avertissement.

## Interface
- Angular Material avec le thème du projet ; couleurs, espacements et typographies uniquement via les jetons de design.
- Mobile d'abord, accessibilité WCAG AA, `aria-live` pour les messages entrants.
- Textes en français, tutoiement.

## Confidentialité
- Contenu des messages uniquement en mémoire (signal du store de la discussion), effacé à la fin.
- Jamais dans `localStorage`, `sessionStorage`, IndexedDB, le cache du service worker ou la console.

## Tests
- Composants de présentation : tests d'entrées et de sorties, sans dépendance.
- Stores et services : tests de comportement avec doubles pour le transport.
- Parcours critiques : Playwright, sélecteurs par rôle et libellé accessibles (`getByRole`), pas par classe CSS.
