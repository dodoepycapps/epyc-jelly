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

STACK="[1:v]split[d][s];[s]colorchannelmixer=rr=0:gg=0:bb=0:aa=0.7,format=yuva444p,boxblur=luma_radius=40:luma_power=2:alpha_radius=40:alpha_power=2[sh];[0:v][sh]overlay=0:50[b1];[b1][d]overlay[b2];[b2][2:v]overlay"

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
  "$FF" -v error -y -framerate 1 -i "$O/c%02d.png" -vf "scale=640:-1,tile=3x$(( (n + 2) / 3 ))" -frames:v 1 "$O/sheet.png"
  echo "$O/sheet.png"
  exit
fi

O="$WORK/full"; mkdir -p "$O"
node render-layers.mjs "$(cygpath -w "$O")"
"$BLENDER" -b --factory-startup -P scene.py -- "$(cygpath -w "$O")" 0 959 1 >/dev/null 2>&1
mkdir -p ../out
"$FF" -v error -y -framerate 30 -i "$O/back/%04d.png" -framerate 30 -i "$O/dev/%04d.png" -framerate 30 -i "$O/front/%04d.png" \
  -filter_complex "$STACK,format=yuv420p" -c:v libx264 -preset slow -crf 17 -movflags +faststart ../out/epyc-jelly-promo.mp4
echo "store/video/out/epyc-jelly-promo.mp4"
