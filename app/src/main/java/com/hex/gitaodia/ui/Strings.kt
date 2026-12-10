package com.hex.gitaodia.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Interface text is Odia only. Kept in code rather than res/values-or so the app
 * reads correctly even when the device locale is something else entirely.
 */
data class Strings(
    val appTitle: String,
    val chapters: String,
    val settings: String,
    val bookmarks: String,
    val textSize: String,
    val darkTheme: String,
    val verse: String,
    val listen: String,
    val pauseAudio: String,
    val translation: String,
    val sanskritCommentaries: String,
    val transliteration: String,
    val speaker: String,
    val noTranslation: String,
    val readNow: String,
    val continueReading: String,
    val back: String,
    val addBookmark: String,
    val bookmarked: String,
    val noBookmarks: String,
    val offlineNote: String,
    val odiaNote: String,
    val about: String,
    val verses: String,
    val previous: String,
    val next: String
)

val OdiaStrings = Strings(
    appTitle = "ଭଗବଦ୍ ଗୀତା",
    chapters = "ଅଧ୍ୟାୟ",
    settings = "ସେଟିଂସ୍",
    bookmarks = "ବୁକମାର୍କ",
    textSize = "ଅକ୍ଷର ଆକାର",
    darkTheme = "ଗାଢ଼ ରଙ୍ଗ",
    verse = "ଶ୍ଳୋକ",
    listen = "ଶ୍ଳୋକ ଶୁଣନ୍ତୁ",
    pauseAudio = "ବିରାମ",
    translation = "ଅନୁବାଦ",
    sanskritCommentaries = "ସଂସ୍କୃତ ଟୀକା",
    transliteration = "ଲିପ୍ୟନ୍ତରଣ",
    speaker = "କଥକ",
    noTranslation = "ଏହି ଶ୍ଳୋକର ଅନୁବାଦ ଉପଲବ୍ଧ ନାହିଁ।",
    readNow = "ପଢ଼ନ୍ତୁ",
    continueReading = "ପଢ଼ିବା ଜାରି ରଖନ୍ତୁ",
    back = "ପଛକୁ",
    addBookmark = "ବୁକମାର୍କ କରନ୍ତୁ",
    bookmarked = "ବୁକମାର୍କ ହୋଇଛି",
    noBookmarks = "ଏପର୍ଯ୍ୟନ୍ତ କୌଣସି ବୁକମାର୍କ ନାହିଁ। ଯେକୌଣସି ଶ୍ଳୋକରେ ବୁକମାର୍କ ବଟନ ଦବାନ୍ତୁ।",
    offlineNote = "ପ୍ରତ୍ୟେକ ଶ୍ଳୋକ, ଅନୁବାଦ ଓ ଟୀକା ଡିଭାଇସରେ ସଞ୍ଚିତ। ଇଣ୍ଟରନେଟ ଦରକାର ନାହିଁ।",
    odiaNote = "ଓଡ଼ିଆ ଅନୁବାଦ ସ୍ୱାମୀ ରାମସୁଖଦାସଙ୍କ ହିନ୍ଦୀ ଅର୍ଥରୁ ମେସିନ ଅନୁବାଦ ଦ୍ୱାରା ପ୍ରସ୍ତୁତ; ପ୍ରକାଶନ ପୂର୍ବରୁ ମାନବ ସମୀକ୍ଷା ଆବଶ୍ୟକ।",
    about = "ପରିଚୟ",
    verses = "ଶ୍ଳୋକ",
    previous = "ପୂର୍ବବର୍ତ୍ତୀ",
    next = "ପରବର୍ତ୍ତୀ"
)

val LocalStrings = staticCompositionLocalOf { OdiaStrings }
