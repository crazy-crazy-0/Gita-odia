<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="140" alt="Gita Odia">

# ଭଗବଦ୍ ଗୀତା · Gita Odia

**The Bhagavad Gita, read entirely in Odia letters.**

An offline Android app where the shloka, the translation and the commentaries are all
written in Odia script — so a reader who knows Odia and nothing else can read the Gita aloud
without ever meeting a Devanagari character.

[![Build](https://img.shields.io/github/actions/workflow/status/crazy-crazy-0/Gita-odia/android.yml?label=build&logo=github)](../../actions)
[![Release](https://img.shields.io/github/v/release/crazy-crazy-0/Gita-odia?label=release)](../../releases)
[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Offline](https://img.shields.io/badge/network-not%20required-8C4A16)](docs/Architecture.md)

**[Install](#install)** · **[Features](#what-is-inside)** · **[How the script works](#the-problem-this-solves)** · **[Wiki](../../wiki)** · **[Build](#building-it-yourself)** · **[Roadmap](docs/Roadmap.md)**

</div>

---

## The problem this solves

The Gita is Sanskrit. Its traditional script is Devanagari. Odia readers are used to seeing
it that way — but plenty of people in Odisha read Odia fluently and Devanagari not at all.
For them the shloka is a block of unreadable marks, and the app around it does not help.

Devanagari and Odia are cousins: the same Unicode block layout, offset by a fixed `+0x200`.
So the verse can be written in Odia letters without changing a single sound.

| | |
|---|---|
| **Devanagari** | कर्मण्येवाधिकारस्ते मा फलेषु कदाचन । मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि |
| **Odia script** | କର୍ମଣ୍ଯେଵାଧିକାରସ୍ତେ ମା ଫଲେଷୁ କଦାଚନ । ମା କର୍ମଫଲହେତୁର୍ଭୂର୍ମା ତେ ସଙ୍ଗୋଽସ୍ତ୍ଵକର୍ମଣି |
| **Roman** | *karmaṇy-evādhikāras te mā phaleṣu kadācana…* |

Same verse. Same pronunciation. Letters an Odia reader already knows.

It is **not** a translation — the Sanskrit is untouched. Only the writing system changes.

> [!NOTE]
> **ଵ vs ବ** — Sanskrit *va* maps to ଵ, the letter Odia uses for it in scholarly text. Modern
> Odia writing often prefers ବ. This build uses ଵ, the faithful transliteration. Switching is
> one rule in [`tools/prepare_data.py`](tools/prepare_data.py) if you'd rather have ବ.

---

## What is inside

| | |
|---|---|
| **18 chapters** | 719 verse records — the canonical 700 plus chapter colophons |
| **Shloka in Odia script** | every verse, converted, no Devanagari anywhere |
| **Odia translation** | every verse, from Swami Ramsukhdas's Hindi meaning |
| **10 Sanskrit commentaries** | ଶଙ୍କରାଚାର୍ଯ୍ୟ, ମଧୁସୂଦନ ସରସ୍ୱତୀ and eight more — in Odia script |
| **701 recitations** | Sanskrit chanting, one file per verse, ~116 MB, bundled |
| **Fully offline** | no `INTERNET` permission in the manifest at all |
| **Bookmarks, dark mode, text size** | saved on the device |

### Screens

```mermaid
flowchart LR
    A[ଅଧ୍ୟାୟ<br/>Chapters] -->|tap| B[ଅଧ୍ୟାୟ detail<br/>summary + verse list]
    A -->|ପଢ଼ିବା ଜାରି ରଖନ୍ତୁ| D[ଶ୍ଳୋକ detail]
    A -->|ବୁକମାର୍କ| E[Bookmarks]
    A -->|ସେଟିଂସ୍| F[Settings]
    B -->|tap verse| D
    D -->|ଶ୍ଳୋକ ଶୁଣନ୍ତୁ| G((♪ plays))
    D -->|back| B
```

**Chapter list** — every chapter with its Odia meaning, Sanskrit name in Odia letters, and a
"continue reading" card.
**Chapter** — the summary, then every verse with its translation as a preview.
**Verse** — shloka, roman transliteration, the Odia translation, the ten Sanskrit
commentaries in a collapsible card, a play button, bookmark, previous/next.
**Settings** — text size 80–180 %, dark theme, and an honest note about the translation.

---

## Install

Grab the newest APK from **[Releases](../../releases)** and open it on the phone. Allow
installs from unknown sources when asked.

```bash
adb install GitaOdia-1.0.0.apk
```

| | |
|---|---|
| Package | `com.hex.gitaodia` |
| Version | 1.0.0 |
| Size | 136 MB |
| Android | 8.0 (API 24) and newer |

It installs **alongside** [Gita Reader](https://github.com/crazy-crazy-0/Gita-Reader) — different
package names, so you can keep both.

> [!WARNING]
> These are **debug-signed** builds. They install and run normally, but they are not signed
> for store distribution.

---

## Building it yourself

You need JDK 17 and Android SDK 36.

```bash
git clone https://github.com/crazy-crazy-0/Gita-Odia.git
cd Gita-Odia

python3 tools/fetch_audio.py 600        # 701 recitations, ~2 min, resumable
python3 tools/build_audio_assets.py     # verifies numbering, writes the manifest

./gradlew :app:assembleDebug
```

<details>
<summary><b>Why the two Python steps?</b></summary>

<br/>

The 116 MB of audio is **not** in git — it would bloat every clone forever. The scripts fetch
it from [gita/gita](https://github.com/gita/gita) and stage it into `assets/audio/`. Both are
git-ignored, so a fresh clone builds a working but **silent** app until you run them.

`build_audio_assets.py` also refuses to run if the chapter/verse numbering has shifted. That
check is the reason every chant lands on the right verse.

</details>

<details>
<summary><b>Regenerating the data</b></summary>

<br/>

```bash
python3 tools/prepare_data.py
```

Converts the Odia bundle to Odia script: shloka, chapter names, speaker labels and the ten
Sanskrit commentaries. It exits non-zero if **any** Devanagari letter survives, which is the
guard that keeps this promise true.

</details>

---

## Automation

Every push to `main` builds and publishes:

```mermaid
flowchart LR
    P[push to main] --> C[checkout + JDK 17]
    C --> A[fetch 701 recitations<br/>cached between runs]
    A --> M[verify numbering<br/>write manifest]
    M --> G[assemble APK]
    G --> R[release v1.0.0-bN]
```

First run takes about 4 minutes because of the audio download; later runs skip it from cache
and finish in under a minute.

---

## Documentation

| | |
|---|---|
| **[Wiki](../../wiki)** | The full manual — architecture, script conversion, playback internals, troubleshooting |
| [Architecture](docs/Architecture.md) | Layers, every class, data flow, why there is no Hilt or Room |
| [Script Conversion](docs/Script-Conversion.md) | How Devanagari becomes Odia, and every edge case found |
| [Data Quality](docs/Data-Quality.md) | What is machine translated, what is unverified, what to be careful about |
| [Roadmap](docs/Roadmap.md) | What is missing and what should come next |

---

## Credits

| | |
|---|---|
| **Text, translations, commentaries** | [vedicscriptures/bhagavad-gita](https://github.com/vedicscriptures/bhagavad-gita) (MIT) |
| **Recitations** | [gita/gita](https://github.com/gita/gita) (Unlicense) |
| **Odia translation** | Machine translated from Swami Ramsukhdas's Hindi verse meaning |
| **Icon** | Chariot artwork supplied by the project owner |

The Gita is public domain. Individual translations and performances may not be — see
[Data Quality](docs/Data-Quality.md) before any commercial use.

---

<div align="center">
<sub>ସର୍ବଧର୍ମାନ୍ ପରିତ୍ୟଜ୍ୟ ମାମେକଂ ଶରଣଂ ବ୍ରଜ · 18.66</sub>
</div>
