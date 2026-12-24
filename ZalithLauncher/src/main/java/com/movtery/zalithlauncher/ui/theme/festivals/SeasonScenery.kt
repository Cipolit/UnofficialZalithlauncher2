package com.movtery.zalithlauncher.ui.theme.festivals

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.utils.festival.Festival

/** Seasons that repaint the launcher background, highest priority first */
private val SCENES = listOf(Festival.CHRISTMAS, Festival.RAMADAN, Festival.WINTER, Festival.SUMMER)

/** Static, translucent scenery for the current season, drawn behind the launcher content */
@Composable
fun SeasonScenery(festivals: List<Festival>) {
    if (!LauncherSettings.launcherFestivalEffects.state) return
    val scene = SCENES.firstOrNull { it in festivals } ?: return

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            // the crescent is cut out with BlendMode.Clear, which needs its own layer
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        when (scene) {
            Festival.CHRISTMAS -> {
                sky(Color(0x55B3202A), Color(0x44146B3A))
                ground(Color(0x66FFFFFF))
                listOf(0.06f, 0.14f, 0.86f, 0.95f).forEach { tree(it * size.width, size.height * 0.92f) }
            }
            Festival.RAMADAN -> {
                crescent(Offset(size.width * 0.85f, size.height * 0.24f), size.minDimension * 0.09f)
                sky(Color(0x662A1B6B), Color(0x440B5D4B))
                listOf(0.08f to 0.20f, 0.2f to 0.12f, 0.68f to 0.16f).forEach { (x, length) ->
                    lantern(x * size.width, length * size.height)
                }
            }
            Festival.WINTER -> {
                sky(Color(0x665AA9E6), Color(0x22FFFFFF))
                ground(Color(0x88FFFFFF))
            }
            else -> {
                sky(Color(0x44FFB300), Color(0x33FF6F00))
                drawCircle(Color(0x99FFD54F), size.minDimension * 0.12f, Offset(size.width * 0.86f, size.height * 0.24f))
                ground(Color(0x660288D1))
            }
        }
    }
}

private fun DrawScope.sky(top: Color, bottom: Color) {
    drawRect(Brush.verticalGradient(listOf(top, bottom)))
}

/** Rolling band along the bottom edge: snow drifts or sea waves */
private fun DrawScope.ground(color: Color) {
    val (w, h) = size
    val path = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.9f)
        quadraticTo(w * 0.25f, h * 0.82f, w * 0.5f, h * 0.9f)
        quadraticTo(w * 0.75f, h * 0.98f, w, h * 0.87f)
        lineTo(w, h)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.tree(x: Float, baseY: Float) {
    val unit = size.minDimension * 0.05f
    repeat(3) { level ->
        val bottom = baseY - level * unit * 0.8f
        val half = unit * (1.2f - level * 0.3f)
        val path = Path().apply {
            moveTo(x - half, bottom)
            lineTo(x, bottom - unit * 1.4f)
            lineTo(x + half, bottom)
            close()
        }
        drawPath(path, Color(0x99146B3A))
    }
}

private fun DrawScope.crescent(center: Offset, radius: Float) {
    drawCircle(Color(0xCCFFE082), radius, center)
    drawCircle(Color.Black, radius * 0.85f, center + Offset(radius * 0.45f, -radius * 0.25f), blendMode = BlendMode.Clear)
}

private fun DrawScope.lantern(x: Float, length: Float) {
    val unit = size.minDimension * 0.03f
    drawLine(Color(0x99FFE082), Offset(x, 0f), Offset(x, length), strokeWidth = unit * 0.12f)
    drawCircle(Color(0x33FFC107), unit * 2.2f, Offset(x, length + unit))
    drawRect(Color(0xCCFFB300), Offset(x - unit * 0.7f, length), Size(unit * 1.4f, unit * 2f))
}
