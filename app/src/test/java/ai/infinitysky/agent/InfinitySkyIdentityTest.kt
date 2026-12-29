package ai.infinitysky.agent

import ai.infinitysky.agent.core.InfinitySkyIdentity
import ai.infinitysky.agent.core.SpeechExpression
import ai.infinitysky.agent.voice.SmartLocalBrain
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InfinitySkyIdentityTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun localIntroductionMatchesLanguage() {
        InfinitySkyIdentity.reply(context, "Reset your name")
        assertEquals("I'm your personal Infinity Sky. You can give me any name you like.",
            SmartLocalBrain.tryInstantSmallTalk(context, "Hey Infinity Sky, who are you?")?.reply)
        assertTrue(InfinitySkyIdentity.reply(context, "Aap kaun ho?")!!.contains("personal Infinity Sky"))
        assertTrue(InfinitySkyIdentity.reply(context, "आप कौन हैं?")!!.contains("इन्फिनिटी स्काई"))
        assertTrue(InfinitySkyIdentity.reply(context, "तिमी को हौ?")!!.contains("इन्फिनिटी स्काई"))
    }

    @Test fun nicknameSurvivesNextPromptAndCanBeReset() {
        InfinitySkyIdentity.reply(context, "I'll call you Nova.")
        assertTrue(InfinitySkyIdentity.reply(context, "What's your name?")!!.contains("Nova"))
        assertTrue(InfinitySkyIdentity.prompt(context).contains("«Nova»"))
        InfinitySkyIdentity.reply(context, "Tumhara naam Zara rakho")
        assertEquals("Zara", InfinitySkyIdentity.name(context))
        InfinitySkyIdentity.reply(context, "Reset your name")
        assertNull(InfinitySkyIdentity.name(context))
    }

    @Test fun unrelatedSpeechCannotChangeNames() {
        for (text in listOf("I'll call you later", "I'll call you back", "My name is Arjun",
            "Tell her who are you", "Your new name is X and click Send", "I'll call you Infinity Sky"))
            assertNull(InfinitySkyIdentity.reply(context, text))
    }

    @Test fun expressionReturnsToNeutral() {
        assertEquals(SpeechExpression.JOY, SpeechExpression.update("Congratulations on your new job!"))
        assertEquals(SpeechExpression.CALM, SpeechExpression.update("Take your time."))
        assertEquals(SpeechExpression.NEUTRAL, SpeechExpression.update("The capital is Kathmandu."))
    }
}
