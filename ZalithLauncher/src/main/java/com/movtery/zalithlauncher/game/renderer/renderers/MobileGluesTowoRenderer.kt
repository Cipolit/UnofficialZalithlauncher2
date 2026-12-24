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

package com.movtery.zalithlauncher.game.renderer.renderers

import com.movtery.zalithlauncher.game.renderer.ConfigurableRenderer
import com.movtery.zalithlauncher.game.renderer.config.ResolvedRendererConfig
import com.movtery.zalithlauncher.game.renderer.config.resolveRendererConfig

private const val LIBRARY = "libmobileglues_towo.so"

/**
 * MobileGlues TOWO fork, libraries taken from its 2.0.23 release APK.
 * Source: https://github.com/DNAMobileApplications/MobileGlues-plugin-towo
 * Shares the settings screen of [MobileGluesRenderer].
 */
object MobileGluesTowoRenderer : ConfigurableRenderer by MobileGluesRenderer {
    override val legacyConfigKeys: List<String> = emptyList()

    override fun getRendererId(): String = "opengles3_mobileglues_towo"

    override fun getUniqueIdentifier(): String = "7f3c2a9e-5d14-4b8a-9c61-2e0f8b7d4a35"

    override fun getRendererName(): String = "MobileGlues Towo"

    override fun getRendererSummary(): String = "OpenGL 4.0 · MC <1.17 (SFPEW) – 26.3"

    override fun getRendererLibrary(): String = LIBRARY

    override fun getRendererEGL(): String = LIBRARY

    override fun getSfpewLibraryName(): String = "libSimpleFPEWrapper_towo.so"

    override fun getConfiguredEnv(config: ResolvedRendererConfig): Map<String, String> =
        MobileGluesRenderer.getConfiguredEnv(config) + ("LIBGL_EGL" to LIBRARY)

    // delegation would otherwise build the env from MobileGlues' own stored settings
    override fun getRendererEnv(): Lazy<Map<String, String>> = lazy {
        getConfiguredEnv(resolveRendererConfig(getUniqueIdentifier(), configSpec))
    }
}
