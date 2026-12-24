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
package com.movtery.zalithlauncher.game.launch

import java.io.File
import java.util.zip.ZipFile

private val DH_JAR = Regex("distant[ _-]?horizons", RegexOption.IGNORE_CASE)
private val DH_ZSTD_ENTRY = Regex("""(?:^|/)(libzstd-jni_dh-[^/]+\.so)$""")

/**
 * Distant Horizons ships a glibc zstd-jni that Android cannot load. Its loader tries
 * System.loadLibrary first, so copy our Android build under the exact name the mod asks for.
 *
 * @return the directory to add to java.library.path, or null if the mod is not installed
 */
fun prepareDistantHorizonsNatives(modsDir: File, androidLib: File, outDir: File): File? {
    // shortcut: only jars named like Distant Horizons are opened, scan every jar if renamed files matter
    val names = modsDir.listFiles { file -> file.extension == "jar" && DH_JAR.containsMatchIn(file.name) }
        .orEmpty()
        .flatMap { jar ->
            ZipFile(jar).use { zip ->
                zip.entries().asSequence()
                    .mapNotNull { DH_ZSTD_ENTRY.find(it.name)?.groupValues?.get(1) }
                    .toList()
            }
        }
        .distinct()
    if (names.isEmpty()) return null

    outDir.mkdirs()
    names.forEach { androidLib.copyTo(File(outDir, it), overwrite = true) }
    return outDir
}
