# Stratégie de communication — EPYC Jelly

Écrite le 15/12/2026, en attendant l'accès production Google Play.

## Le constat

Le marché des clients Jellyfin pour TV est **encombré** : l'app officielle, plus JellyWatch, Moonfin, Wholphin,
Void, JellyPlay, MuseVu, Plezy, Streamyfin… Plusieurs ont déjà une fiche Play, un site, voire des articles
« meilleur client Jellyfin 2026 ». Dire « un nouveau client Jellyfin » ne suffit donc pas : il faut **montrer**
en quoi EPYC Jelly est différente, et le faire là où sont les utilisateurs de Jellyfin.

**Ce qui nous distingue (à répéter partout, toujours dans le même ordre)**
1. **Belle** : interface « cinéma » inspirée du thème Abyss, fond et extrait qui suivent le titre survolé, ambiance.
2. **Partout** : Android TV, Google TV, Fire TV, téléphone, tablette, et bientôt les TV LG.
3. **Gratuite et honnête** : pas de pub, pas de traqueur, pas d'abonnement, code ouvert (GPL). Dons sur Ko-fi.
4. **Complète** : lecture directe, TV en direct, musique, téléchargements, visionnage à plusieurs.

Un client TV se vend **par l'image**. L'atout n° 1 n'est pas un texte, c'est une **vidéo de 30 à 60 s** filmée
sur un vrai téléviseur (ou capturée proprement) : accueil, survol avec le fond qui change, ouverture d'une fiche,
lecture. Tout le reste s'appuie dessus.

## Phase 0 — Préparer (avant que Play soit public)

- [x] **Vidéo de démo** (faite le 15/12 : `store/video/out/`, muette) 30–60 s, en 16:9 (Reddit, YouTube, site) + une version verticale 9:16 de 15–30 s (Shorts, TikTok, Reels).
      Bibliothèque de démo uniquement : jamais les sources TV en direct de test, jamais de contenu piraté reconnaissable
      (affiches de films récents = risque ; préférer des films du domaine public / Blender Open Movies).
