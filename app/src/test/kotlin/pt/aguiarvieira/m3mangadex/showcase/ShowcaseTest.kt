package pt.aguiarvieira.m3mangadex.showcase

import androidx.annotation.StringRes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.decode.DataSource
import coil3.intercept.Interceptor
import coil3.request.SuccessResult
import coil3.request.transformations
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import pt.aguiarvieira.m3mangadex.core.designsystem.theme.CoverSeed
import pt.aguiarvieira.m3mangadex.core.designsystem.theme.M3MangaDexTheme
import pt.aguiarvieira.m3mangadex.core.model.PageFit
import pt.aguiarvieira.m3mangadex.core.model.coverUrl
import pt.aguiarvieira.m3mangadex.navigation.TopLevel
import java.util.Locale
import pt.aguiarvieira.m3mangadex.feature.search.R as SearchR

/**
 * Draws the app's real screens with made-up data, for the README, the website and Google Play. It
 * compares nothing (the features' own Roborazzi tests do that): it writes, under app/build,
 * - `screenshots/<phone|tablet>/`: published in `screenshots/`;
 * - `store/<locale>/images/<phone|tablet>/`: Google Play's sizes and order, published in `docs/play-listing/`;
 * - `screen-checks/`: large text and Portuguese, only to look at.
 *
 * A new screen gets a case here, in the same change that adds it. See ShowcaseArt for the pictures.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@OptIn(DelicateCoilApi::class, ExperimentalRoborazziApi::class)
class ShowcaseTest(
    private val device: Device,
) {
    @get:Rule
    val compose = createComposeRule()

    private val hostLocale = Locale.getDefault()

    @Before
    fun setUp() {
        SingletonImageLoader.setUnsafe(
            ImageLoader
                .Builder(RuntimeEnvironment.getApplication())
                .components {
                    add(
                        Interceptor { chain ->
                            val request = chain.request
                            val bitmap =
                                request.transformations.fold(ShowcaseArt.forUrl(request.data.toString())) { picture, step ->
                                    step.transform(picture, chain.size)
                                }
                            // As if already in memory: anything else fades in and is captured blank.
                            SuccessResult(bitmap.asImage(), request, DataSource.MEMORY_CACHE)
                        },
                    )
                }.build(),
        )
        // The app works a cover's colours out in the background; here they're known from the first frame.
        listOf(ShowcaseData.pepper, ShowcaseData.lanterns).forEach { manga ->
            val url = checkNotNull(manga.coverUrl())
            CoverSeed.from(url, ShowcaseArt.forUrl(url))
        }
    }

    @After
    fun tearDown() {
        SingletonImageLoader.reset()
        Locale.setDefault(hostLocale)
    }

    @Test
    fun browse() = capture("01_browse") { Tab(TopLevel.Browse) { Browse() } }

    @Test
    fun browseDark() = capture("02_browse_dark", dark = true) { Tab(TopLevel.Browse) { Browse() } }

    @Test
    fun details() =
        capture("03_manga_details") {
            Tab(TopLevel.Browse, ShowcaseData.pepper) { if (device.wide) BrowseBesideDetails() else PepperDetails() }
        }

    @Test
    fun detailsDark() = capture("04_cover_colors_dark", dark = true) { Tab(TopLevel.Browse, ShowcaseData.lanterns) { LanternDetails() } }

    /** The controls hide by themselves after a moment, leaving the page. A tablet gets a spread. */
    @Test
    fun reader() = capture("05_reader", settle = 5_000) { Reader(startPage = if (device.wide) 1 else 0, fit = PageFit.Screen) }

    @Test
    fun readerControls() = capture("06_reader_controls", settle = 1_000) { Reader(startPage = 1, fit = PageFit.Screen) }

    @Test
    fun library() = capture("07_library") { Tab(TopLevel.Library) { Library() } }

    @Test
    fun updates() = capture("08_updates") { Tab(TopLevel.Updates) { Updates() } }

    @Test
    fun downloads() = capture("09_downloads") { Tab(TopLevel.Library) { Downloads() } }

    @Test
    fun search() = capture("10_search") { Tab(TopLevel.Browse) { Search("the") } }

    @Test
    fun filters() = capture("11_filters", open = SearchR.string.search_filters) { Tab(TopLevel.Browse) { Search("") } }

    @Test
    fun settings() = capture("12_settings") { Tab(TopLevel.Settings) { Settings() } }

    @Test
    fun login() = capture("13_login") { Tab(TopLevel.Library) { Login() } }

    /** [open] names a button that opens a window of its own (a sheet), captured on top of the screen. */
    private fun capture(
        name: String,
        dark: Boolean = false,
        settle: Long = 2_000,
        @StringRes open: Int? = null,
        content: @Composable () -> Unit,
    ) {
        val file = device.fileFor(name)
        assumeTrue("Not among the pictures for Google Play", file != null)
        RuntimeEnvironment.setQualifiers(device.qualifiers(dark))
        RuntimeEnvironment.setFontScale(device.fontScale)
        // Android does this itself; dates are written in the default locale.
        Locale.setDefault(
            RuntimeEnvironment
                .getApplication()
                .resources.configuration.locales[0]
        )
        compose.mainClock.autoAdvance = false
        compose.setContent { M3MangaDexTheme(dynamicColor = false) { Surface(content = content) } }
        compose.mainClock.advanceTimeBy(settle)
        if (open != null) {
            compose.mainClock.autoAdvance = true
            compose.onNodeWithContentDescription(RuntimeEnvironment.getApplication().getString(open)).performClick()
            compose.waitForIdle()
        }
        saveJpeg(checkNotNull(file)) { path, options ->
            if (open != null) captureScreenRoboImage(path, options) else compose.onRoot().captureRoboImage(path, options)
        }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Device.entries.map { arrayOf(it) }
    }
}

