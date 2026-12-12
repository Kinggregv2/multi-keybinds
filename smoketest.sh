#!/bin/bash
# Launches Minecraft with both mods for each given version (headless, software OpenGL),
# opens every mod screen, and reports PASS/FAIL per version.
# Needs Xvfb, Mesa and (for versions before 1.13) xrandr. Usage: ./smoketest.sh 26.3 1.21.1 ...   (logs in build/smoketest/)
cd "$(dirname "$0")"
mkdir -p build/smoketest
if [ -z "$DISPLAY" ]; then
  Xvfb :97 -screen 0 1280x720x24 +extension GLX +extension RANDR +render -noreset >/dev/null 2>&1 &
  XVFB=$!
  export DISPLAY=:97
  sleep 2
fi
export LIBGL_ALWAYS_SOFTWARE=1
# 26.x creates its window through SDL; EGL finds a software OpenGL config where GLX may not
export SDL_VIDEO_FORCE_EGL=1
status=0
for v in "$@"; do
  log=build/smoketest/$v.log
  rm -f "$log"
  # versions before 1.14 are built by the Ornithe build in legacy/
  dir=.
  grep -q "^    \"$v\" to " legacy/settings.gradle.kts && dir=legacy
  (cd $dir && timeout ${SMOKE_TIMEOUT:-600} ./gradlew ":keybind-profiles:$v:runClient" -Psmoketest --no-parallel -q) > "$log" 2>&1 &
  run=$!
  # With SMOKE_SHOTS=1, save a screenshot of each mod screen (needs xwd and ImageMagick)
  while kill -0 $run 2>/dev/null; do
    sleep 1
    if [ -n "$SMOKE_SHOTS" ]; then
      for s in $(grep -o 'showing [A-Za-z]*' "$log" 2>/dev/null | cut -d' ' -f2); do
        shot=build/smoketest/$v-$s.png
        [ -f "$shot" ] || { sleep 1; xwd -root | convert xwd:- "$shot"; }
      done
    fi
  done
  if grep -q "keybindmods smoke test\] OK" "$log"; then
    echo "PASS $v"
  else
    echo "FAIL $v ($log)"
    status=1
  fi
done
[ -n "$XVFB" ] && kill $XVFB
exit $status
