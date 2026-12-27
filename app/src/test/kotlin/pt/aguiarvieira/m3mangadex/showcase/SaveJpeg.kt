package pt.aguiarvieira.m3mangadex.showcase

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import java.io.File

/**
 * Writes what [capture] draws to `app/build/<file>.jpg`. Roborazzi's PNGs have an alpha channel, which
 * Google Play refuses, and are several times larger with artwork in them.
 */
@OptIn(ExperimentalRoborazziApi::class)
internal fun saveJpeg(
    file: String,
    capture: (path: String, options: RoborazziOptions) -> Unit,
) {
    val png = File("build/$file.png")
    capture(png.path, RoborazziOptions(taskType = RoborazziTaskType.Record))
    val bitmap = checkNotNull(BitmapFactory.decodeFile(png.path)) { "Nothing was drawn to $png" }
    File("build/$file.jpg").outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    png.delete()
}
