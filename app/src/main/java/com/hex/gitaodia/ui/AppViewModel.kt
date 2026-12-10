package com.hex.gitaodia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hex.gitaodia.data.Bookmark
import com.hex.gitaodia.data.ChapterDoc
import com.hex.gitaodia.data.Commentary
import com.hex.gitaodia.data.GitaIndex
import com.hex.gitaodia.data.Settings
import com.hex.gitaodia.data.VerseDoc
import com.hex.gitaodia.di.AppContainer
import com.hex.gitaodia.player.PlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val settings: Settings = Settings(),
    val index: GitaIndex = GitaIndex(),
    val chapter: ChapterDoc? = null,
    val sanskritVerses: Map<Int, Map<String, Commentary>> = emptyMap(),
    val bookmarks: List<Bookmark> = emptyList(),
    val audioFiles: Map<String, String> = emptyMap(),
    val loadingChapter: Boolean = false,
    val ready: Boolean = false,
    val error: String? = null
) {
    fun verse(number: Int): VerseDoc? = chapter?.verses?.firstOrNull { it.v == number }

    fun isBookmarked(chapter: Int, verse: Int): Boolean =
        bookmarks.any { it.chapter == chapter && it.verse == verse }

    /** Asset path of the recitation for this verse, or null when none is bundled. */
    fun audioFor(chapter: Int, verse: Int): String? = audioFiles["$chapter.$verse"]
}

class AppViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    /** Recitation playback, owned by the application-scoped controller. */
    val playback: StateFlow<PlaybackState> = container.playback.state

    private var loadedChapter = 0

    init {
        viewModelScope.launch {
            container.settingsStore.settings.collect { settings ->
                _state.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            container.bookmarkStore.load()
            container.bookmarkStore.bookmarks.collect { list ->
                _state.update { it.copy(bookmarks = list) }
            }
        }
        viewModelScope.launch {
            runCatching { container.repository.audioManifest() }
                .onSuccess { manifest ->
                    _state.update { it.copy(audioFiles = manifest.files) }
                }
        }
        viewModelScope.launch {
            runCatching { container.repository.index() }
                .onSuccess { index -> _state.update { it.copy(index = index, ready = true) } }
                .onFailure { error ->
                    _state.update { it.copy(ready = true, error = error.message) }
                }
        }
    }

    fun openChapter(number: Int, force: Boolean = false) {
        if (!force && loadedChapter == number && _state.value.chapter?.chapter == number) return
        viewModelScope.launch {
            _state.update { it.copy(loadingChapter = true, error = null) }
            runCatching {
                val chapter = container.repository.chapter(number)
                val sanskrit = container.repository.sanskritCommentaries(number)
                chapter to sanskrit.verses.associate { it.v to it.commentaries }
            }.onSuccess { (chapter, sanskrit) ->
                loadedChapter = number
                _state.update {
                    it.copy(chapter = chapter, sanskritVerses = sanskrit, loadingChapter = false)
                }
            }.onFailure { error ->
                _state.update { it.copy(loadingChapter = false, error = error.message) }
            }
        }
    }

    fun toggleAudio(chapter: Int, verse: Int) {
        val path = _state.value.audioFor(chapter, verse) ?: return
        container.playback.toggle(chapter, verse, path)
    }

    fun stopAudio() {
        container.playback.stop()
    }

    fun setFontScale(scale: Float) = viewModelScope.launch {
        container.settingsStore.setFontScale(scale)
    }

    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch {
        container.settingsStore.setDarkTheme(enabled)
    }

    fun markRead(chapter: Int, verse: Int) = viewModelScope.launch {
        container.settingsStore.setLastRead(chapter, verse)
    }

    fun toggleBookmark(chapter: Int, verse: Int, title: String, preview: String) =
        viewModelScope.launch {
            container.bookmarkStore.toggle(
                Bookmark(
                    chapter = chapter,
                    verse = verse,
                    chapterTitle = title,
                    preview = preview.take(140),
                    createdAt = System.currentTimeMillis()
                )
            )
        }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AppViewModel(container) as T
    }
}
