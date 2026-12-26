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

package com.movtery.zalithlauncher.ui.control

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardLayoutTest {
    @Test
    fun blocksStayAlignedAndKeysAreUnique() {
        listOf(MAIN_LAYOUT to 14.5f, NAV_LAYOUT to 3f, NUMPAD_LAYOUT to 4f).forEach { (rows, units) ->
            assertEquals(6, rows.size)
            rows.forEach { row -> assertEquals(units, row.map { it.weight }.sum(), 0.01f) }
        }
        val codes = (MAIN_LAYOUT + NAV_LAYOUT + NUMPAD_LAYOUT).flatten()
            .filter { it.label.isNotEmpty() }.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
    }
}
