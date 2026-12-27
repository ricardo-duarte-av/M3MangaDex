package pt.aguiarvieira.m3mangadex.showcase

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import pt.aguiarvieira.m3mangadex.core.auth.Session
import pt.aguiarvieira.m3mangadex.core.data.BrowseSection
import pt.aguiarvieira.m3mangadex.core.designsystem.theme.CoverTheme
import pt.aguiarvieira.m3mangadex.core.model.Chapter
import pt.aguiarvieira.m3mangadex.core.model.ChapterNeighbors
import pt.aguiarvieira.m3mangadex.core.model.ChapterProgress
import pt.aguiarvieira.m3mangadex.core.model.ContentPolicy
import pt.aguiarvieira.m3mangadex.core.model.ContentRating
import pt.aguiarvieira.m3mangadex.core.model.Manga
import pt.aguiarvieira.m3mangadex.core.model.MangaFilter
import pt.aguiarvieira.m3mangadex.core.model.MangaStats
import pt.aguiarvieira.m3mangadex.core.model.PageFit
import pt.aguiarvieira.m3mangadex.core.model.ReadingStatus
import pt.aguiarvieira.m3mangadex.core.model.Tag
import pt.aguiarvieira.m3mangadex.core.model.TagGroup
import pt.aguiarvieira.m3mangadex.core.model.UserPreferences
import pt.aguiarvieira.m3mangadex.core.model.coverUrl
import pt.aguiarvieira.m3mangadex.feature.browse.BrowseScreen
import pt.aguiarvieira.m3mangadex.feature.browse.BrowseUiState
import pt.aguiarvieira.m3mangadex.feature.browse.SectionState
import pt.aguiarvieira.m3mangadex.feature.browse.Suggestions
import pt.aguiarvieira.m3mangadex.feature.downloads.DownloadsScreen
import pt.aguiarvieira.m3mangadex.feature.library.LibraryScreen
import pt.aguiarvieira.m3mangadex.feature.library.LibraryUiState
import pt.aguiarvieira.m3mangadex.feature.login.LoginScreen
import pt.aguiarvieira.m3mangadex.feature.login.LoginUiState
import pt.aguiarvieira.m3mangadex.feature.manga.AccountState
import pt.aguiarvieira.m3mangadex.feature.manga.ChaptersState
import pt.aguiarvieira.m3mangadex.feature.manga.MangaScreen
import pt.aguiarvieira.m3mangadex.feature.manga.MangaUiState
import pt.aguiarvieira.m3mangadex.feature.manga.OtherLanguages
import pt.aguiarvieira.m3mangadex.feature.manga.ReadingState
import pt.aguiarvieira.m3mangadex.feature.manga.groupByVolume
import pt.aguiarvieira.m3mangadex.feature.reader.PagesState
import pt.aguiarvieira.m3mangadex.feature.reader.ReaderScreen
import pt.aguiarvieira.m3mangadex.feature.reader.ReaderUiState
import pt.aguiarvieira.m3mangadex.feature.search.SearchScreen
import pt.aguiarvieira.m3mangadex.feature.search.TagsState
import pt.aguiarvieira.m3mangadex.feature.settings.SettingsScreen
import pt.aguiarvieira.m3mangadex.feature.updates.UpdatesScreen
import pt.aguiarvieira.m3mangadex.navigation.BrowseKey
import pt.aguiarvieira.m3mangadex.navigation.M3MangaDexShell
import pt.aguiarvieira.m3mangadex.navigation.MangaKey
import pt.aguiarvieira.m3mangadex.navigation.TopLevel
import java.time.Instant

// The app's own screens, given ShowcaseData instead of a view model.

/** A tab, in the colours of [cover] when it's about one manga, as M3MangaDexApp does it. */
@Composable
internal fun Tab(
    tab: TopLevel,
    cover: Manga? = null,
    content: @Composable () -> Unit,
) {
    CoverTheme(cover?.coverUrl()) { M3MangaDexShell(selected = tab, onSelect = {}, content = content) }
}

@Composable
internal fun Browse() {
    val sections =
        BrowseSection.entries.withIndex().associate { (index, section) ->
            section to SectionState.Loaded(ShowcaseData.from(index * 5 + 1))
        }
    BrowseScreen(
        BrowseUiState(sections, languages = ShowcaseData.languages),
        Suggestions.Idle,
        onQueryChange = {},
        onRefresh = {},
        onOpenManga = { _, _ -> },
        onOpenSearch = { _, _ -> },
    )
}

