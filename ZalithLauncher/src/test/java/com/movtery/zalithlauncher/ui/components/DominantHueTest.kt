package com.movtery.zalithlauncher.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DominantHueTest {
    @Test
    fun picksTheMostCommonColorAndIgnoresGrayAndTransparent() {
        val green = 0xFF00FF00.toInt()
        val red = 0xFFFF0000.toInt()
        val gray = 0xFF808080.toInt()
        assertEquals(120f, dominantHue(intArrayOf(green, green, red, gray, gray, gray))!!, 0.5f)
        assertNull(dominantHue(intArrayOf(gray, 0x00FF0000)))
    }
}
