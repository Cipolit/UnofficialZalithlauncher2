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
 * 内置鼠标指针模板：与默认指针相同的 Material Symbols (Apache-2.0) 图形，仅配色不同
 */
enum class CursorTemplate(
    val dir: String,
    @get:StringRes val nameRes: Int,
    private val arrow: CursorHotspot = CursorHotspot(25, 13),
    private val link: CursorHotspot = CursorHotspot(38, 14),
    private val center: CursorHotspot = CENTER_HOTSPOT
) {
    WHITE("white", R.string.settings_control_cursor_template_white),
    BLACK("black", R.string.settings_control_cursor_template_black),
    SKY("sky", R.string.settings_control_cursor_template_sky),
    AMBER("amber", R.string.settings_control_cursor_template_amber),
    MINT("mint", R.string.settings_control_cursor_template_mint),
    PINK("pink", R.string.settings_control_cursor_template_pink),
    PURPLE("purple", R.string.settings_control_cursor_template_purple),
    RED("red", R.string.settings_control_cursor_template_red),
    ORANGE("orange", R.string.settings_control_cursor_template_orange),
    CYAN("cyan", R.string.settings_control_cursor_template_cyan),
    BLUE("blue", R.string.settings_control_cursor_template_blue),
    LIME("lime", R.string.settings_control_cursor_template_lime);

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
