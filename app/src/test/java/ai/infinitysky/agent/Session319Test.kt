package ai.infinitysky.agent
import ai.infinitysky.agent.core.InfinitySkyPolicy
import ai.infinitysky.agent.brain.InfinitySkyCommandRouter
import ai.infinitysky.agent.ui.*
import org.junit.Assert.*
import org.junit.Test
class Session319Test {
    @Test fun sleepIsExplicit() {
        for (s in listOf("पूरी ऐप सो जाओ","पूरी app को quit","बंद हो जाओ","good night Infinity Sky","quit the whole app"))
            assertTrue(s,InfinitySkyPolicy.exits(s))
        for (s in listOf("close YouTube","stop scrolling","send good night to Mom","don't quit Infinity Sky","close the floating video"))
            assertFalse(s,InfinitySkyPolicy.exits(s))
    }
    @Test fun videoTaskIsNotPlayback() {
        assertEquals("video_gen",InfinitySkyCommandRouter.classifyHeavyAntiGemTask("Generate a short video of Nepal"))
        assertEquals("video_gen",InfinitySkyCommandRouter.classifyHeavyAntiGemTask("वीडियो बना दो"))
        assertNull(InfinitySkyCommandRouter.classifyHeavyAntiGemTask("Play the next video"))
    }
    @Test fun minimalSettings() {
        assertTrue(mainPages.contains(PrefPage.ACCESS))
        assertTrue(mainPages.contains(PrefPage.PHONE))
        assertEquals(PrefPage.GUIDE,mainPages.last())
        assertEquals("Listening",mcpLabel(true,true,true,null))
        assertNotEquals("Listening",mcpLabel(true,false,true,null))
    }
}
