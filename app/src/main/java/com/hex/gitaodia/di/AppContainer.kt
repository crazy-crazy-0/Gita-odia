package com.hex.gitaodia.di

import android.content.Context
import com.hex.gitaodia.data.BookmarkStore
import com.hex.gitaodia.data.GitaRepository
import com.hex.gitaodia.data.SettingsStore
import com.hex.gitaodia.player.PlaybackController

/**
 * Hand-rolled dependency graph. The app has no network layer and no database,
 * so a generated graph would only add build surface for no benefit.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val repository: GitaRepository = GitaRepository(appContext.assets)
    val settingsStore: SettingsStore = SettingsStore(appContext)
    val bookmarkStore: BookmarkStore = BookmarkStore(appContext)
    val playback: PlaybackController = PlaybackController(appContext)
}
