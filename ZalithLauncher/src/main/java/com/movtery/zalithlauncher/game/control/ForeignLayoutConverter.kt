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

package com.movtery.zalithlauncher.game.control

import androidx.compose.ui.graphics.Color
import com.movtery.inputmap.keycodes.ControlEventKeycode
import com.movtery.layer_controller.data.ButtonPosition
import com.movtery.layer_controller.data.ButtonShape
import com.movtery.layer_controller.data.ButtonSize
import com.movtery.layer_controller.data.ButtonStyle
import com.movtery.layer_controller.data.JoystickData
import com.movtery.layer_controller.data.NormalData
import com.movtery.layer_controller.data.TextAlignment
import com.movtery.layer_controller.data.VisibilityType
import com.movtery.layer_controller.data.lang.TranslatableString
import com.movtery.layer_controller.event.ClickEvent
import com.movtery.layer_controller.layout.ControlLayer
import com.movtery.layer_controller.layout.ControlLayout
import com.movtery.layer_controller.layout.EmptyControlLayout
import com.movtery.zalithlauncher.ui.control.event.LAUNCHER_EVENT_SCROLL_DOWN
import com.movtery.zalithlauncher.ui.control.event.LAUNCHER_EVENT_SCROLL_UP
import com.movtery.zalithlauncher.ui.control.event.LAUNCHER_EVENT_SWITCH_IME
import com.movtery.zalithlauncher.ui.control.event.LAUNCHER_EVENT_SWITCH_MENU
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import java.util.UUID
import kotlin.math.min
import kotlin.math.roundToInt

/** Screen the imported layout is placed on, in landscape pixels */
data class ImportScreen(val width: Float, val height: Float, val density: Float)

/**
 * Converts control layouts of Pojav based launchers (Pojav, Zalith Launcher 1, MojoLauncher, Amethyst)
 * and DroidBridge into a [ControlLayout].
 * @return null when [jsonString] is not one of those formats
 */
fun convertForeignLayout(jsonString: String, screen: ImportScreen): ControlLayout? {
    val root = runCatching { Json.parseToJsonElement(jsonString) }.getOrNull() as? JsonObject ?: return null
    if ("editorVersion" in root) return null
    return when {
        "mControlDataList" in root -> LayoutBuilder(screen).pojav(root)
        root.str("format") == "JavaLauncherTouchControls" -> LayoutBuilder(screen).droidBridge(root)
        else -> null
    }
}

//special key codes shared by every Pojav based launcher
private const val KEYBOARD = -1
private const val TOGGLE_CONTROLS = -2
private const val MOUSE_LEFT = -3
private const val MOUSE_RIGHT = -4
private const val MOUSE_MIDDLE = -6
private const val SCROLL_UP = -7
private const val SCROLL_DOWN = -8
private const val MENU = -9
private const val KEYBOARD_PAN = -10

