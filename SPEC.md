# Éphémère : spécification produit V1

> Statut : validée le 2026-12-01. Toute évolution passe par une décision consignée dans
> [docs/decisions.md](docs/decisions.md) et, si elle est structurante, par un ADR.

## 1. Manifeste

Les IA et les robots prennent une place croissante dans nos vies, jusque dans nos confidences.
Éphémère part du principe inverse : **rien ne remplace une vraie discussion entre deux humains**,
avec leurs avis, leur vécu et leurs conseils.

Éphémère est une *safe place* : on y lance un sujet, un inconnu le rejoint, on discute
le temps d'une veillée, puis la conversation disparaît. L'anonymat permet de parler sans jugement.

> L'IA a servi à construire l'outil. Elle n'entre jamais dans les conversations.

## 2. Positionnement et limites

- Éphémère est un **espace de discussion entre pairs**. Ce n'est **pas** un service d'écoute
  psychologique ni un service d'urgence. Ce point est dit clairement dans l'accueil et les CGU.
- Le ton reste celui d'une *safe place* : bienveillant, tutoiement, sans pression.
- Un **unique encart 3114** figure sur la page d'accueil. Aucun autre numéro ni message d'aide n'apparaît
  dans l'application (ADR 0014).
- Réservé aux **personnes majeures** (18 ans et plus).

## 3. Glossaire

| Terme | Définition |
|---|---|
| **Appel** | Un sujet lancé par une personne, visible sur le mur, en attente d'un interlocuteur. |
| **Lanceur** | La personne qui a créé l'appel. |
| **Rejoignant** | La personne qui rejoint un appel. |
| **Mur** | La liste des appels ouverts. |
| **Discussion** | L'échange en temps réel entre le lanceur et le rejoignant. |
| **Créneau** | La plage horaire d'ouverture du service : 18h–2h, heure de Paris. |
| **Soirée** | Un créneau donné (par exemple du lundi 18h au mardi 2h). |

## 4. Parcours principaux

### 4.1 Inscription et connexion
1. La personne saisit son e-mail et reçoit un **lien magique** (pas de mot de passe).
2. À la première connexion, un parcours court (environ 30 secondes) : date de naissance (obligatoire, refus si moins de 18 ans), case
   « je certifie avoir 18 ans ou plus », acceptation des CGU.
   Elle choisit aussi son sexe : **homme, femme, ou ne souhaite pas le dire**. Ce choix n'est
   **pas modifiable dans l'application**. Une correction se demande au modérateur, qui la traite lui-même.
   Une case, décochée au départ et modifiable ensuite, permet d'**afficher son sexe à son interlocuteur**.
3. Facultatif : département, modifiable ou retirable à tout moment.
4. L'e-mail n'est **jamais** affiché aux autres utilisateurs.
5. Une protection anti-robot auto-hébergée (défi de calcul invisible) s'applique à l'inscription.

### 4.2 Lancer un appel
1. Possible uniquement **pendant le créneau** (18h–2h).
2. Le lanceur saisit un sujet (titre court et, si besoin, quelques lignes) et indique une catégorie :
   soit une **suggestion** (envie de parler, actualité, vie quotidienne, relations, travail et études),
   soit une **catégorie libre de 50 caractères maximum**.
   Il choisit aussi **à qui il veut parler** : tout le monde (par défaut) ou
   **les personnes du même sexe que lui**. Cibler un autre sexe est impossible. Ce choix est réservé aux personnes ayant renseigné leur sexe.
3. L'appel apparaît sur le mur avec : **sujet, catégorie, âge** (si le lanceur l'a choisi). **Le pseudo n'apparaît jamais sur le mur.**
   **Le sexe n'apparaît jamais sur le mur**, et le public choisi non plus.
   Un appel à public restreint n'est **visible et joignable** que par les personnes concernées ; la règle
   est appliquée côté serveur. Une personne sans sexe renseigné ne voit que les appels ouverts à tous.
   Le sexe est **déclaratif** : l'interface ne présente jamais ce choix comme une garantie.
4. Un appel reste sur le mur jusqu'à ce que quelqu'un le rejoigne, que le lanceur le retire, ou
   jusqu'à **2h du matin**, fermeture du mur. Il n'y a pas d'autre délai d'expiration.
5. Une personne ne peut avoir **qu'une seule activité à la fois** : un appel ouvert *ou* une discussion en cours.

