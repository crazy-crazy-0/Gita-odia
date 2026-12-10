package com.hex.gitaodia.data

import kotlinx.serialization.Serializable

/**
 * The Odia bundle is flat: one commentator, so the translation sits directly on
 * the verse instead of behind a per-author map.
 */
@Serializable
data class VerseDoc(
    val v: Int,
    val slok: String = "",
    val translit: String = "",
    val speaker: String = "",
    val tr: String = ""
)

@Serializable
data class ChapterDoc(
    val chapter: Int,
    val name: String = "",
    val translation: String = "",
    val transliteration: String = "",
    val meaning: String = "",
    val summary: String = "",
    val verses: List<VerseDoc> = emptyList()
)

@Serializable
data class ChapterSummary(
    val n: Int,
    val verses: Int = 0,
    val name: String = "",
    val translation: String = "",
    val meaning: String = ""
)

@Serializable
data class GitaIndex(val chapters: List<ChapterSummary> = emptyList())

/** One classical Sanskrit commentary, already rendered in Odia script. */
@Serializable
data class Commentary(val a: String = "", val cm: String = "")

@Serializable
data class SaVerse(val v: Int, val commentaries: Map<String, Commentary> = emptyMap())

@Serializable
data class SaChapter(val chapter: Int, val verses: List<SaVerse> = emptyList())

/** `chapter.verse` -> asset path, for the bundled Sanskrit recitations. */
@Serializable
data class AudioManifest(val count: Int = 0, val files: Map<String, String> = emptyMap())

/** A saved place in the text. */
@Serializable
data class Bookmark(
    val chapter: Int,
    val verse: Int,
    val chapterTitle: String = "",
    val preview: String = "",
    val createdAt: Long = 0L
)
