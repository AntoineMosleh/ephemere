---
name: rediger-adr
description: Rédige un ADR (Architecture Decision Record) Éphémère dans docs/adr/ et met à jour le registre des décisions. À utiliser quand une décision structurante est prise ou remise en cause.
---

# Rédiger un ADR

## Quand
- Une décision est coûteuse à changer plus tard (technologie, architecture, données, sécurité, organisation).
- Une décision existante est remise en cause : on écrit un **nouvel** ADR, qui *remplace* l'ancien.
  On ne réécrit jamais l'histoire.

## Comment
1. Numéro suivant : `ls docs/adr/`. Nom de fichier `NNNN-titre-court.md`.
2. Toujours présenter **au moins deux options** et leurs compromis.
3. Statut **proposé** tant que l'humain n'a pas validé. Puis **accepté**, ou **remplacé par NNNN**.
4. Ajouter ou mettre à jour la ligne correspondante dans `docs/decisions.md`.
5. Si un ADR est remplacé, mettre à jour son statut (« remplacé par NNNN ») sans modifier le reste.

## Modèle

```markdown
# ADR NNNN : <titre>

- **Statut :** proposé | accepté | remplacé par NNNN
- **Date :** AAAA-MM-JJ
- **Décisions liées :** <identifiants du registre>

## Contexte
<Le problème, les contraintes, ce qui pousse à décider maintenant.>

## Options
1. **<Option A>** : <description>
2. **<Option B>** : <description>

## Décision
<L'option retenue et ses modalités concrètes.>

## Conséquences
- (+) <bénéfice>
- (−) <coût ou risque accepté>
```
