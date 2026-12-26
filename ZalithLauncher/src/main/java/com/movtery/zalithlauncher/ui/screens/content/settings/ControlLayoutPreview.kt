/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.movtery.layer_controller.data.ButtonPosition
import com.movtery.layer_controller.data.ButtonSize
import com.movtery.layer_controller.data.VisibilityType
import com.movtery.layer_controller.layout.RendererStyleBox
import com.movtery.layer_controller.observable.DefaultObservableButtonStyle
import com.movtery.layer_controller.observable.ObservableButtonStyle
import com.movtery.layer_controller.observable.ObservableControlLayout
import com.movtery.zalithlauncher.setting.enums.isLauncherInDarkTheme
import kotlin.math.roundToInt

private class PreviewWidget(
    val position: ButtonPosition,
    val content: @Composable () -> Unit
)

/** The in-game view of a layout, drawn at screen size and scaled down to fit */
@Composable
fun ControlLayoutPreview(
    modifier: Modifier = Modifier,
    layout: ObservableControlLayout
) {
    val window = LocalWindowInfo.current.containerSize
    val screenWidth = maxOf(window.width, window.height).coerceAtLeast(1)
    val screenHeight = minOf(window.width, window.height).coerceAtLeast(1)
    val density = LocalDensity.current
    val locale = LocalConfiguration.current.locales[0]
    val isDark = isLauncherInDarkTheme()

    val widgets = remember(layout, screenWidth, screenHeight, locale, isDark, density) {
        val data = layout.pack()
        val styles = data.styles.associate { it.uuid to ObservableButtonStyle(it) }

        fun sizeModifier(size: ButtonSize): Modifier = with(density) {
            fun reference(reference: ButtonSize.Reference) =
                if (reference == ButtonSize.Reference.ScreenWidth) screenWidth else screenHeight
            when (size.type) {
                ButtonSize.Type.Dp -> Modifier.size(size.widthDp.dp, size.heightDp.dp)
                ButtonSize.Type.Percentage -> Modifier.size(
                    (reference(size.widthReference) * size.widthPercentage / 10000f).toDp(),
                    (reference(size.heightReference) * size.heightPercentage / 10000f).toDp()
                )
                ButtonSize.Type.WrapContent -> Modifier
            }
        }

        fun button(position: ButtonPosition, size: ButtonSize, styleId: String?, text: String) =
            PreviewWidget(position) {
                RendererStyleBox(
                    modifier = sizeModifier(size),
                    style = styles[styleId] ?: DefaultObservableButtonStyle,
                    text = text,
                    isDark = isDark,
                    isPressed = false
                )
            }

        //hidden layers (drawers) and menu only controls are not on screen while playing
        data.layers.filter { !it.hide && it.visibilityType != VisibilityType.IN_MENU }.flatMap { layer ->
            layer.normalButtons.filter { it.visibilityType != VisibilityType.IN_MENU }.map {
                button(it.position, it.buttonSize, it.buttonStyle, it.text.translate(locale))
            } + layer.textBoxes.filter { it.visibilityType != VisibilityType.IN_MENU }.map {
                button(it.position, it.buttonSize, it.buttonStyle, it.text.translate(locale))
            } + layer.joystickButtons.filter { it.visibilityType != VisibilityType.IN_MENU }.map {
                PreviewWidget(it.position) {
                    Box(
                        modifier = sizeModifier(it.toButtonSize())
                            .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(32.dp).background(Color.White.copy(alpha = 0.6f), CircleShape))
                    }
                }
            }
        }
    }

    var width by remember { mutableFloatStateOf(0f) }
    Box(
        modifier = modifier
            .aspectRatio(screenWidth / screenHeight.toFloat())
            .clip(MaterialTheme.shapes.large)
            //a game-like backdrop, the buttons are translucent white on dark
            .background(Color(0xFF3A4652))
            .onSizeChanged { width = it.width.toFloat() }
    ) {
        Layout(
            modifier = Modifier
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .requiredSize(with(density) { screenWidth.toDp() }, with(density) { screenHeight.toDp() })
                .graphicsLayer {
                    val scale = width / screenWidth
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                },
            content = { widgets.forEach { it.content() } }
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(Constraints()) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { index, placeable ->
                    val position = widgets[index].position
                    placeable.place(
                        x = ((constraints.maxWidth - placeable.width) * position.xPercentage()).roundToInt(),
                        y = ((constraints.maxHeight - placeable.height) * position.yPercentage()).roundToInt()
                    )
                }
            }
        }
    }
}
