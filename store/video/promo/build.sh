#!/usr/bin/env bash
# Builds the promo video: 2D layers (Chrome) + 3D devices (Blender), stacked as
# background/words -> soft shadow of the devices -> devices -> chips.
#   bash build.sh            whole video -> store/video/out/epyc-jelly-promo.mp4
#   bash build.sh 150 900 120  only those frames, as a contact sheet (to check a change quickly)
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
WORK=/c/Users/darkm/AndroidDev/build/promo
FF="/c/Users/darkm/AppData/Local/Microsoft/WinGet/Packages/Gyan.FFmpeg_Microsoft.Winget.Source_8wekyb3d8bbwe/ffmpeg-9.1-full_build/bin/ffmpeg.exe"
BLENDER="/c/Program Files/Blender Foundation/Blender 5.3/blender.exe"
cd "$HERE"

# The TV home screen: the recorded take, twice as fast
[ -f "$WORK/home_browse.mp4" ] || "$FF" -v error -y -i ../raw/take.mp4 -vf "fps=60,trim=2:19,setpts=(PTS-STARTPTS)/2,fps=30" -an -c:v libx264 -crf 16 -pix_fmt yuv420p "$WORK/home_browse.mp4"

# Everything is drawn at SCALE x 1080p (2 = 4K) and the 1080p video is scaled down from it: sharper, no shimmering text
export SCALE=${SCALE:-2}
# VERTICAL=1: the 1080 x 1920 cut -> epyc-jelly-promo-vertical.mp4
export VERTICAL=${VERTICAL:-0}
if [ "$VERTICAL" = 1 ]; then SIZE=1080:1920; NAME=epyc-jelly-promo-vertical; WORK=$WORK/v; mkdir -p "$WORK"; cp -n /c/Users/darkm/AndroidDev/build/promo/home_browse.mp4 /c/Users/darkm/AndroidDev/build/promo/music.m4a "$WORK/" 2>/dev/null || true; else SIZE=1920:1080; NAME=epyc-jelly-promo; fi
B=$((40 * SCALE)); OFF=$((50 * SCALE))
STACK="[1:v]split[d][s];[s]colorchannelmixer=rr=0:gg=0:bb=0:aa=0.7,format=yuva444p,boxblur=luma_radius=$B:luma_power=2:alpha_radius=$B:alpha_power=2[sh];[0:v][sh]overlay=0:$OFF[b1];[b1][d]overlay[b2];[b2][2:v]overlay"

if [ -n "$1" ]; then
  O="$WORK/test"; rm -rf "$O"; mkdir -p "$O"
  node render-layers.mjs "$(cygpath -w "$O")" "$1" "$2" "$3" >/dev/null
  "$BLENDER" -b --factory-startup -P scene.py -- "$(cygpath -w "$O")" "$1" "$2" "$3" >/dev/null 2>&1
  n=0
  for f in $(seq "$1" "$3" "$2"); do
    p=$(printf %04d "$f")
    "$FF" -v error -y -i "$O/back/$p.png" -i "$O/dev/$p.png" -i "$O/front/$p.png" -filter_complex "$STACK" "$O/c$(printf %02d $n).png"
    n=$((n + 1))
  done
  "$FF" -v error -y -framerate 1 -i "$O/c%02d.png" -vf "scale=640:-1:flags=lanczos,tile=$([ "$VERTICAL" = 1 ] && echo 6x$(( (n + 5) / 6 )) || echo 3x$(( (n + 2) / 3 )))" -frames:v 1 "$O/sheet.png"
  echo "$O/sheet.png"
  exit
fi

O="$WORK/full"; mkdir -p "$O"
node render-layers.mjs "$(cygpath -w "$O")"
"$BLENDER" -b --factory-startup -P scene.py -- "$(cygpath -w "$O")" 0 959 1 >/dev/null 2>&1
mkdir -p ../out
# Master: lossless-ish 4K, then the 1080p video and the 4K one (YouTube) from it; music added by music.sh if present
"$FF" -v error -y -framerate 30 -i "$O/back/%04d.png" -framerate 30 -i "$O/dev/%04d.png" -framerate 30 -i "$O/front/%04d.png" \
  -filter_complex "$STACK,format=yuv444p" -c:v libx264 -preset medium -crf 8 "$WORK/master.mp4"
AUDIO=(); [ -f "$WORK/music.m4a" ] && AUDIO=(-i "$WORK/music.m4a" -map 0:v -map 1:a -c:a aac -b:a 256k -shortest)
"$FF" -v error -y -i "$WORK/master.mp4" "${AUDIO[@]}" -vf "scale=$SIZE:flags=lanczos,format=yuv420p" -c:v libx264 -preset slow -crf 16 -tune animation -movflags +faststart ../out/$NAME.mp4
"$FF" -v error -y -i "$WORK/master.mp4" "${AUDIO[@]}" -vf "format=yuv420p" -c:v libx264 -preset slow -crf 18 -movflags +faststart ../out/$NAME-4k.mp4
echo "store/video/out/$NAME.mp4 + -4k.mp4"
