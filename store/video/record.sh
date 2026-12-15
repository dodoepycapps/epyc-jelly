#!/usr/bin/env bash
# Films one continuous take of the app on the TV emulator, driven like a remote, from the demo server (free films only).
# Usage: bash store/video/record.sh   -> store/video/raw/take.mp4
# Needs: the TV emulator (emulator-5554) with the app signed in to the local demo server, demo server in English
# (bash C:/Users/darkm/AndroidDev/demo-jellyfin/demo-lang.sh en).
export MSYS_NO_PATHCONV=1
D=/c/Users/darkm/AndroidDev/demo-jellyfin
ADB="/c/Users/darkm/AndroidDev/sdk/platform-tools/adb.exe -s emulator-5554"
O="$(cd "$(dirname "$0")" && pwd)/raw"; mkdir -p "$O"
w() { ping -n $(($1+1)) 127.0.0.1 >/dev/null; }
k() { $ADB shell input keyevent "$@"; }
link() { MSYS_NO_PATHCONV=1 $ADB shell am start -n app.epyc.jelly/.MainActivity -a android.intent.action.VIEW -d "$1" >/dev/null 2>&1; }
id() { grep "^$1=" $D/ids.txt | cut -d= -f2; }

$ADB shell wm size reset; $ADB shell wm density reset
$ADB shell cmd locale set-app-locales app.epyc.jelly --locales en >/dev/null 2>&1
$ADB shell am force-stop app.epyc.jelly
$ADB shell monkey -p app.epyc.jelly -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null 2>&1; w 14

$ADB shell rm -f /sdcard/take.mp4
$ADB shell screenrecord --bit-rate 16000000 --time-limit 170 /sdcard/take.mp4 &
REC=$!; w 2

# 1. Home: the background follows the focused title
w 3; k 22; w 4; k 22; w 4; k 20; w 3; k 22; w 3; k 22; w 4; k 20; w 3; k 22; w 3; k 19; k 19; w 2
# 2. Details of Cosmos Laundromat
link "epycjelly://item/$(id 'Cosmos Laundromat')"; w 7; k 20; w 3; k 20; w 3; k 19; k 19; w 2
# 3. Player: Sintel, then the controls
link "epycjelly://item/$(id 'Sintel')?play=1"; w 12; k 23; w 5; k 20; w 3; k 4; w 3; k 4; w 2; k 4; w 2
# 4. Movies library
link "epycjelly://show/library/0"; w 5; k 20; w 2; k 22; w 2; k 22; w 2; k 20; w 3
# 5. Music: the album, then what is playing
link "epycjelly://show/album/$(id 'Tears of Steel (Original Soundtrack)')"; w 5; k 23; w 8
# 6. Watch together
link "epycjelly://show/sync"; w 5

$ADB shell pkill -INT screenrecord; wait $REC 2>/dev/null; w 2
$ADB pull /sdcard/take.mp4 "$(cygpath -w "$O")\take.mp4" >/dev/null && ls -la "$O/take.mp4"
$ADB shell am force-stop app.epyc.jelly
