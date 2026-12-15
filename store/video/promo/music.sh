#!/usr/bin/env bash
# Soundtrack: "Epic Hybrid" by The_Mountain (Pixabay Content License, free to use, no credit required).
# https://pixabay.com/music/main-title-epic-hybrid-179498/  -> saved as $WORK/music/epic-hybrid.mp3
# Cut so the track's big hit (79.9 s) lands as the TV slams in (2.6 s), the full-energy part carries
# the features, and the last hit (120.0 s) opens the end card (28.6 s), then rings out.
set -e
WORK=/c/Users/darkm/AndroidDev/build/promo
FF="/c/Users/darkm/AppData/Local/Microsoft/WinGet/Packages/Gyan.FFmpeg_Microsoft.Winget.Source_8wekyb3d8bbwe/ffmpeg-9.1-full_build/bin/ffmpeg.exe"
SRC="$WORK/music/epic-hybrid.mp3"
"$FF" -v error -y -i "$SRC" -filter_complex "\
[0:a]atrim=77.3:105.95,asetpts=PTS-STARTPTS,afade=t=in:d=0.4[a];\
[0:a]atrim=119.95:124.5,asetpts=PTS-STARTPTS[b];\
[a][b]acrossfade=d=0.05:c1=tri:c2=tri,atrim=0:32,afade=t=out:st=30.6:d=1.4,loudnorm=I=-14:TP=-1.5:LRA=11" \
  -c:a aac -b:a 256k "$WORK/music.m4a"
echo "$WORK/music.m4a"
