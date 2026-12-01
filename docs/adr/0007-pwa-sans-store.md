# ADR 0007 : PWA Angular mobile-first, sans store en V1

- **Statut :** accepté
- **Date :** 2026-12-01
- **Décisions liées :** T2, D1

## Contexte
L'usage est surtout mobile, le soir. La règle 1.2 des conditions de l'App Store d'Apple cite le
« chat aléatoire ou anonyme » parmi les types d'applications pouvant être retirés. L'App Store iOS
est donc très probablement fermé au concept, quelle que soit la technologie.

## Options
1. **PWA Angular**, sans store.
2. **App native ou multiplateforme** (Flutter, React Native), avec publication en store.
3. PWA et app Android via Capacitor dès la V1.

## Décision
**PWA Angular 22, conçue d'abord pour le mobile, sans store en V1.**

- Installable sur l'écran d'accueil. Un écran d'aide guide l'installation sur iOS et Android.
- **Notifications push web** : « quelqu'un a rejoint ton appel », « ton interlocuteur a répondu ».
  Sur iOS, elles exigent que la PWA soit installée.
- **Angular Material** avec un thème entièrement personnalisé (D1), pour que plusieurs agents
  produisent une interface homogène.
- L'architecture reste compatible avec **Capacitor** pour une app Android en V2.

## Conséquences
- (+) Une seule base de code, mises à jour instantanées, aucune validation de store.
- (−) Pas de présence en store pour faire découvrir l'application. Installation manuelle sur iOS.
- Les notifications push supposent un service worker et des clés VAPID, gérées comme des secrets.
