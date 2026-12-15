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

## 2026-12-15 — point de départ

- **À faire** : l'app utilise le SDK 1.8.12 alors que la 1.9.4 est sortie (avec le serveur 12.4). Passer en 1.9.x, vérifier ce qui change, tester contre le serveur de démo.
