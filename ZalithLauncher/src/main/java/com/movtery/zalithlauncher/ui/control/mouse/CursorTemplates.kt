package com.movtery.zalithlauncher.ui.control.mouse

import android.content.Context
import androidx.annotation.StringRes
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.ui.components.LocalFileRevisions
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * 内置鼠标指针模板：每个模板图形各不相同。授权见 res/raw/cursor_icons_license.txt
 */
enum class CursorTemplate(
    val dir: String,
    @get:StringRes val nameRes: Int,
    private val arrow: CursorHotspot,
    private val link: CursorHotspot,
    private val center: CursorHotspot = CENTER_HOTSPOT
) {
    CLASSIC("classic", R.string.settings_control_cursor_template_classic,
        CursorHotspot(25, 12), CursorHotspot(48, 12)),
    CLAW("claw", R.string.settings_control_cursor_template_claw,
        CursorHotspot(19, 13), CursorHotspot(42, 12)),
    BOLD("bold", R.string.settings_control_cursor_template_bold,
        CursorHotspot(15, 12), CursorHotspot(44, 12)),
    LINE("line", R.string.settings_control_cursor_template_line,
        CursorHotspot(15, 13), CursorHotspot(37, 12)),
    PIXEL("pixel", R.string.settings_control_cursor_template_pixel,
        CursorHotspot(21, 12), CursorHotspot(37, 12)),
    CHEVRON("chevron", R.string.settings_control_cursor_template_chevron,
        CursorHotspot(15, 12), CursorHotspot(41, 12)),
    NEEDLE("needle", R.string.settings_control_cursor_template_needle,
        CursorHotspot(14, 14), CursorHotspot(39, 12)),
    SLIM("slim", R.string.settings_control_cursor_template_slim,
        CursorHotspot(31, 12), CursorHotspot(40, 12)),
    WEDGE("wedge", R.string.settings_control_cursor_template_wedge,
        CursorHotspot(21, 12), CursorHotspot(49, 12)),
    OUTLINE("outline", R.string.settings_control_cursor_template_outline,
        CursorHotspot(13, 12), CursorHotspot(44, 12)),
    DROP("drop", R.string.settings_control_cursor_template_drop,
        CursorHotspot(15, 12), CursorHotspot(45, 12)),
    SQUARE("square", R.string.settings_control_cursor_template_square,
        CursorHotspot(12, 12), CursorHotspot(42, 12));

    /** 预览图：模板的默认箭头 */
    fun preview(context: Context): ImageBitmap? = runCatching {
        context.assets.open("cursor_templates/$dir/arrow.png").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
    }.getOrNull()

    /** 覆盖当前所有自定义指针图片与热点 */
    fun apply(context: Context) {
        arrowPointerFile.parentFile?.mkdirs()
        val items = listOf(
            Triple("arrow", arrowPointerFile, ControlSettings.arrowMouseHotspot to arrow),
            Triple("link", linkPointerFile, ControlSettings.linkMouseHotspot to link),
            Triple("ibeam", iBeamPointerFile, ControlSettings.iBeamMouseHotspot to center),
            Triple("crosshair", crossHairPointerFile, ControlSettings.crossHairMouseHotspot to center),
            Triple("resize_ns", resizeNSPointerFile, ControlSettings.resizeNSMouseHotspot to center),
            Triple("resize_ew", resizeEWPointerFile, ControlSettings.resizeEWMouseHotspot to center),
            Triple("resize_all", resizeAllPointerFile, ControlSettings.resizeAllMouseHotspot to center),
            Triple("not_allowed", notAllowedPointerFile, ControlSettings.notAllowedMouseHotspot to center)
        )
        items.forEach { (name, file: File, hs) ->
            context.assets.open("cursor_templates/$dir/$name.png").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            hs.first.save(hs.second)
            LocalFileRevisions.notifyChanged(file)
        }
    }
}
