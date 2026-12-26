#!/usr/bin/env bash
# Runs a Gradle command again if Maven Central rate-limited it (HTTP 429).
set -o pipefail
for attempt in 1 2 3; do
  if "$@" 2>&1 | tee build.log; then
    exit 0
  fi
  grep -q "status code 429" build.log || exit 1
  sleep $((attempt * 60))
done
exit 1
