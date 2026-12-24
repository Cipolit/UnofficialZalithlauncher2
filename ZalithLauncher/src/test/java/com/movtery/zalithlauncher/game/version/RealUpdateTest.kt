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

package com.movtery.zalithlauncher.game.version

import com.movtery.zalithlauncher.game.version.mod.update.isInstalledFile
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformReleaseType.BETA
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformReleaseType.RELEASE
import com.movtery.zalithlauncher.game.version.mod.update.isRealUpdate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RealUpdateTest {
    @Test
    fun onlyANewVersionOnAnAtLeastAsStableChannelCounts() {
        assertTrue(isRealUpdate("1.0", RELEASE, "1.1", RELEASE))
        assertTrue(isRealUpdate("1.1-beta", BETA, "1.1", RELEASE))
        assertFalse(isRealUpdate("1.0", RELEASE, "1.0", RELEASE))
        assertFalse(isRealUpdate("1.0", RELEASE, "1.1-beta", BETA))
    }

    @Test
    fun theFileOnDiskIsRecognised() {
        assertTrue(isInstalledFile("ab12", "old-name.jar", "AB12", "a.jar"))
        assertTrue(isInstalledFile("ab12", "a.jar.disabled", null, "a.jar"))
        assertFalse(isInstalledFile("ab12", "a-1.0.jar", "cd34", "a-1.1.jar"))
    }
}