/** What is drawn, and where to. Google Play wants exactly 9:16 and 16:9. */
enum class Device(
    private val folder: String,
    private val qualifiers: String,
    val fontScale: Float = 1f,
    private val store: List<String>? = null,
) {
    Phone("screenshots/phone", "en-rUS-w432dp-h936dp-port-400dpi"),
    Tablet("screenshots/tablet", "en-rUS-w1280dp-h800dp-land-240dpi"),
    LargeText("screen-checks/large-text", "en-rUS-w432dp-h936dp-port-400dpi", fontScale = 2f),
    Portuguese("screen-checks/portuguese", "pt-rPT-w432dp-h936dp-port-400dpi"),
    StorePhone("store/en-US/images/phone", "en-rUS-w432dp-h768dp-port-400dpi", store = PHONE_PICTURES),
    StorePhonePt("store/pt-PT/images/phone", "pt-rPT-w432dp-h768dp-port-400dpi", store = PHONE_PICTURES),
    StoreTablet("store/en-US/images/tablet", "en-rUS-w1280dp-h720dp-land-240dpi", store = TABLET_PICTURES),
    StoreTabletPt("store/pt-PT/images/tablet", "pt-rPT-w1280dp-h720dp-land-240dpi", store = TABLET_PICTURES),
    ;

    val wide: Boolean get() = "-land-" in qualifiers

    /** Resource qualifiers have a fixed order, in which night comes just before the density. */
    fun qualifiers(dark: Boolean): String = qualifiers.replaceAfterLast('-', "") + (if (dark) "night-" else "notnight-") + qualifiers.substringAfterLast('-')

    /** Where the picture [name] goes; null when it isn't one of this listing's. */
    fun fileFor(name: String): String? {
        if (store == null) return "$folder/$name"
        val place = store.indexOf(name) + 1
        return if (place > 0) "$folder/$place${name.dropWhile { it != '_' }}" else null
    }
}

// In the order of the listing. None shows the content ratings.
private val PHONE_PICTURES =
    listOf("01_browse", "03_manga_details", "05_reader", "07_library", "04_cover_colors_dark", "08_updates", "09_downloads", "10_search")
private val TABLET_PICTURES =
    listOf("03_manga_details", "05_reader", "07_library", "08_updates", "09_downloads")
