#!/usr/bin/env bash
# Used by CI: puts newly drawn pictures on the newest main, refreshes README.md and pushes the result.
# Usage: SHOTS=<screenshots folder> STORE=<store folder> commit_to_main.sh "message"
# Pushes made with the workflow token don't start other workflows.
set -euo pipefail
message=$1
: "${SHOTS:?}" "${STORE:?}"
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
for attempt in 1 2 3 4 5; do
  git fetch -q origin main
  git checkout -q -f -B main origin/main
  scripts/place_pictures.sh "$SHOTS" "$STORE"
  git add README.md screenshots docs/play-listing
  if git diff --cached --quiet; then
    echo "Nothing changed"
    exit 0
  fi
  git commit -qm "$message"
  git push -q origin main && exit 0
  echo "main moved, trying again ($attempt)"
  sleep $((attempt * 3))
done
exit 1
