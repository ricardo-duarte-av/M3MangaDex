package pt.aguiarvieira.m3mangadex.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pt.aguiarvieira.m3mangadex.core.auth.Session
import pt.aguiarvieira.m3mangadex.core.designsystem.component.Loading
import pt.aguiarvieira.m3mangadex.core.model.ContentRating
import pt.aguiarvieira.m3mangadex.core.model.Languages
import pt.aguiarvieira.m3mangadex.core.model.UserPreferences
import pt.aguiarvieira.m3mangadex.core.designsystem.R as DsR

@Composable
fun SettingsRoute(
    versionName: String,
    onLogin: () -> Unit,
    onOpenDownloads: () -> Unit,
    debugTools: Boolean,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    SettingsScreen(
        preferences = state,
        selectableRatings = viewModel.selectableRatings,
        session = session,
        onLogin = onLogin,
        onLogout = viewModel::logout,
        onOpenDownloads = onOpenDownloads,
        onNotificationsChange = viewModel::setNewChapterNotifications,
        onCheckNow = viewModel::checkNewChaptersNow.takeIf { debugTools },
        versionName = versionName,
        onToggleLanguage = viewModel::toggleLanguage,
        onToggleRating = viewModel::toggleRating,
        onDataSaverChange = viewModel::setDataSaver,
        onSpreadsChange = viewModel::setDoublePageSpreads,
        onVolumeKeysChange = viewModel::setVolumeKeyPaging,
        onCoverThemingChange = viewModel::setCoverTheming,
        onCropBordersChange = viewModel::setCropBorders,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences?,
    selectableRatings: List<ContentRating>,
    session: Session,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onOpenDownloads: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onCheckNow: (() -> Unit)?,
    versionName: String,
    onToggleLanguage: (String) -> Unit,
    onToggleRating: (ContentRating) -> Unit,
    onDataSaverChange: (Boolean) -> Unit,
    onSpreadsChange: (Boolean) -> Unit,
    onVolumeKeysChange: (Boolean) -> Unit,
    onCoverThemingChange: (Boolean) -> Unit,
    onCropBordersChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                scrollBehavior = scrollBehavior
            )
        },
    ) { padding ->
        if (preferences == null) {
            Loading(Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = 24.dp)
        ) {
            item { Heading(R.string.settings_account) }
            item { AccountItem(session, onLogin, onLogout) }
            item { Heading(R.string.settings_notifications) }
            item {
                NotificationsItem(
                    preferences.newChapterNotifications,
                    session is Session.LoggedIn,
                    onNotificationsChange
                )
            }
            onCheckNow?.let { check ->
                item { ListItem(onClick = check) { Text(stringResource(R.string.settings_check_now)) } }
            }
            item { Heading(R.string.settings_storage) }
            item {
                ListItem(
                    onClick = onOpenDownloads,
                    supportingContent = { Text(stringResource(R.string.settings_downloads_hint)) },
                ) { Text(stringResource(R.string.settings_downloads)) }
            }
            item { Heading(R.string.settings_languages) }
            item { Hint(R.string.settings_languages_hint) }
            item {
                val locale = LocalConfiguration.current.locales[0]
                // Selected first (in priority order), then the common ones not chosen yet.
                val options = preferences.chapterLanguages + (Languages.common - preferences.chapterLanguages.toSet())
                Chips {
                    options.forEach { code ->
                        FilterChip(
                            selected = code in preferences.chapterLanguages,
                            onClick = { onToggleLanguage(code) },
                            label = { Text(Languages.displayName(code, locale)) },
                        )
                    }
                }
            }
            item { Heading(R.string.settings_content) }
            item { Hint(R.string.settings_content_hint) }
            item {
                Chips {
                    selectableRatings.forEach { rating ->
                        FilterChip(
                            selected = rating in preferences.contentRatings,
                            onClick = { onToggleRating(rating) },
                            label = { Text(stringResource(rating.label)) },
                        )
                    }
                }
            }
            item { Heading(R.string.settings_appearance) }
            item {
                ListItem(
                    onClick = { onCoverThemingChange(!preferences.coverTheming) },
                    supportingContent = { Text(stringResource(R.string.settings_cover_theming_hint)) },
                    trailingContent = { Switch(checked = preferences.coverTheming, onCheckedChange = null) },
                ) { Text(stringResource(R.string.settings_cover_theming)) }
            }
            item { Heading(R.string.settings_reading) }
            item {
                ListItem(
                    onClick = { onCropBordersChange(!preferences.cropBorders) },
                    supportingContent = { Text(stringResource(R.string.settings_crop_borders_hint)) },
                    trailingContent = { Switch(checked = preferences.cropBorders, onCheckedChange = null) },
                ) { Text(stringResource(R.string.settings_crop_borders)) }
            }
            item {
                ListItem(
                    onClick = { onDataSaverChange(!preferences.dataSaver) },
                    supportingContent = { Text(stringResource(R.string.settings_data_saver_hint)) },
                    trailingContent = { Switch(checked = preferences.dataSaver, onCheckedChange = null) },
                ) { Text(stringResource(R.string.settings_data_saver)) }
            }
            item {
                ListItem(
                    onClick = { onSpreadsChange(!preferences.doublePageSpreads) },
                    supportingContent = { Text(stringResource(R.string.settings_spreads_hint)) },
                    trailingContent = { Switch(checked = preferences.doublePageSpreads, onCheckedChange = null) },
                ) { Text(stringResource(R.string.settings_spreads)) }
            }
            item {
                ListItem(
                    onClick = { onVolumeKeysChange(!preferences.volumeKeyPaging) },
                    trailingContent = { Switch(checked = preferences.volumeKeyPaging, onCheckedChange = null) },
                ) { Text(stringResource(R.string.settings_volume_keys)) }
            }
            item { Heading(R.string.settings_about) }
            item {
                ListItem(supportingContent = { Text(stringResource(R.string.settings_credit)) }) {
                    Text(stringResource(R.string.settings_version, versionName))
                }
            }
            items(LINKS) { (label, url) ->
                ListItem(
                    onClick = { uriHandler.openUri(url) },
                    trailingContent = { Icon(painterResource(DsR.drawable.ic_open_in_new), contentDescription = null) },
                ) { Text(stringResource(label)) }
            }
        }
    }
}

