package com.movtery.zalithlauncher.game.control

import com.movtery.layer_controller.event.ClickEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForeignLayoutConverterTest {
    private val screen = ImportScreen(width = 2000f, height = 1000f, density = 2f)

    @Test
    fun `pojav layout keeps position and keys`() {
        val layout = convertForeignLayout(
            """{"version":6,"mControlDataList":[{"name":"W","keycodes":[87,0,0,0],"width":50,"height":50,
                "dynamicX":"${'$'}{margin} + px(2)","dynamicY":"${'$'}{bottom}"}],
                "mDrawerDataList":[{"orientation":"RIGHT","properties":{"name":"D","keycodes":[]},
                "buttonProperties":[{"name":"E","keycodes":[69]}]}]}""",
            screen
        )!!
        val button = layout.layers.first().normalButtons.first()
        assertEquals("GLFW_KEY_W", button.clickEvents.single().key)
        //(2 * density + 2 * density) / (2000 - 100)
        assertEquals(42, button.position.x)
        assertEquals(10000, button.position.y)
        val drawer = layout.layers.last()
        assertEquals(true, drawer.hide)
        assertEquals(drawer.uuid, layout.layers.first().normalButtons.last().clickEvents.single().key)
    }

    @Test
    fun `mojo version 9 uses android key codes`() {
        val layout = convertForeignLayout(
            """{"version":9,"mControlDataList":[{"name":"W","keycodes":[51,-3]}]}""", screen
        )!!
        val events = layout.layers.first().normalButtons.single().clickEvents
        assertEquals(listOf("GLFW_KEY_W", "GLFW_MOUSE_BUTTON_LEFT"), events.map { it.key })
        assertEquals(ClickEvent.Type.LauncherEvent, events.last().type)
    }

    @Test
    fun `droidbridge layout is read`() {
        val layout = convertForeignLayout(
            """{"format":"JavaLauncherTouchControls","version":1,"controls":[
                {"label":"Jump","action":"key","keyCodes":[32],"x":10,"y":10}]}""",
            screen
        )!!
        assertEquals("GLFW_KEY_SPACE", layout.layers.first().normalButtons.single().clickEvents.single().key)
    }

    @Test
    fun `own layouts are left alone`() {
        assertNull(convertForeignLayout("""{"editorVersion":12}""", screen))
    }
}
