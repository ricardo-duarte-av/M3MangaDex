package pt.aguiarvieira.m3mangadex.showcase

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.random.Random

/**
 * The pictures in the screenshots. MangaDex's covers belong to their publishers, so none appear: titles
 * are either episodes of Pepper&Carrot (CC BY 4.0, see resources/showcase/CREDITS.md) or made up, with
 * covers drawn here.
 */
internal object ShowcaseArt {
    private const val WIDTH = 640
    private const val HEIGHT = 960

    private val cache = mutableMapOf<String, Bitmap>()

    /** Finds the picture for an address the app asks for: a cover on MangaDex's server, or a page. */
    fun forUrl(url: String): Bitmap =
        cache.getOrPut(url.substringBefore(".jpg")) {
            val name = url.substringAfterLast('/').substringBefore(".jpg")
            when {
                "/pages/" in url -> resource("pages/$name.jpg")
                name.startsWith("pc-") -> resource("covers/$name.jpg")
                else -> drawn(DrawnCover.valueOf(name))
            }
        }

    private fun resource(path: String): Bitmap =
        checkNotNull(javaClass.getResourceAsStream("/showcase/$path")) { "No showcase picture $path" }
            .use(BitmapFactory::decodeStream)

    private fun drawn(cover: DrawnCover): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val random = Random(cover.name.hashCode())
        paint.shader =
            LinearGradient(0f, 0f, 0f, HEIGHT.toFloat(), cover.color(0f, 0.75f, 0.35f), cover.color(cover.warm, 0.5f, 0.98f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null
        when (cover.scene) {
            Scene.Ridges -> canvas.ridges(cover, paint, random)
            Scene.City -> canvas.city(cover, paint, random)
            Scene.Sea -> canvas.sea(cover, paint, random)
            Scene.Orbit -> canvas.orbit(cover, paint, random)
            Scene.Forest -> canvas.forest(cover, paint, random)
            Scene.Lanterns -> canvas.lanterns(cover, paint, random)
        }
        canvas.title(cover)
        return bitmap
    }

    private fun Canvas.stars(
        paint: Paint,
        random: Random,
    ) {
        paint.color = Color.WHITE
        repeat(70) {
            paint.alpha = random.nextInt(60, 220)
            drawCircle(random.nextFloat() * WIDTH, random.nextFloat() * HEIGHT * 0.6f, 1f + random.nextFloat() * 3, paint)
        }
        paint.alpha = 255
    }

    private fun Canvas.sun(
        cover: DrawnCover,
        paint: Paint,
        x: Float,
        y: Float,
        radius: Float,
    ) {
        paint.color = cover.color(cover.warm, 0.18f, 1f)
        paint.alpha = 60
        drawCircle(x, y, radius * 1.35f, paint)
        paint.alpha = 255
        drawCircle(x, y, radius, paint)
    }

    private fun Canvas.ridges(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        sun(cover, paint, 200f + random.nextFloat() * 240, 470f, 110f)
        repeat(4) { ridge ->
            paint.color = cover.color(12f * ridge, 0.6f, 0.62f - 0.14f * ridge)
            val base = 560f + ridge * 95
            val path = Path().apply { moveTo(0f, HEIGHT.toFloat()) }
            for (x in 0..WIDTH step 80) path.lineTo(x.toFloat(), base + random.nextFloat() * 130 - 65)
            path.lineTo(WIDTH.toFloat(), HEIGHT.toFloat())
            path.close()
            drawPath(path, paint)
        }
    }

    private fun Canvas.city(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        stars(paint, random)
        sun(cover, paint, 450f, 400f, 90f)
        repeat(3) { row ->
            var x = -20f
            while (x < WIDTH) {
                val width = 60f + random.nextFloat() * 70
                val top = 470f + row * 110 + random.nextFloat() * 170
                paint.color = cover.color(10f * row, 0.6f, 0.42f - 0.12f * row)
                drawRect(x, top, x + width, HEIGHT.toFloat(), paint)
                paint.color = cover.color(cover.warm, 0.45f, 1f)
                var y = top + 18
                while (y < HEIGHT) {
                    var windowX = x + 12
                    while (windowX < x + width - 18) {
                        if (random.nextFloat() < 0.4f) drawRect(windowX, y, windowX + 9, y + 14, paint)
                        windowX += 20
                    }
                    y += 30
                }
                x += width + 4
            }
        }
    }

    private fun Canvas.sea(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        sun(cover, paint, 320f, 520f, 150f)
        repeat(6) { wave ->
            paint.color = cover.color(-6f * wave, 0.55f + 0.05f * wave, 0.8f - 0.1f * wave)
            val base = 560f + wave * 68
            val shift = random.nextFloat() * 160
            val path = Path().apply { moveTo(-200f + shift, HEIGHT.toFloat()) }
            path.lineTo(-200f + shift, base)
            repeat(6) { path.rQuadTo(80f, -70f, 160f, 0f) }
            path.lineTo(WIDTH + 200f, HEIGHT.toFloat())
            path.close()
            drawPath(path, paint)
        }
    }

    private fun Canvas.orbit(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        stars(paint, random)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = cover.color(cover.warm, 0.2f, 1f)
        listOf(210f, 290f, 380f).forEach { drawOval(320f - it, 620f - it * 0.45f, 320f + it, 620f + it * 0.45f, paint) }
        paint.style = Paint.Style.FILL
        sun(cover, paint, 320f, 620f, 120f)
        paint.color = cover.color(180f, 0.5f, 0.95f)
        drawCircle(560f, 545f, 38f, paint)
        paint.color = cover.color(120f, 0.5f, 0.9f)
        drawCircle(120f, 690f, 26f, paint)
    }

    private fun Canvas.forest(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        sun(cover, paint, 330f, 430f, 95f)
        repeat(4) { row ->
            paint.color = cover.color(8f * row, 0.6f, 0.6f - 0.14f * row)
            var x = -40f + random.nextFloat() * 40
            while (x < WIDTH + 40) {
                val height = 220f + random.nextFloat() * 160
                val base = 780f + row * 70
                repeat(3) { tier ->
                    val top = base - height + tier * height * 0.22f
                    val half = 34f + tier * 18
                    val path = Path().apply { moveTo(x, top) }
                    path.lineTo(x + half, top + height * 0.4f)
                    path.lineTo(x - half, top + height * 0.4f)
                    path.close()
                    drawPath(path, paint)
                }
                drawRect(x - 6, base - height * 0.2f, x + 6, HEIGHT.toFloat(), paint)
                x += 80 + random.nextFloat() * 40
            }
            // The ground, from where this row's lowest branches end.
            drawRect(0f, 700f + row * 70, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        }
    }

    private fun Canvas.lanterns(
        cover: DrawnCover,
        paint: Paint,
        random: Random,
    ) {
        stars(paint, random)
        repeat(11) {
            val x = 50f + random.nextFloat() * 540
            val y = 340f + random.nextFloat() * 520
            val size = 26f + random.nextFloat() * 36
            paint.color = cover.color(cover.warm, 0.35f, 1f)
            paint.alpha = 50
            drawCircle(x, y, size * 1.9f, paint)
            paint.alpha = 255
            drawRoundRect(x - size * 0.75f, y - size, x + size * 0.75f, y + size, size * 0.45f, size * 0.45f, paint)
            paint.color = cover.color(cover.warm - 25, 0.75f, 0.8f)
            drawRect(x - size * 0.45f, y - size - 5, x + size * 0.45f, y - size + 4, paint)
            drawRect(x - size * 0.45f, y + size - 4, x + size * 0.45f, y + size + 5, paint)
        }
    }

    private fun Canvas.title(cover: DrawnCover) {
        val paint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 76f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                setShadowLayer(10f, 0f, 4f, 0x99000000.toInt())
            }
        val layout =
            StaticLayout.Builder
                .obtain(cover.title, 0, cover.title.length, paint, WIDTH - 150)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 0.95f)
                .build()
        save()
        translate(84f, 64f)
        layout.draw(this)
        restore()
    }
}

