# Google Play listing

What to enter in the Play Console, under Grow > Store presence > Main store listing. Everything comes in English
(`en-US/`) and Portuguese (`pt-PT/`). CI checks the lengths and counts (`scripts/check_listing.py`).

| Field | Take it from |
| --- | --- |
| App name | `<language>/title.txt` |
| Short description | `<language>/short_description.txt` |
| Full description | `<language>/full_description.txt`. Keep the artwork credit at its end: the licence requires it |
| App icon | `graphics/icon-512.png` |
| Feature graphic | `graphics/feature-graphic.jpg` (1024 × 500), the same for both languages |
| Phone screenshots | `<language>/images/phone/` (1080 × 1920), in the order of their numbers |
| 7-inch and 10-inch tablet screenshots | `<language>/images/tablet/` (1920 × 1080), the same for both |

| Elsewhere in the Console | Value |
| --- | --- |
| Website | <https://ricardo-duarte-av.github.io/M3MangaDex/> |
| Privacy policy | <https://ricardo-duarte-av.github.io/M3MangaDex/privacy/> |
| Support, and how to delete data | <https://ricardo-duarte-av.github.io/M3MangaDex/support/>, `#deleting-your-data` |

The website is built from `site/` and [`docs/privacy-policy.md`](../privacy-policy.md). **Renaming the repository
would break its addresses**, which Play and the app link to.

## Screenshots

The `Showcase` workflow draws them, and the feature graphic, from the app's real screens
(`app/src/test/.../showcase`), on every release tag or by hand: `gh workflow run showcase.yml`. Don't edit the files
here: the next run replaces them.

They never show manga from MangaDex: the artwork is the publishers' copyright, and listings that feature it are a
common reason for rejection. See [the credits](../../app/src/test/resources/showcase/CREDITS.md). They also leave out
the content ratings.

## Content rating questionnaire (IARC)

- Category: Reference, news or educational? No. It's a reader of user-chosen content:
  pick "All other app types".
- User-generated or shared content: the app shows third-party content (MangaDex) that the developer
  doesn't control. Answer *yes* to "shows content not created by the developer".
- Sexuality: the Play build is limited to Safe and Suggestive. Suggestive titles can contain
  sexual innuendo and partial nudity in artwork, so answer accordingly (expect a Teen / PEGI 12–16 rating).
- Violence: manga can contain cartoon and realistic violence. Answer yes to the depiction of violence.
- No in-app purchases, no gambling, no location sharing, no user-to-user communication.

## Data safety form (suggested answers; you are responsible for the final submission)

- **Does the app collect or share user data?** The app sends data only to MangaDex, which is required
  for its core function, and the developer receives nothing.
  - *Account info (username) and authentication (password, API client credentials):* sent to
    MangaDex when the user chooses to log in. Mark them **collected**, not shared, **not optional
    for login** (login itself is optional), and **encrypted in transit**. Purpose: *Account management*.
  - *App activity (pages read, library changes):* synced to the user's MangaDex account when logged
    in. Mark it **collected**, purpose *App functionality*.
  - *App activity (in-app search history):* what is searched for goes to MangaDex to get the results.
    Mark it **collected**, not shared, required, purpose *App functionality*.
  - No location, contacts, photos, messages, financial or health data. No analytics or advertising IDs.
- **Is all data encrypted in transit?** Yes (HTTPS only).
- **Can users request deletion?** Yes. The app's data is deleted by clearing it or uninstalling. Data in
  the MangaDex account is managed by MangaDex.
