# Choix techniques, alternatives et utilité réelle

Pour chaque décision, trois questions (doctrine posée le 2026-12-09) :
1. **Pourquoi ce choix ?**
2. **Pourquoi pas autre chose ?** (alternatives connues, pas forcément évaluées dans un ADR)
3. **Est-ce vraiment utile ?** (verdict honnête, y compris « redondant » ou « pas encore »)

La colonne « Tracé » dit où la décision est écrite : un ADR, un commentaire de fichier, ou **« à documenter »**
quand seul ce document la porte. Ce fichier alimente la fiche PDF de fin de passe d'explication.

## CI et chaîne de livraison

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| GitHub Actions comme CI | Jenkins, GitLab CI, CircleCI | Le dépôt est déjà sur GitHub, minutes gratuites sur un dépôt public, les contrôles alimentent directement le ruleset. | Oui. | ADR 0011 (alternatives non comparées dans l'ADR) |
| Un job par contrôle (14 jobs) | Un seul gros job séquentiel | Les jobs tournent en parallèle sur des machines séparées, et chacun devient un contrôle nommé exigible par le ruleset : on voit tout de suite ce qui échoue. | Oui, mais chaque job front refait `npm ci` : un coût de temps assumé. | Commentaires de `ci.yml` ; à documenter |
| Actions épinglées par SHA | Tags `@v7` | Un tag peut être republié vers du code malveillant, un SHA non. | Oui. | ADR 0015 |
| `permissions` minimales, `persist-credentials: false` | Droits par défaut du jeton | Un jeton qui ne peut que lire limite les dégâts d'une étape compromise. | Oui. | ADR 0015, commentaires des workflows |
| CodeQL pour l'analyse de code | SonarQube/SonarCloud, Semgrep, Checkmarx One | Gratuit sur dépôt public, intégré à GitHub (la règle `code_scanning` du ruleset en dépend), analyse aussi les workflows. | Faible rendement aujourd'hui (peu de code), fort intérêt structurel. | ADR 0011 (Checkmarx écarté ; Sonar et Semgrep non comparés) |
| KICS pour Dockerfile, Compose, workflows | `trivy config`, Checkov, Hadolint | Un seul outil pour les trois types de fichiers. | Partiel : recoupe CodeQL `actions` sur les workflows. | ADR 0011 cite KICS sans comparer ; à documenter |
| Trivy lancé par son image figée, pas par son action | Action officielle | Les actions Trivy et KICS ont été détournées en mars 2026 (d'après les commentaires de `security.yml`). | Oui. | `security.yml`, ADR 0015 |
| Trivy bloque sur CRITICAL seulement | Bloquer dès HIGH | Éviter de bloquer sur des failles sans correctif ; tout reste visible dans l'onglet Security. | Compromis : une faille HIGH passe. | Commentaires de `security.yml` ; à documenter |
| Alakazam (agent) comme contrôle bloquant | Revue humaine seule | Un second regard automatique au contexte vierge, et un terrain d'apprentissage. | Utile mais non déterministe : ce n'est pas une preuve, l'humain reste le verrou. | ADR 0013 |
| Ruleset JSON versionné | Protection de branche classique | Lisible, relisible en PR, plus expressif (`code_scanning`, source du contrôle). | Oui, mais le fichier ne s'applique pas tout seul (`gh api`) : risque de dérive. | `docs/reglages-depot.md` |
| 0 approbation requise | 1 approbation | Les PR sont ouvertes avec le compte de l'humain et GitHub interdit d'approuver sa propre PR. | Compromis assumé pour un projet à une personne. | `docs/reglages-depot.md` |

## Exécution

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| Docker Compose sur un VPS | Kubernetes, Podman, installation directe, PaaS | Une machine, un petit budget, données en France ; Kubernetes serait de la sur-ingénierie. | Oui. | ADR 0012 |
| Image multi-étapes, JRE seul, non root | Une seule étape avec JDK ; Jib ou buildpacks | Image plus petite, sans compilateur ni sources, surface d'attaque réduite. | Oui. | `backend/Dockerfile` ; raison du choix face à Jib à confirmer (ticket #30) |
| Conteneurs durcis (lecture seule, `cap_drop: ALL`) | Réglages par défaut | Une compromission ne peut ni écrire ni élever ses privilèges. | Oui, vérifié par le test de fumée. | ADR 0015, `compose.yaml` |
| Étape de build sur l'image officielle `maven`, épinglée par digest (ticket #89, décision du 2026-12-10) | Wrapper Maven dans une image Temurin ; cache de construction | Plus de téléchargement de Maven pendant le build : un 429 de Maven Central ne casse plus `app-image`. Le cache est vide sur un runner neuf. | Partiel : les dépendances viennent toujours de Maven Central ; un miroir reste hors périmètre. JDK de compilation parfois un correctif en retard sur l'image finale. | `backend/Dockerfile`, `ApplicationImageTests` |

## Stockage

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| PostgreSQL pour le durable, Redis pour l'éphémère | PostgreSQL seul (messages en JVM ou en base) | Redis sans disque rend vérifiable la promesse « rien n'est gardé » ; la JVM seule perdrait tout au redémarrage. | Oui, pour les messages. | ADR 0003 |
| Sessions dans Redis | Sessions JDBC dans PostgreSQL ; JWT | Révocation immédiate, expiration native, Redis déjà requis. | L'ADR 0004 compare aux JWT, pas aux sessions JDBC : cette alternative est viable. | ADR 0004 |

## Squelette Spring Boot (thème a)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| Monolithe modulaire | Microservices | Quelques dizaines d'utilisateurs, un seul déploiement, un seul VPS. | Oui. Les microservices seraient de la sur-ingénierie. | ADR 0001 |
| Spring Modulith pour les frontières | Plusieurs modules Maven, ArchUnit seul, discipline sans contrôle | Contrôle automatique en CI sans six `pom.xml` à tenir par des agents en parallèle. | Faible aujourd'hui (modules vides), fort dès que le code arrive. | ADR 0001 ; alternatives non comparées dans l'ADR |
| Architecture hexagonale dans tous les modules métier (décision du 2026-12-10) | Deux vitesses (hexagonal seulement où il y a des règles) ; couches partout | Une seule règle pour les agents et le relecteur ; domaine testable sans Spring partout ; stockage remplaçable derrière un port. | Plus de classes dans les modules simples : limité par « un port seulement pour une vraie dépendance sortante » ; aucun test d'architecture ne vérifie encore la règle. | ADR 0016 (remplace en partie 0001, A7) |
| Événements entre modules quand aucune réponse n'est attendue | Appels directs seulement | Évite les cycles (`moderation` ne dépend pas de `chat`) ; les appels directs restent pour les questions qui attendent une réponse. | À valider au premier cas réel : fiabilité d'un événement non décidée. | ADR 0001 (A10), fiche Modulith du skill |
| Consignes Java 21 à 25 et gestion des erreurs dans le référentiel back | Rien d'écrit, laisser l'agent choisir | L'agent et Alakazam lisent le même référentiel : ce qui y est écrit est appliqué et relu. | Oui. | `.claude/skills/bonnes-pratiques/references/back-java.md` |
| Spring Boot 4.2, Java 25 | Versions précédentes plus rodées | Le porteur maîtrise Spring et doit relire le code des agents ; aucune migration majeure avant longtemps. | Oui, au prix de versions récentes mal connues des agents. | ADR 0006 |
| Spring MVC avec threads virtuels | WebFlux (réactif), threads classiques | Code bloquant simple, tenue de charge sans réactif. | Marginale à cette échelle : 200 threads classiques suffiraient. Coût nul. | ADR 0006 (l'écart de WebFlux n'y est pas justifié) ; à documenter |
| Actuator : seul `health` ouvert, accès refusé par défaut | Exposition large, contrôleur de santé maison | Un seul endpoint utile (Docker), le reste ne doit jamais fuiter. | Oui, vérifié par deux tests. | `application.yaml`, ADR 0015 |
| Journaux JSON au format ECS | Journaux texte, encodeur Logback JSON | Lisible par les outils, fourni par Spring Boot. | Moyenne : aucun outil de collecte avant la V2. | `application.yaml` ; à documenter |

## Contrat de l'identité (ticket n° 47, décisions du 2026-12-10)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| URL courtes centrées sur la personne (`/session`, `/me/profile`) | Préfixe par module (`/identity/…`) | Les modules restent internes ; aucun identifiant d'utilisateur dans l'URL, donc pas d'IDOR. | Oui. | `contracts/openapi.yaml` ; à documenter |
| Première connexion en un seul appel (`POST /me/registration`) | Deux appels (inscription, puis profil) | Pas d'état « inscrit sans sexe » ; un écran (P15) ; le sexe absent du schéma de modification le rend non modifiable par construction. | Oui ; contrepartie : #54 et #55 touchent le même point d'API. | `contracts/openapi.yaml` |
| Aucun pseudo dans l'identité | Pseudo en lecture seule dans le profil | P13 le tire à chaque appel et jonction : ce n'est pas une donnée du compte. | Oui. | P13, `contracts/openapi.yaml` |
| Lien vers une page front, jeton dans le fragment, puis `POST /session` | `GET /magic-links/{token}` direct sur le back | Les robots de messagerie ne consomment pas le jeton ; jeton absent des journaux ; CSRF contre le login CSRF. | Oui. | `contracts/openapi.yaml` ; à documenter |
| Un seul code `MAGIC_LINK_INVALID` (inconnu, utilisé, expiré) | Un code par cas | Ne révèle pas quels jetons ont existé. | Oui, au prix d'un message moins précis. | `contracts/openapi.yaml` |
| Erreurs : `type: about:blank` + `code` (liste fermée) + `violations` sans valeur | Un `type` URI par erreur | Union typée côté TypeScript, textes gérés par le front, aucune donnée personnelle renvoyée. | Oui. | `contracts/openapi.yaml` |
| ALTCHA hors de #47 | L'ajouter dès #47 | Périmètre du ticket ; un champ non vérifié donnerait une fausse sécurité. | Ticket manquant signalé au PO. | Commentaire sur #47 |
| Règles Spectral sur mesure comme « tests » du contrat | Relecture seule | Les exigences de confidentialité deviennent des contrôles de CI, valables pour les contrats suivants. | Oui ; elles ne prouvent pas que le code respecte le contrat (rôle des tests back). | `contracts/.spectral.yaml` |

## Contrat des appels et du mur (ticket n° 48, décisions du 2026-12-10)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| `GET /board` et `DELETE /me/call` | Collection `/calls` et `DELETE /calls/{callId}` | Le mur est une vue filtrée, pas la liste des appels ; une seule activité à la fois, donc pas d'identifiant ni d'IDOR pour retirer son appel. | Oui ; à revoir si une personne peut un jour ouvrir plusieurs appels. | `contracts/openapi.yaml` |
| Pagination par curseur | Numéro de page | Le mur change sans cesse : un numéro de page saute ou répète des appels. | Oui. | `contracts/openapi.yaml` |
| Jonction d'un appel décrite dans #49 | Dans #48 | Rejoindre crée une discussion, dont #49 définit le schéma. | Oui ; critère à ajouter par le PO. | Commentaire sur #49 |
| Catégorie : suggestion (liste fermée) ou texte libre | Une seule chaîne | Libellés traduits par le front ; le texte libre est identifiable pour le filtre. | Oui. | `contracts/openapi.yaml` |
| Sujet : titre de 80, détails de 280 caractères | 120 et 500 | Lisible sur téléphone, moins de texte public à modérer. | Oui ; la SPEC ne fixait pas de chiffre. | `contracts/openapi.yaml` |
| Son appel exclu de son mur, lu par `GET /me/call` | Sur le mur, marqué `mine` | Le lanceur revoit son public et son pseudo, et le front retrouve l'appel après un rechargement. | Oui. | `contracts/openapi.yaml` |
| `closesAt` calculé par le serveur | Le front recalcule 2h, heure de Paris | Une seule source pour le créneau (`OpeningHours`). | Oui. | `contracts/openapi.yaml` |

## Contrat de l'anti-robot (ticket n° 86, décisions du 2026-12-10)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| Défi et preuve opaques dans le contrat | Champs d'ALTCHA typés | ALTCHA ne publie pas de schéma stable et son format a changé de version ; le ticket demande de ne pas figer l'algorithme. | Oui ; contrepartie : pas de typage à l'intérieur du défi côté front. | `contracts/openapi.yaml` |
| `GET /anti-bot-challenge` public, `no-store` | `POST` | Délivrer un défi ne change rien côté serveur ; pas de jeton CSRF nécessaire avant l'inscription. | Oui. | `contracts/openapi.yaml` |
| Un seul code 403 `ANTI_BOT_CHALLENGE_FAILED` (absent, expiré, invalide, réutilisé) | Un code par cas ; 422 | Le robot n'apprend pas pourquoi il échoue ; « action refusée » comme le CSRF. | Oui. | `contracts/openapi.yaml` |

## Contrat de la discussion (ticket n° 49, décisions du 2026-12-10)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| `/conversations/{conversationId}/…`, `GET /me/conversation`, jonction en `POST /calls/{callId}/conversation` | Tout sous `/me/conversation` | Une discussion terminée doit rester désignable pour le retour anonyme et la reproposition ; l'identifiant aléatoire et le contrôle à chaque requête évitent l'IDOR. | Oui. | `contracts/openapi.yaml` |
| Non-participant : 404 `CONVERSATION_NOT_FOUND` | 403 | Ne pas révéler qu'une discussion existe. | Oui. | `contracts/openapi.yaml` |
| Prolongation en `PUT`/`DELETE` sur `extension-acceptance`, réponse `PENDING` ou `GRANTED` | `POST …/extension-requests` | Idempotent par définition HTTP ; refus et absence de réponse indiscernables (SPEC §4.4). | Oui. | `contracts/openapi.yaml` |
| `end` et `relaunch` séparés, dans ce ticket | Booléen « reproposer » ; ticket à part | Deux actions nommées, sans argument booléen ; la fin et la reproposition se conçoivent ensemble. | Oui ; élargit le ticket n° 49. | `contracts/openapi.yaml` |
| `showAge` demandé aussi à la jonction | Âge toujours montré | « Ce que l'autre a choisi de partager » (SPEC §4.3.2) : le minimum par défaut, des deux côtés. | Oui ; un choix de plus pour le rejoignant. | `contracts/openapi.yaml` |
| Retours anonymes `DID_ME_GOOD`, `PLEASANT`, `NOT_FOR_ME` | Une seule valeur | Choix minimal et sans jugement ; libellés côté front. | Oui. | `contracts/openapi.yaml` |

## Contrat du temps réel (ticket n° 50, décisions du 2026-12-11)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| Files privées `/user/queue/chat.*`, une vue par destinataire | `/topic/chat.{conversationId}` commun | Spring ne livre `/user/…` qu'à son propriétaire : aucun contrôle d'abonnement à oublier ; même vue `SELF`/`INTERLOCUTOR` que l'historique REST. | Oui. | `contracts/asyncapi.yaml` |
| `clientMessageId`, écho ou `chat.message-rejected` | Trames STOMP `ERROR` ou `receipt` | `ERROR` ferme la connexion, `receipt` n'a pas de motif ; le texte refusé n'est jamais renvoyé. | Oui. | `contracts/asyncapi.yaml` |
| Message de 1 000 caractères au plus | 2 000 | Conversation en messages courts ; filtre moins coûteux, moins d'abus. | Oui. | `contracts/asyncapi.yaml`, `contracts/openapi.yaml` |
| Fin : `TIME_ELAPSED` ou `ENDED`, sans `REPORTED` | Cause « signalement » visible | La personne signalée ne l'apprend pas sur le moment. | Oui. | `contracts/asyncapi.yaml` |
| Événements sur changement, avec `endsAt` | `chat.time-remaining` chaque minute | Moins de trafic ; le front calcule le décompte. | Oui. | `contracts/asyncapi.yaml` |
| `calls.call-joined` dans ce ticket | Laisser à #63 | Sans lui, le lanceur ne sait pas qu'une discussion a commencé. | Oui ; élargit le ticket n° 50. | `contracts/asyncapi.yaml` |
| Refus : `filterReason` par famille (coordonnées, lien, insulte, contenu sexuel), plus `TOO_MANY_MESSAGES` | Un code unique `MESSAGE_FILTERED` ; code de fréquence plus tard | La SPEC §5.1 veut que l'auteur voie pourquoi ; la famille aide à se corriger sans donner le mot détecté ; la limite par seconde est déjà dans la SPEC §5.4. Rattrapé par la revue d'Alakazam. | Oui. | `contracts/asyncapi.yaml` |

## Vérification serveur de l'anti-robot (ticket n° 96, décisions du 2026-12-11)

| Choix | Alternatives | Pourquoi | Utile vraiment ? | Tracé |
|---|---|---|---|---|
| Bibliothèque officielle `org.altcha:altcha` 2.1.1 (MIT) | Vérification HMAC + PBKDF2 écrite à la main | Pas de cryptographie maison (ADR 0015) ; dépendance légère, scannée par Trivy. | Oui ; une dépendance de plus à suivre. | `backend/pom.xml` |
| Vérification dans `identity`, interface nommée `identity.antibot` | Nouveau module `antibot` ; `shared` | `calls` dépend déjà d'`identity` ; pas de module ni d'ADR de plus ; `shared` reste minimal. | Oui. | `fr.ephemere.identity.antibot` |
| Limite de 30 défis par minute et par adresse IP, clé en HMAC, effacée au bout d'une minute | Limite globale sans donnée personnelle | Une limite globale laisse un seul robot bloquer tout le monde ; l'IP n'est jamais stockée en clair et vit une minute. | Oui. | `IssueAntiBotChallenge`, `RedisRateLimiter` |
| Clés de toutes les limites de fréquence en HMAC (e-mail compris) | SHA-256 simple (avant) | Un SHA-256 d'une IP ou d'un e-mail connu se retrouve par essais ; pas avec une clé secrète. | Oui. | `RedisRateLimiter` |
| Usage unique par la signature du défi, `SET NX` jusqu'à `expiresAt` | Liste en mémoire | Atomique, survit à plusieurs requêtes simultanées, expire seul. | Oui. | `RedisSolvedChallengeRegistry` |

## Propositions en attente de décision de l'humain (2026-12-09)

- **SonarQube à la place de (ou en plus de) CodeQL.** Décision de l'humain à prendre ; elle remplacerait l'ADR 0011 sur ce point.
- **Recoupement `codeql (actions)` / KICS** sur les workflows : à comparer avant de retirer l'un des deux.

## Décisions prises (2026-12-09)

- **Jobs front fusionnés** en `front-verify` (un seul `npm ci`). Alternative écartée : garder trois jobs pour un rouge plus précis ;
  la contrepartie (première étape en échec arrête le job) est acceptée. Tracé : décision C5, ADR 0011, PR n° 44.
- **Image construite une seule fois** : le job `app-image` (workflow Security) fait le test de fumée puis scanne la même image.
  Alternatives écartées : un artefact partagé entre trois jobs (plus complexe), le job dans `ci.yml` (perdrait le rescan hebdomadaire
  de l'image). Tracé : décision C5, ADR 0011, PR n° 44.

## Points relevés pendant la passe (à décider par l'humain)

- `front-e2e` n'est pas un contrôle requis du ruleset.
- `app-image` et `trivy-image` construisent chacun l'image : travail dupliqué.
- Le swap du VPS peut écrire de la mémoire Redis sur disque : à traiter au ticket d'hébergement.
- `required_approving_review_count: 0` : seul le contrôle Alakazam bloque, puis le clic de l'humain.
