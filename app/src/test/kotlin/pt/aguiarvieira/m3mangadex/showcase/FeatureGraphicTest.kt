package pt.aguiarvieira.m3mangadex.showcase

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import pt.aguiarvieira.m3mangadex.R
import pt.aguiarvieira.m3mangadex.core.designsystem.theme.M3MangaDexTheme

/**
 * Google Play's banner, 1024 x 500. Only the app's name, so that it suits every language, and only
 * drawn covers, since a banner has no room for a credit.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w1024dp-h500dp-land-mdpi")
class FeatureGraphicTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun featureGraphic() {
        compose.setContent { M3MangaDexTheme(darkTheme = false, dynamicColor = false) { Banner() } }
        saveJpeg("store/graphics/feature-graphic") { path, options -> compose.onRoot().captureRoboImage(path, options) }
    }
}

@Composable
private fun Banner() {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(colors.primaryContainer, colors.tertiaryContainer)))) {
        Row(
            Modifier.align(Alignment.CenterStart).padding(start = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(colors.primary), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_launcher_monochrome), null, Modifier.requiredSize(144.dp), tint = colors.onPrimary)
            }
            Text("M3MangaDex", color = colors.onPrimaryContainer, fontSize = 50.sp, fontWeight = FontWeight.Bold)
        }
        // The outer ones first, so that the middle one ends up in front.
        Cover(DrawnCover.CedarSong, x = 562, y = 134, tilt = -14f)
        Cover(DrawnCover.LastTrain, x = 782, y = 134, tilt = 14f)
        Cover(DrawnCover.TinPlanets, x = 612, y = 108, tilt = -7f)
        Cover(DrawnCover.MapMaker, x = 732, y = 108, tilt = 7f)
        Cover(DrawnCover.PaperLanterns, x = 672, y = 96, tilt = 0f)
    }
}

@Composable
private fun Cover(
    cover: DrawnCover,
    x: Int,
    y: Int,
    tilt: Float,
) {
    val shape = RoundedCornerShape(24.dp)
    Image(
        ShowcaseArt.forUrl("${cover.name}.jpg").asImageBitmap(),
        contentDescription = null,
        modifier =
            Modifier
                .offset(x.dp, y.dp)
                .size(200.dp, 300.dp)
                .rotate(tilt)
                .shadow(12.dp, shape)
                .clip(shape),
    )
}
