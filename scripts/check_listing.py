#!/usr/bin/env python3
"""Checks docs/play-listing against Google Play's limits. CI runs this."""
import sys
from pathlib import Path

LISTING = Path(__file__).resolve().parent.parent / "docs" / "play-listing"
LIMITS = {"title.txt": 30, "short_description.txt": 80, "full_description.txt": 4000}
problems = []
for locale in ("en-US", "pt-PT"):
    for name, limit in LIMITS.items():
        length = len((LISTING / locale / name).read_text().strip())
        print(f"{locale}/{name}: {length} of {limit}")
        if not 0 < length <= limit:
            problems.append(f"{locale}/{name} has {length} characters, Google Play allows 1 to {limit}")
    for device in ("phone", "tablet"):
        count = len(list((LISTING / locale / "images" / device).glob("*.jpg")))
        if not 2 <= count <= 8:
            problems.append(f"{locale}/images/{device} has {count} pictures, Google Play allows 2 to 8")
sys.exit("\n".join(problems) or 0)
