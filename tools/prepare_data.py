#!/usr/bin/env python3
"""Convert the Odia bundle to a fully Odia-script, single-commentator dataset.

Everything that reaches the screen must be readable by someone who knows Odia
letters and nothing else. Devanagari and Odia share block layout, so the shloka,
the chapter names, the speaker labels and the ten Sanskrit commentaries convert
with a fixed +0x200 codepoint offset. U+0964/U+0965 (danda, double danda) are
shared punctuation used by both scripts and are left alone.

Output schema is flattened for a single-commentator app:

  chapter: {chapter, name, translation, transliteration, meaning, summary,
            verses: [{v, slok, translit, speaker, tr}]}
  sanskrit: {chapter, verses: [{v, commentaries: {key: {a, cm}}}]}
  index:   {chapters: [{n, verses, name, translation, meaning}]}
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "app" / "src" / "main" / "assets" / "data"

SHARED_PUNCT = {0x0964, 0x0965}   # danda / double danda: same codepoint in both scripts

# Latin fragments the translator left inside Sanskrit text, e.g. "(or लोव्यनु)"
LATIN_ASIDE = re.compile(r"\s*\((?:or\b|[A-Za-z])[^)]*\)")
# Trailing verse reference embedded in the shloka: "||२-४७||" or "।।2.47।।"
VERSE_TAIL = re.compile(r"\s*[|।]{1,2}\s*[०-९0-9]+\s*[-–]\s*[०-९0-9]+\s*[|।]{1,2}\s*$")

SANSKRIT_AUTHORS = {
    "madhav":  "ଶ୍ରୀ ମାଧବାଚାର୍ଯ୍ୟ",
    "anand":   "ଶ୍ରୀ ଆନନ୍ଦଗିରି",
    "jaya":    "ଶ୍ରୀ ଜୟତୀର୍ଥ",
    "vallabh": "ଶ୍ରୀ ବଲ୍ଲଭାଚାର୍ଯ୍ୟ",
    "ms":      "ଶ୍ରୀ ମଧୁସୂଦନ ସରସ୍ୱତୀ",
    "srid":    "ଶ୍ରୀ ଶ୍ରୀଧର ସ୍ୱାମୀ",
    "dhan":    "ଶ୍ରୀ ଧନପତି",
    "venkat":  "ବେଦାନ୍ତଦେଶିକାଚାର୍ଯ୍ୟ ବେଙ୍କଟନାଥ",
    "puru":    "ଶ୍ରୀ ପୁରୁଷୋତ୍ତମଜୀ",
    "neel":    "ଶ୍ରୀ ନୀଳକଣ୍ଠ",
}


def to_odia(text):
    """Devanagari -> Odia, leaving shared punctuation and non-Devanagari alone."""
    out = []
    for ch in text:
        cp = ord(ch)
        if cp in SHARED_PUNCT:
            out.append(ch)
        elif 0x0900 <= cp <= 0x097F:
            out.append(chr(cp + 0x200))
        else:
            out.append(ch)
    return "".join(out)


def clean_shloka(text):
    """Convert, drop the embedded verse number, normalise pipes to dandas."""
    text = LATIN_ASIDE.sub("", text)
    text = VERSE_TAIL.sub("", text)
    text = to_odia(text)
    text = text.replace("||", "॥").replace("|", "।")
    text = re.sub(r"[ \t]+", " ", text)
    text = re.sub(r"\n{3,}", "\n\n", text)
    return text.strip()


def main():
    chapters = []
    total = 0

    for n in range(1, 19):
        src = json.loads((DATA / "od" / f"chapter_{n}.json").read_text(encoding="utf-8"))
        verses = []
        for v in src["verses"]:
            versions = v.get("versions", {})
            entry = versions.get("rams", {})
            speaker = to_odia(v.get("speaker", "")).strip()
            if speaker:
                speaker = speaker + " କହିଲେ"
            verses.append({
                "v": v["v"],
                "slok": clean_shloka(v["slok"]),
                "translit": v.get("translit", "").strip(),
                "speaker": speaker,
                "tr": entry.get("tr", "").strip(),
            })
            total += 1

        doc = {
            "chapter": n,
            "name": to_odia(src["name"]),
            "translation": src.get("translation", ""),
            "transliteration": src.get("transliteration", ""),
            "meaning": src.get("meaning", "").strip(),
            "summary": src.get("summary", "").strip(),
            "verses": verses,
        }
        (DATA / "od" / f"chapter_{n}.json").write_text(
            json.dumps(doc, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
        chapters.append({
            "n": n,
            "verses": len(verses),
            "name": doc["name"],
            "translation": doc["translation"],
            "meaning": doc["meaning"],
        })
        print(f"ch{n:02d}: {len(verses):3d} verses  {doc['name']}  {doc['meaning']}")

    (DATA / "index.json").write_text(
        json.dumps({"chapters": chapters}, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8")

    # ---- Sanskrit commentaries, converted to Odia script -------------------
    sa_total = 0
    for n in range(1, 19):
        src = json.loads((DATA / "sa" / f"chapter_{n}.json").read_text(encoding="utf-8"))
        verses = []
        for v in src["verses"]:
            comms = {}
            for key, val in v.get("versions", {}).items():
                text = clean_shloka(val.get("cm", ""))
                if not text:
                    continue
                comms[key] = {"a": SANSKRIT_AUTHORS.get(key, val.get("a", key)), "cm": text}
                sa_total += 1
            if comms:
                verses.append({"v": v["v"], "commentaries": comms})
        (DATA / "sa" / f"chapter_{n}.json").write_text(
            json.dumps({"chapter": n, "verses": verses}, ensure_ascii=False, separators=(",", ":")),
            encoding="utf-8")

    print(f"\ntotal verses: {total}, sanskrit commentary entries: {sa_total}")

    # ---- sanity: nothing Devanagari may survive ----------------------------
    # Devanagari letters only. U+0964/U+0965 (danda, double danda) are shared
    # punctuation and are correct in Odia text, so they are not leaks.
    dev = re.compile(r"[\u0900-\u0963\u0966-\u097F]")
    leaks = 0
    for path in list((DATA / "od").glob("*.json")) + list((DATA / "sa").glob("*.json")) + [DATA / "index.json"]:
        leaks += len(dev.findall(path.read_text(encoding="utf-8")))
    if leaks:
        print(f"FAIL: {leaks} Devanagari letters remain")
        sys.exit(1)
    print("check: no Devanagari letters left in the Odia or Sanskrit bundles")


if __name__ == "__main__":
    main()
