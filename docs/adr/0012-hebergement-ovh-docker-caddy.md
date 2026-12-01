# ADR 0012 : Hébergement sur un VPS OVHcloud, Docker Compose et Caddy

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** H1, H2, H3, A8

## Contexte
Peu d'utilisateurs, un budget personnel, une promesse de confidentialité (données en France).
Les offres gratuites étudiées (Oracle Cloud Always Free, plateformes clés en main) récupèrent ou
mettent en veille les applications peu actives, et/ou sont soumises au droit américain.
Hetzner a fortement augmenté ses prix en 2026 et son entrée de gamme était indisponible.

## Décision
- **VPS OVHcloud**, en France. Le VPS-1 de la gamme 2027 propose 2 vCores, 4 Go de RAM et 40 Go NVMe,
  à partir d'environ 3,81 € HT par mois (relevé le 2026-12-01). Le **palier au-dessus** est recommandé
  pour accueillir la recette : fiche technique et prix à vérifier au moment de la souscription.
- **Souscription uniquement à la première mise en ligne.** Avant, tout tourne en local.
- **Docker Compose**, deux projets sur la même machine : `ephemere-prod` et `ephemere-staging`
  (bases séparées). Pas de Kubernetes.
- **Caddy** en proxy inverse : HTTPS automatique, WebSocket.
  - Front et API sous le **même domaine** (A8).
  - La recette est sur un sous-domaine protégé par mot de passe.
- **Durcissement :** Linux LTS, SSH par clé uniquement, pare-feu, fail2ban, mises à jour de sécurité automatiques.
- **E-mails de connexion :** service d'envoi européen (Brevo envisagé), DPA, enregistrements SPF, DKIM et DMARC.
- **Supervision minimale :**
  - points de santé Spring Actuator (non exposés publiquement) ;
  - journaux JSON structurés, **sans contenu de message** ;
  - surveillance de disponibilité externe avec alerte.
- **Sauvegardes :** `pg_dump` chiffré chaque nuit vers un stockage objet OVH dans une autre région,
  avec rotation. **Restauration testée** régulièrement. Redis n'est jamais sauvegardé, par conception.
- **Domaine :** à acheter au moment de la mise en ligne.

## Conséquences
- (+) Coût de l'ordre de 60 à 80 € par an, données en France.
- (−) Machine unique : la recette peut gêner la production si les ressources sont justes. On surveille la mémoire.
- Supervision avancée (Prometheus, Grafana, Loki) reportée en V2.
