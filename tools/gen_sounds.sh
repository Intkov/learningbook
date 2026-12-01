#!/usr/bin/env bash
# Synthesises the altar sounds with ffmpeg (sine/noise layers -> ogg vorbis, mono 44.1k).
set -e
D="$(dirname "$0")/../src/main/resources/assets/learningbook/sounds"
mkdir -p "$D"
mk() { name="$1"; shift; ffmpeg -loglevel error -y "$@" -ac 1 -ar 44100 -c:a libvorbis -q:a 4 "$D/$name.ogg"; }
# soul deposited: two rising chime tones with echo
mk altar_deposit -f lavfi -i "sine=f=440:d=0.9" -f lavfi -i "sine=f=660:d=0.9" -f lavfi -i "sine=f=880:d=0.9" \
  -filter_complex "[0][1][2]amix=inputs=3,afade=t=in:d=0.02,afade=t=out:st=0.1:d=0.8,aecho=0.8:0.6:120|240:0.4|0.25,volume=2.2"
# soul withdrawn: falling tone
mk altar_withdraw -f lavfi -i "sine=f=700:d=0.5" -f lavfi -i "sine=f=350:d=0.5" \
  -filter_complex "[0][1]amix=inputs=2,afade=t=out:st=0.05:d=0.45,aecho=0.8:0.5:90:0.4,tremolo=f=14:d=0.6,volume=2.2"
# tier up: deep swell + shimmer
mk altar_tier_up -f lavfi -i "sine=f=110:d=1.8" -f lavfi -i "sine=f=165:d=1.8" -f lavfi -i "sine=f=1320:d=1.8" \
  -filter_complex "[0][1][2]amix=inputs=3:weights=3 2 0.6,afade=t=in:d=0.8,afade=t=out:st=0.9:d=0.9,tremolo=f=6:d=0.5,aecho=0.8:0.7:200:0.35,volume=2.5"
# ambient hum (short loopable-ish pad, played sparsely)
mk altar_ambient -f lavfi -i "sine=f=82:d=2.5" -f lavfi -i "sine=f=123:d=2.5" -f lavfi -i "anoisesrc=d=2.5:c=pink:a=0.05" \
  -filter_complex "[0][1][2]amix=inputs=3:weights=3 2 1,afade=t=in:d=0.9,afade=t=out:st=1.4:d=1.1,tremolo=f=3:d=0.4,volume=2.6"
# world influence: dry crack + crystal tink
mk altar_influence -f lavfi -i "anoisesrc=d=0.35:c=brown:a=0.5" -f lavfi -i "sine=f=1760:d=0.35" \
  -filter_complex "[0]highpass=f=300,afade=t=out:st=0.02:d=0.3[a];[1]afade=t=out:st=0.0:d=0.3,volume=0.3[b];[a][b]amix=inputs=2,aecho=0.8:0.5:60:0.3,volume=2.2"
# soul extraction: whoosh rising
mk soul_extract -f lavfi -i "anoisesrc=d=0.8:c=white:a=0.4" -f lavfi -i "sine=f=300:d=0.8" \
  -filter_complex "[0]bandpass=f=1200:w=600,afade=t=in:d=0.4,afade=t=out:st=0.4:d=0.4[a];[1]vibrato=f=9:d=0.6,afade=t=out:st=0.2:d=0.6,volume=0.5[b];[a][b]amix=inputs=2,aecho=0.8:0.6:100:0.4,volume=2.4"
ls -la "$D"
