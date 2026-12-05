# Jetons de design : palette Prune

Source de vérité du thème pour le front (décision D3). Les maquettes (`maquettes.html`) en sont l'illustration.
Thème sombre uniquement. Toute nouvelle couleur passe par un jeton ajouté ici, contraste vérifié.

## Couleurs

| Jeton | Valeur | Usage |
|---|---|---|
| `--bg` | `#170E1C` | Fond de toutes les pages (la couleur la plus foncée) |
| `--surface` | `#3D2948` | Cartes, menus |
| `--surface-2` | `#4A3355` | Surfaces secondaires |
| `--border` | `#5E4266` | Bordures décoratives |
| `--border-strong` | `#A383A8` | Contour des champs (contraste ≥ 3:1) |
| `--text` | `#F8EEEA` | Texte principal (crème rosé) |
| `--text-muted` | `#DAC7D2` | Texte secondaire |
| `--accent` | `#F19A83` | Corail : boutons, liens, catégories, onglet actif, feu |
| `--accent-hover` | `#F6B4A2` | Survol des boutons |
| `--on-accent` | `#2B1521` | Texte sur le corail |
| `--accent-shadow` | `#B0605A` | Ombre portée des boutons |
| `--rose` | `#C77B91` | Rose poudré : détails de la scène (bûches, troncs) |
| `--field-bg` | `#A69BD8` | Fond des champs de saisie (lavande) |
| `--field-text` / `--field-muted` | `#170E1C` / `#3D2948` | Texte et aide dans les champs |
| `--bubble-them` | `#A69BD8` | Bulles de l'interlocuteur (lavande, texte `#170E1C`) |
| `--bubble-me` | `#69435F` | Mes bulles (violet prune, texte `--text`) |
| `--danger` / `--danger-bg` | `#FFB877` / `#4B2B33` | Alerte, message bloqué |
| `--help` / `--help-bg` | `#F4C4D1` / `#4A2A45` | Encart 3114 de l'accueil |

**Fragments de papier du mur :** papiers `#F5EBE3`, `#F3D9D6`, `#DDD7F3` en alternance, encre `#2B1521`,
texte secondaire `#5A4652`, catégorie et « Rejoindre » `#9B3F33`, punaise `--accent`.

**Scène :** ciel `#3B2746`, arbres `#533760`, premier plan `#3A2745`, sol `--bg`, lune `--text`,
silhouettes `#69435F`. Flamme : extérieur `--accent`, milieu `#FFC2A6`, cœur `#FFF4EC`, halo `#FFB59C`, fumée `#C2B3CC`.

## Contrastes vérifiés (WCAG AA : 4,5 pour le texte, 3 pour les contours)
Texte sur fond 16,5 · corail sur fond 8,7 · texte sur bouton corail 7,9 · texte des champs et des bulles lavande 7,4 ·
heures des bulles ≥ 5,1 · texte sur mes bulles 7,2 · contour des champs 5,7 · encre et catégorie sur papier ≥ 4,8.

## Typographie
- Titres : **IM Fell English** ; texte : **Alegreya Sans** (Google Fonts).
- Texte courant 16 px ; titres de l'accueil 30 px, des écrans 27 px.

## Formes et espacements
- Arrondi « découpé » : `14px 5px 16px 4px / 5px 15px 4px 14px` (boutons, champs, encarts).
- Espacements : 4, 8, 12, 16, 24, 32 px. Cibles tactiles d'au moins 44 px.

## Animations
Flamme : trois couches qui ondulent (1,3 s, 1,9 s, 2,6 s) et un halo (3,2 s). Extinction : environ 3 s
(sursaut, extinction des couches, braises, fumée, apparition du texte). Toujours désactivées si
`prefers-reduced-motion: reduce`.
