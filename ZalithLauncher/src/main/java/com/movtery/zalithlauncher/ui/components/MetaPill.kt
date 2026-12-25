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

package com.movtery.zalithlauncher.ui.components

import com.movtery.zalithlauncher.utils.file.formatFileSize
import android.util.LruCache
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.isGameProcess
import com.movtery.zalithlauncher.utils.formatNumberByLocale

/** Each kind of info sits at its own offset from the mod's color, so neighbouring pills differ */
enum class PillKind(val hueShift: Float) {
    AUTHOR(0f), DOWNLOADS(60f), STARS(120f), LOADER(180f), TAG(240f), SIZE(300f)
}

private val hueCache = LruCache<Any, Float>(256)

/**
 * Hue of the mod icon. Falls back to a hue derived from [name] when there is no usable icon
 * (the game process never decodes icons, see AddonIcon).
 */
@Composable
fun rememberModHue(icon: Any?, name: String): Float {
    val context = LocalContext.current
    val fallback = name.hashCode().mod(360).toFloat()
    val model = icon?.takeUnless { isGameProcess() || it == "" }
    val hue by produceState(model?.let { hueCache.get(it) } ?: fallback, model, name) {
        if (model == null) {
            value = fallback
            return@produceState
        }
        value = hueCache.get(model) ?: run {
            val request = ImageRequest.Builder(context).data(model).size(24).allowHardware(false).build()
            val bitmap = (context.imageLoader.execute(request) as? SuccessResult)?.image?.toBitmap()
                ?: return@run fallback
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            (dominantHue(pixels) ?: fallback).also { hueCache.put(model, it) }
        }
    }
    return hue
}

/** Most common hue of the colorful pixels (ARGB), null for a gray or empty image */
internal fun dominantHue(pixels: IntArray): Float? {
    val weights = FloatArray(12)
    val sums = FloatArray(12)
    for (pixel in pixels) {
        if (pixel ushr 24 < 128) continue
        val r = (pixel shr 16 and 0xFF) / 255f
        val g = (pixel shr 8 and 0xFF) / 255f
        val b = (pixel and 0xFF) / 255f
        val max = maxOf(r, g, b)
        val delta = max - minOf(r, g, b)
        if (delta < 0.15f) continue
        val hue = 60f * when (max) {
            r -> ((g - b) / delta).mod(6f)
            g -> (b - r) / delta + 2f
            else -> (r - g) / delta + 4f
        }
        val bin = (hue / 30f).toInt().coerceIn(0, 11)
        weights[bin] += delta
        sums[bin] += hue * delta
    }
    val best = weights.indices.maxBy { weights[it] }
    return if (weights[best] > 0f) sums[best] / weights[best] else null
}

/** Small tinted pill; the tint is translucent so the text keeps the card's own content color */
@Composable
fun MetaPill(
    text: String,
    hue: Float,
    kind: PillKind,
    modifier: Modifier = Modifier,
    icon: Int? = null
) {
    Surface(
        modifier = modifier,
        color = Color.hsv((hue + kind.hueShift) % 360f, 0.7f, 0.85f, alpha = 0.32f),
        contentColor = LocalContentColor.current,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Icon(modifier = Modifier.size(12.dp), painter = painterResource(it), contentDescription = null)
            }
            Text(
                modifier = Modifier.widthIn(max = 180.dp),
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Author, download and star pills of a project */
@Composable
fun ProjectStats(
    hue: Float,
    authors: List<String>?,
    downloads: Long?,
    follows: Long?,
    modifier: Modifier = Modifier,
    size: Long? = null
) {
    val context = LocalContext.current
    Row(
        modifier = modifier.marquee(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        authors?.takeIf { it.isNotEmpty() }?.let {
            MetaPill(it.joinToString(", "), hue, PillKind.AUTHOR, icon = R.drawable.ic_person_filled)
        }
        size?.let {
            MetaPill(formatFileSize(it), hue, PillKind.SIZE, icon = R.drawable.ic_save_filled)
        }
        downloads?.let {
            MetaPill(formatNumberByLocale(context, it), hue, PillKind.DOWNLOADS, icon = R.drawable.ic_download_2_filled)
        }
        follows?.let {
            MetaPill(formatNumberByLocale(context, it), hue, PillKind.STARS, icon = R.drawable.ic_star_filled)
        }
    }
}
