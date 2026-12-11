# Journal d'apprentissage

Ce projet sert aussi à apprendre l'orchestration d'agents IA et les technologies d'Éphémère.
Chaque agent consulte ce journal avant d'expliquer une notion, et y ajoute toute notion nouvelle qu'il explique
(règle « mentor » de CLAUDE.md). Une ligne par notion : courte définition, où elle a été expliquée.

Fiches détaillées : [Angular pour un développeur Java/Spring](angular-pour-dev-java.md).

## Orchestration d'agents IA

| Notion | En une phrase | Expliquée |
|---|---|---|
| Persona / sous-agent | Un agent spécialisé, défini dans `.claude/agents/`, avec son rôle, ses outils et ses limites. | Cadrage (2026-12-01) |
| Skill | Une procédure ou un référentiel que l'agent charge quand la tâche le demande (`.claude/skills/`). | Cadrage |
| CLAUDE.md | Les règles chargées dans chaque session de chaque agent. | Cadrage |
| Worktree git | Une copie de travail séparée sur sa propre branche, pour que plusieurs agents codent en parallèle. | Cadrage |
| Relecteur au contexte vierge | Un agent qui découvre le code sans avoir participé à son écriture, donc sans biais. | Cadrage |

## Méthode et architecture

| Notion | En une phrase | Expliquée |
|---|---|---|
| ADR | Une fiche qui consigne une décision structurante, ses options et ses conséquences. | Cadrage |
| Contrat d'abord (OpenAPI) | On écrit l'API d'abord, puis on génère le code back et front. | Cadrage |
| TDD, tests de mutation | Le test avant le code ; la mutation vérifie que les tests détectent vraiment les erreurs. | Cadrage |
| PWA | Un site installable sur l'écran d'accueil, qui se comporte comme une application. | Cadrage |

## Technologies

