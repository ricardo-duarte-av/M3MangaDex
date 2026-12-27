#!/usr/bin/env bash
# Copies the pictures ShowcaseTest drew to where they are published, and refreshes README.md:
#   ./gradlew :app:testPlayDebugUnitTest --tests '*.showcase.*' && scripts/place_pictures.sh
# Usage: place_pictures.sh [screenshots folder] [store folder]
set -euo pipefail
cd "$(dirname "$0")/.."
shots=${1:-app/build/screenshots}
store=${2:-app/build/store}
# Before anything is replaced.
[[ -d $shots/phone && -d $shots/tablet && -d $store/en-US/images && -d $store/pt-PT/images && -d $store/graphics ]] ||
  { echo "No complete set of pictures in $shots and $store" >&2; exit 1; }
rm -rf screenshots docs/play-listing/en-US/images docs/play-listing/pt-PT/images
cp -r "$shots" screenshots
cp -r "$store"/. docs/play-listing/
python3 scripts/update_readme.py
