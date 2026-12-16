#!/usr/bin/env bash
set -uo pipefail

log="${RUNNER_TEMP:-/tmp}/gradle-tests.log"
attempts=3
rate_limited="status code 429|429 Too Many Requests"

if [[ ${RECOMPILE_PATCHES:-false} == true ]]; then
  set -- :patches:compileKotlin --rerun "$@"
fi

for attempt in $(seq 1 "$attempts"); do
  ./gradlew "$@" --no-daemon 2>&1 | tee "$log"
  status=${PIPESTATUS[0]}
  if [ "$status" -eq 0 ]; then
    exit 0
  fi
  if [[ " $* " == *' --offline '* ]]; then exit "$status"; fi
  if ! grep -qE "$rate_limited|MavenArtifactFetcher|Could not (GET|HEAD) |Received status code 5[0-9][0-9]|could not resolve plugin artifact 'app\.morphe\.patches:app\.morphe\.patches\.gradle\.plugin:" "$log"; then
    exit "$status"
  fi
  echo "::warning::A dependency download failed (attempt $attempt of $attempts)"
  if [ "$attempt" -lt "$attempts" ]; then
    delay=30
    if grep -qE "$rate_limited" "$log"; then
      delay=$((30 * attempt + RANDOM % 11))
    fi
    sleep "$delay"
  fi
done
exit "$status"