| Notion | En une phrase | Expliquée |
|---|---|---|
| SAST (CodeQL) | Analyse le code sans l'exécuter pour y trouver des failles. | PR n° 3 (2026-12-04) |
| DAST (OWASP ZAP) | Attaque l'application en fonctionnement, comme le ferait un pirate. | PR n° 3 |
| SCA (Dependabot, Trivy) | Repère les failles connues dans les bibliothèques utilisées. | PR n° 3 |
| IaC (KICS) | Vérifie la configuration : Dockerfile, Compose, workflows. | PR n° 3 |
| Spring Modulith | Chaque sous-package direct de `fr.ephemere` est un module ; `verify()` échoue si un module touche l'interne d'un autre. | PR n° 17 |
| Wrapper Maven (`mvnw`) | Script versionné qui télécharge la version exacte de Maven, vérifiée par son empreinte SHA-256 : même build partout, sans installation. | PR n° 17 |
| Threads virtuels | Threads légers gérés par la JVM (Java 21+), adaptés aux nombreuses connexions qui attendent. | PR n° 17 |
| Actuator | Points techniques de Spring Boot (santé, métriques…) ; seul `health` est ouvert, tout le reste est refusé. | PR n° 17 |
| Journaux structurés (ECS) | Chaque ligne de journal est un objet JSON au schéma Elastic Common Schema, lisible par les outils. | PR n° 17 |
| Manifeste et service worker | Le manifeste décrit l'appli installable (nom, icônes, couleurs) ; le service worker, script d'arrière-plan, met ses fichiers en cache. | PR du ticket n° 9 (2026-12-05) |
| Zoneless et `OnPush` | Angular 22 se passe de zone.js et ne revérifie un composant que si ses entrées ou ses signals changent : c'est le défaut. | PR du ticket n° 9 |
| Vitest | Lanceur de tests unitaires par défaut d'Angular 22, avec jsdom pour simuler le navigateur. | PR du ticket n° 9 |
| angular-eslint | ESLint et ses règles Angular (code et templates) ; `no-explicit-any` interdit `any`. | PR du ticket n° 9 |
| `node --test`, `.nvmrc`, `engines` | Lanceur de tests intégré à Node ; fichier qui fixe la version de Node ; champ de `package.json` qui déclare les versions compatibles. | PR du ticket n° 9 |
| CI/CD | CI : un robot construit et teste chaque PR sur une machine neuve ; CD : un robot livre le code fusionné (recette, puis production après approbation). | PR n° 21 (2026-12-08) |
| GitHub Actions, workflow | Service de CI de GitHub ; un workflow est un fichier de `.github/workflows/`, déclenché par des événements (`on:`). | PR n° 21 |
| Runner | Machine virtuelle neuve fournie par GitHub (ici `ubuntu-24.04`) qui exécute un job, puis est détruite. | PR n° 21 |
| Job, étape (step) | Un job est une tâche indépendante sur son propre runner, en parallèle des autres, et devient un contrôle sur la PR ; il enchaîne des étapes (`uses:` une action, `run:` une commande). | PR n° 21 |
| Cache de la CI | Dépendances Maven et npm gardées entre deux exécutions, avec une clé calculée sur `pom.xml` et `package-lock.json`. | PR n° 21 |
| Action épinglée par empreinte | `uses: action@<empreinte de commit>` plutôt que `@v7` : un tag peut être déplacé vers du code malveillant, une empreinte non. | PR n° 21 |
| Contrôle obligatoire | Contrôle de CI que les règles de protection de `main` exigent au vert avant toute fusion (#6). | PR n° 21 |
| Jetons système de Material 3 | Material lit des variables CSS (`--mat-sys-primary`, `--mat-sys-surface`…) ; on les fait pointer vers nos jetons (`var(--accent)`) avec `mat.theme` et ses `overrides`. | PR du ticket n° 10 (2026-12-07) |
| CSS critique en ligne | Optimisation du build qui place le CSS du premier affichage dans le HTML avec un petit script : désactivée ici, car incompatible avec la CSP stricte. | PR du ticket n° 10 |
| `prefers-reduced-motion` | Préférence du système de la personne pour réduire les animations ; une requête média CSS coupe alors transitions et animations. | PR du ticket n° 10 |
| Contraste WCAG | Rapport de luminance entre deux couleurs : au moins 4,5:1 pour le texte, 3:1 pour un contour ou un indicateur de focus. | PR du ticket n° 10 |
| Options par défaut d'un composant Material | Un jeton d'injection (`MAT_FORM_FIELD_DEFAULT_OPTIONS`) fourni dans `app.config.ts` change le réglage par défaut de tous les champs, par exemple `subscriptSizing: 'dynamic'`. | PR du ticket n° 10 |
| `pull_request` et `pull_request_target` | `pull_request` exécute le workflow de la PR sans secrets si elle vient d'un fork ; `pull_request_target` lui donne les secrets du dépôt : dangereux sur du code externe. | PR n° 25 (2026-12-08) |
| Permissions du `GITHUB_TOKEN` | Jeton créé par GitHub pour chaque exécution, limité aux droits déclarés dans `permissions:` et expiré à la fin du job. | PR n° 25 |
| Job sauté et contrôle obligatoire | Un job dont le `if:` est faux compte comme « réussi » : pour un contrôle obligatoire, on fait échouer plutôt que sauter. | PR n° 25 |
| claude-code-action, sortie structurée | Action qui lance Claude Code dans la CI ; `--json-schema` lui fait rendre un JSON (le verdict) que les étapes suivantes lisent. | PR n° 25 |
| Ruleset GitHub | Ensemble de règles sur des branches (PR obligatoire, contrôles requis…), décrit en JSON et versionnable ; successeur de la protection de branche « classique ». | PR du ticket n° 6 (2026-12-08) |
| Source d'un contrôle requis | Exiger qu'un contrôle vienne d'une application précise (GitHub Actions) empêche de le simuler en publiant un statut par l'API. | PR du ticket n° 6 |
| Push protection | Blocage à l'envoi : GitHub refuse un `git push` qui contient un secret au format reconnu. | PR du ticket n° 6 |
| Fusion par squash | Les commits d'une PR sont réunis en un seul commit sur `main` : historique linéaire, une PR = un commit. | PR du ticket n° 6 |
| SPA et routeur Angular | Une seule page HTML ; le routeur affiche dans `<router-outlet>` le composant associé à l'URL, sans recharger la page. | [Fiche Angular](angular-pour-dev-java.md) (2026-12-08) |
| Composant, `@Component`, template | Une classe et son morceau de HTML ; le décorateur (≈ annotation) donne la balise (`selector`), le template, les styles et les `imports`. | [Fiche Angular](angular-pour-dev-java.md) |
| Directive | Comportement ajouté à un élément HTML existant, comme `matInput` sur un `<input>`. | [Fiche Angular](angular-pour-dev-java.md) |
| `providers` et injection Angular | `app.config.ts` ≈ `@Configuration` : chaque provider déclare un « bean », un jeton d'injection joue le rôle d'un `@Qualifier`. | [Fiche Angular](angular-pour-dev-java.md) |
| `TestBed`, `fixture` | Mini conteneur d'injection pour un test (≈ `@SpringBootTest`) ; la fixture donne la classe du composant et son HTML. | [Fiche Angular](angular-pour-dev-java.md) |
| Signal | Valeur qui prévient Angular quand elle change, pour ne redessiner que ce qui en dépend. | [Fiche Angular](angular-pour-dev-java.md) |
| SCSS, mixin, variable CSS | CSS enrichi traduit au build ; `@include` appelle un mixin qui produit du CSS ; `$x` disparaît au build, `--x` vit dans le navigateur. | [Fiche Angular](angular-pour-dev-java.md) |
| CSP | En-tête HTTP qui n'autorise que les scripts venant de fichiers du site : un script injecté (XSS) est refusé. | [Fiche Angular](angular-pour-dev-java.md) |
| OpenAPI | Format YAML qui décrit une API REST (chemins, paramètres, réponses, schémas JSON). `contracts/openapi.yaml` fait foi : le code Java et TypeScript en est généré. | PR du ticket n° 11 (2026-12-08) |
| AsyncAPI | Équivalent d'OpenAPI pour les échanges par messages (ici STOMP sur WebSocket) : serveurs, canaux, messages. | PR du ticket n° 11 |
| STOMP et ses destinations | Protocole de messagerie texte au-dessus de WebSocket. Le client envoie vers `/app/…`, s'abonne à `/topic/…` (diffusion) ou `/user/queue/…` (privé). | PR du ticket n° 11 |
| Spectral | Linter de contrats OpenAPI et AsyncAPI : règles de validité et de style, contrôle `contract-lint` en CI. | PR du ticket n° 11 |
| OpenAPI Generator | Plugin Maven qui génère, à chaque build, l'interface Java (`SystemApi`) et les DTO depuis le contrat ; le contrôleur écrit à la main l'implémente. | PR du ticket n° 11 |
| Problem Details (RFC 9457) | Format JSON standard des erreurs HTTP (`type`, `title`, `status`, `detail`, `instance`), servi en `application/problem+json`, activé par `spring.mvc.problemdetails.enabled`. | PR du ticket n° 11 |
| Validation par le contrat | Le test vérifie la vraie réponse HTTP contre `openapi.yaml` (`openapi-request-validator-mockmvc`) : un écart entre code et contrat fait échouer le build. | PR du ticket n° 11 |
| Fichier de verrouillage npm | `package-lock.json` fige toutes les dépendances, même indirectes, avec leur empreinte ; `npm ci` installe exactement celles-là. | PR du ticket n° 11 |
| Docker Compose | Fichier `compose.yaml` qui décrit plusieurs conteneurs (ici PostgreSQL et Redis) et leur configuration ; `docker compose up` les démarre ensemble. | PR du ticket n° 8 (2026-12-08) |
| Empreinte d'image (*digest*) | `image:tag@sha256:…` : identifie l'image à l'octet près, même si le tag est republié ; même principe que les actions figées par SHA. | PR du ticket n° 8 |
| Testcontainers | Bibliothèque de test qui démarre un vrai PostgreSQL ou Redis dans Docker pendant les tests, puis le jette : jamais de base imitée (H2). | PR du ticket n° 8 |
| Flyway | Applique au démarrage les scripts SQL versionnés de `db/migration` et note ceux déjà joués dans `flyway_schema_history`. | PR du ticket n° 8 |
| Moindre privilège PostgreSQL | Deux comptes : `ephemere_migration` possède le schéma (Flyway), `ephemere_app` ne fait que lire et écrire (`ALTER DEFAULT PRIVILEGES`). Une injection SQL ne peut rien supprimer. | PR du ticket n° 8 |
| Persistance Redis (RDB, AOF) | Redis peut écrire des instantanés (`save`) ou un journal de chaque écriture (`appendonly`) ; on coupe les deux : rien sur disque. | PR du ticket n° 8 |
| ACL Redis | Utilisateurs Redis avec mot de passe et droits ; `default` désactivé, l'application n'a pas les commandes `@dangerous` (`CONFIG`, `FLUSHALL`…). | PR du ticket n° 8 |
| Conteneur durci | Système de fichiers en lecture seule, utilisateur non root, aucune capacité Linux (`cap_drop: ALL`), `no-new-privileges`, port lié à `127.0.0.1`. | PR du ticket n° 8 |
| Contre-épreuve | Casser volontairement la configuration pour vérifier qu'un test échoue vraiment ; attention aux fichiers restés dans `target/`. | PR du ticket n° 8 |
| Image et conteneur Docker | L'image est un modèle figé (système minimal et logiciel installé), le conteneur est une image qui tourne, isolée ; comme une classe et son instance. | PR du ticket n° 30 (2026-12-08) |
| Dockerfile multi-étapes | Une étape compile avec le JDK, une autre n'embarque que le JRE et le jar : l'image finale n'a ni compilateur ni code source. | PR du ticket n° 30 |
| Contexte de construction et `.dockerignore` | Fichiers envoyés à Docker pour construire l'image ; une liste blanche évite d'y envoyer `.env` ou `.git`. | PR du ticket n° 30 |
| Profil Compose | `profiles: [app]` : un service ne démarre qu'avec `--profile app`. | PR du ticket n° 30 |
| Réseau Compose | Les services d'un même fichier se joignent par leur nom (`postgres`, `redis`), sans passer par la machine hôte. | PR du ticket n° 30 |
| `HEALTHCHECK` et `depends_on` | L'image déclare comment vérifier sa santé ; Compose attend qu'un service soit sain (`service_healthy`) avant de lancer ceux qui en dépendent. | PR du ticket n° 30 |
| Test de fumée | Vérification rapide qu'un système assemblé démarre et répond, sans tester chaque règle. | PR du ticket n° 30 |
| Client d'API généré (ng-openapi-gen) | Types et fonctions d'appel produits depuis `contracts/openapi.yaml` avant chaque build ; non versionnés, jamais modifiés. | PR du ticket n° 12 (2026-12-08), [fiche Angular](angular-pour-dev-java.md) |
| Scripts npm `pre…` | npm lance `prebuild` avant `build`, `pretest` avant `test` : ici, la génération du client (≈ phase `generate-sources` de Maven). | PR du ticket n° 12 |
| `HttpClient`, `Observable`, `Promise` | Client HTTP d'Angular, injectable par défaut depuis Angular 21 (API `fetch`) ; il renvoie un `Observable` (flux RxJS), que le client généré convertit en `Promise`. | PR du ticket n° 12 |
| `HttpTestingController` | Faux serveur des tests Angular (≈ `MockRestServiceServer`) : `expectOne` vérifie la requête, `flush` y répond. | PR du ticket n° 12 |
| Proxy du serveur de développement, CORS | `ng serve` relaie `/api` vers le back local : une seule origine, donc pas de CORS (autorisation d'appels venant d'une autre origine) à ouvrir. | PR du ticket n° 12 |
| Navigation et `navigationUrls` du service worker | Le service worker répond aux navigations (GET qui attend du HTML) avec `index.html` ; `navigationUrls` en exclut des chemins (`!/api/**`) pour qu'ils atteignent le serveur. Déclarer la liste remplace les valeurs par défaut. | PR du ticket n° 20 (2026-12-09), [fiche Angular](angular-pour-dev-java.md) |
| SARIF et onglet Security | Format JSON standard des résultats d'analyse ; GitHub l'affiche dans l'onglet « Security » et en annotations sur la PR. | PR du ticket n° 14 (2026-12-09) |
| Blocage par code scanning | Règle de ruleset qui refuse la fusion si un outil (ici CodeQL) signale une alerte au-dessus d'un seuil. | PR du ticket n° 14 |
| SBOM | Inventaire de tous les composants d'une image (*Software Bill of Materials*), ici au format CycloneDX : savoir en minutes si une faille nous concerne. | PR du ticket n° 14 |
| Détournement de tags | Attaque de la chaîne logicielle : un tag d'action ou d'image est republié vers du code malveillant (Trivy et KICS, mars 2026). Parade : figer par SHA ou empreinte. | PR du ticket n° 14 |
| `cooldown` Dependabot | Attendre qu'une version ait quelques jours avant de la proposer, le temps qu'une version piratée soit repérée. | PR du ticket n° 14 |
| Faux positif | Alerte qui ne correspond pas à un vrai problème ; on l'exclut au plus près (une ligne), avec justification, jamais pour tout un fichier. | PR du ticket n° 14 |
| Playwright, projets, émulation mobile | Pilote un vrai Chromium depuis un test ; chaque projet rejoue les tests dans une configuration (bureau, Pixel 7 émulé). | PR du ticket n° 15 (2026-12-09), [fiche Angular](angular-pour-dev-java.md) |
| Trace Playwright | Enregistrement pas à pas d'un test (DOM, réseau, console), ouvert avec `show-trace` ; gardé seulement en cas d'échec. | PR du ticket n° 15 |
| Job dans un conteneur | `container:` fait tourner les étapes d'un job dans une image Docker, ici celle de Playwright figée par empreinte. | PR du ticket n° 15 |
| Artefact GitHub Actions | Fichier joint à une exécution (`upload-artifact`), téléchargeable depuis GitHub pendant la durée de rétention choisie. | PR du ticket n° 15 |
| Workflow, job, étape, runner (détail) | Un workflow est un fichier déclenché par un événement ; ses jobs tournent en parallèle (sauf `needs:`), chacun sur sa propre machine virtuelle neuve ; les étapes d'un job s'exécutent dans l'ordre, sur la même machine. | Passe d'explication du Lot 1 (2026-12-09) |
| `concurrency`, `timeout-minutes`, matrice | `concurrency` annule l'exécution précédente d'une même PR ; `timeout-minutes` évite qu'un job bloqué tourne des heures ; `matrix` lance le même job une fois par valeur (langage CodeQL). | Passe Lot 1 |
| `persist-credentials: false`, `npm ci --ignore-scripts` | Ne pas laisser le jeton dans `.git/config` ; ne pas exécuter les scripts d'installation des dépendances : deux façons de réduire l'impact d'un paquet piégé. | Passe Lot 1 |
| Cycle de vie Maven (`verify`) | `validate`, `generate-sources`, `compile`, `test`, `package`, `verify` : demander `verify` joue toutes les phases précédentes. | Passe Lot 1 |
| Analyse par flux de données (CodeQL) | CodeQL transforme le code en base de données interrogeable et suit une valeur venue de l'extérieur (source) jusqu'à un point dangereux (puits : SQL, commande…). | Passe Lot 1 |
| Conteneur : espaces de noms, cgroups, couches | Un conteneur est un processus Linux isolé (espaces de noms : processus, réseau, fichiers), limité en ressources (cgroups), sur un système de fichiers en couches ; il partage le noyau de l'hôte, contrairement à une machine virtuelle. | Passe Lot 1 |
| Volume Docker | Dossier géré par Docker qui survit à la suppression du conteneur (`postgres-data`) ; sans lui, tout ce que le conteneur écrit disparaît avec lui. | Passe Lot 1 |
| Table `UNLOGGED`, swap | Une table PostgreSQL `UNLOGGED` évite le journal d'écriture mais reste un fichier sur disque ; le swap de l'OS peut écrire de la mémoire (donc Redis) sur disque. Les deux limitent la promesse « rien sur disque ». | Passe Lot 1 |
| JAR et « fat jar » Spring Boot | Un JAR est une archive zip de classes Java compilées ; le jar exécutable de Spring Boot y range aussi toutes les dépendances et Tomcat, donc `java -jar app.jar` suffit (≈ un WAR qui embarque son serveur). | Passe Lot 1 |
| Runner hébergé par GitHub | La CI tourne sur une machine virtuelle `ubuntu-24.04` fournie par GitHub, jamais sur le poste du développeur ni sur le VPS. | Passe Lot 1 |
| Pipeline Jenkins et workflow Actions | Jenkins enchaîne des étapes sur un espace de travail partagé ; Actions lance des jobs indépendants en parallèle, sur des machines séparées, et ne les enchaîne que par `needs:`. | Passe Lot 1 |
| Dependabot | Robot de GitHub : alerte sur les dépendances à faille connue, propose des PR de correctif, et des PR de mise à jour de version selon `.github/dependabot.yml`. | Passe Lot 1 |
| Pod, orchestration | Un pod (Kubernetes) regroupe des conteneurs lancés ensemble ; un orchestrateur place, relance et met à l'échelle des conteneurs sur plusieurs machines. Éphémère n'a ni l'un ni l'autre : Compose, sur une machine. | Passe Lot 1 |
| VPS | Machine virtuelle louée chez un hébergeur, avec son propre Linux, un accès root et une adresse IP fixe, allumée en permanence. | Passe Lot 1 |
| Découpage par fonctionnalité | Les packages portent le métier (`chat`, `calls`…) et non le rôle technique (`controller`, `service`) ; chaque module range ses propres couches. Modulith y ajoute une règle d'accès vérifiée par un test. | Passe Lot 1, thème a (2026-12-10) |
| API publique d'un module | Les classes à la racine d'un module sont utilisables par les autres ; tout sous-package est interne. Un accès interdit fait échouer `ApplicationModules.verify()`. | Passe Lot 1, thème a |
| Visibilité package-private | Classe sans `public` : visible seulement de son package. Première barrière d'encapsulation, avant Modulith (nos contrôleurs et configurations sont package-private). | Passe Lot 1, thème a |
| MVC et threads virtuels contre WebFlux | MVC garde le code bloquant habituel ; un thread virtuel libère son thread porteur pendant qu'il attend une entrée-sortie, ce qui évite la programmation réactive de WebFlux. | Passe Lot 1, thème a |
| `/actuator/health` agrégé | L'indicateur de santé interroge PostgreSQL et Redis : « UP » veut dire que l'application et ses deux bases répondent. Sert au `HEALTHCHECK` Docker. | Passe Lot 1, thème a |
| Spring MVC | Framework web de Spring pour serveurs à servlets : une `DispatcherServlet` reçoit chaque requête, trouve le contrôleur, convertit le JSON en objets, puis la réponse ; un thread (ici virtuel) traite une requête. | Passe Lot 1, thème a |
| Événement contre appel direct | Un appel pose une question et attend la réponse ; un événement annonce un fait sans connaître ses écouteurs. Il inverse une dépendance, donc évite un cycle entre modules. | Passe Lot 1, thème a |
| Noyau partagé (`shared`) | Petit module de types utilisés par plusieurs modules (identifiants, horloge). Utile pour éviter un cycle, dangereux s'il grossit : tout le monde en dépend. | Passe Lot 1, thème a |
| Fonctionnalités Java 21 à 25 | Voir `.claude/skills/bonnes-pratiques/references/back-java.md` : motifs et `sealed`, `_`, collections séquencées, `ScopedValue`, constructeurs flexibles ; aucune préversion sans accord. | Passe Lot 1, thème a |
| `Instant` et fuseau horaire (`ZoneId`) | Un `Instant` est un point du temps universel ; `atZone(Europe/Paris)` donne l'heure murale de Paris, changements d'heure compris. Le domaine reçoit un `Instant`, l'appelant le tire d'une `Clock` injectée. | Ticket n° 58 |
| Tests paramétrés (JUnit) | `@ParameterizedTest` + `@CsvSource` : un tableau de cas littéraux, écrits à la main, pour tester les bornes sans dupliquer le test. | Ticket n° 58 |
| IDOR | *Insecure Direct Object Reference* : changer un identifiant dans l'URL (`/users/42`) pour lire le compte d'un autre. Les URL `/me/…` n'en portent aucun : la personne est celle de la session. | PR du ticket n° 47 (2026-12-10) |
| Fragment d'URL (`#`) | La partie après `#` reste dans le navigateur : elle n'est envoyée à aucun serveur, donc absente des journaux et de l'en-tête `Referer`. Le jeton du lien magique y est placé. | PR du ticket n° 47 |
| Préchargement des liens par les messageries | Les filtres de sécurité des messageries ouvrent les liens des e-mails pour les analyser : un `GET` à usage unique serait consommé avant la personne. D'où une page front qui envoie le jeton par `POST`. | PR du ticket n° 47 |
| Login CSRF | Un site tiers connecte la victime au compte de l'attaquant ; le jeton CSRF exigé sur `POST /session` l'empêche. | PR du ticket n° 47 |
| 400 ou 422 | 400 : requête mal formée (champ manquant, format faux). 422 : requête bien formée mais refusée par une règle métier (moins de 18 ans). | PR du ticket n° 47 |
| Règle Spectral sur mesure | Une règle de `.spectral.yaml` (`given` : chemin JSONPath, `then` : fonction comme `falsy`) qui transforme une exigence du ticket en contrôle automatique du contrat, par exemple « aucun e-mail dans une réponse ». | PR du ticket n° 47 |
| SMTP et outil de capture (Mailpit) | SMTP est le protocole d'envoi des e-mails ; Mailpit joue le serveur SMTP en local, garde les e-mails en mémoire et les montre sur `127.0.0.1:8025`, sans jamais les transmettre. | Ticket n° 78 |
| Séparation des environnements | Les valeurs par défaut visent la machine locale ; la production les remplace par des variables d'environnement. Un oubli fait échouer l'envoi au lieu de fuiter. | Ticket n° 78 |
| Cache de construction Docker (`RUN --mount=type=cache`) | Dossier gardé par le moteur de build entre deux constructions **sur la même machine** (ici `/root/.m2`) ; il n'entre pas dans l'image et il est vide sur un runner de CI neuf. | Ticket n° 89 (2026-12-10) |
| HTTP 429 et limitation de fréquence | « Trop de requêtes » : un service public (Maven Central) refuse temporairement une adresse IP qui l'appelle trop ; les runners GitHub partagent leurs IP, donc la limite peut tomber sans faute de notre part. | Ticket n° 89 |
| Pagination par curseur | Le serveur renvoie un curseur opaque qui veut dire « après le dernier élément vu » ; contrairement à un numéro de page, une liste qui change (appels rejoints, retirés) ne fait ni sauter ni répéter d'éléments. En base : requête par clé (*keyset*), sans `OFFSET`. | PR du ticket n° 48 (2026-12-10) |
| Règle sur les noms de propriétés | Dans un `given` Spectral, `~` sélectionne le **nom** d'une propriété plutôt que sa valeur ; avec `pattern` et `notMatch`, on interdit toute une famille de noms (`initiatorPseudonym`, `audienceType`…). | PR du ticket n° 48 |
| Empreinte d'un jeton (SHA-256) | On stocke le hachage du jeton, pas le jeton : une fuite de Redis ne donne aucun lien utilisable. Un hachage rapide suffit pour un secret aléatoire de 256 bits ; bcrypt sert aux mots de passe devinables. | Ticket n° 51 |
| Énumération de comptes | Deviner qui est inscrit d'après une réponse différente. Parade : même réponse, qu'un compte existe ou non. | Ticket n° 51 |
| Limite de fréquence en fenêtre fixe (Redis, Lua) | Un compteur par clé qui expire avec la fenêtre ; un script Lua fait `INCR` et `PEXPIRE` d'un bloc, sinon un compteur sans expiration bloquerait pour toujours. | Ticket n° 51 |
| Interface nommée (Spring Modulith) | `@NamedInterface` sur un sous-package le rend utilisable par les autres modules ; tout le reste du module reste interne. | Ticket n° 51 |
| Relaxed binding (Spring Boot) | Une propriété `a.b-c` se remplace par la variable d'environnement `A_BC` : points en `_`, tirets retirés, majuscules. | Ticket n° 51 |
| Défi de calcul (*proof of work*, ALTCHA) | Le serveur délivre un défi que le navigateur résout en quelques fractions de seconde ; un robot qui envoie des milliers de demandes paie ce calcul à chaque fois. Auto-hébergé, sans service tiers ni suivi de la personne, contrairement à un CAPTCHA. | PR du ticket n° 86 (2026-12-10) |
| Usage unique côté serveur | ALTCHA ne garantit pas qu'une preuve ne serve qu'une fois : le serveur garde la liste des défis résolus jusqu'à leur expiration et refuse une seconde utilisation. | PR du ticket n° 86 |
| `Cache-Control: no-store` | En-tête qui interdit à tout cache (navigateur, proxy) de garder la réponse : chaque demande reçoit un défi neuf. | PR du ticket n° 86 |
| Usage unique atomique (Redis `GETDEL`) | Lire et effacer en une seule commande : deux requêtes simultanées avec le même lien ne peuvent pas réussir toutes les deux, contrairement à `GET` puis `DEL`. | Ticket n° 52 |
| Échéance métier et TTL technique | Le domaine décide si le lien est échu (échéance comparée à la `Clock`) ; le TTL de Redis ne fait que nettoyer. La règle se teste sans attendre 15 minutes. | Ticket n° 52 |
| Session côté serveur (Spring Session + Redis) | Le navigateur ne garde qu'un identifiant opaque dans un cookie ; qui est connecté est écrit dans Redis, expire après 24 h sans requête et peut être effacé côté serveur. | Ticket n° 53 |
| Cookie `__Host-`, `HttpOnly`, `SameSite=Strict` | `__Host-` impose `Secure` et `Path=/` sans `Domain` (aucun sous-domaine ne peut le poser) ; `HttpOnly` le cache à JavaScript ; `Strict` empêche un autre site de l'envoyer. | Ticket n° 53 |
| CSRF en double envoi (`XSRF-TOKEN`) | Le serveur dépose un jeton dans un cookie lisible ; Angular le recopie dans l'en-tête `X-XSRF-TOKEN`. Un site tiers ne peut pas lire ce cookie, donc pas forger l'en-tête. | Ticket n° 53 |
| Fixation de session | Changer l'identifiant de session à la connexion : un identifiant posé avant la connexion par un attaquant ne vaut plus rien après. | Ticket n° 53 |
| Refus par défaut (`anyRequest().authenticated()`) | Seules les routes listées sont publiques : une route oubliée est fermée, pas ouverte. | Ticket n° 53 |
| Sérialisation JSON plutôt que Java | La désérialisation Java peut exécuter du code si quelqu'un écrit dans le stockage ; le JSON avec liste blanche de types ne crée que des objets attendus. | Ticket n° 53 |
| Idempotence (HTTP) | Une action est idempotente si la faire une ou plusieurs fois donne le même état final : `GET`, `PUT` et `DELETE` le sont par définition (RFC 9110 §9.2.2), pas `POST`. Accepter deux fois la prolongation (`PUT`) ne la double pas, même si le réseau renvoie la requête. | PR du ticket n° 49 |
| 404 plutôt que 403 pour masquer une ressource | Répondre « interdit » révèle que la ressource existe ; répondre « absente » à un non-participant ne dit rien de la discussion. L'accès reste vérifié côté serveur à chaque requête. | PR du ticket n° 49 |
| Règle Spectral qui exige une présence | Une règle dont le `given` vise un chemin absent ne se déclenche pas : pour un test qui échoue d'abord, on vise `$.paths` et on exige les chemins avec la fonction `schema` (`required`). | PR du ticket n° 49 |
| Âge calculé avec une `Clock` et un fuseau | `Period.between(naissance, aujourd'hui à Paris)` : l'âge change à minuit en France, et l'horloge figée permet de tester la veille et le jour des 18 ans. | Ticket n° 54 |
| Consentement daté | Le serveur, et non le navigateur, horodate la certification des 18 ans et l'acceptation des CGU : c'est la preuve qu'on peut présenter. | Ticket n° 54 |
| `JdbcClient` | SQL écrit à la main avec paramètres nommés, sans ORM : le code suit exactement le schéma des migrations Flyway. | Ticket n° 54 |
| Contrainte d'unicité comme garde | Deux inscriptions simultanées avec le même e-mail : c'est la base qui tranche (`UNIQUE`), pas un « vérifier puis insérer » qui laisserait passer les deux. | Ticket n° 54 |
| `PATCH` « champ absent = retiré » | Ici, `PATCH` remplace les champs modifiables : un département absent du corps est retiré. C'est une règle du contrat, différente d'un PATCH partiel où l'absence voudrait dire « inchangé ». | Ticket n° 55 |
| Champs inconnus refusés (`fail-on-unknown-properties`) | Par défaut, Spring ignore un champ inattendu : un `"sex"` glissé dans la mise à jour passerait en silence. Le refuser rend visible toute tentative et respecte `additionalProperties: false`. | Ticket n° 55 |
| Défense en profondeur dans le SQL | L'`UPDATE` ne cite que les colonnes modifiables : même si un bug fabriquait un compte au sexe changé, la base ne le changerait pas. | Ticket n° 55 |
| STOMP sur WebSocket | WebSocket ouvre un tuyau permanent ; STOMP y ajoute des commandes simples : `SUBSCRIBE` à une destination, `SEND` vers une autre, `MESSAGE` poussé par le serveur. Spring route `/app/…` vers le code et `/user/queue/…` vers une seule personne. | PR du ticket n° 50 |
| AsyncAPI | L'équivalent d'OpenAPI pour les échanges par messages : canaux (adresses STOMP), opérations (`send` ou `receive`, du point de vue du serveur) et charges utiles. | PR du ticket n° 50 |
| Accusé de réception par identifiant client | Le client tire un `clientMessageId` ; le serveur le renvoie avec le message accepté ou avec le refus. Sans lui, impossible de savoir quel envoi a été refusé. | PR du ticket n° 50 |
| HMAC (empreinte à clé secrète) | Un hachage calculé avec une clé : sans la clé, impossible de le recalculer. Le serveur signe ainsi ses défis anti-robot, et pseudonymise les clés de limite (adresse IP, e-mail) : un SHA-256 simple d'une adresse IPv4 se retrouve en essayant les 4 milliards de valeurs. | PR du ticket n° 96 |
| `SET NX` avec expiration (Redis) | « Écris seulement si la clé n'existe pas », avec une durée de vie, en une seule commande : deux usages simultanés d'une même preuve ne peuvent pas réussir tous les deux, et aucune clé ne survit à son défi. | PR du ticket n° 96 |
| Adresse du client derrière un proxy | Derrière Caddy, l'adresse vue par l'application est celle de Caddy. `server.request.header.forwarded.strategy: web-server` fait lire `X-Forwarded-For` par Tomcat, seulement depuis un proxy interne (plages privées) : un client ne peut pas s'inventer une adresse. Remplace `server.forward-headers-strategy`, dépréciée en Spring Boot 4.2. | PR du ticket n° 96 |
| Échouer au démarrage plutôt que dégrader | Un secret absent ou trop court arrête l'application : aucune configuration ne peut désactiver la vérification anti-robot. | PR du ticket n° 96 |
| Messages d'erreur du parseur JSON | Jackson cite souvent la valeur reçue (« Cannot deserialize value "12/04/1998" »). On ne renvoie ni ne journalise jamais ce message : on garde seulement le chemin du champ (`getPath()`). | Ticket n° 99 |
| *(à compléter au fil des tickets : WebSocket, STOMP, TLS, sessions, Redis, Flyway…)* | | |

Choix, alternatives écartées et utilité réelle de chaque décision : [choix-et-alternatives.md](choix-et-alternatives.md).
