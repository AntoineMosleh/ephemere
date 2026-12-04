# ADR 0009 : Conservation des données et RGPD

- **Statut :** accepté, **sous réserve d'une relecture juridique avant ouverture**
- **Date :** 2026-12-01
- **Décisions liées :** S1, S2, S3, S4, S8, H1

## Contexte
Les messages peuvent révéler des données sensibles (santé, orientation, religion). Éphémère est un
**hébergeur** au sens de la LCEN et du DSA. Des obligations de conservation de données
d'identification s'appliquent (décrets du 20 octobre 2021). Le porteur est un particulier.

## Décision
- **Statut d'éditeur :** particulier, éditeur non professionnel (LCEN art. 1-1 II, depuis la loi SREN
  de 2024). Les mentions légales affichent l'hébergeur. L'identité de l'éditeur est transmise à l'hébergeur.
- **Messages :** uniquement en mémoire (Redis sans persistance), effacés à la fin de la discussion.
  Les échanges sont protégés en transit par TLS. Le serveur voit les messages au passage, pour le filtre.
- **Discussion signalée :** copie **chiffrée** (clé hors base, dans un secret de production) dans
  PostgreSQL, **30 jours maximum**, accessible uniquement depuis le back-office. Suppression automatique.
- **Journal d'identification :** table séparée. Identifiant du compte, date, IP si le texte l'exige,
  pour l'inscription et chaque discussion. **Jamais de contenu.** Conservation 1 an. Accès réservé
  aux réquisitions judiciaires. La liste exacte des champs est **à confirmer sur Légifrance**.
- **Compte :** e-mail, date de naissance, sexe et département facultatifs.
  - Suppression immédiate par l'utilisateur.
  - Purge automatique après 12 mois d'inactivité.
  - Compte supprimé pendant une sanction : empreinte salée de l'e-mail gardée jusqu'à la fin de la sanction (précisé le 2026-12-03).
  - Compte banni : seule une empreinte salée de l'e-mail est conservée, pour bloquer la réinscription.
- **Appels :** supprimés après expiration ou fin.
- **Sous-traitant unique :** le service d'envoi d'e-mails (Brevo envisagé), qui ne voit que l'adresse e-mail. Un DPA est signé.
- **Hébergement :** en France (ADR 0012).
- **Bases légales (à valider) :** exécution du contrat (service), intérêt légitime (sécurité,
  modération), obligation légale (journal d'identification).
- **Chiffrement de bout en bout :** hors V1. L'architecture ne doit pas l'interdire.

## Conséquences
- (+) Promesse publique tenable : « on ne garde jamais vos conversations ».
- (−) Le journal d'identification nuance le « on ne garde rien ». La politique de confidentialité l'explique clairement.
- **À faire avant ouverture :** CGU, politique de confidentialité, registre des traitements,
  liste des données d'identification, relecture par un juriste.
