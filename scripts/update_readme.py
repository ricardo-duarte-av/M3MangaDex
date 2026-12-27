#!/usr/bin/env python3
"""Redraws the screenshots part of README.md from screenshots/. CI runs this; the rest is hand-written."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
README = ROOT / "README.md"
SHOTS = ROOT / "screenshots"
COLUMNS = {"phone": (4, 200), "tablet": (2, 400)}
MARKERS = re.compile(r"(<!-- screenshots:start -->).*?(<!-- screenshots:end -->)", re.S)


def table(device, columns, width):
    cells = []
    for image in sorted((SHOTS / device).glob("*.jpg")):
        # 02_browse_dark.jpg -> Browse dark
        label = image.stem.split("_", 1)[-1].replace("_", " ").capitalize()
        path = image.relative_to(ROOT).as_posix()
        cells.append(f'<td align="center"><img src="{path}" width="{width}" alt="{label}"><br>{label}</td>')
    if not cells:
        raise SystemExit(f"No screenshots for {device}")
    rows = [cells[i:i + columns] for i in range(0, len(cells), columns)]
    return "<table>\n" + "\n".join("<tr>" + "".join(row) + "</tr>" for row in rows) + "\n</table>"


def main():
    phone, tablet = (table(device, *layout) for device, layout in COLUMNS.items())
    body = f"\n### Phone\n\n{phone}\n\n<details>\n<summary><b>Tablet</b></summary>\n\n{tablet}\n\n</details>\n"
    text = README.read_text()
    if not MARKERS.search(text):
        raise SystemExit("README.md has no screenshots markers")
    README.write_text(MARKERS.sub(lambda m: f"{m[1]}{body}{m[2]}", text))


if __name__ == "__main__":
    main()
