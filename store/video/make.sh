#!/usr/bin/env bash
# Cuts raw/take.mp4 (from record.sh) into the demo videos and GIFs.
#   out/epyc-jelly-demo.mp4           16:9, ~1 min (Reddit, YouTube, site, forum)
#   out/epyc-jelly-demo-vertical.mp4  9:16, ~30 s (Shorts, TikTok, Reels)
#   out/*.gif                         short loops for the README and posts
# Silent on purpose: the Tears of Steel soundtrack is CC BY-ND and may not be put on a video.
set -e
cd "$(dirname "$0")"
FF="/c/Users/darkm/AppData/Local/Microsoft/WinGet/Packages/Gyan.FFmpeg_Microsoft.Winget.Source_8wekyb3d8bbwe/ffmpeg-9.1-full_build/bin/ffmpeg.exe"
cp -f /c/Windows/Fonts/seguisb.ttf semi.ttf
cp -f /c/Windows/Fonts/segoeuib.ttf bold.ttf
cp -f ../visuels/banniere-tv-1280x720.png banner.png
mkdir -p out
S=semi.ttf; B=bold.ttf
PINK=0xF06BC8
sec() { awk "BEGIN{print $1}"; }

# Outro card: where to get it
OUTRO="scale=1920:1080,setsar=1,drawbox=x=0:y=ih-270:w=iw:h=270:color=black@0.6:t=fill,drawtext=fontfile=$S:text='Free · No ads · No trackers · Open source':x=(w-tw)/2:y=h-230:fontsize=56:fontcolor=white,drawtext=fontfile=$S:text='Google Play   ·   Fire TV\: Downloader code 8494736   ·   epycjelly.com':x=(w-tw)/2:y=h-130:fontsize=46:fontcolor=$PINK"

# 16:9: intro card, captioned segments, outro card
wide() { # $1 output, rest: "start end caption"
  out=$1; shift; fc=""; n=0; labels=""
  fc+="[1:v]scale=1920:1080,setsar=1,drawtext=fontfile=$S:text='The Jellyfin player for your TV':x=(w-tw)/2:y=h-150:fontsize=60:fontcolor=white,trim=0:3.2,setpts=PTS-STARTPTS,fps=30,fade=in:0:12,fade=out:st=2.8:d=0.4[i];"
  labels+="[i]"
  for s in "$@"; do
    set -- $s; a=$1; b=$2; shift 2; c="$*"; d=$(sec "$b-$a")
    fc+="[0:v]fps=30,trim=$a:$b,setpts=PTS-STARTPTS,drawbox=x=0:y=ih-180:w=iw:h=180:color=black@0.6:t=fill,drawtext=fontfile=$S:text='$c':x=96:y=h-124:fontsize=56:fontcolor=white,fade=in:0:9,fade=out:st=$(sec "$d-0.3"):d=0.3[s$n];"
    labels+="[s$n]"; n=$((n+1))
  done
  fc+="[1:v]$OUTRO,trim=0:5,setpts=PTS-STARTPTS,fps=30,fade=in:0:9[o];${labels}[o]concat=n=$((n+2)):v=1:a=0[v]"
  "$FF" -v error -y -i raw/take.mp4 -loop 1 -i banner.png -filter_complex "$fc" -map "[v]" \
    -c:v libx264 -preset slow -crf 20 -pix_fmt yuv420p -movflags +faststart -r 30 "out/$out"
  echo "out/$out"
}

# 9:16: no intro (the first second must already show the app), picture in the middle on a blurred copy,
# title above, big caption below, outro card at the end
tall() { # $1 output, rest: "start end caption"
  out=$1; shift; fc=""; n=0; labels=""; caps=""; t=0
  for s in "$@"; do
    set -- $s; a=$1; b=$2; shift 2; c="$*"; d=$(sec "$b-$a")
    fc+="[0:v]fps=30,trim=$a:$b,setpts=PTS-STARTPTS,fade=in:0:6,fade=out:st=$(sec "$d-0.2"):d=0.2[s$n];"
    labels+="[s$n]"; n=$((n+1))
    caps+=",drawtext=fontfile=$B:text='$c':x=(w-tw)/2:y=1330:fontsize=72:fontcolor=white:enable='between(t,$t,$(sec "$t+$d"))'"
    t=$(sec "$t+$d")
  done
  fc+="[1:v]$OUTRO,trim=0:4,setpts=PTS-STARTPTS,fps=30,fade=in:0:6[o];${labels}[o]concat=n=$((n+1)):v=1:a=0[m];"
  fc+="[m]split[a][b];[a]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,boxblur=40:2,eq=brightness=-0.3[bg];[b]scale=1080:-2[fg];"
  fc+="[bg][fg]overlay=0:(H-h)/2,drawtext=fontfile=$B:text='EPYC Jelly':x=(w-tw)/2:y=300:fontsize=130:fontcolor=white,drawtext=fontfile=$S:text='A Jellyfin player for your TV':x=(w-tw)/2:y=460:fontsize=64:fontcolor=$PINK${caps},drawtext=fontfile=$S:text='Free on Google Play  ·  epycjelly.com':x=(w-tw)/2:y=1560:fontsize=50:fontcolor=0xCCCCCC:enable='lt(t,$t)'[v]"
  "$FF" -v error -y -i raw/take.mp4 -loop 1 -i banner.png -filter_complex "$fc" -map "[v]" \
    -c:v libx264 -preset slow -crf 20 -pix_fmt yuv420p -movflags +faststart -r 30 "out/$out"
  echo "out/$out"
}

wide epyc-jelly-demo.mp4 \
  "2 19 Your home screen follows what you browse" \
  "32.5 44 Details, cast and more like this" \
  "48.5 57.5 Direct play, subtitles, clear quality info" \
  "75.5 85 Every library, sorted and filtered" \
  "92 100 Your music too"
tall epyc-jelly-demo-vertical.mp4 \
  "2.5 15 Follows what you browse" \
  "33 38.5 Details and cast" \
  "48.5 54.5 Direct play" \
  "76 81.5 Every library" \
  "93 97.5 Your music too"

# GIFs: no captions, 960 px, 12 fps, own palette
gif() { # $1 name, $2 start, $3 end, $4 width (960), $5 fps (12)
  "$FF" -v error -y -ss "$2" -to "$3" -i raw/take.mp4 -vf "fps=${5:-12},scale=${4:-960}:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=160[p];[b][p]paletteuse=dither=bayer:bayer_scale=4" "out/$1.gif"
  echo "out/$1.gif"
}
gif home 2 14
gif details 33 40
gif player 49 53.5 640 10
gif library 75 83
rm -f semi.ttf bold.ttf banner.png
