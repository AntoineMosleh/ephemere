# Réglages de sécurité du dépôt

Réglages GitHub appliqués au dépôt (ticket #6, ADR 0011, 0013, 0015). Ils vivent dans GitHub, pas dans le code :
ce document et [`.github/rulesets/main.json`](../.github/rulesets/main.json) les décrivent pour qu'ils soient relus
et reproductibles. Toute modification passe par une PR qui met à jour ces fichiers, puis par l'humain qui l'applique.

## Branche `main` : ruleset « main »
Défini dans [`.github/rulesets/main.json`](../.github/rulesets/main.json).

| Règle | Effet |
|---|---|
| Aucun contournement (`bypass_actors` vide) | S'applique **à tout le monde, administrateurs compris** : aucun push direct, même en urgence (décision validée). |
| `pull_request` | Toute modification de `main` passe par une PR. Fils de discussion à résoudre avant fusion. Fusion par **squash** uniquement. |
| `required_status_checks` | Contrôles obligatoires, verts et **à jour avec `main`** (`strict`) : `Revue Alakazam`, `back-verify`, `app-image`, `contract-lint`, `front-verify`, `codeql (java-kotlin)`, `codeql (javascript-typescript)`, `codeql (actions)`, `kics`, `trivy-deps`. |
| `code_scanning` | Fusion bloquée si CodeQL signale une alerte de sécurité de gravité **haute ou plus**, ou une alerte de niveau « erreur » (#14). CodeQL doit aussi avoir des résultats sur `main`. |
| Source des contrôles (`integration_id: 15368`) | Les contrôles doivent venir de **l'application GitHub Actions**. Un statut publié à la main par l'API (par exemple avec le jeton d'un agent) ne compte pas. |
| `required_linear_history` | Historique linéaire, sans commit de fusion. |
| `non_fast_forward`, `deletion` | Pas de réécriture forcée de l'historique, pas de suppression de `main`. |

Approbations requises : **0**. Les PR sont ouvertes avec le compte de l'humain (les agents utilisent sa connexion `gh`),
et GitHub interdit d'approuver sa propre PR. Le verrou est donc le contrôle « Revue Alakazam », puis la décision de
fusion de l'humain.

**PR à jour avec `main` :** après chaque fusion, les autres PR ouvertes doivent être mises à jour (bouton
« Update branch »). Cela relance la CI et une relecture d'Alakazam.

## Règle humaine : relire soi-même tout changement de `.github/`
Avec le déclencheur `pull_request`, une PR exécute **sa propre version** des workflows. Une PR qui modifie
`.github/workflows/` pourrait donc affaiblir un contrôle (par exemple remplacer une étape par `exit 0`) et le faire
passer au vert. Un fichier `CODEOWNERS` imposant ta revue est impossible tant que les PR sont ouvertes avec ton compte.

➡️ **Avant de fusionner une PR qui touche `.github/`, l'humain relit lui-même ce diff**, en plus du verdict d'Alakazam.
Évolution possible : un compte GitHub dédié aux agents, qui permettrait `CODEOWNERS` avec revue obligatoire.

## Fusion et branches
- Fusion par squash uniquement ; fusion classique et rebase désactivés.
- Branche supprimée automatiquement après fusion.

## Secrets et dépendances
- Détection de secrets (*secret scanning*) et **blocage à l'envoi** (*push protection*) : un commit contenant un
  secret au format reconnu par GitHub est refusé au `git push`.
- **Alertes Dependabot** : signalent les dépendances qui ont une faille connue.
- **Mises à jour de sécurité Dependabot** : ouvrent automatiquement une PR qui corrige ces failles.
- **Mises à jour régulières** (`.github/dependabot.yml`, #14) : chaque lundi, pour Maven, npm (`frontend`, `contracts`),
  GitHub Actions, le Dockerfile et Compose. Délai de **7 jours** (`cooldown`) avant de proposer une nouvelle version,
  pour laisser le temps de repérer une version piratée.

## Analyses de sécurité (#14)
| Contrôle | Outil | Analyse | Bloque si |
|---|---|---|---|
| `codeql (…)` | CodeQL, suite `security-extended` | Code Java, TypeScript et workflows | Alerte de sécurité haute ou plus (règle `code_scanning`) |
| `kics` | KICS | Dockerfile, Compose, workflows | Gravité haute ou critique (`--fail-on critical,high`) |
| `trivy-deps` | Trivy | Dépendances Maven et npm, développement compris | Faille critique |
| `app-image` | Test de fumée puis Trivy | Image Docker de l'application, construite une seule fois ; Trivy produit aussi son SBOM (CycloneDX, conservé 90 jours) | Test de fumée en échec, ou faille critique |

- Tous les résultats, même non bloquants, sont publiés dans l'onglet **Security** (format SARIF), visible des seuls administrateurs.
- Trivy et KICS tournent depuis leurs **images officielles figées par empreinte**, jamais par leurs actions GitHub
  (détournées en mars 2026).
- CodeQL et Trivy tournent aussi chaque semaine : de nouvelles failles et règles paraissent sans que le code change.
- Les journaux de la CI sont **publics** : un contrôle bloquant n'y écrit jamais le détail d'une faille (rapport jetable,
  message générique renvoyant à l'onglet Security).
- Trivy analyse l'image depuis une archive (`docker save`), sans accès au socket Docker, qui lui donnerait la machine.
- Faux positifs de KICS : commentaire `# kics-scan ignore-line` sur la ligne précédente, jamais d'exclusion globale.

## Appliquer ou vérifier les réglages
Commandes `gh` (compte administrateur du dépôt, depuis la racine du dépôt) :

```bash
# Créer le ruleset (la première fois)
gh api --method POST repos/AntoineMosleh/ephemere/rulesets --input .github/rulesets/main.json
# Mettre à jour le ruleset existant (<id> donné par la commande de liste)
gh api repos/AntoineMosleh/ephemere/rulesets --jq '.[] | "\(.id) \(.name)"'
gh api --method PUT repos/AntoineMosleh/ephemere/rulesets/<id> --input .github/rulesets/main.json
# Alertes et mises à jour de sécurité Dependabot
gh api --method PUT repos/AntoineMosleh/ephemere/vulnerability-alerts
gh api --method PUT repos/AntoineMosleh/ephemere/automated-security-fixes
```

Quand un nouveau contrôle de CI devient obligatoire (#14, #15), on l'ajoute à `required_status_checks` dans
`main.json`, puis on met à jour le ruleset.

**Renommer, fusionner ou supprimer un contrôle : mettre à jour le ruleset avant de fusionner la PR.** Un contrôle requis
qui n'est plus produit par aucun job reste « en attente » pour toujours et bloque la fusion, y compris celle de la PR
qui le supprime. Ordre : la PR met à jour `main.json` et les workflows ; l'humain relit le diff de `.github/`, applique
`main.json` au ruleset (`gh api … PUT`), vérifie que les nouveaux contrôles de la PR passent, puis fusionne. Les autres PR
ouvertes doivent ensuite être mises à jour (« Update branch ») pour produire les nouveaux contrôles.