private fun JsonObject.prim(key: String) = this[key] as? JsonPrimitive
private fun JsonObject.str(key: String) = prim(key)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
private fun JsonObject.num(key: String) = prim(key)?.floatOrNull?.takeIf { it.isFinite() }
private fun JsonObject.int(key: String) = prim(key)?.intOrNull ?: num(key)?.toInt()
private fun JsonObject.bool(key: String) = prim(key)?.booleanOrNull
private fun JsonObject.obj(key: String) = this[key] as? JsonObject
private fun JsonObject.objects(key: String) = (this[key] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()
private fun JsonObject.ints(key: String) = (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.intOrNull }.orEmpty()

private fun newId() = UUID.randomUUID().toString().replace("-", "").take(18)

private class Rect(val x: Float, val y: Float, val width: Float, val height: Float)

private class LayoutBuilder(private val screen: ImportScreen) {
    private val mainId = newId()
    private val mainButtons = mutableListOf<NormalData>()
    private val joysticks = mutableListOf<JoystickData>()
    /** Buttons that must survive "hide all controls" */
    private val alwaysButtons = mutableListOf<NormalData>()
    private val drawers = mutableListOf<ControlLayer>()
    private val styles = LinkedHashMap<ButtonStyle.StyleConfig, ButtonStyle>()

    private val margin = 2f * screen.density

    fun pojav(root: JsonObject): ControlLayout {
        val version = root.int("version")
            ?: throw SerializationException("This control layout is too old to be imported.")
        //MojoLauncher stores Android key codes since version 9
        val androidCodes = version >= 9

        fun size(data: JsonObject) = (data.num("width") ?: 50f) * screen.density to
                (data.num("height") ?: 50f) * screen.density

        fun rect(data: JsonObject, width: Float, height: Float) = Rect(
            x = position(data.str("dynamicX"), width, height, (screen.width - width) / 2f),
            y = position(data.str("dynamicY"), width, height, (screen.height - height) / 2f),
            width = width,
            height = height
        )

        fun style(data: JsonObject, rect: Rect): String {
            var stroke = data.num("strokeWidth") ?: 0f
            //before version 6 the stroke width was a percentage of the button size
            if (version < 6) stroke = maxOf(rect.width, rect.height) / 2f * stroke / 100f / screen.density
            val radius = min(rect.width, rect.height) / 2f * (data.num("cornerRadius") ?: 0f) / 100f
            return styleId(
                alpha = data.num("opacity") ?: 1f,
                background = data.int("bgColor") ?: 0x4D000000,
                stroke = data.int("strokeColor") ?: -1,
                strokeDp = stroke,
                radiusPx = radius
            )
        }

        fun button(data: JsonObject, rect: Rect, extra: List<ClickEvent> = emptyList()): NormalData? {
            val codes = data.ints("keycodes")
            val events = (codes.mapNotNull { event(it, androidCodes) } + extra).distinct()
            //a button left with no action (virtual mouse) would do nothing
            if (events.isEmpty() && codes.any { it < 0 }) return null
            return normal(
                label = data.str("name") ?: "",
                rect = rect,
                styleId = style(data, rect),
                visibility = visibility(data.bool("displayInGame"), data.bool("displayInMenu")) ?: return null,
                events = events,
                swipe = data.bool("isSwipeable") == true,
                passThrough = data.bool("passThruEnabled") == true,
                toggle = data.bool("isToggle") == true
            )
        }

        root.objects("mControlDataList").forEach { data ->
            val (width, height) = size(data)
            val button = button(data, rect(data, width, height)) ?: return@forEach
            if (TOGGLE_CONTROLS in data.ints("keycodes")) alwaysButtons += button else mainButtons += button
        }

        root.objects("mDrawerDataList").forEach { drawer ->
            val properties = drawer.obj("properties") ?: return@forEach
            val (width, height) = size(properties)
            val anchor = rect(properties, width, height)
            val layerId = newId()
            mainButtons += button(properties, anchor, listOf(ClickEvent(ClickEvent.Type.SwitchLayer, layerId)))
                ?: return@forEach
            val orientation = drawer.str("orientation") ?: "LEFT"
            val children = drawer.objects("buttonProperties").mapIndexedNotNull { index, data ->
                val step = index + 1
                val dx = (width + margin) * step
                val dy = (height + margin) * step
                //the launchers give drawer children the drawer's size, except in FREE mode
                val childRect = when (orientation) {
                    "RIGHT" -> Rect(anchor.x + dx, anchor.y, width, height)
                    "LEFT" -> Rect(anchor.x - dx, anchor.y, width, height)
                    "UP" -> Rect(anchor.x, anchor.y - dy, width, height)
                    "DOWN" -> Rect(anchor.x, anchor.y + dy, width, height)
                    else -> size(data).let { (w, h) -> rect(data, w, h) }
                }
                button(data, childRect)
            }
            drawers += layer(properties.str("name") ?: "Drawer", layerId, hide = true, buttons = children)
        }

        root.objects("mJoystickDataList").forEach { data ->
            val (width, height) = size(data)
            val rect = rect(data, width, height)
            //before version 8 joysticks could be taller than wide, only the square part is kept
            val extra = if (version < 8) (height - width).coerceAtLeast(0f) else 0f
            joystick(
                rect = Rect(rect.x, rect.y + extra, width, width),
                visibility = visibility(data.bool("displayInGame"), data.bool("displayInMenu")) ?: return@forEach,
                forwardLock = data.bool("forwardLock") == true
            )
        }

        val info = root.obj("mControlInfoDataList")
        return build(info?.str("name"), info?.str("author"), info?.str("desc"), info?.str("version"))
    }

    fun droidBridge(root: JsonObject): ControlLayout {
        val pixels = root.str("coordinateUnit") == "px"
        val controls = root.objects("controls")

        fun furthest(position: String, length: String) = controls.maxOfOrNull {
            (it.num(position) ?: 0f) + (it.num(length) ?: 0f)
        } ?: 0f
        val sourceWidth = root.num("sourceWidth") ?: maxOf(furthest("x", "width"), 854f)
        val sourceHeight = root.num("sourceHeight") ?: maxOf(furthest("y", "height"), 480f)
        val scale = if (pixels) min(screen.width / sourceWidth, screen.height / sourceHeight) else screen.density

        controls.forEach { data ->
            val percent = (data.num("sizePercent") ?: 100f) / 100f
            val width = (data.num("width") ?: 64f) * scale * percent
            val height = (data.num("height") ?: 48f) * scale * percent
            val x = data.num("x") ?: 0f
            val y = data.num("y") ?: 0f
            //a pixel canvas has another aspect ratio, so controls on the right half stay at the right edge
            val fixedX = if (pixels && x + (data.num("width") ?: 0f) / 2f > sourceWidth / 2f) {
                screen.width - (sourceWidth - x) * scale
            } else {
                x * scale
            }
            val rect = Rect(
                x = position(data.str("rawX") ?: data.str("dynamicX"), width, height, fixedX),
                y = position(data.str("rawY") ?: data.str("dynamicY"), width, height, y * scale),
                width = width,
                height = height
            )
            val visibility = visibility(data.bool("visibleInGame"), data.bool("visibleInMenu"))
                ?: return@forEach
            val action = data.str("action") ?: "key"
            if (action == "joystick") {
                joystick(rect, visibility, data.bool("joystickForwardLock") == true)
                return@forEach
            }

            val codes = when (action) {
                "key" -> data.ints("keyCodes").ifEmpty { listOfNotNull(data.int("keyCode")) }
                "mouse" -> listOf(
                    when (data.int("mouseButton")) {
                        1 -> MOUSE_RIGHT
                        2 -> MOUSE_MIDDLE
                        else -> MOUSE_LEFT
                    }
                )
                "scroll" -> listOf(if ((data.int("scrollY") ?: 0) > 0) SCROLL_UP else SCROLL_DOWN)
                "menu" -> listOf(MENU)
                "keyboard" -> listOf(KEYBOARD)
                "toggle_controls" -> listOf(TOGGLE_CONTROLS)
                else -> return@forEach
            }
            val radius = (data.num("cornerRadius") ?: 0f) * screen.density
            val button = normal(
                label = data.str("label") ?: "",
                rect = rect,
                styleId = styleId(
                    alpha = data.num("opacity") ?: 1f,
                    background = data.int("backgroundColor") ?: 0x66000000,
                    stroke = data.int("strokeColor") ?: -1,
                    strokeDp = data.num("strokeWidth") ?: 0f,
                    radiusPx = min(radius, min(width, height) / 2f)
                ),
                visibility = visibility,
                events = codes.mapNotNull { event(it, androidCodes = false) }.distinct(),
                toggle = data.bool("toggle") == true
            )
            if (action == "toggle_controls" || data.bool("visibleWhenControlsHidden") == true) {
                alwaysButtons += button
            } else {
                mainButtons += button
            }
        }

        return build(root.str("name"), null, null, null)
    }

    private fun event(code: Int, androidCodes: Boolean): ClickEvent? {
        fun launcher(key: String) = ClickEvent(ClickEvent.Type.LauncherEvent, key)
        return when (code) {
            KEYBOARD, KEYBOARD_PAN -> launcher(LAUNCHER_EVENT_SWITCH_IME)
            TOGGLE_CONTROLS -> ClickEvent(ClickEvent.Type.SwitchLayer, mainId)
            MOUSE_LEFT -> launcher(ControlEventKeycode.GLFW_MOUSE_BUTTON_LEFT)
            MOUSE_RIGHT -> launcher(ControlEventKeycode.GLFW_MOUSE_BUTTON_RIGHT)
            MOUSE_MIDDLE -> launcher(ControlEventKeycode.GLFW_MOUSE_BUTTON_MIDDLE)
            SCROLL_UP -> launcher(LAUNCHER_EVENT_SCROLL_UP)
            SCROLL_DOWN -> launcher(LAUNCHER_EVENT_SCROLL_DOWN)
            MENU -> launcher(LAUNCHER_EVENT_SWITCH_MENU)
            else -> (if (androidCodes) ANDROID_KEYS[code] else GLFW_KEYS[code])
                ?.let { ClickEvent(ClickEvent.Type.Key, "GLFW_KEY_$it") }
        }
    }

    private fun position(expression: String?, width: Float, height: Float, fallback: Float): Float {
        if (expression == null) return fallback
        val variables = mapOf(
            "top" to 0f,
            "left" to 0f,
            "right" to screen.width - width,
            "bottom" to screen.height - height,
            "width" to width,
            "height" to height,
            "screen_width" to screen.width,
            "screen_height" to screen.height,
            "margin" to margin,
            "preferred_scale" to 100f
        )
        return Expression(expression, variables, screen.density).evaluate()?.takeIf { it.isFinite() } ?: fallback
    }

    private fun percentagePosition(rect: Rect): ButtonPosition {
        fun percent(value: Float, free: Float) =
            if (free > 0f) (value / free * 10000f).roundToInt().coerceIn(0, 10000) else 0
        return ButtonPosition(
            x = percent(rect.x, screen.width - rect.width),
            y = percent(rect.y, screen.height - rect.height)
        )
    }

    private fun visibility(inGame: Boolean?, inMenu: Boolean?): VisibilityType? = when {
        inGame != false && inMenu != false -> VisibilityType.ALWAYS
        inGame != false -> VisibilityType.IN_GAME
        inMenu != false -> VisibilityType.IN_MENU
        else -> null
    }

    private fun styleId(
        alpha: Float,
        background: Int,
        stroke: Int,
        strokeDp: Float,
        radiusPx: Float
    ): String {
        val border = strokeDp.roundToInt().coerceIn(0, 50)
        val shape = ButtonShape(radiusPx.coerceIn(0f, 100f))
        val opacity = alpha.coerceIn(0f, 1f)
        val config = ButtonStyle.StyleConfig(
            alpha = opacity,
            pressedAlpha = opacity,
            backgroundColor = Color(background),
            pressedBackgroundColor = Color.Gray.copy(alpha = 0.7f),
            contentColor = Color.White,
            pressedContentColor = Color.White,
            borderWidth = border,
            pressedBorderWidth = border,
            borderColor = Color(stroke),
            pressedBorderColor = Color(stroke),
            borderRadius = shape,
            pressedBorderRadius = shape
        )
        return styles.getOrPut(config) {
            ButtonStyle(
                name = "Imported ${styles.size + 1}",
                uuid = newId(),
                animateSwap = false,
                commonStyle = true,
                lightStyle = config,
                darkStyle = config
            )
        }.uuid
    }

    private fun normal(
        label: String,
        rect: Rect,
        styleId: String,
        visibility: VisibilityType,
        events: List<ClickEvent>,
        swipe: Boolean = false,
        passThrough: Boolean = false,
        toggle: Boolean = false
    ): NormalData {
        val widthDp = (rect.width / screen.density).coerceAtLeast(5f)
        val heightDp = (rect.height / screen.density).coerceAtLeast(5f)
        fun percent(value: Float) = (value / screen.height * 10000f).roundToInt().coerceIn(100, 10000)
        return NormalData(
            text = TranslatableString(label, emptyList()),
            uuid = newId(),
            position = percentagePosition(rect),
            buttonSize = ButtonSize(
                type = ButtonSize.Type.Dp,
                widthDp = widthDp,
                heightDp = heightDp,
                widthPercentage = percent(rect.width),
                heightPercentage = percent(rect.height),
                widthReference = ButtonSize.Reference.ScreenHeight,
                heightReference = ButtonSize.Reference.ScreenHeight
            ),
            buttonStyle = styleId,
            textAlignment = TextAlignment.Center,
            visibilityType = visibility,
            _clickEvents = events,
            isSwipple = swipe,
            isPenetrable = passThrough,
            isToggleable = toggle
        )
    }

    private fun joystick(rect: Rect, visibility: VisibilityType, forwardLock: Boolean) {
        joysticks += JoystickData(
            uuid = newId(),
            position = percentagePosition(rect),
            sizeType = ButtonSize.Type.Dp,
            sizeDp = rect.width / screen.density,
            visibilityType = visibility,
            canLock = forwardLock
        )
    }

    private fun layer(
        name: String,
        uuid: String,
        hide: Boolean = false,
        buttons: List<NormalData>,
        joystickButtons: List<JoystickData> = emptyList()
    ) = ControlLayer(
        name = name,
        uuid = uuid,
        hide = hide,
        visibilityType = VisibilityType.ALWAYS,
        normalButtons = buttons,
        joystickButtons = joystickButtons
    )

    private fun build(name: String?, author: String?, description: String?, versionName: String?): ControlLayout {
        fun text(value: String) = TranslatableString(value, emptyList())
        val layers = buildList {
            add(layer("Main", mainId, buttons = mainButtons, joystickButtons = joysticks))
            if (alwaysButtons.isNotEmpty()) add(layer("GUI", newId(), buttons = alwaysButtons))
            addAll(drawers)
        }
        return EmptyControlLayout.copy(
            info = ControlLayout.Info(
                name = text((name ?: "Imported").take(64)),
                author = text((author ?: "").take(128)),
                description = text(description ?: ""),
                versionCode = 0,
                versionName = (versionName ?: "1.0").take(32)
            ),
            layers = layers,
            styles = styles.values.toList()
        )
    }
}

/** The arithmetic used by dynamicX / dynamicY: + - * /, brackets, px(), dp() and ${variables} */
private class Expression(
    source: String,
    private val variables: Map<String, Float>,
    private val density: Float
) {
    private val text = source.filterNot { it.isWhitespace() }
    private var index = 0

    /** @return null when the text cannot be understood */
    fun evaluate(): Float? = runCatching {
        sum().also { require(index == text.length) }
    }.getOrNull()

    private fun eat(char: Char): Boolean =
        (index < text.length && text[index] == char).also { if (it) index++ }

    private fun sum(): Float {
        var value = product()
        while (true) {
            value = when {
                eat('+') -> value + product()
                eat('-') -> value - product()
                else -> return value
            }
        }
    }

    private fun product(): Float {
        var value = factor()
        while (true) {
            value = when {
                eat('*') -> value * factor()
                eat('/') -> value / factor()
                else -> return value
            }
        }
    }

    private fun factor(): Float {
        if (eat('-')) return -factor()
        if (eat('+')) return factor()
        if (eat('(')) return sum().also { require(eat(')')) }
        if (text.startsWith("\${", index)) {
            val end = text.indexOf('}', index)
            val name = text.substring(index + 2, end)
            index = end + 1
            return variables.getValue(name)
        }
        if (text.startsWith("px(", index) || text.startsWith("dp(", index)) {
            val toPixels = text[index] == 'p'
            index += 3
            val value = sum().also { require(eat(')')) }
            return if (toPixels) value * density else value / density
        }
        val number = NUMBER.matchAt(text, index) ?: error("Unexpected input")
        index += number.value.length
        return number.value.toFloat()
    }

    companion object {
        private val NUMBER = Regex("""(\d+(\.\d*)?|\.\d+)([eE][+-]?\d+)?""")
    }
}

/** GLFW key code to the name after "GLFW_KEY_" */
private val GLFW_KEYS: Map<Int, String> = buildMap {
    put(32, "SPACE"); put(39, "APOSTROPHE"); put(44, "COMMA"); put(45, "MINUS"); put(46, "PERIOD"); put(47, "SLASH")
    for (char in '0'..'9') put(char.code, "$char")
    put(59, "SEMICOLON"); put(61, "EQUAL")
    for (char in 'A'..'Z') put(char.code, "$char")
    put(91, "LEFT_BRACKET"); put(92, "BACKSLASH"); put(93, "RIGHT_BRACKET"); put(96, "GRAVE_ACCENT")
    put(161, "WORLD_1"); put(162, "WORLD_2")
    listOf("ESCAPE", "ENTER", "TAB", "BACKSPACE", "INSERT", "DELETE", "RIGHT", "LEFT", "DOWN", "UP", "PAGE_UP",
        "PAGE_DOWN", "HOME", "END").forEachIndexed { i, name -> put(256 + i, name) }
    listOf("CAPS_LOCK", "SCROLL_LOCK", "NUM_LOCK", "PRINT_SCREEN", "PAUSE")
        .forEachIndexed { i, name -> put(280 + i, name) }
    for (i in 1..25) put(289 + i, "F$i")
    for (i in 0..9) put(320 + i, "KP_$i")
    listOf("KP_DECIMAL", "KP_DIVIDE", "KP_MULTIPLY", "KP_SUBTRACT", "KP_ADD", "KP_ENTER", "KP_EQUAL")
        .forEachIndexed { i, name -> put(330 + i, name) }
    listOf("LEFT_SHIFT", "LEFT_CONTROL", "LEFT_ALT", "LEFT_SUPER", "RIGHT_SHIFT", "RIGHT_CONTROL", "RIGHT_ALT",
        "RIGHT_SUPER", "MENU").forEachIndexed { i, name -> put(340 + i, name) }
}

/** Android KeyEvent code to the name after "GLFW_KEY_" */
private val ANDROID_KEYS: Map<Int, String> = buildMap {
    for (i in 0..9) put(7 + i, "$i")
    for (char in 'A'..'Z') put(29 + (char - 'A'), "$char")
    for (i in 1..12) put(130 + i, "F$i")
    for (i in 0..9) put(144 + i, "KP_$i")
    put(19, "UP"); put(20, "DOWN"); put(21, "LEFT"); put(22, "RIGHT")
    put(55, "COMMA"); put(56, "PERIOD"); put(57, "LEFT_ALT"); put(58, "RIGHT_ALT")
    put(59, "LEFT_SHIFT"); put(60, "RIGHT_SHIFT"); put(61, "TAB"); put(62, "SPACE")
    put(66, "ENTER"); put(67, "BACKSPACE"); put(68, "GRAVE_ACCENT"); put(69, "MINUS"); put(70, "EQUAL")
    put(71, "LEFT_BRACKET"); put(72, "RIGHT_BRACKET"); put(73, "BACKSLASH"); put(74, "SEMICOLON")
    put(75, "APOSTROPHE"); put(76, "SLASH"); put(82, "MENU"); put(92, "PAGE_UP"); put(93, "PAGE_DOWN")
    put(111, "ESCAPE"); put(112, "DELETE"); put(113, "LEFT_CONTROL"); put(114, "RIGHT_CONTROL")
    put(115, "CAPS_LOCK"); put(116, "SCROLL_LOCK"); put(117, "LEFT_SUPER"); put(118, "RIGHT_SUPER")
    put(120, "PRINT_SCREEN"); put(121, "PAUSE"); put(122, "HOME"); put(123, "END"); put(124, "INSERT")
    put(143, "NUM_LOCK"); put(154, "KP_DIVIDE"); put(155, "KP_MULTIPLY"); put(156, "KP_SUBTRACT")
    put(157, "KP_ADD"); put(158, "KP_DECIMAL"); put(160, "KP_ENTER"); put(161, "KP_EQUAL")
}
