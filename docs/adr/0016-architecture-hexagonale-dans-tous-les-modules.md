# ADR 0016 : Architecture hexagonale dans tous les modules métier

- **Statut :** accepté (2026-12-10)
- **Date :** 2026-12-10
- **Décisions liées :** A7 (révisée), A1
- **Remplace en partie :** ADR 0001, section « Organisation interne » seulement. Le reste de l'ADR 0001 (monolithe
  modulaire, modules, API publique ou événements) reste valable.

## Contexte
L'ADR 0001 retenait deux vitesses : l'architecture hexagonale (`domain`, `application`, `infrastructure`, `web`)
là où se trouvent de vraies règles métier, des couches simples (`web`, `service`, `repository`) ailleurs.
Le porteur du projet (orchestrateur et architecte) préfère une seule architecture pour tout le back, pour trois raisons :
- un domaine pur se teste en millisecondes, sans Spring ni base, dans tous les modules ;
- un stockage (Redis, PostgreSQL) reste remplaçable derrière un port ;
- une seule règle à appliquer pour les agents et pour le relecteur : plus besoin de décider si un module est « à règles »
  ou « simple », une classification qui devient fausse dès qu'un module grossit.

## Options
1. **Deux vitesses** (ADR 0001) : hexagonale seulement là où il y a des règles, couches simples ailleurs.
   Moins de classes dans les modules simples, mais deux styles à connaître et un classement à tenir à jour.
2. **Hexagonale dans tous les modules métier.** Une seule structure, au prix de classes supplémentaires (ports,
   adaptateurs, mappers) dans les modules simples.
3. **Couches simples partout.** Le plus rapide à écrire, mais la règle métier dépend de JPA et de Spring.
   Écartée dès l'ADR 0001 pour les modules à règles.

## Décision
**Option 2.** Les modules `identity`, `calls`, `chat`, `moderation` et `admin` ont tous la structure
`domain` ← `application` ← `infrastructure` et `web` :
- `domain` pur : aucune dépendance à Spring, JPA, Redis ni au web ;
- `application` : un cas d'usage par intention, et les ports (interfaces) dont il a besoin ;
- `infrastructure` : les adaptateurs qui implémentent ces ports (PostgreSQL, Redis, e-mail, horloge) ;
- `web` : contrôleurs et listeners STOMP fins ;
- les dépendances pointent toujours vers le domaine.

Garde-fous contre la sur-ingénierie (règle 8 de CLAUDE.md) :
- **Un port n'existe que pour une vraie dépendance sortante** : stockage, horloge, envoi d'e-mail, autre module.
  Jamais pour une classe interne.
- **Même structure, pas même taille.** Un module simple a un domaine réduit à quelques objets valeur et un cas d'usage
  par opération. On ne crée aucun package ni aucune couche vide pour remplir un schéma.
- Le module `shared` n'a pas de règle métier : il est hors de cette règle et reste minimal.
- Le modèle de persistance est séparé du modèle de domaine dans tous les modules (un mapper simple suffit).

## Conséquences
- (+) Tests de domaine sans Spring dans tous les modules, y compris pour les tests de mutation.
- (+) Un stockage se remplace en écrivant un adaptateur, sans toucher aux règles.
- (+) Une seule règle, plus simple à appliquer pour les agents et à relire.
- (−) Plus de classes (ports, adaptateurs, mappers) dans les modules simples, avec un domaine parfois presque vide.
  Le garde-fou « un port pour une vraie dépendance sortante » limite les classes passe-plat.
- (−) La règle « le domaine ne dépend ni de Spring ni de JPA » n'est vérifiée par aucun test aujourd'hui : un test
  d'architecture est à créer dans un ticket. En attendant, c'est le relecteur (Alakazam) qui la contrôle.
