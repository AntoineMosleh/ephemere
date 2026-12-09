# Angular pour un développeur Java/Spring

Visite guidée du front d'Éphémère tel qu'il est après les tickets #9 (squelette), #10 (thème) et #12 (client
d'API généré), #20 (service worker et chemins du back)
et #15 (tests de bout en bout Playwright), avec le vrai code du dépôt et des comparaisons avec Java et Spring.

> Les extraits datent du 2026-12-09. **Le code fait foi** : en cas d'écart, c'est cette fiche qu'il faut corriger.

## 0. Les outils autour du code

Angular construit une **application qui tourne dans le navigateur**. On l'écrit en **TypeScript** (du JavaScript
typé), que le build traduit en JavaScript, seul langage compris par le navigateur.

| Java/Spring | Front | Rôle |
|---|---|---|
| `pom.xml` | `package.json` | Dépendances et commandes |
| Maven | npm | Télécharge les dépendances, lance les commandes |
| `~/.m2` | `node_modules/` | Dépendances téléchargées |
| (pas d'équivalent courant) | `package-lock.json` | Version exacte de chaque dépendance, même indirecte |
| La JVM | Node.js | Fait tourner les outils de build et de test (pas utilisé dans le navigateur) |
| Configuration des plugins Maven | `angular.json` | Réglages du build (styles, optimisations…) |

```json
"scripts": {
  "start": "ng serve",
  "build": "ng build",
  "test": "ng test",
  "lint": "ng lint",
  "test:build": "ng build && node --test \"tests/*.test.mjs\""
}
```

- `scripts` : des raccourcis, `npm start` lance `ng serve` (≈ `./mvnw spring-boot:run`).
- `ng` : l'outil en ligne de commande d'Angular (construire, tester, générer).
- `dependencies` partent dans l'appli livrée ; `devDependencies` sont les outils (compilateur, Vitest, ESLint),
  comme les scopes `test` ou `provided` de Maven.

## 1. Le chemin d'un affichage

Comme `main()` puis `SpringApplication.run(...)`, mais **dans le navigateur de la personne**.

### `src/index.html`, la seule page HTML

```html
<!doctype html>
<html lang="fr">
  <head>
    <meta charset="utf-8" />
    <title>Éphémère</title>
    <base href="/" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <link rel="icon" type="image/x-icon" href="favicon.ico" />
    <link rel="manifest" href="manifest.webmanifest" />
    <meta name="theme-color" content="#170E1C" />
  </head>
  <body>
    <app-root></app-root>
    <noscript>Active JavaScript pour utiliser Éphémère.</noscript>
  </body>
</html>
```

- Angular fait une **SPA** (Single Page Application) : la page n'est jamais rechargée, Angular remplace son
  contenu en JavaScript.
- `<app-root>` n'est pas du HTML standard : c'est l'emplacement où Angular affiche le composant racine.
- `lang="fr"` sert aux lecteurs d'écran et à la traduction automatique.
- Aucun `<script>` ici : le build ajoute `<script src="main-XXXX.js">`, en fichier séparé, **jamais en ligne**
  (voir la CSP, partie 5).

### `src/main.ts`, l'équivalent du `main()` Java

```ts
import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

bootstrapApplication(App, appConfig)
  .catch((err) => console.error(err));
```

- `import { X } from '...'` : depuis un fichier (`'./app/app'` est `app.ts`) ou un paquet npm (`'@angular/...'`).
- `bootstrapApplication(App, appConfig)` ≈ `SpringApplication.run(App.class, ...)` : crée le conteneur
  d'injection avec `appConfig`, puis affiche `App` dans `<app-root>`.
- Le démarrage renvoie une `Promise` (≈ `CompletableFuture`) ; `.catch` journalise un échec de démarrage.

### `src/app/app.ts`, le composant racine

```ts
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {}
```

Un **composant** est la brique de base : **une classe et son morceau de HTML (son template)**. L'interface est un
arbre de composants.

- `@Component` est un **décorateur**, l'équivalent d'une annotation (`@RestController`).
- `selector: 'app-root'` : la balise qui représente ce composant.
- `templateUrl` : son HTML. `styleUrl` : ses styles, **isolés** à ce composant par Angular.
- `imports` : les composants que le template peut utiliser. C'est le principe **standalone** : plus besoin de
  `NgModule`.
- `export` rend la classe visible depuis les autres fichiers (proche de `public`).

### `src/app/app.html` et `src/app/app.routes.ts`

```html
<router-outlet />
```

```ts
import { Routes } from '@angular/router';

export const routes: Routes = [];
```

- `<router-outlet />` est l'emplacement que le **routeur** remplit avec le composant correspondant à l'URL.
- `routes` est la table URL → composant, l'équivalent des `@GetMapping`, mais côté navigateur. Elle est vide :
  d'où la page vide. Plus tard, par exemple (**illustration, pas du code du dépôt**) :

```ts
export const routes: Routes = [
  { path: '', component: AccueilPage },      // "/"      → AccueilPage
  { path: 'appel', component: AppelPage },   // "/appel" → AppelPage
];
```

```
index.html (<app-root>) → main.ts (bootstrapApplication) → App (app.ts + app.html)
                                    ↑ appConfig                      ↓
                                                      <router-outlet> ← routes
```

## 2. `app.config.ts` : configuration et injection de dépendances

```ts
const formFieldDefaults: MatFormFieldDefaultOptions = { subscriptSizing: 'dynamic' };

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideServiceWorker('ngsw-worker.js', {
      enabled: !isDevMode(),
      registrationStrategy: 'registerWhenStable:30000',
    }),
    { provide: MAT_FORM_FIELD_DEFAULT_OPTIONS, useValue: formFieldDefaults },
  ],
};
```

| Spring | Angular |
|---|---|
| `@Configuration` avec des `@Bean` | `appConfig.providers` |
| Auto-configuration d'un starter, `@EnableXxx` | Une fonction `provideXxx()` qui déclare un lot de « beans » |
| `@Bean @Qualifier("x")` | `{ provide: JETON, useValue: valeur }` |
| Injection par constructeur | `inject(Service)` dans un composant |

- `provideBrowserGlobalErrorListeners()` : les erreurs JavaScript non rattrapées passent par le gestionnaire
  d'erreurs d'Angular (un peu comme un `@ControllerAdvice` global).
- `provideRouter(routes)` : active le routeur.
- `provideServiceWorker(...)` : active le service worker **en production seulement** (en développement, il
  servirait l'ancien code depuis son cache), installé une fois l'appli au repos ou après 30 s.
- `MAT_FORM_FIELD_DEFAULT_OPTIONS` est un **jeton d'injection** de Material (≈ un nom de bean). Chaque champ
  Material le demande au conteneur et s'en sert comme réglage par défaut. `subscriptSizing: 'dynamic'` fait que
  la zone sous un champ prend la taille de son message : l'anneau de focus, qui entoure tout le champ, n'encadre
  plus d'espace vide. Sans le jeton, il faudrait répéter l'attribut sur chaque champ.
- `const x: Type = ...` : une constante typée. En **TypeScript strict**, une faute de frappe dans le nom ou la
  valeur ne compile pas.

## 3. Les tests unitaires (Vitest)

**Vitest** est l'équivalent de JUnit (`npm test`). `describe` ≈ classe de test, `it` ≈ `@Test`,
`beforeEach` ≈ `@BeforeEach`, `expect(...).toEqual(...)` ≈ `assertThat(...)`.

### `src/app/app.spec.ts`

```ts
describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
  });

  it('should render only the router outlet, leaving pages to the routes', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;

    const tagNames = Array.from(root.children, (child) => child.tagName.toLowerCase());

    expect(tagNames).toEqual(['router-outlet']);
  });
});
```

- `TestBed` ≈ `@SpringBootTest` : un mini conteneur d'injection pour le test.
- `createComponent(App)` affiche le composant dans **jsdom**, un faux navigateur.
- `fixture` : `componentInstance` donne la classe, `nativeElement` le HTML produit.
- `async`/`await` : écrire de l'asynchrone comme du séquentiel ; `whenStable()` attend la fin de l'affichage.
- Le test échoue si un écran est mis directement dans `App` au lieu de passer par une route.

### `src/app/app.config.spec.ts`

```ts
@Component({
  imports: [MatFormField, MatInput],
  template: `<mat-form-field><input matInput /></mat-form-field>`,
})
class FieldWithoutMessage {
  readonly field = viewChild.required(MatFormField);
}

describe('appConfig', () => {
  it('should size the space under a field to its message, so the focus ring fits the field', () => {
    TestBed.configureTestingModule({ providers: appConfig.providers });
    const fixture = TestBed.createComponent(FieldWithoutMessage);
    fixture.detectChanges();

    expect(fixture.componentInstance.field().subscriptSizing).toBe('dynamic');
  });
});
```

- Un petit composant de test, avec son template écrit en ligne (`template:`).
- `<mat-form-field>` est le cadre du champ ; `matInput` est une **directive** : un comportement ajouté à un
  élément HTML existant.
- `viewChild.required(MatFormField)` : « donne-moi le `MatFormField` de mon template », sous forme de signal,
  lu en l'appelant : `field()`.
- `providers: appConfig.providers` : le test utilise la **vraie configuration**.
- `detectChanges()` : affiche le composant maintenant.

### Les signals

Pas encore dans le code de production, mais ce sera la base des écrans (**illustration**) :

```ts
@Component({
  selector: 'app-compteur',
  template: `<button (click)="ajouter()">Cliqué {{ compte() }} fois</button>`,
})
export class Compteur {
  readonly compte = signal(0);
  ajouter() { this.compte.update(n => n + 1); }
}
```

- `signal(0)` : une valeur qui **prévient Angular quand elle change**.
- `{{ compte() }}` affiche la valeur ; Angular ne redessine que cet endroit.
- `(click)="ajouter()"` branche un événement HTML sur une méthode.
- C'est ce qui permet les défauts d'Angular 22 : **zoneless** (plus de bibliothèque zone.js qui surveille tout
  le navigateur) et **OnPush** (un composant n'est revérifié que si ses entrées ou ses signals changent).

## 4. Les styles et le thème

**SCSS** est du CSS avec des extras, traduit en CSS au build :
- `@use 'x'` importe un fichier ; `@include fonction(...)` appelle un **mixin**, qui produit des règles CSS.
- `$title-font` est une variable SCSS, **remplacée au build** ; `--accent` est une **variable CSS**, qui existe
  dans le navigateur et se lit avec `var(--accent)`.

### `src/styles/tokens.scss` : la seule source des couleurs

```scss
:root {
  --bg: #170E1C;
  --accent: #F19A83;
  --field-bg: #A69BD8;
  --field-text: #170E1C;
  /* … tous les jetons de docs/design/tokens.md */
}
```

`:root` rend les variables visibles partout. Aucun autre fichier n'écrit de couleur (un test le vérifie) : comme
une valeur dans `application.yml`, elle n'existe qu'à un endroit.

### `src/styles.scss` : brancher Material sur nos jetons

Material 3 lit ses couleurs dans ses propres variables CSS (`--mat-sys-primary`…). On les fait pointer vers les
nôtres :

```scss
@use '@angular/material' as mat;
@use 'styles/tokens';

html {
  color-scheme: dark;

  @include mat.theme(
    (
      color: (primary: mat.$rose-palette, theme-type: dark),
      typography: (plain-family: $text-font, brand-family: $title-font, ...),
      density: 0,
    ),
    $overrides: (
      primary: var(--accent),
      on-primary: var(--on-accent),
      surface: var(--bg),
      on-surface: var(--text),
      ...
    )
  );
```

- `mat.theme` génère les variables `--mat-sys-*` à partir d'une palette de base (`rose`) ; les `$overrides` les
  remplacent par nos jetons. Les rôles sans jeton (secondaire, tertiaire) gardent la base.
- Convention `on-xxx` : `primary` est le fond d'un bouton, `on-primary` le texte posé dessus.

Réglages par composant, **par l'API officielle** (jamais par les classes CSS internes de Material, qui changent
d'une version à l'autre) :

```scss
  @include mat.form-field-overrides(
    (
      filled-container-color: var(--field-bg),
      filled-input-text-color: var(--field-text),
      filled-label-text-color: var(--field-muted),
      filled-error-label-text-color: var(--field-text),
      error-text-color: var(--danger),
      ...
    )
  );
```

Dans un champ en erreur, le texte reste sombre (le `--danger` serait illisible sur la lavande) ; c'est le message
sous le champ, sur le fond nuit, qui porte l'erreur.

Règles globales :

```scss
:focus-visible {
  outline: 3px solid var(--accent);
  outline-offset: 2px;
}

mat-form-field:focus-within {
  outline: 3px solid var(--accent);
  outline-offset: 2px;
}

@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after {
    animation-duration: 0s !important;
    transition-duration: 0s !important;
    ...
  }
}
```

- `:focus-visible` : l'anneau corail n'apparaît qu'à la navigation **au clavier**.
- `:focus-within` : le focus est sur l'`<input>` intérieur, mais l'anneau entoure le champ entier, sur le fond
  nuit (8,7:1). La ligne de focus du champ, elle, touchait la lavande et le fond nuit : aucune couleur ne
  contraste à 3:1 avec les deux.
- `prefers-reduced-motion` : coupe les animations si la personne l'a demandé dans son système.

### Les polices (`angular.json`)

```json
"styles": [
  "@fontsource/im-fell-english/latin-400.css",
  "@fontsource/alegreya-sans/latin-400.css",
  "@fontsource/alegreya-sans/latin-500.css",
  "@fontsource/alegreya-sans/latin-700.css",
  "src/styles.scss"
]
```

Les polices sont des paquets npm, servies par **notre** serveur. Google Fonts aurait reçu l'adresse IP de chaque
visiteur : interdit (règle n° 2, pas de service tiers). `latin-400` : caractères latins (accents, `œ`), graisse
normale.

## 5. Le build de production et la PWA

`ng build` produit `dist/ephemere/browser/` (HTML, JavaScript et CSS minifiés, polices) : l'équivalent du `.jar`.

```json
"optimization": { "scripts": true, "styles": { "minify": true, "inlineCritical": false }, "fonts": true },
"serviceWorker": "ngsw-config.json"
```

- `inlineCritical: false` : par défaut, Angular copie le CSS du premier affichage dans `index.html` avec un
  **script en ligne**. Or la **CSP** (Content Security Policy, un en-tête HTTP) dit au navigateur de n'exécuter
  que les scripts venant de fichiers du site : un script injecté par un pirate (attaque XSS) est alors refusé.
  Autoriser un script en ligne rouvrirait cette porte (ADR 0015). Coût : 1,9 ko.
- `ngsw-config.json` ne met en cache **que les fichiers de l'appli** (`assetGroups`) : aucun `dataGroups`, donc
  aucune réponse d'API sur l'appareil (règle n° 1).

## 6. Les tests sur le build (`tests/*.test.mjs`)

jsdom ne charge pas les styles globaux : le thème et la sécurité sont donc vérifiés sur le **build de
production**, avec le lanceur intégré à Node (`npm run test:build`).

Le contraste est **calculé** avec la formule WCAG (`tests/theme.test.mjs`) :

```js
function relativeLuminance(hex) {
  const channels = [1, 3, 5].map((start) => parseInt(hex.slice(start, start + 2), 16) / 255);
  const [red, green, blue] = channels.map((channel) =>
    channel <= 0.03928 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4,
  );
  return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
}

function contrastRatio(firstHex, secondHex) {
  const [lighter, darker] = [relativeLuminance(firstHex), relativeLuminance(secondHex)].sort((a, b) => b - a);
  return (lighter + 0.05) / (darker + 0.05);
}
```

- La luminance va de 0 à 1 ; le vert pèse le plus, l'œil y étant plus sensible.
- Le rapport va de 1:1 à 21:1. Seuils WCAG AA : 4,5:1 pour le texte, 3:1 pour les contours et le focus.
- Le test retrouve, dans le CSS construit, le jeton derrière chaque couleur d'un champ et vérifie le seuil : si
  un jeton change dans `tokens.md` et que le contraste tombe, il échoue.

Autres garde-fous : aucune couleur littérale hors de `tokens.scss` et `index.html` (la balise `theme-color` est
lue avant le CSS) ; aucun `<script>` en ligne ni attribut `onclick=` dans le `index.html` construit
(`tests/production-build.test.mjs`) ; ESLint interdit `any`, qui désactiverait la vérification de types.

## 7. L'arborescence

```
frontend/
├── package.json, package-lock.json   ← dépendances (≈ pom.xml)
├── angular.json                      ← réglages du build
├── ng-openapi-gen.json               ← génération du client d'API (#12)
├── ngsw-config.json                  ← cache du service worker
├── public/                           ← icônes, manifest.webmanifest
├── src/
│   ├── index.html                    ← l'unique page, avec <app-root>
│   ├── proxy.conf.json               ← /api relayé vers le back en développement (#12)
│   ├── main.ts                       ← démarrage (≈ SpringApplication.run)
│   ├── styles.scss                   ← thème Material et règles globales
│   ├── styles/tokens.scss            ← les couleurs, nulle part ailleurs
│   └── app/
│       ├── api/                      ← client d'API GÉNÉRÉ, non versionné, jamais modifié (#12)
│       ├── app.ts, app.html, app.scss   ← composant racine
│       ├── app.routes.ts             ← table des routes
│       ├── app.config.ts             ← providers (≈ @Configuration)
│       └── *.spec.ts                 ← tests unitaires Vitest
└── tests/*.test.mjs                  ← tests sur le build de production
```

## 8. Le client d'API généré (#12)

**Le principe** est le même que côté back. Le plugin Maven `openapi-generator` lit `contracts/openapi.yaml` et produit
des interfaces Java et des DTO. Côté front, **ng-openapi-gen** lit le même contrat et produit des types TypeScript et
des fonctions d'appel. On n'écrit **aucun appel HTTP à la main** (ADR 0005).

### La configuration : `ng-openapi-gen.json` et les scripts npm

```json
{
  "$schema": "node_modules/ng-openapi-gen/ng-openapi-gen-schema.json",
  "input": "../contracts/openapi.yaml",
  "output": "src/app/api"
}
```

```json
"generate:api": "ng-openapi-gen",
"prestart": "npm run generate:api",
"prebuild": "npm run generate:api",
"pretest": "npm run generate:api",
"prewatch": "npm run generate:api",
"test:build": "npm run build && node --test \"tests/*.test.mjs\""
```

- npm lance **automatiquement** le script `preX` avant le script `X` : `npm test` régénère donc le client, puis lance
  les tests. C'est l'équivalent d'un plugin Maven attaché à la phase `generate-sources`.
- `src/app/api/` est dans `.gitignore` (décision : le client n'est pas versionné, le contrat est l'unique source) et
  dans les exclusions d'ESLint (`globalIgnores`) : on ne relit ni ne corrige un code qu'on ne modifie jamais.
- `tsconfig.app.json` inclut `src/**/*.ts` : le code généré est compilé en **TypeScript strict** à chaque build.

### Ce qui est généré

```ts
// src/app/api/models/version-response.ts : un type (≈ un DTO, mais sans code à l'exécution)
export interface VersionResponse {
  /** Version d'Éphémère, au format SemVer. */
  version: string;
}
```

```ts
// src/app/api/fn/system/get-version.ts : une fonction par opération du contrat
export function getVersion(http: HttpClient, rootUrl: string, params?: GetVersion$Params, context?: HttpContext)
  : Observable<StrictHttpResponse<VersionResponse>> {
  const rb = new RequestBuilder(rootUrl, getVersion.PATH, 'get');
  ...
}
getVersion.PATH = '/version';
```

```ts
// src/app/api/api.ts : un service injectable qui exécute ces fonctions
@Injectable({ providedIn: 'root' })
export class Api {
  ...
  async invoke<P, R>(fn: ..., params: P, context?: HttpContext): Promise<R> { ... }
}
```

- **`interface`** en TypeScript décrit seulement une forme : elle disparaît à la compilation. C'est un contrôle de
  types, pas une classe.
- **`@Injectable({ providedIn: 'root' })`** déclare un service singleton disponible partout, sans rien ajouter dans
  `app.config.ts` (≈ un `@Service` détecté automatiquement).
- **`Observable`** (bibliothèque RxJS) est un flux de valeurs à venir ; `HttpClient` en renvoie un pour chaque
  requête. `invoke` le transforme en **`Promise`** (une seule valeur à venir, ≈ `CompletableFuture`), plus simple à
  lire avec `await`.
- **L'adresse racine** vaut `/api`, tirée de `servers` dans le contrat (`ApiConfiguration.rootUrl`). Le front et
  l'API sont sur la même origine (ADR 0012), donc `/api` est la bonne valeur en développement comme en production.

Utilisation dans un futur composant (**illustration, pas du code du dépôt**) :

```ts
export class VersionBadge {
  private readonly api = inject(Api);              // ≈ injection par constructeur
  protected readonly version = signal<string | null>(null);

  async ngOnInit() {
    const response = await this.api.invoke(getVersion);   // GET /api/version
    this.version.set(response.version);
  }
}
```

### `HttpClient` : rien à configurer

Depuis Angular 21, `HttpClient` est **injectable par défaut** et utilise l'API `fetch` du navigateur. `app.config.ts`
n'a donc pas besoin de `provideHttpClient()`. On ne l'ajoutera que pour une fonctionnalité précise (un intercepteur,
par exemple).

### Le test : `HttpTestingController`

```ts
it('should call the API on the same origin, under /api, through the client generated from the contract', async () => {
  TestBed.configureTestingModule({ providers: [...appConfig.providers, provideHttpClientTesting()] });
  const httpTesting = TestBed.inject(HttpTestingController);

  const response = TestBed.inject(Api).invoke(getVersion);
  const request = httpTesting.expectOne({ method: 'GET', url: '/api/version' });
  request.flush({ version: '1.4.0' });

  expect((await response).version).toBe('1.4.0');
  httpTesting.verify();
});
```

- `provideHttpClientTesting()` remplace le réseau par un **faux serveur** (≈ `MockRestServiceServer` de Spring).
- `[...appConfig.providers, ...]` : l'opérateur `...` recopie les éléments d'un tableau dans un autre.
- `expectOne` vérifie qu'**une** requête `GET /api/version` est partie, `flush` y répond, `verify` vérifie qu'aucune
  autre requête n'a été faite.
- Le test lit `.version` à travers le type généré : si le champ est renommé dans le contrat, **la compilation casse**
  (`TS2339: Property 'version' does not exist on type 'VersionResponse'`), comme une interface Java modifiée.

### Le proxy du serveur de développement : `src/proxy.conf.json`

```json
{
  "/api/**": {
    "target": "http://localhost:8080"
  }
}
```

```json
"serve": {
  "builder": "@angular/build:dev-server",
  "options": { "proxyConfig": "src/proxy.conf.json" },
```

- En développement, le front est servi sur le port 4200 et le back sur le port 8080. `ng serve` relaie tout ce qui
  commence par `/api` vers le back : le navigateur ne voit **qu'une origine**, comme derrière Caddy en production.
- Pas d'origine différente, donc pas de **CORS** à ouvrir. Le CORS est le mécanisme par lequel un serveur autorise
  des pages d'une autre origine à l'appeler ; ne pas l'ouvrir, c'est une surface d'attaque en moins.
- `/api/**` couvre `/api` et tout ce qui est en dessous, mais pas `/api-docs` (`/api` seul l'aurait couvert).
- Ce fichier sert seulement à `ng serve` : il n'est pas dans le build livré.

## 9. Le service worker et les chemins du back (#20)

Le service worker (partie 5) répond lui-même aux **navigations** : quand on ouvre une URL de l'appli, il renvoie
`index.html` depuis son cache, et le routeur Angular affiche la bonne page, même hors ligne. Une navigation, c'est une
requête `GET` qui attend du HTML, comme un clic sur un lien ou une URL tapée dans la barre d'adresse.

**Le risque.** Un futur lien de connexion du back (`/api/...?token=...`, reçu par e-mail) serait lui aussi une
navigation. Sans précaution, une PWA installée le servirait avec `index.html` : la requête n'atteindrait jamais le
serveur, et le jeton resterait inutilisé dans la barre d'adresse.

**La correction**, dans `ngsw-config.json` :

```json
"navigationUrls": ["/**", "!/**/*.*", "!/**/*__*", "!/**/*__*/**", "!/api", "!/api/**"],
```

- Le service worker traite une URL comme une navigation si elle correspond à **au moins un** motif positif et à
  **aucun** motif négatif (ceux qui commencent par `!`). La query string (`?token=...`) est ignorée.
- `/**` : toutes les URL. `!/api` et `!/api/**` : `/api` et tout ce qui est en dessous vont au serveur.
- Piège : déclarer `navigationUrls` **remplace** les valeurs par défaut d'Angular. Les trois motifs du milieu les
  répètent : un fichier (`/manifest.webmanifest`) ou une URL avec `__` n'est pas une navigation.
- Ailleurs, rien ne change : pas de `dataGroups`, donc aucune réponse du back n'est mise en cache.

**Les tests** (`tests/service-worker.test.mjs`) lisent le préfixe du back dans `servers` du contrat, et rejouent sur
le `ngsw.json` construit la règle du service worker : `/api/auth/magic-link` va au serveur, `/appel/42` reçoit
l'appli, `/favicon.ico` reste un fichier.

## 10. Les tests de bout en bout avec Playwright (#15)

**Playwright** pilote un **vrai navigateur** (Chromium) depuis un script : il ouvre des pages, clique, et vérifie ce
qui s'affiche. Il complète Vitest, dont le faux navigateur (jsdom) ne charge ni les styles ni le service worker.
C'est l'équivalent d'un test Selenium côté Java.

```ts
// frontend/e2e/home.spec.ts
test('the home page opens, in French, under the name Éphémère', async ({ page }) => {
  await page.goto('/');

  await expect(page).toHaveTitle('Éphémère');
  await expect(page.locator('html')).toHaveAttribute('lang', 'fr');
});
```

- `page` est un onglet du navigateur, fourni par Playwright à chaque test.
- `expect(...).toHaveTitle(...)` **réessaie** jusqu'à ce que la condition soit vraie (5 s par défaut) : pas besoin
  d'attendre à la main que la page soit chargée.

```ts
// frontend/playwright.config.ts (extraits)
use: { baseURL: BASE_URL, trace: 'retain-on-failure', screenshot: 'only-on-failure' },
projects: [
  { name: 'desktop', use: { ...devices['Desktop Chrome'] } },
  { name: 'mobile', use: { ...devices['Pixel 7'] } },
],
webServer: { command: `node e2e/serve-build.mjs ${PORT}`, url: BASE_URL, reuseExistingServer: !isCi },
```

- **Projets** : chaque test tourne deux fois, en bureau et en mobile émulé (taille d'écran, tactile, agent
  utilisateur d'un Pixel 7). Pixel plutôt qu'iPhone : les modèles d'iPhone supposent WebKit, et seul Chromium est
  installé.
- **Traces** : un enregistrement pas à pas du test (DOM, réseau, console), à ouvrir avec
  `npx playwright show-trace trace.zip`. Gardées **seulement en cas d'échec**, avec une capture d'écran. Une trace
  enregistre le contenu des pages : les tests n'utilisent que des données fictives (règle 1 de CLAUDE.md).
- **Types et linter** : Playwright retire les types sans les vérifier. `tsconfig.e2e.json` (qui étend le
  `tsconfig.json` strict) et `ng lint` couvrent donc aussi `e2e/` et `playwright.config.ts`, vérifiés par
  `tests/e2e-tooling.test.mjs`.
- **`webServer`** : Playwright démarre le serveur avant les tests et l'arrête après. `npm run e2e` construit d'abord
  le build de production (`pree2e`), puis `e2e/serve-build.mjs` le sert tel qu'il sera livré, sur `127.0.0.1`, sans
  jamais sortir du dossier du build.

**En CI**, le job `front-e2e` tourne dans un **conteneur** : l'image officielle de Playwright, qui contient déjà
Chromium, figée par son empreinte `sha256`. Pourquoi : `npx playwright install` télécharge le navigateur sans vérifier
d'empreinte ni de signature (seulement la taille). Node 24 y est réinstallé, car l'image fournit Node 26. Si un test
échoue, les traces sont envoyées comme **artefact** (fichier joint à l'exécution, téléchargeable depuis GitHub) pendant
7 jours.

## Documentation officielle

- Composants : https://angular.dev/guide/components
- Injection de dépendances : https://angular.dev/guide/di
- Routage : https://angular.dev/guide/routing
- Signals : https://angular.dev/guide/signals
- Tests : https://angular.dev/guide/testing
- Thème Material : https://material.angular.dev/guide/theming
- `HttpClient` : https://angular.dev/guide/http/setup
- Tests des requêtes HTTP : https://angular.dev/guide/http/testing
- Proxy du serveur de développement : https://angular.dev/tools/cli/serve#proxying-to-a-backend-server
- ng-openapi-gen : https://github.com/cyclosproject/ng-openapi-gen
- Configuration du service worker : https://angular.dev/ecosystem/service-workers/config
- Playwright : https://playwright.dev/docs/intro
- Playwright en CI et dans Docker : https://playwright.dev/docs/ci et https://playwright.dev/docs/docker