internal enum class Scene { Ridges, City, Sea, Orbit, Forest, Lanterns }

/** A made-up title. [hue] is its cover's main colour and [warm] how far the sky's lower half turns from it. */
internal enum class DrawnCover(
    val title: String,
    val scene: Scene,
    val hue: Float,
    val warm: Float,
) {
    PaperLanterns("Paper Lanterns", Scene.Lanterns, 262f, 130f),
    LastTrain("Last Train to the Coast", Scene.Sea, 200f, 190f),
    TinPlanets("Tin Planets", Scene.Orbit, 236f, 160f),
    SnowLine("North of the Snow Line", Scene.Ridges, 205f, 25f),
    NightShift("Night Shift Bakery", Scene.City, 285f, 110f),
    CedarSong("Cedar Song", Scene.Forest, 150f, -90f),
    TideLetters("Letters at Low Tide", Scene.Sea, 330f, 60f),
    MapMaker("The Map Maker's Niece", Scene.Ridges, 18f, 28f),
    RooftopRadio("Rooftop Radio", Scene.City, 218f, 170f),
    MothSeason("Moth Season", Scene.Forest, 268f, 70f),
    ;

    fun color(
        shift: Float,
        saturation: Float,
        value: Float,
    ): Int = Color.HSVToColor(floatArrayOf((hue + shift + 720) % 360, saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f)))
}
