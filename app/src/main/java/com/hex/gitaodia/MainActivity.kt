package com.hex.gitaodia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hex.gitaodia.di.AppContainer
import com.hex.gitaodia.player.PlaybackState
import com.hex.gitaodia.ui.AppUiState
import com.hex.gitaodia.ui.AppViewModel
import com.hex.gitaodia.ui.LocalStrings
import com.hex.gitaodia.ui.OdiaStrings
import com.hex.gitaodia.ui.screens.BookmarksScreen
import com.hex.gitaodia.ui.screens.ChapterListScreen
import com.hex.gitaodia.ui.screens.ChapterScreen
import com.hex.gitaodia.ui.screens.SettingsScreen
import com.hex.gitaodia.ui.screens.VerseScreen
import com.hex.gitaodia.ui.theme.GitaTheme

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        container = (application as GitaApplication).container
        val appContainer = container

        setContent {
            val viewModel: AppViewModel = viewModel(
                factory = AppViewModel.Factory(appContainer)
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            val playback by viewModel.playback.collectAsStateWithLifecycle()

            GitaTheme(
                darkTheme = state.settings.darkTheme,
                textScale = state.settings.fontScale
            ) {
                CompositionLocalProvider(LocalStrings provides OdiaStrings) {
                    GitaNavHost(viewModel, state, playback)
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // No foreground service in this build, so audio stops with the UI.
        if (::container.isInitialized) container.playback.stop()
    }
}

@Composable
private fun GitaNavHost(
    viewModel: AppViewModel,
    state: AppUiState,
    playback: PlaybackState
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "chapters") {

        composable("chapters") {
            ChapterListScreen(
                state = state,
                onOpenChapter = { chapter -> navController.navigate("chapter/$chapter") },
                onContinue = {
                    navController.navigate(
                        "verse/${state.settings.lastChapter}/${state.settings.lastVerse}"
                    )
                },
                onOpenSettings = { navController.navigate("settings") },
                onOpenBookmarks = { navController.navigate("bookmarks") }
            )
        }

        composable(
            route = "chapter/{n}",
            arguments = listOf(navArgument("n") { type = NavType.IntType })
        ) { entry ->
            val chapter = entry.arguments?.getInt("n") ?: 1
            LaunchedEffect(chapter) { viewModel.openChapter(chapter) }
            ChapterScreen(
                state = state,
                chapterNumber = chapter,
                onBack = { navController.popBackStack() },
                onOpenVerse = { verse -> navController.navigate("verse/$chapter/$verse") },
                playback = playback
            )
        }

        composable(
            route = "verse/{c}/{v}",
            arguments = listOf(
                navArgument("c") { type = NavType.IntType },
                navArgument("v") { type = NavType.IntType }
            )
        ) { entry ->
            val chapter = entry.arguments?.getInt("c") ?: 1
            val verse = entry.arguments?.getInt("v") ?: 1
            LaunchedEffect(chapter) { viewModel.openChapter(chapter) }
            LaunchedEffect(chapter, verse) { viewModel.markRead(chapter, verse) }

            // Leaving this verse - to the next verse, back to the chapter, or anywhere
            // else - stops the recitation instead of letting it run on.
            DisposableEffect(chapter, verse) {
                onDispose { viewModel.stopAudio() }
            }

            VerseScreen(
                state = state,
                chapterNumber = chapter,
                verseNumber = verse,
                onBack = { navController.popBackStack() },
                onOpenVerse = { target ->
                    val count = state.chapter?.verses?.size ?: 0
                    if (target in 1..count) {
                        navController.navigate("verse/$chapter/$target") {
                            popUpTo(
                                navController.currentBackStackEntry?.destination?.id ?: 0
                            ) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onToggleBookmark = { preview ->
                    viewModel.toggleBookmark(
                        chapter = chapter,
                        verse = verse,
                        title = state.chapter?.meaning.orEmpty(),
                        preview = preview
                    )
                },
                playback = playback,
                onToggleAudio = { viewModel.toggleAudio(chapter, verse) }
            )
        }

        composable("settings") {
            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onFontScale = { viewModel.setFontScale(it) },
                onDarkTheme = { viewModel.setDarkTheme(it) }
            )
        }

        composable("bookmarks") {
            BookmarksScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onOpen = { chapter, verse -> navController.navigate("verse/$chapter/$verse") }
            )
        }
    }
}