- [x] 3–4 **GIF** courts (survol + fond, lecteur, Fire TV) pour les posts et le README GitHub.
- [x] **README GitHub à jour** (il dit encore « pas de TV en direct, musique, mise en page téléphone » : faux aujourd'hui),
      en anglais, avec le GIF en tête, le bouton Play et le code Downloader.
- [ ] **Page presse** sur le site (`/press`) : logo, captures, vidéo, texte de 3 lignes et contact. Les journalistes et
      créateurs piochent dedans.
- [ ] **Liens Play suivis par canal** : `…details?id=app.epyc.jelly&referrer=utm_source%3Dreddit%26utm_campaign%3Dlaunch`
      pour savoir dans la console Play quel canal amène des installations.
- [ ] Une **adresse de contact** dédiée (dodoepycapps@gmail.com) dans chaque message.

## Phase 1 — Le lancement (dès que la fiche Play est publique)

Ordre conseillé, **un ou deux canaux par jour**, pour pouvoir répondre à chaque commentaire (c'est ce qui fait
remonter un post) :

| Jour | Canal | Comment |
|---|---|---|
| J1 | **Forum Jellyfin**, section *Development › Client Development* | C'est l'endroit prévu pour annoncer un client tiers (MuseVu l'a fait en juillet 2026). Post sobre : ce que c'est, vidéo, liens, demande de retours. |
| J1 | **r/jellyfin** | Le plus gros public. Lire les règles et utiliser la bonne étiquette ; en cas de doute, écrire aux modérateurs avant. Titre factuel, vidéo native en tête, ton « je l'ai faite pour moi, voilà, dites-moi ». Rester 2–3 h pour répondre. |
| J2 | **r/AndroidTV**, **r/fireTV**, **r/googletv** | Angle « appareil » : sur Fire TV, mettre en avant le code Downloader 8494736. |
| J3 | **r/selfhosted** | Projet de moins de 3 mois → uniquement dans le **mégathread hebdomadaire des nouveaux projets** (post isolé supprimé). Le commentaire doit indiquer le nom du projet et **la part d'IA dans le développement** : être transparent. |
| J3 | **Lemmy** (`!jellyfin@lemmy.ml`, `!selfhosted@lemmy.world`) | Public très sensible au libre et à « sans traqueur ». |
| J4 | **Communautés françaises** : forum-nas.fr, Frandroid (forum), HFR (Home cinéma / NAS), r/AndroidFrance si actif | Un post en français, « fait en France ». |
| J5 | **Show HN** (Hacker News) | Optionnel. Titre « Show HN: EPYC Jelly – an open-source Jellyfin client for Android TV ». Marche si le dépôt GitHub est soigné. |

**Annuaires et listes (à faire une fois, ça travaille ensuite tout seul)**
- **Liste officielle des clients jellyfin.org** : pull request sur le dépôt `jellyfin/jellyfin.org`. Critères : app de qualité,
  plate-forme populaire, qui comble un manque de l'offre officielle, pas de fonctions payantes, rien qui facilite le piratage.
  À tenter **après** quelques semaines de retours positifs, en mettant en avant la couverture TV + LG.
- **IzzyOnDroid** (dépôt F-Droid tiers, accepte les APK signés de GitHub releases) puis éventuellement **F-Droid** : le public
  Jellyfin est très « libre », c'est un vrai canal.
- **AlternativeTo** (fiche « alternative à Plex / Jellyfin for Android TV »), listes « awesome-jellyfin » sur GitHub.
- **AFTVnews** (site de référence Fire TV, créé par l'auteur de Downloader) : courriel court avec la vidéo. Ils publient
  chaque semaine les nouvelles apps Fire TV.

## Phase 2 — Créateurs et médias (semaines 2 à 6)

**YouTube** est le bon canal : les tutos Jellyfin y font de l'audience longtemps. **TikTok** beaucoup moins : le public
qui installe un serveur Jellyfin n'y est pas vraiment. On réutilise juste la vidéo verticale sur Shorts/TikTok/Reels
sans y passer du temps.

Viser d'abord les **petits et moyens créateurs** (5 k – 100 k abonnés) qui ont déjà fait une vidéo Jellyfin récente :
ils répondent, les gros non. Pistes :
- International : TechHut, Techno Tim, DB Tech, Raid Owl, Wolfgang's Channel, Jeff Geerling (rarement), Lon.TV (Fire TV / boîtiers),
  AFTVnews/Elias Saba, Tech Doctor UK, troypoint (attention : public orienté piratage, à éviter).
- Francophone : IT-Connect (tutos Jellyfin/Synology), Korben (blog, adore le libre), JustGeek, Frandroid, Les Numériques,
  Clubic (fiche téléchargement), Next.ink.

**Le message type** (court, personnel, en anglais ou en français selon la personne) :
1. Une phrase qui prouve qu'on a vu leur vidéo Jellyfin (titre + ce qu'on en a retenu).
2. Ce qu'est EPYC Jelly en une phrase + le lien vers la vidéo de 45 s.
3. Gratuit, libre, sans pub : rien à vendre, pas de contrepartie demandée.
4. « Si ça t'intéresse pour une vidéo comparative des clients Jellyfin, je réponds à toutes les questions. »
Jamais de relance plus d'une fois. **Ne jamais payer** une vidéo (ça se voit et ça abîme la confiance du public libre).

**Contenu à nous** (léger, régulier) :
- Une **note de version lisible** à chaque mise à jour (GitHub release + post court sur le forum Jellyfin dans le même fil).
- Un article « Comment installer Jellyfin sur Fire TV Stick (sans galère) » sur le site : c'est une recherche Google
  fréquente, et notre code Downloader est la réponse. Même idée pour « client Jellyfin pour TV LG » quand LG valide.

## Phase 3 — LG (quand le Content Store valide)

Deuxième vague complète : peu de clients Jellyfin tiers soignés existent sur webOS, c'est un vrai **angle de nouvelle**
(« EPYC Jelly arrive sur les TV LG »). Reposter sur r/jellyfin, r/LGOLED, r/webos, forum Jellyfin, AFTVnews non (pas Fire TV),
et relancer les créateurs qui ont répondu la première fois.

## À éviter

- r/Piracy, groupes Telegram de « box IPTV », sites type troypoint : association au piratage = refus de la liste
  jellyfin.org et risque côté Play.
- Faux comptes, avis Play achetés ou demandés à des proches en masse : Google les détecte et les retire.
- Poster le même texte partout le même jour (filtré comme spam sur Reddit).
- Utiliser le logo Jellyfin ou laisser croire que l'app est officielle : garder « non affiliée à Jellyfin ».
- Promettre des fonctions pas encore là.

## Mesurer

- Console Play : installations par source (grâce aux `referrer`), notes et avis (répondre à **tous** les avis).
- Google Analytics (G-B59PX5R2GJ) : visites du site par source.
- Search Console : recherches « epyc jelly » qui apparaissent.
- Un petit bilan dans ce fichier à J+7, J+30.

## Sources

- Règles de r/selfhosted (mégathread des nouveaux projets) : https://dev.to/mcgregor_c2ef8e78244eb422/rselfhosted-q2-2026-quarter-update-revisiting-rules-what-every-self-hoster-needs-to-know-plus-566k
- Critères de la liste des clients Jellyfin : https://jellyfin.org/docs/general/clients/ et https://jellyfin.org/downloads/clients/all
- Exemple d'annonce de client tiers sur le forum Jellyfin (MuseVu) : https://forum.jellyfin.org/t-musevu-a-cinematic-jellyfin-client-for-android-tv-phone-and-tablet
- Concurrence (comparatifs) : https://jellywatch.app/blog/jellywatch-tv-moonfin-wholphin-streamyfin-best-jellyfin-client-2026
- Créateurs self-hosting : https://dev.to/selfhostingsh/top-42-self-hosting-creators-to-follow-in-2026-3m8k
- Tutos Jellyfin en français : https://www.it-connect.fr/nas-synology-media-center-jellyfin/
- AFTVnews : https://www.aftvnews.com/about/
