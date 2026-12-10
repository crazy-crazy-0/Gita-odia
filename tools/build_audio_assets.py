#!/usr/bin/env python3
"""Copy the recitation corpus into the app assets and build audio/manifest.json.

Reads build/audio-src/<chapter>/<verse>.mp3 (produced by tools/fetch_audio.py)
and writes app/src/main/assets/audio/, which is git-ignored.

The recitation is Sanskrit, so it is identical whichever script the reader uses
and needs no per-language handling.

Numbering check: the Odia bundle carries exactly one record per chapter beyond
the canonical count, and that record is the closing colophon, which has no
translation and no recording. So audio c/v.mp3 maps to verse c.v with no offset.
"""
import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
AUDIO = ROOT / "build" / "audio-src"
DATA = ROOT / "app" / "src" / "main" / "assets" / "data" / "od"
DEST = ROOT / "app" / "src" / "main" / "assets" / "audio"

COUNTS = {1: 47, 2: 72, 3: 43, 4: 42, 5: 29, 6: 47, 7: 30, 8: 28, 9: 34,
          10: 42, 11: 55, 12: 20, 13: 35, 14: 27, 15: 20, 16: 24, 17: 28, 18: 78}

problems = []
for chapter, count in COUNTS.items():
    doc = json.loads((DATA / f"chapter_{chapter}.json").read_text(encoding="utf-8"))
    verses = sorted(doc["verses"], key=lambda v: v["v"])
    if len(verses) != count + 1:
        problems.append(f"ch{chapter}: {len(verses)} records, expected {count + 1}")
        continue
    last = verses[-1]
    if last["tr"] != "":
        problems.append(f"ch{chapter}: last record is not a colophon (has a translation)")

if problems:
    print("ALIGNMENT PROBLEMS:")
    for problem in problems:
        print("  ", problem)
    sys.exit(1)
print("alignment ok: every chapter = canonical count + 1 colophon")

missing = [f"{c}/{v}.mp3" for c, n in COUNTS.items() for v in range(1, n + 1)
           if not (AUDIO / str(c) / f"{v}.mp3").exists()]
if missing:
    print(f"missing {len(missing)} source files, e.g. {missing[:3]}")
    print("run tools/fetch_audio.py first")
    sys.exit(1)

manifest = {}
for chapter, count in COUNTS.items():
    (DEST / str(chapter)).mkdir(parents=True, exist_ok=True)
    for verse in range(1, count + 1):
        shutil.copyfile(AUDIO / str(chapter) / f"{verse}.mp3",
                        DEST / str(chapter) / f"{verse}.mp3")
        manifest[f"{chapter}.{verse}"] = f"audio/{chapter}/{verse}.mp3"

DEST.mkdir(parents=True, exist_ok=True)
(DEST / "manifest.json").write_text(
    json.dumps({"count": len(manifest), "files": manifest}, separators=(",", ":")))

total = sum((DEST / str(c) / f"{v}.mp3").stat().st_size
            for c, n in COUNTS.items() for v in range(1, n + 1))
print(f"copied {len(manifest)} files, {total / 1e6:.1f} MB")
print(f"manifest entries: {len(manifest)}")
