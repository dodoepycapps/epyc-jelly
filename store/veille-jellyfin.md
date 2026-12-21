# Veille Jellyfin

Rapport hebdomadaire : ce qui sort chez Jellyfin et ce que ça change pour EPYC Jelly.
Le plus récent en haut. La tâche programmée « veille-jellyfin » ajoute une entrée chaque lundi.

## Dernières versions vues

| Dépôt | Version | Date |
|---|---|---|
| jellyfin/jellyfin (serveur) | v12.4 | 2026-10-26 |
| jellyfin/jellyfin-web | v12.4 | 2026-10-26 |
| jellyfin/jellyfin-sdk-kotlin | v1.9.4 | 2026-10-26 |
| jellyfin/jellyfin-androidtv | v0.20.2 | 2026-12-07 |
| jellyfin/jellyfin-android | v2.7.3 | 2026-09-14 |
| jellyfin/jellyfin-webos | v1.2.2 | 2024-04-10 |

Dans l'app : SDK `jellyfin-sdk` 1.8.12, `jellyfin-androidx-media` 1.9.0+1 (voir `gradle/libs.versions.toml`).

## 2026-12-21

- **Rien à signaler** : aucune nouvelle version sur les six dépôts depuis le 15 décembre, aucune RC serveur à tester.
- **SDK** : la branche master de jellyfin-androidtv est toujours en SDK 1.8.12 et androidx-media 1.9.0+1, comme l'app. Pas de migration 1.9 à prévoir pour l'instant.
- **Dependabot** : trois PR ouvertes, aucune ne touche `jellyfin-sdk` ni `jellyfin-androidx-media`. #2 Kotlin 2.4.21 → 2.5.0 ; #3 Gradle 9.9.4, Coil 3.7.0, slf4j-timber 0.0.8 ; #4 (nouvelle) mediarouter 1.9.1 et core-ktx 1.20.0.

## 2026-12-15 — point de départ

- **SDK 1.9.x** : l'app reste en 1.8.12. La 1.9.0 exige un serveur Jellyfin 12.0+ (plus compatible 10.11), et l'app officielle jellyfin-androidtv 0.20.2 reste elle aussi en 1.8.12 pour garder les serveurs 10.11. La 1.8.12 marche avec un serveur 12.4.
- **À surveiller** : le jour où jellyfin-androidtv passe en SDK 1.9 (ou exige 12.0), migrer aussi, avec un message clair pour les serveurs trop anciens.
