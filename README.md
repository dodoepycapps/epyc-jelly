# EPYC Jelly

**A polished Jellyfin player for Android TV, Google TV, Fire TV, phones and tablets.**
Movies, shows, music and live TV from your own Jellyfin server, with a home screen that moves with you.

Free · No ads · No trackers · Open source — [epycjelly.com](https://epycjelly.com)

![The home screen: the backdrop follows the highlighted title](store/video/out/home.gif)

## Get it

- **Phone, tablet, Android TV, Google TV**: [Google Play](https://play.google.com/store/apps/details?id=app.epyc.jelly)
- **Fire TV Stick**: install the free *Downloader* app from the Amazon Appstore, then type the code **8494736**
  (or `epycjelly.com/tv`). The app then offers its own updates.
- **Any Android device**: the `.apk` of the [latest release](../../releases/latest).

On first launch: the address of your Jellyfin server, then your username and password, or a Quick Connect
code approved from another device. EPYC Jelly brings no content: it plays what is on your server.

## What it does

| | |
|---|---|
| ![Details page](store/video/out/details.gif) | ![Player](store/video/out/player.gif) |
| ![Library](store/video/out/library.gif) | |

- **Home**: continue watching, next up, recently added per library; the backdrop, a preview or the theme music of
  the highlighted title
- **Library**: movies, shows, collections, music, home videos and photos, with sort, filters, genres and search as you type
- **Player**: direct play first (4K, HDR10, Dolby Vision, Atmos, HEVC, AV1), audio and subtitle tracks (ASS included),
  chapters, skip intro, next episode, display refresh rate matched to the film, and a plain-words reason when the
  server has to transcode
- **Live TV** with guide, **music** in the background (albums, artists, playlists, lyrics, instant mix)
- **Downloads** for offline viewing, in original quality or lighter; offline progress reported to the server later
- **Watch together** (SyncPlay), **Chromecast**, several accounts and servers, Quick Connect
- English, French, Spanish and German

## Build

JDK 21 and the Android SDK (platform 37). `local.properties` (not versioned) holds:

```properties
sdk.dir=<Android SDK path>
# optional: build outputs outside the source folder
epyc.buildRoot=<folder>
# optional: signing keys of the published builds
epyc.keystore=<file>
epyc.keystorePassword=<password>
epyc.keyAlias=<alias>
epyc.keyPassword=<password>
```

```sh
./gradlew dist       # direct flavour, with its own updater: dist/EPYC-Jelly-<version>.apk
./gradlew distPlay   # Google Play flavour: dist/EPYC-Jelly-<version>-play.aab
```

The logo is rebuilt with `design/build-assets.sh --render` (Blender and Chrome needed). The demo video and GIFs
come from `store/video/record.sh` and `store/video/make.sh`.

## Licence

GPL-2.0, see [LICENSE](LICENSE). `app/src/main/kotlin/app/epyc/jelly/playback/profile` reuses code from
[jellyfin-androidtv](https://github.com/jellyfin/jellyfin-androidtv) (GPL-2.0). The interface is inspired by the
[Abyss](https://github.com/AumGupta/abyss-jellyfin) theme for Jellyfin Web. The Google Sans Flex font is under the
SIL OFL, see `licenses/`.

Pictures and videos show open movies by Blender Studio (Sintel, Cosmos Laundromat, Caminandes, Tears of Steel…),
© Blender Foundation, CC BY — [studio.blender.org](https://studio.blender.org).

EPYC Jelly is an independent project, not affiliated with the Jellyfin project.
