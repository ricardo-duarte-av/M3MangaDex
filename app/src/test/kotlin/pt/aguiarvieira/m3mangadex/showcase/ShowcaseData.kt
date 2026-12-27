package pt.aguiarvieira.m3mangadex.showcase

import pt.aguiarvieira.m3mangadex.core.data.LibraryEntry
import pt.aguiarvieira.m3mangadex.core.model.Chapter
import pt.aguiarvieira.m3mangadex.core.model.ChapterProgress
import pt.aguiarvieira.m3mangadex.core.model.ContentRating
import pt.aguiarvieira.m3mangadex.core.model.Download
import pt.aguiarvieira.m3mangadex.core.model.DownloadState
import pt.aguiarvieira.m3mangadex.core.model.FeedEntry
import pt.aguiarvieira.m3mangadex.core.model.Manga
import pt.aguiarvieira.m3mangadex.core.model.PublicationStatus
import pt.aguiarvieira.m3mangadex.core.model.ReadingStatus
import pt.aguiarvieira.m3mangadex.core.model.ScanlationGroup
import pt.aguiarvieira.m3mangadex.core.model.Tag
import pt.aguiarvieira.m3mangadex.core.model.TagGroup
import pt.aguiarvieira.m3mangadex.core.model.coverUrl
import pt.aguiarvieira.m3mangadex.feature.downloads.DownloadGroup
import java.time.Instant
import java.time.temporal.ChronoUnit

/** What the screenshots show. Everything is rated Safe, and nobody's account or library. */
internal object ShowcaseData {
    val languages = listOf("en")

    /**
     * David Revoy's comic, described in the words of its own website (peppercarrot.com, English and
     * Brazilian Portuguese). He asks that no text about it be AI-generated, so don't add any.
     */
    val pepper =
        manga(
            id = "pepper",
            title = "Pepper&Carrot",
            cover = "pc-11",
            description =
                mapOf(
                    "en" to
                        "A free(libre) and open-source webcomic about Pepper, a young witch and her cat, Carrot. " +
                        "They live in a fantasy universe of potions, magic, and creatures.",
                    "pt" to
                        "Um HQ grátis/livre e open-source sobre Pepper, uma jovem bruxa e seu gato, Carrot. " +
                        "Eles vivem em um universo fantástico com poções, magia e criaturas mágicas.",
                ),
            author = REVOY,
            year = 2014,
            tags = listOf("Fantasy", "Comedy", "Magic"),
        )

    /** Single episodes under their own names, for more real covers in the lists. */
    private val episodes =
        listOf(
            "pc-32" to "The Battlefield",
            "pc-37" to "The Tears of the Phoenix",
            "pc-07" to "The Wish",
            "pc-03" to "The Secret Ingredients",
            "pc-16" to "The Sage of the Mountain",
            "pc-26" to "Books Are Great",
            "pc-14" to "The Dragon's Tooth",
            "pc-29" to "Destroyer of Worlds",
        ).map { (cover, title) -> manga(cover, title, cover, author = REVOY, year = null) }

    private val drawn =
        DrawnCover.entries.associateWith {
            manga(it.name, it.title, it.name, author = "Studio Paper Boat", year = 2024)
        }

    val lanterns =
        drawn.getValue(DrawnCover.PaperLanterns).copy(
            description =
                mapOf(
                    "en" to
                        "Every summer the river town lights a thousand lanterns, one for each wish. " +
                        "This year Aya, who repairs them, finds one that is already lit.",
                    "pt" to
                        "Todos os verões, a vila do rio acende mil lanternas, uma por cada desejo. " +
                        "Este ano a Aya, que as conserta, encontra uma que já está acesa.",
                ),
            tags = listOf("Slice of Life", "Mystery", "Supernatural").map(::tag),
        )

    /** Alternates real and drawn covers, so any stretch of it looks varied. */
    val all: List<Manga> =
        buildList {
            val made = listOf(lanterns) + drawn.values.drop(1)
            add(pepper)
            made.forEachIndexed { index, manga ->
                add(manga)
                episodes.getOrNull(index)?.let(::add)
            }
        }

    /** [all] starting somewhere else, for lists that shouldn't look the same. */
    fun from(start: Int): List<Manga> = all.drop(start) + all.take(start)

    /** Pepper&Carrot's latest episodes: number, name, date and pages as published. */
    val chapters: List<Chapter> =
        listOf(
            Episode(39, "The Tavern", "2025-11-12", 12),
            Episode(38, "The Healer", "2023-04-26", 9),
            Episode(37, "The Tears of the Phoenix", "2022-08-03", 9),
            Episode(36, "The Surprise Attack", "2021-12-15", 16),
            Episode(35, "The Reflection", "2021-06-18", 13),
            Episode(34, "The Knighting of Shichimi", "2021-03-31", 11),
            Episode(33, "Spell of War", "2020-06-29", 9),
            Episode(32, "The Battlefield", "2020-03-31", 8),
        ).map { chapter("pepper", it.number, it.title, REVOY, it.pages, Instant.parse("${it.date}T12:00:00Z")) }

