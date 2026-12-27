<img src="docs/play-listing/graphics/feature-graphic.jpg" alt="M3MangaDex" width="100%">

# M3MangaDex

An unofficial Android app for [MangaDex](https://mangadex.org), built with Material 3 Expressive. It's a manga
reader for phones, tablets and foldables, and it takes its colours from the covers.

**[Website](https://ricardo-duarte-av.github.io/M3MangaDex/)** ·
**[Download](https://github.com/ricardo-duarte-av/M3MangaDex/releases/latest)** ·
[Privacy policy](https://ricardo-duarte-av.github.io/M3MangaDex/privacy/) ·
[Support](https://ricardo-duarte-av.github.io/M3MangaDex/support/)

## Features

- **Read** right to left, left to right, vertically or as a webtoon, remembered per manga, with zoom, page fit,
  trimmed scan borders and two-page spreads on wide screens
- **Browse and search** without an account, with filters for status, demographic, language and tags
- **Sync** your library, follows and read chapters with your own MangaDex
  [personal API client](https://api.mangadex.org/docs/02-authentication/personal-clients/), and get notified about
  new chapters
- **Download** chapters to read offline
- **Colours** from your wallpaper, and from each manga's cover
- **Adaptive** layout: a bottom bar on phones, a rail on larger screens, lists beside details on tablets
- In English and Portuguese, for Android 12 and later. No ads, no tracking

## Screenshots

Drawn by CI from the app's real screens. The comic in them is [Pepper&Carrot](https://www.peppercarrot.com) by
David Revoy, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), with covers cropped and pages
scaled. He isn't affiliated with this app. The other titles are made up, and their covers drawn in code.
[Full credits](app/src/test/resources/showcase/CREDITS.md)

<!-- screenshots:start -->
### Phone

<table>
<tr><td align="center"><img src="screenshots/phone/01_browse.jpg" width="200" alt="Browse"><br>Browse</td><td align="center"><img src="screenshots/phone/02_browse_dark.jpg" width="200" alt="Browse dark"><br>Browse dark</td><td align="center"><img src="screenshots/phone/03_manga_details.jpg" width="200" alt="Manga details"><br>Manga details</td><td align="center"><img src="screenshots/phone/04_cover_colors_dark.jpg" width="200" alt="Cover colors dark"><br>Cover colors dark</td></tr>
<tr><td align="center"><img src="screenshots/phone/05_reader.jpg" width="200" alt="Reader"><br>Reader</td><td align="center"><img src="screenshots/phone/06_reader_controls.jpg" width="200" alt="Reader controls"><br>Reader controls</td><td align="center"><img src="screenshots/phone/07_library.jpg" width="200" alt="Library"><br>Library</td><td align="center"><img src="screenshots/phone/08_updates.jpg" width="200" alt="Updates"><br>Updates</td></tr>
<tr><td align="center"><img src="screenshots/phone/09_downloads.jpg" width="200" alt="Downloads"><br>Downloads</td><td align="center"><img src="screenshots/phone/10_search.jpg" width="200" alt="Search"><br>Search</td><td align="center"><img src="screenshots/phone/11_filters.jpg" width="200" alt="Filters"><br>Filters</td><td align="center"><img src="screenshots/phone/12_settings.jpg" width="200" alt="Settings"><br>Settings</td></tr>
<tr><td align="center"><img src="screenshots/phone/13_login.jpg" width="200" alt="Login"><br>Login</td></tr>
</table>

<details>
<summary><b>Tablet</b></summary>

<table>
<tr><td align="center"><img src="screenshots/tablet/01_browse.jpg" width="400" alt="Browse"><br>Browse</td><td align="center"><img src="screenshots/tablet/02_browse_dark.jpg" width="400" alt="Browse dark"><br>Browse dark</td></tr>
<tr><td align="center"><img src="screenshots/tablet/03_manga_details.jpg" width="400" alt="Manga details"><br>Manga details</td><td align="center"><img src="screenshots/tablet/04_cover_colors_dark.jpg" width="400" alt="Cover colors dark"><br>Cover colors dark</td></tr>
<tr><td align="center"><img src="screenshots/tablet/05_reader.jpg" width="400" alt="Reader"><br>Reader</td><td align="center"><img src="screenshots/tablet/06_reader_controls.jpg" width="400" alt="Reader controls"><br>Reader controls</td></tr>
<tr><td align="center"><img src="screenshots/tablet/07_library.jpg" width="400" alt="Library"><br>Library</td><td align="center"><img src="screenshots/tablet/08_updates.jpg" width="400" alt="Updates"><br>Updates</td></tr>
<tr><td align="center"><img src="screenshots/tablet/09_downloads.jpg" width="400" alt="Downloads"><br>Downloads</td><td align="center"><img src="screenshots/tablet/10_search.jpg" width="400" alt="Search"><br>Search</td></tr>
<tr><td align="center"><img src="screenshots/tablet/11_filters.jpg" width="400" alt="Filters"><br>Filters</td><td align="center"><img src="screenshots/tablet/12_settings.jpg" width="400" alt="Settings"><br>Settings</td></tr>
<tr><td align="center"><img src="screenshots/tablet/13_login.jpg" width="400" alt="Login"><br>Login</td></tr>
</table>

</details>
<!-- screenshots:end -->

## Building

Requires JDK 21 and the Android SDK with `platforms;android-37.1` and `build-tools;37.0.0`.

```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest verifyRoborazziDebug -PwarningsAsErrors=true
```

To redraw the screenshots, the store pictures and the table above:

```bash
./gradlew :app:testPlayDebugUnitTest --rerun --tests '*.showcase.*' && scripts/place_pictures.sh
```

[RELEASE.md](RELEASE.md) covers releases, [docs/play-listing](docs/play-listing/README.md) the Google Play listing,
and [docs/MILESTONES.md](docs/MILESTONES.md) the roadmap.

Not affiliated with MangaDex. The manga is provided by MangaDex and its scanlation groups.
