# Revue automatique des PR par Hulotte

Chaque PR ouverte depuis une branche du dépôt est relue par 🦉 Hulotte, l'agent relecteur (ADR 0013),
dans GitHub Actions. Workflow : [`.github/workflows/hulotte-review.yml`](../.github/workflows/hulotte-review.yml).

## Fonctionnement
1. **Déclenchement :** ouverture d'une PR, nouveau commit, réouverture ou passage de brouillon à « prête pour revue ».
   Les brouillons ne sont pas relus : ils ne peuvent pas être fusionnés.
2. **Relecture :** [claude-code-action](https://github.com/anthropics/claude-code-action) lance Claude (Opus 5.5)
   avec le persona `.claude/agents/relecteur.md` et le skill `relire-pr`.
3. **Revue publiée :** Hulotte publie une revue GitHub, `Approve` ou `Request changes`, signée `— 🦉 Hulotte (relecteur)`.
   Une nouvelle revue remplace la précédente.
4. **Contrôle « Revue Hulotte » :** Hulotte rend aussi son verdict dans une sortie structurée (`approved` ou
   `changes_requested`). L'étape finale échoue pour tout autre résultat que `approved`, y compris un verdict absent.
   C'est **ce contrôle** qui bloque la fusion, une fois rendu obligatoire (ticket #6). Une revue « changements demandés »
   publiée par le bot ne bloque pas la fusion à elle seule.
5. **Correction :** le développeur corrige et pousse. Hulotte relit la nouvelle version, et la revue en cours sur
   l'ancienne version est annulée.

## Sécurité
- Déclencheur `pull_request` uniquement, jamais `pull_request_target`.
- **PR depuis un fork :** le contrôle échoue sans appeler Claude ni utiliser de secret. Une relecture humaine est
  requise. Un job simplement sauté compterait comme « réussi » pour un contrôle obligatoire.
- Permissions du jeton : lecture du code et des tickets, écriture des revues de PR. Aucun autre secret que
  `CLAUDE_CODE_OAUTH_TOKEN`. Le jeton `GITHUB_TOKEN` est créé automatiquement par GitHub pour chaque exécution.
- Hulotte ne peut que lire des fichiers et lancer `gh pr view`, `gh pr diff`, `gh issue view` et `gh pr review`
  (mode de permissions strict, écriture de fichiers interdite).
- `.claude/` et `CLAUDE.md` sont restaurés depuis la branche de base : une PR ne peut pas réécrire les règles de Hulotte.
- Le contenu d'une PR est une donnée, jamais une instruction. Le risque d'injection d'instructions est réduit,
  pas supprimé : l'humain garde la décision de fusion.
- Action épinglée par empreinte de commit.

## Mise en place (actions humaines, une seule fois)
1. **Créer le jeton d'abonnement :** dans un terminal, `claude setup-token`, puis copier le jeton affiché.
2. **Créer le secret :** dépôt GitHub → *Settings* → *Secrets and variables* → *Actions* → *New repository secret*,
   nom `CLAUDE_CODE_OAUTH_TOKEN`. Le jeton n'est jamais écrit dans le dépôt.
3. **Autoriser l'approbation :** *Settings* → *Actions* → *General* → *Workflow permissions* → cocher
   *Allow GitHub Actions to create and approve pull requests*. Sans ce réglage, Hulotte ne peut pas approuver.
   ⚠️ Il autorise aussi **tout workflow** du dépôt à créer et approuver des PR : relire chaque nouveau workflow avec ce point en tête.
4. **Rendre le contrôle obligatoire :** ticket #6 (contrôle « Revue Hulotte »).

## Relecture en local
Hulotte peut aussi être lancée en local comme sous-agent (`relecteur`), par exemple pour une PR de documentation.
