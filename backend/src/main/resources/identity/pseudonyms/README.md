# Listes de pseudos

Pseudo tiré au hasard à chaque création d'appel et à chaque jonction (P13, SPEC §4.3) :
un **animal** ou un **personnage connu de film ou de série**, suivi d'un **adjectif**
(« Renard tranquille », « Gandalf sage »).

| Fichier | Contenu |
|---|---|
| `animals.json` | Animaux |
| `characters.json` | Personnages de films ou de séries |
| `adjectives.json` | Adjectifs, **invariables** en genre : ils s'accordent avec n'importe quel nom |

## Règles
- Ni personne réelle, ni insulte, ni mot ambigu : chaque ajout passe par une PR relue par un humain.
- Un mot par entrée, lettres, espaces, traits d'union et apostrophes seulement, 30 caractères au plus.
  Noms avec une majuscule, adjectifs en minuscules. `PseudonymListsTests` vérifie la forme, pas le sens.
- ⚠️ La liste des personnages doit être relue au regard du droit (noms protégés) avant la mise en production (P13).
