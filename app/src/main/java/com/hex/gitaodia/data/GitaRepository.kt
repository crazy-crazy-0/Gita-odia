package com.hex.gitaodia.data

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Reads the bundled Odia dataset. One language, so the paths are fixed rather
 * than assembled from a language key.
 */
class GitaRepository(private val assets: AssetManager) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val chapterCache = mutableMapOf<Int, ChapterDoc>()
    private val saCache = mutableMapOf<Int, SaChapter>()
    private var cachedIndex: GitaIndex? = null
    private var cachedAudio: AudioManifest? = null
    private val lock = Mutex()

    suspend fun index(): GitaIndex = lock.withLock {
        cachedIndex ?: read("data/index.json", GitaIndex.serializer()).also { cachedIndex = it }
    }

    suspend fun audioManifest(): AudioManifest = lock.withLock {
        cachedAudio ?: read("audio/manifest.json", AudioManifest.serializer())
            .also { cachedAudio = it }
    }

    suspend fun chapter(number: Int): ChapterDoc = lock.withLock {
        chapterCache[number] ?: read(
            "data/od/chapter_$number.json",
            ChapterDoc.serializer()
        ).also { chapterCache[number] = it }
    }

    suspend fun sanskritCommentaries(number: Int): SaChapter = lock.withLock {
        saCache[number] ?: read(
            "data/sa/chapter_$number.json",
            SaChapter.serializer()
        ).also { saCache[number] = it }
    }

    private suspend fun <T> read(
        path: String,
        serializer: kotlinx.serialization.DeserializationStrategy<T>
    ): T = withContext(Dispatchers.IO) {
        assets.open(path).bufferedReader().use { reader ->
            json.decodeFromString(serializer, reader.readText())
        }
    }
}
