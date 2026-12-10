# Gita Odia — ଭଗବଦ୍ ଗୀତା

An offline Bhagavad Gita reader for Odia readers, in Kotlin and Jetpack Compose.
**Odia only**: the interface, the chapter names, the shloka, the translation and the
Sanskrit commentaries are all in Odia script, so nothing on screen requires reading
Devanagari.

| | |
|---|---|
| Chapters | 18 |
| Verse records | 719 (700 canonical + colophons) |
| Shloka script | Odia (converted from Devanagari) |
| Translation | Odia, from Swami Ramsukhdas's Hindi meaning |
| Commentary | 10 classical Sanskrit commentaries, in Odia script |
| Recitations | 701 Sanskrit recordings, ~116 MB, fully offline |
| Minimum Android | 8.0 (API 24) |

## The script conversion

Devanagari and Odia share the same Unicode block layout, so the shloka, chapter
names, speaker labels and Sanskrit commentaries convert with a fixed `+0x200`
codepoint offset. U+0964/U+0965 (danda, double danda) are shared punctuation and
are left alone. `tools/prepare_data.py` does the conversion and refuses to finish
if any Devanagari letter survives.

## Building

```bash
python3 tools/fetch_audio.py 600
python3 tools/build_audio_assets.py
./gradlew :app:assembleDebug
```

Every push to `main` builds an APK and publishes it under Releases.

## Licences

- Text, translations, commentaries: [vedicscriptures/bhagavad-gita](https://github.com/vedicscriptures/bhagavad-gita) (MIT)
- Recitations: [gita/gita](https://github.com/gita/gita) (Unlicense)
- Odia translation: machine translated from Swami Ramsukhdas's Hindi verse meaning — **a draft, not reviewed by a native speaker**
