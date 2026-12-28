# Veille Jellyfin

Rapport hebdomadaire : ce qui sort chez Jellyfin et ce que ça change pour EPYC Jelly.
Le plus récent en haut. La tâche programmée « veille-jellyfin » ajoute une entrée chaque lundi.

## Dernières versions vues

| Dépôt | Version | Date |
|---|---|---|
| jellyfin/jellyfin (serveur) | v12.4 | 2026-10-26 |
| jellyfin/jellyfin-web | v12.4 | 2026-10-26 |
| jellyfin/jellyfin-sdk-kotlin | v1.9.4 | 2026-10-26 |
| jellyfin/jellyfin-androidtv | v0.20.3 | 2026-12-22 |
| jellyfin/jellyfin-android | v2.7.3 | 2026-09-14 |
| jellyfin/jellyfin-webos | v1.2.2 | 2024-04-10 |

Dans l'app : SDK `jellyfin-sdk` 1.8.12, `jellyfin-androidx-media` 1.9.0+1 (voir `gradle/libs.versions.toml`).

## 2026-12-28

Une seule nouveauté : jellyfin-androidtv v0.20.3 (22 décembre). Rien sur le serveur, le web, le SDK, l'app Android ni webOS.

- **Casse ou risque** : aucun. La 0.20.3 reste en SDK 1.8.12 et androidx-media 1.9.0+1, comme l'app (master aussi). Pas de migration 1.9 à prévoir.
- **Nouveautés à ajouter** : Dolby Vision conservé quand le serveur remuxe (PR amont #6062). Avant ce correctif, le profil ne listait que les types HDR non lus ; le serveur ne recevait donc jamais `DOVI` et renvoyait du H.264 SDR dès que la lecture directe échouait (piste audio ou sous-titres PGS non lus, par exemple). L'app a le même montage : `app/src/main/kotlin/app/epyc/jelly/playback/profile/deviceProfile.kt` construit `unsupportedRangeTypesHevc` et `unsupportedRangeTypesAv1` (lignes 449 à 530). À reprendre : lister les types pris en charge, et déclarer que le MPEG-TS ne transporte pas le DV pour que le serveur choisisse le profil fMP4. Effet de bord amont : une vidéo DV limitée au MPEG-TS (TV en direct) est transcodée au lieu d'être lue en HDR10. Je n'ai pas vérifié ce comportement sur un téléviseur, seulement comparé le code.
- **Media3** : l'amont passe à 1.11.2, l'app est en 1.11.1 (`gradle/libs.versions.toml`). D'après la PR #6062, il faut Media3 1.12 pour que certains téléviseurs restent en DV au lieu de prendre la variante SDR ; à suivre.
- **Petits correctifs amont à comparer si le souci existe chez nous** : économiseur d'écran qui ne démarre plus après un changement d'utilisateur (#6090) et qui interroge le serveur en arrière-plan (#6100).
- **RC à tester** : aucune préversion serveur.
- **Dependabot** : toujours les trois PR #2, #3, #4, aucune ne touche `jellyfin-sdk` ni `jellyfin-androidx-media`.

## 2026-12-21

- **Rien à signaler** : aucune nouvelle version sur les six dépôts depuis le 15 décembre, aucune RC serveur à tester.
- **SDK** : la branche master de jellyfin-androidtv est toujours en SDK 1.8.12 et androidx-media 1.9.0+1, comme l'app. Pas de migration 1.9 à prévoir pour l'instant.
- **Dependabot** : trois PR ouvertes, aucune ne touche `jellyfin-sdk` ni `jellyfin-androidx-media`. #2 Kotlin 2.4.21 → 2.5.0 ; #3 Gradle 9.9.4, Coil 3.7.0, slf4j-timber 0.0.8 ; #4 (nouvelle) mediarouter 1.9.1 et core-ktx 1.20.0.

## 2026-12-15 — point de départ

- **SDK 1.9.x** : l'app reste en 1.8.12. La 1.9.0 exige un serveur Jellyfin 12.0+ (plus compatible 10.11), et l'app officielle jellyfin-androidtv 0.20.2 reste elle aussi en 1.8.12 pour garder les serveurs 10.11. La 1.8.12 marche avec un serveur 12.4.
- **À surveiller** : le jour où jellyfin-androidtv passe en SDK 1.9 (ou exige 12.0), migrer aussi, avec un message clair pour les serveurs trop anciens.