/** The new-chapters switch; turning it on asks for the notification permission first (Android 13+). */
@Composable
private fun NotificationsItem(
    enabled: Boolean,
    loggedIn: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val permission =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted -> if (granted) onChange(true) }
    val turnOn = {
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) onChange(true) else permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    ListItem(
        onClick = {
            when {
                !loggedIn -> {}

                enabled -> {
                    onChange(false)
                }

                else -> {
                    turnOn()
                }
            }
        },
        enabled = loggedIn,
        supportingContent = {
            Text(
                stringResource(
                    if (loggedIn) R.string.settings_new_chapters_hint else R.string.settings_new_chapters_login
                )
            )
        },
        trailingContent = { Switch(checked = enabled && loggedIn, onCheckedChange = null, enabled = loggedIn) },
    ) { Text(stringResource(R.string.settings_new_chapters)) }
}

@Composable
private fun AccountItem(
    session: Session,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
) {
    when (session) {
        Session.LoggedOut -> {
            ListItem(
                onClick = onLogin,
                supportingContent = { Text(stringResource(R.string.settings_login_hint)) },
            ) { Text(stringResource(R.string.settings_login)) }
        }

        is Session.Expired -> {
            ListItem(
                onClick = onLogin,
                supportingContent = { Text(stringResource(R.string.settings_session_expired)) },
            ) { Text(stringResource(R.string.settings_logged_in_as, session.username)) }
        }

        is Session.LoggedIn -> {
            ListItem(
                trailingContent = { TextButton(onClick = onLogout) { Text(stringResource(R.string.settings_logout)) } },
                supportingContent = { Text(stringResource(R.string.settings_sync_hint)) },
            ) { Text(stringResource(R.string.settings_logged_in_as, session.username)) }
        }
    }
}

@Composable
private fun Heading(
    @StringRes text: Int,
) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 4.dp),
    )
}

@Composable
private fun Hint(
    @StringRes text: Int,
) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
private fun Chips(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

private val ContentRating.label: Int
    get() =
        when (this) {
            ContentRating.Safe -> R.string.settings_rating_safe
            ContentRating.Suggestive -> R.string.settings_rating_suggestive
            ContentRating.Erotica, ContentRating.Pornographic -> R.string.settings_rating_erotica
        }

private const val WEBSITE_URL = "https://ricardo-duarte-av.github.io/M3MangaDex/"

/** The links under About. Google Play wants the privacy policy reachable from inside the app. */
private val LINKS =
    listOf(
        R.string.settings_mangadex to "https://mangadex.org",
        R.string.settings_website to WEBSITE_URL,
        R.string.settings_privacy to "${WEBSITE_URL}privacy/",
        R.string.settings_source to "https://github.com/ricardo-duarte-av/M3MangaDex",
    )