/** Browse with a manga open beside it, through the scene strategy the app uses on large screens. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun BrowseBesideDetails() {
    NavDisplay(
        backStack = listOf<NavKey>(BrowseKey, MangaKey(ShowcaseData.pepper.id)),
        onBack = {},
        sceneStrategies = listOf(rememberListDetailSceneStrategy()),
        entryProvider =
            entryProvider {
                entry<BrowseKey>(metadata = ListDetailSceneStrategy.listPane()) { Browse() }
                entry<MangaKey>(metadata = ListDetailSceneStrategy.detailPane()) { PepperDetails() }
            },
    )
}

@Composable
internal fun PepperDetails() {
    // Episode 36 read, 37 begun.
    val (current, previous) = ShowcaseData.chapters.drop(2)
    Details(ShowcaseData.pepper, null, ShowcaseData.chapters, current, listOf(ShowcaseData.progress(current, 4), ShowcaseData.progress(previous, previous.pages - 1)))
}

@Composable
internal fun LanternDetails() {
    val chapters = ShowcaseData.lanternChapters
    Details(ShowcaseData.lanterns, MangaStats(follows = 48_200, rating = 8.74), chapters, chapters[2], listOf(ShowcaseData.progress(chapters[2], 9)))
}

@Composable
private fun Details(
    manga: Manga,
    stats: MangaStats?,
    chapters: List<Chapter>,
    resume: Chapter,
    progress: List<ChapterProgress>,
) {
    val locale = LocalConfiguration.current.locales[0].language
    MangaScreen(
        state = MangaUiState.Loaded(manga, stats, ChaptersState.Loaded(groupByVolume(chapters), chapters), listOf(locale, "en")),
        snackbar = remember { SnackbarHostState() },
        onBack = {},
        onRetry = {},
        onOpenTag = {},
        onOpenChapter = {},
        reading = ReadingState(progress.associateBy { it.chapterId }, progress.filter { it.isRead }.map { it.chapterId }.toSet(), resume, started = true),
        otherLanguages = OtherLanguages(),
        onToggleLanguage = {},
        account = AccountState(loggedIn = true, status = ReadingStatus.Reading, following = true),
        onSetStatus = {},
        onToggleFollow = {},
        onToggleRead = {},
        downloads = ShowcaseData.downloads.flatMap { it.downloads }.associateBy { it.chapterId },
        onDownload = {},
        onDeleteDownload = {},
        onRetryDownload = {},
    )
}

@Composable
internal fun Reader(
    startPage: Int,
    fit: PageFit = PageFit.Auto,
) {
    val textFree = LocalConfiguration.current.locales[0].language != "en"
    val chapters = ShowcaseData.chapters
    CoverTheme(ShowcaseData.pepper.coverUrl()) {
        ReaderScreen(
            state =
                ReaderUiState(
                    manga = ShowcaseData.pepper,
                    chapter = chapters[2],
                    neighbors = ChapterNeighbors(previous = chapters[3], next = chapters[1]),
                    pages = PagesState.Loaded(ShowcaseData.pages(textFree), generation = 0),
                    startPage = startPage,
                    pageFit = fit,
                    languages = ShowcaseData.languages,
                ),
            onBack = {},
            onOpenChapter = {},
            onPageShow = {},
            onPageFail = {},
            onRetryPage = {},
            onRetry = {},
            onModeChange = {},
            onSpreadsChange = {},
            onVolumeKeysChange = {},
            onPageFitChange = {},
            onCropBordersChange = {},
        )
    }
}

@Composable
internal fun Library() {
    LibraryScreen(LibraryUiState.Loaded(ShowcaseData.library), ShowcaseData.languages, {}, {}, { _, _ -> }, {}, {})
}

@Composable
internal fun Updates() {
    UpdatesScreen(loggedIn = true, updates = paged(remember { ShowcaseData.updates(Instant.now()) }), ShowcaseData.languages, { _, _ -> }, {})
}

@Composable
internal fun Downloads() {
    DownloadsScreen(ShowcaseData.downloads, {}, { _, _ -> }, {}, {}, {})
}

/** [sampleTags]: names as MangaDex's API gives them, which is always in English. */
@Composable
internal fun Search(query: String) {
    val sampleTags =
        listOf("Adventure", "Comedy", "Drama", "Fantasy", "Mystery", "Sci-Fi", "Slice of Life").map { Tag(it, it, TagGroup.Genre) }
    SearchScreen(
        query = rememberTextFieldState(query),
        filter = MangaFilter(includedTags = setOf("Fantasy"), excludedTags = setOf("Drama")),
        selectableRatings = ContentPolicy.Play.selectable,
        results = paged(remember { ShowcaseData.all.filter { query.isEmpty() || "the" in it.title.getValue("en").lowercase() } }),
        languages = ShowcaseData.languages,
        tags = TagsState.Loaded(sampleTags),
        onlyMyLanguages = true,
        onFilterChange = {},
        onCycleTag = {},
        onOnlyMyLanguagesChange = {},
        onResetFilters = {},
        onRetryTags = {},
        onBack = {},
        onOpenManga = { _, _ -> },
    )
}

@Composable
internal fun Settings() {
    SettingsScreen(
        preferences = UserPreferences(listOf("en", "pt"), ContentRating.Default, dataSaver = false, newChapterNotifications = true),
        selectableRatings = ContentPolicy.Play.selectable,
        session = Session.LoggedIn("demo_user"),
        onLogin = {},
        onLogout = {},
        onOpenDownloads = {},
        onNotificationsChange = {},
        onCheckNow = null,
        versionName = "1.0.0",
        onToggleLanguage = {},
        onToggleRating = {},
        onDataSaverChange = {},
        onSpreadsChange = {},
        onVolumeKeysChange = {},
        onCoverThemingChange = {},
        onCropBordersChange = {},
    )
}

@Composable
internal fun Login() {
    LoginScreen(LoginUiState(), {}, { _, _, _, _ -> })
}

/** A finished one-page list, with its content there from the first frame. */
@Composable
private fun <T : Any> paged(items: List<T>) =
    remember(items) {
        val done = LoadState.NotLoading(endOfPaginationReached = true)
        flowOf(PagingData.from(items, LoadStates(done, done, done)))
    }.collectAsLazyPagingItems()
