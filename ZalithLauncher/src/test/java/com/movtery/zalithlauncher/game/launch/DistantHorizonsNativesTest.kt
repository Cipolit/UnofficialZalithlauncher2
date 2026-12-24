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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class DistantHorizonsNativesTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun copiesLibraryUnderNameRequestedByMod() {
        val mods = temp.newFolder("mods")
        val lib = temp.newFile("libzstd-jni_dh.so").apply { writeText("so") }
        val out = File(temp.root, "out")
        assertNull(prepareDistantHorizonsNatives(mods, lib, out))

        ZipOutputStream(File(mods, "DistantHorizons-3.4.1.jar").outputStream()).use {
            it.putNextEntry(ZipEntry("linux/aarch64/libzstd-jni_dh-1.6.0-1.so"))
        }
        assertEquals(out, prepareDistantHorizonsNatives(mods, lib, out))
        assertEquals("so", File(out, "libzstd-jni_dh-1.6.0-1.so").readText())
    }
}