    val lanternChapters: List<Chapter> =
        listOf("The First Wish", "Borrowed Matches", "A Light Upstream", "What the River Keeps", "Paper and Glue", "The Unlit Row")
            .mapIndexed { index, title -> chapter(lanterns.id, index + 1, title, "Quiet Page Group", 24, null, "${index / 3 + 1}") }
            .reversed()

    /** Episode 37's first pages; the reader never gets to the repeats after them. */
    fun pages(textFree: Boolean): List<String> {
        val language = if (textFree) "gfx" else "en"
        return List(9) { "https://uploads.mangadex.org/pages/$language-${it % 4 + 1}.jpg" }
    }

    fun progress(
        chapter: Chapter,
        page: Int,
    ) = ChapterProgress(chapter.id, checkNotNull(chapter.mangaId), chapter.number, page, chapter.pages, Instant.EPOCH)

    val library: List<LibraryEntry> =
        all.mapIndexed { index, manga ->
            val status =
                when (index % 7) {
                    0, 1, 2, 3 -> ReadingStatus.Reading
                    4, 5 -> ReadingStatus.PlanToRead
                    else -> ReadingStatus.Completed
                }
            LibraryEntry(manga, status)
        }

    fun updates(now: Instant): List<FeedEntry> {
        val names = listOf("A Light Upstream", "Salt and Signal", "First Snow", "The Long Way Home", "Static", "Open Late", "Low Orbit", "Kindling", "Postmarks")
        return drawn.values.take(names.size).mapIndexed { index, manga ->
            val published = now.minus(2L + index * index * 3L, ChronoUnit.HOURS)
            FeedEntry(chapter(manga.id, 41 - index * 4, names[index], "Quiet Page Group", 24, published), manga)
        }
    }

    val downloads: List<DownloadGroup> =
        listOf(
            group(pepper, chapters.take(4).reversed(), done = 4),
            group(lanterns, lanternChapters.reversed(), done = 3),
        )

    /** The first [done] chapters are saved, the next one is on its way and the rest wait. */
    private fun group(
        manga: Manga,
        chapters: List<Chapter>,
        done: Int,
    ) = DownloadGroup(
        manga.id,
        manga.title.getValue("en"),
        manga.coverUrl(),
        chapters.mapIndexed { index, chapter ->
            val state =
                when {
                    index < done -> DownloadState.Done
                    index == done -> DownloadState.Downloading
                    else -> DownloadState.Queued
                }
            val pages =
                when (state) {
                    DownloadState.Done -> chapter.pages
                    DownloadState.Downloading -> chapter.pages * 2 / 3
                    else -> 0
                }
            Download(
                chapterId = chapter.id,
                mangaId = manga.id,
                mangaTitle = manga.title.getValue("en"),
                coverUrl = manga.coverUrl(),
                chapterNumber = chapter.number,
                chapterTitle = chapter.title,
                language = "en",
                state = state,
                pagesDone = pages,
                pageCount = chapter.pages,
                sizeBytes = pages * 870_000L,
                createdAt = Instant.EPOCH,
            )
        },
    )

    private class Episode(
        val number: Int,
        val title: String,
        val date: String,
        val pages: Int,
    )

    private fun chapter(
        mangaId: String,
        number: Int,
        title: String,
        group: String,
        pages: Int,
        published: Instant?,
        volume: String? = null,
    ) = Chapter("$mangaId-$number", mangaId, volume, "$number", title, "en", pages, null, published, listOf(ScanlationGroup(group, group, false)))

    private fun tag(name: String) = Tag(name, name, TagGroup.Genre)

    private fun manga(
        id: String,
        title: String,
        cover: String,
        author: String,
        year: Int?,
        description: Map<String, String> = emptyMap(),
        tags: List<String> = emptyList(),
    ) = Manga(
        id = id,
        title = mapOf("en" to title),
        altTitles = emptyList(),
        description = description,
        originalLanguage = "en",
        status = PublicationStatus.Ongoing,
        demographic = null,
        contentRating = ContentRating.Safe,
        year = year,
        tags = tags.map(::tag),
        authors = listOf(author),
        artists = listOf(author),
        coverFileName = "$cover.jpg",
        availableLanguages = languages,
        lastVolume = null,
        lastChapter = null,
        updatedAt = null,
    )

    private const val REVOY = "David Revoy"
}
