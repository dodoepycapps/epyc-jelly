#!/usr/bin/env bash
# Publishes the version set in app/build.gradle.kts: builds the signed APK, tags and pushes the code,
# then creates the GitHub release that installed apps pick up as an update.
# Usage: bash release.sh "notes shown on the release page"
set -e
cd "$(dirname "$0")"
version=$(sed -nE 's/^\s*versionName = "(.*)"/\1/p' app/build.gradle.kts)
repo=$(sed -nE 's/^epyc\.updateRepo=(.*)/\1/p' gradle.properties)
[ -n "$(git status --porcelain)" ] && { echo "Commit your changes first."; exit 1; }
./gradlew -q dist
git push origin HEAD
# Same APK under a fixed name too: releases/latest/download/EPYC-Jelly.apk always gives the newest one
# (target of epycjelly.com/tv and of the Downloader code for Fire TV)
cp "dist/EPYC-Jelly-$version.apk" dist/EPYC-Jelly.apk
gh release create "v$version" "dist/EPYC-Jelly-$version.apk" dist/EPYC-Jelly.apk --repo "$repo" --title "EPYC Jelly $version" --notes "${1:-Corrections et améliorations.}"
