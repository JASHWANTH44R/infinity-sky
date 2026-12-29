package ai.infinitysky.agent

import ai.infinitysky.agent.voice.InfinitySkyLiveAudioEngine
import ai.infinitysky.agent.voice.InfinitySkyLoudAudioEngine
import ai.infinitysky.agent.voice.LiveVoiceMode
import kotlinx.serialization.json.JsonArray
import org.junit.Assert.*
import org.junit.Test

class VoiceReliabilityTest {
    @Test fun zeroPlaybackHeadCannotExtendTheLastWriteDeadline() {
        val now = 5000L
        val end = now + InfinitySkyLoudAudioEngine.computeRemainingPlaybackMs(
            totalFramesWritten = 24_000L * 3600L, playbackHeadFrames = 0,
            queuedBytes = 9600L, trackBufferFrames = 9600L)
        assertEquals(now + 200L + 400L, end)
        val tail = InfinitySkyLoudAudioEngine.LOUDSPEAKER_TAIL_GUARD_MS
        assertTrue(InfinitySkyLoudAudioEngine.playbackBusy(end + tail - 1, end, tail, 0))
        repeat(100) { assertFalse(InfinitySkyLoudAudioEngine.playbackBusy(end + tail + it, end, tail, 0)) }
        assertTrue(InfinitySkyLoudAudioEngine.playbackBusy(end + tail, end, tail, 80))
        assertFalse(InfinitySkyLoudAudioEngine.playbackBusy(1, 0, tail, 0))
    }

    @Test fun onsetHangoverAndServerVadAgree() {
        assertEquals(220.0, InfinitySkyLoudAudioEngine.speechThreshold(80.0), 0.01)
        assertEquals(440.0, InfinitySkyLoudAudioEngine.speechThreshold(200.0), 0.01)
        assertEquals(40, InfinitySkyLoudAudioEngine.SPEECH_ONSET_FRAMES * 20)
        assertEquals(280, InfinitySkyLoudAudioEngine.HANGOVER_FRAMES * 20)
        val packet = InfinitySkyLiveAudioEngine.buildLiveSetupJson("test-live", "", "Kore",
            LiveVoiceMode.GEMINI_NATIVE_AUDIO, JsonArray(emptyList()))
        assertTrue(packet.contains("START_SENSITIVITY_HIGH"))
        assertTrue(packet.contains("\"silenceDurationMs\":280"))
        assertEquals(15000, InfinitySkyLiveAudioEngine.HEARTBEAT_TIMEOUT_MS)
        assertTrue(InfinitySkyLiveAudioEngine.PING_INTERVAL_MS < InfinitySkyLiveAudioEngine.HEARTBEAT_TIMEOUT_MS)
    }
}