### 4.3 Rejoindre un appel
1. Depuis le mur, la personne choisit un appel et le rejoint.
2. La discussion démarre. Chaque participant voit alors les détails que l'autre a choisi de
   partager : **pseudo**, tiré au hasard à chaque création d'appel et à chaque jonction. Il est composé d'un animal
   ou d'un personnage connu de film ou de série, suivi d'un adjectif, pris dans des listes versionnées dans le dépôt.
   La personne ne choisit pas son pseudo et ne saisit aucun texte libre. Le pseudo tiré pour le rejoignant est
   différent de celui du lanceur. La personne ne peut ni changer son pseudo, ni en tirer un autre. Puis âge, sexe, département.
3. Le lanceur reçoit une **notification push** (« quelqu'un a rejoint ton appel »).
4. Hors créneau, chacun peut demander une **notification à l'ouverture**. Les notifications se coupent dans le compte.

### 4.4 Discussion
- **Texte et émojis uniquement.** Pas de photos, vidéos, fichiers, liens ni coordonnées.
- Durée initiale : **45 minutes**.
- À **5 minutes de la fin**, un encart non bloquant dans la discussion propose aux deux une
  **prolongation de 30 minutes**, sans pop-up. Elle n'est accordée que si **les deux acceptent**.
  Un refus ou une absence de réponse laisse la discussion aller au bout du temps, sans indiquer
  à l'autre qui a refusé. Le nombre de prolongations n'est pas plafonné.
- Il n'y a **aucune fermeture pour inactivité** : chacun prend le temps qu'il veut pour répondre.
- Le décompte du temps restant est affiché discrètement, sans pression.
- Le mur affiche que **le mur ferme à 2h mais qu'une discussion commencée peut continuer après**, tant que les
  deux acceptent les prolongations.
- Une discussion commencée avant 2h peut se poursuivre au-delà de 2h jusqu'à la fin de sa durée
  (prolongations comprises).
- En cas de perte de connexion, le participant retrouve l'historique de la discussion en cours.

### 4.5 Fin d'une discussion
Une discussion se termine dans trois cas :
1. un participant clique sur « Terminer » ;
2. le temps est écoulé sans prolongation acceptée par les deux ;
3. un signalement (voir 5.3).

À la fin :
- le lanceur choisit **« Terminer et reproposer le sujet »** ou **« Terminer »** ;
  c'est aussi le cas quand le rejoignant est parti ;
- un sujet reproposé **ne peut pas être rejoint par la même personne**, et reste sur le mur jusqu'à 2h du matin au plus tard ;
- chacun peut laisser un retour anonyme du type « cette discussion m'a fait du bien 👍 » ;
- **tous les messages sont effacés** immédiatement ;
- il est **impossible de se recontacter**. La discussion est strictement éphémère.

## 5. Sécurité et modération

### 5.1 Filtre local (sans IA, sans tiers)
- Chaque message passe par un **filtre local** côté serveur, à base de mots-clés et de motifs :
  coordonnées (numéros, e-mails, pseudos de réseaux sociaux), liens, insultes, contenu sexuel.
- Le filtre s'applique aussi à **tous les textes du mur** (sujet, description, catégorie libre),
  avant publication.
- Un message interdit est **bloqué avant l'envoi** : l'auteur voit pourquoi, l'autre ne reçoit rien.
- Au **3e texte du mur bloqué**, l'accès à l'application est **interdit pendant 1 jour**, automatiquement
  (compteur remis à zéro à chaque soirée). La règle des discussions, ci-dessous, reste distincte.
- Au **3e blocage** dans une même discussion, celle-ci est fermée et un **signalement automatique** est créé
  (donc une suspension jusqu'à 2h).
- La liste des mots-clés est **hors du dépôt public**, chargée depuis la configuration de production.
- **Aucun message n'est jamais envoyé à une IA ni à un service tiers.**

### 5.2 Personnes en difficulté
- Éphémère est un **lieu de discussion**. L'application ne détecte pas la détresse, n'oriente pas vers un
  numéro pendant une discussion et ne demande pas aux participants de veiller l'un sur l'autre (ADR 0014).

### 5.3 Signalement et blocage
- Un signalement **ferme immédiatement** la discussion et **bloque** l'autre personne pour le signalant.
- Motifs de signalement : harcèlement, contenu sexuel, propos haineux, partage de coordonnées,
  **utilisateur probablement mineur**, autre.
- Les messages de **cette discussion uniquement** sont conservés **chiffrés**, **30 jours au maximum**,
  consultables uniquement depuis le back-office de modération, puis supprimés.
- La personne signalée est **suspendue jusqu'à la fin de la soirée** (2h) dès le premier signalement.
- Garde-fous contre les signalements abusifs :
  - 2 signalements maximum par compte et par soirée ;
  - un signalement jugé abusif par le modérateur compte comme une faute pour son auteur.
    Au 2e, il perd le droit de signaler, puis il est suspendu.

### 5.4 Modération humaine
- **Toute décision au-delà de la suspension de soirée et de l'interdiction d'un jour (5.1) est prise par un humain** (le modérateur).
- Sanctions : avertissement, suspension de 7 jours, bannissement définitif.
- Chaque décision est **motivée** auprès de la personne concernée (motif, durée, recours), comme l'exige le DSA.
- Accès au back-office : lien magique **et second facteur** (code ou clé d'accès). Chaque consultation est journalisée, sans contenu.
- Back-office : file des signalements triée par gravité, « mineur présumé » en tête.
- Un compte banni ne peut pas se réinscrire (empreinte salée de l'e-mail conservée).

### 5.5 Protection contre les robots et les abus
- Défi de calcul auto-hébergé (de type ALTCHA) à l'inscription et à la création d'un appel.
- Limites de fréquence : comptes par IP, appels par jour, messages par seconde, signalements par soirée.

## 6. Données et RGPD

| Donnée | Où | Durée |
|---|---|---|
| E-mail | PostgreSQL | Durée du compte |
| Date de naissance, sexe et département (facultatifs) | PostgreSQL | Durée du compte |
| Appels (sujet, catégorie, statut) | PostgreSQL | Purgés après expiration ou fin |
| **Messages d'une discussion** | **Redis, en mémoire uniquement** | **Effacés à la fin de la discussion** |
| Messages d'une discussion signalée | PostgreSQL, chiffrés | 30 jours maximum |
| Signalements et sanctions | PostgreSQL | Durée nécessaire à la modération |
| Journal d'identification (compte, date, IP si exigée) | PostgreSQL, table séparée | 1 an (obligation légale d'hébergeur) |
| Empreinte de l'e-mail d'un compte banni, ou supprimé pendant une sanction | PostgreSQL | Durée de la sanction |

- **Promesse publique : « on ne garde jamais vos conversations. »**
- Suppression du compte **immédiate**, par l'utilisateur lui-même. Si une sanction est en cours, une
  **empreinte salée de l'e-mail** est gardée jusqu'à sa fin, et l'écran de suppression l'annonce.
- Purge automatique des comptes inactifs depuis **12 mois**.
- Hébergement exclusivement **en France** (OVHcloud).
- Seul sous-traitant : le service d'envoi des e-mails de connexion, qui ne voit que l'adresse e-mail.
  Il est couvert par un contrat de traitement (DPA).
- Éditeur : **particulier, éditeur non professionnel** (LCEN art. 1-1 II). Ses coordonnées sont
  transmises à l'hébergeur, pas affichées au public.
- Points à faire relire par un juriste avant ouverture : CGU, politique de confidentialité, liste
  exacte des données d'identification à conserver (décrets du 20 octobre 2021).

## 7. Design

- Interface **en français**, tutoiement, accessibilité **WCAG AA**.
- Ambiance **« veillée »**, palette **Prune** : thème sombre uniquement (fond prune quasi noir, accent corail,
  champs et bulles lavande, texte crème rosé). Jetons officiels : [docs/design/tokens.md](docs/design/tokens.md).
- Angular Material avec un thème entièrement personnalisé.
- **Les maquettes d'abord :** les écrans clés sont maquettés et validés dans `docs/design/` avant
  tout ticket d'interface.

## 8. Hors périmètre V1

- Application sur les stores (l'App Store iOS est exclu par la règle 1.2 d'Apple ; une app Android via Capacitor est envisageable en V2).
- Chiffrement de bout en bout (l'architecture ne doit pas l'interdire).
- Images, vidéos, vocal, liens.
- Recontact, amis, historique des discussions.
- Modération assistée par IA.
- Supervision avancée (Prometheus, Grafana).
- Discussions de groupe, langues autres que le français.

## 9. Critères de réussite de la V1

- Deux inconnus peuvent se trouver, discuter 45 minutes, prolonger puis terminer, sans qu'aucun
  message ne subsiste ensuite.
- Un comportement abusif est bloqué, signalé et sanctionné en moins d'une soirée.
- Le projet est public, documenté (ADR) et entièrement construit par des agents sous validation humaine.
