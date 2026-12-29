package ai.infinitysky.agent.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ai.infinitysky.agent.voice.VoiceAssistantEngine

/** Only immutable, app-owned PiP actions can reach this private receiver. */
class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (ai.infinitysky.agent.core.InfinitySkyPolicy.asleep(context)) return
        if (!McpState.isInLiveCall.value) return
        val engine = VoiceAssistantEngine.getShared(context.applicationContext).second
        when (intent.action) {
            "ai.infinitysky.agent.MUTE" -> engine.toggleCallMute()
            "ai.infinitysky.agent.END" -> engine.endLiveCall()
        }
    }
}
