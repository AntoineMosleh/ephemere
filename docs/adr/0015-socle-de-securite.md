# ADR 0015 : Socle de sécurité

- **Statut :** accepté (2026-12-04)
- **Date :** 2026-12-04
- **Décisions liées :** S1 à S10, A5, C2

## Contexte
Éphémère met en relation des inconnus et manipule des conversations intimes. La sécurité est la priorité
(règle 9 de CLAUDE.md). Les ADR existants couvrent des points isolés (sessions, filtre, données, CI) ;
il manque un référentiel commun et une liste de contrôles vérifiables.

## Options
1. **Socle complet**, aligné sur OWASP ASVS niveau 2 (référentiel de vérification de la sécurité applicative).
2. **Socle léger**, limité à l'OWASP Top 10 (les dix risques web les plus courants).

## Décision : option 1
La version d'ASVS à retenir (la plus récente publiée) est **à confirmer** avant acceptation.

**Transport**
- TLS 1.3 de préférence, 1.2 au minimum, certificats automatiques (Caddy). HSTS.
- WebSocket uniquement en `wss://`. Vérification de l'en-tête `Origin` à la poignée de main.

**Navigateur**
- Politique de sécurité de contenu (CSP) stricte : aucun script en ligne, `frame-ancestors 'none'`.
- Trusted Types côté Angular si compatible, `Referrer-Policy: no-referrer`, `Permissions-Policy` restrictive,
  `X-Content-Type-Options: nosniff`.

**Identité et sessions**
- Lien magique : jeton aléatoire long, usage unique, valide 15 minutes, stocké sous forme d'empreinte.
- Cookie de session `__Host-`, `HttpOnly`, `Secure`, `SameSite=Strict`, renouvelé à la connexion, délai d'inactivité.
- Modérateur : second facteur, **clé d'accès (passkey, WebAuthn) de préférence** à un code à usage unique.
- Contrôle d'accès vérifié côté serveur sur chaque requête et chaque destination STOMP.

**Données**
- Discussions signalées chiffrées en AES-256-GCM, clé hors base, rotation documentée.
- Comptes PostgreSQL au moindre privilège ; PostgreSQL et Redis jamais exposés hors du réseau Docker ; Redis protégé par ACL.
- Sauvegardes chiffrées.

**Chaîne logicielle**
- Dependabot, CodeQL, détection de secrets avec blocage à l'envoi (push protection).
- Analyse des dépendances et de l'image Docker (par exemple Trivy) et inventaire des composants (SBOM).
- Actions GitHub épinglées par empreinte de commit.

**Exécution**
- Conteneurs non root, système de fichiers en lecture seule, images de base minimales.
- Limites de fréquence et protection anti-robots (S9).

**Vérification**
- Tests de non-régression de sécurité (matrice d'accès, CSRF, en-têtes) dans la CI.
- Analyse dynamique de base (par exemple OWASP ZAP en mode passif) sur la recette.
- Section sécurité de la checklist de Alakazam.

## Conséquences
- (+) Un référentiel reconnu, vérifiable point par point, valorisant sur un CV.
- (−) Plus de travail de configuration et quelques outils supplémentaires en CI.
- Les outils et versions précis sont confirmés dans la documentation officielle au moment des tickets correspondants.
