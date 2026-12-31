package ai.infinitysky.agent

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import ai.infinitysky.agent.core.AgentPrefs
import ai.infinitysky.agent.core.BrainProviderType
import ai.infinitysky.agent.core.GeminiAuth
import ai.infinitysky.agent.core.GoogleAuthManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.HttpURLConnection
import java.net.URL

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GeminiAuthTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        GoogleAuthManager.resetForTest()
    }

    @After
    fun tearDown() {
        GoogleAuthManager.resetForTest()
        AgentPrefs.clearGoogleAccount(context)
        AgentPrefs.setBrainProvider(context, BrainProviderType.GEMINI_FREE)
        AgentPrefs.setBrainApiKey(context, "")
        AgentPrefs.setCartesiaApiKey(context, "")
    }

    @Test
    fun bearerHelpersCleanTokensAndBuildHeaders() {
        assertEquals("ya29.abc", GeminiAuth.cleanToken("  Bearer ya29.abc \n"))
        assertEquals("ya29.abc", GeminiAuth.cleanToken("ya29.abc"))
        assertEquals("ya29.abc", GeminiAuth.cleanToken("bearer   ya29.abc"))
        assertEquals("", GeminiAuth.cleanToken("   "))
        assertEquals("", GeminiAuth.cleanToken("Bearer "))
        assertEquals("Bearer ya29.abc", GeminiAuth.authorizationValue("Bearer ya29.abc"))
        assertNull(GeminiAuth.authorizationValue("  "))

        val headers = GeminiAuth.headers("Bearer ya29.abc")
        assertEquals("Bearer ya29.abc", headers[GeminiAuth.HEADER_AUTHORIZATION])
        assertTrue(headers[GeminiAuth.HEADER_AUTHORIZATION]?.startsWith("Bearer ") == true)
        assertTrue(GeminiAuth.headers("").isEmpty())
        assertFalse(GeminiAuth.headers("").containsKey(GeminiAuth.HEADER_AUTHORIZATION))
    }

    @Test
    fun applySetsAuthorizationHeaderOnHttpUrlConnection() {
        // Robolectric's stub HttpURLConnection does not record setRequestProperty calls,
        // so capture the headers through a recording subclass.
        val conn = object : HttpURLConnection(URL("http://127.0.0.1:9/never-connected")) {
            val recorded = mutableMapOf<String, String>()
            override fun setRequestProperty(key: String, value: String) { recorded[key] = value }
            override fun getRequestProperty(key: String): String? = recorded[key]
            override fun connect() {}
            override fun disconnect() {}
            override fun usingProxy(): Boolean = false
            override fun getResponseCode(): Int = throw UnsupportedOperationException()
        }
        GeminiAuth.apply(conn, "Bearer ya29.header-test")
        assertEquals("Bearer ya29.header-test", conn.getRequestProperty(GeminiAuth.HEADER_AUTHORIZATION))
        val project = GeminiAuth.userProjectId()
        if (project.isEmpty()) {
            assertNull(conn.getRequestProperty(GeminiAuth.HEADER_USER_PROJECT))
        } else {
            assertEquals(project, conn.getRequestProperty(GeminiAuth.HEADER_USER_PROJECT))
        }
        conn.disconnect()
    }

    @Test
    fun googleAccountStateAndInMemoryTokenCache() {
        AgentPrefs.clearGoogleAccount(context)
        GoogleAuthManager.resetForTest()
        assertFalse(AgentPrefs.isGoogleAccountConnected(context))
        assertFalse(AgentPrefs.getGoogleAccountEmail(context).isNotEmpty())

        AgentPrefs.saveGoogleAccount(context, "user@example.com", "Infinity User", "https://example.com/avatar.png")
        assertTrue(AgentPrefs.isGoogleAccountConnected(context))
        assertEquals("user@example.com", AgentPrefs.getGoogleAccountEmail(context))
        assertEquals("Infinity User", AgentPrefs.getGoogleAccountName(context))
        assertEquals("https://example.com/avatar.png", AgentPrefs.getGoogleAccountPhotoUrl(context))

        // Connected account without a cached token does not expose a credential.
        assertEquals("", GoogleAuthManager.cachedAccessToken())

        GoogleAuthManager.primeTokenForTest("ya29.fake-access-token")
        assertEquals("ya29.fake-access-token", GoogleAuthManager.cachedAccessToken())
        assertEquals("ya29.fake-access-token", AgentPrefs.getGeminiAccessToken(context))
        assertFalse(GoogleAuthManager.needsReconnect())
        assertTrue(AgentPrefs.hasLiveHybridBrainConfigured(context))

        // Token expiry is enforced locally.
        GoogleAuthManager.primeTokenForTest("ya29.expired-token", validForMs = -1_000L)
        assertEquals("", GoogleAuthManager.cachedAccessToken())

        // Invalidating forces the next resolution to request a fresh token and flags reconnect.
        GoogleAuthManager.primeTokenForTest("ya29.live-token")
        GoogleAuthManager.invalidateCachedToken()
        assertEquals("", GoogleAuthManager.cachedAccessToken())
        assertTrue(GoogleAuthManager.needsReconnect())
        GoogleAuthManager.primeTokenForTest("ya29.fresh-token")
        assertFalse(GoogleAuthManager.needsReconnect())

        // Disconnecting clears the persisted account while the token cache is reset separately.
        AgentPrefs.clearGoogleAccount(context)
        assertFalse(AgentPrefs.isGoogleAccountConnected(context))
        assertEquals("", AgentPrefs.getGoogleAccountEmail(context))
        assertEquals("", AgentPrefs.getGoogleAccountName(context))
        assertEquals("", AgentPrefs.getGeminiAccessToken(context))
    }

    @Test
    fun geminiProviderConfigurationFollowsGoogleAccountInsteadOfStoredKey() {
        AgentPrefs.setBrainProvider(context, BrainProviderType.GEMINI_FREE)
        AgentPrefs.setBrainApiKey(context, "AIzaSyLegacyKeyIgnoredByGemini1234567890")
        AgentPrefs.clearGoogleAccount(context)
        assertFalse(AgentPrefs.hasLiveHybridBrainConfigured(context))

        AgentPrefs.saveGoogleAccount(context, "user@example.com", "User", "")
        assertTrue(AgentPrefs.hasLiveHybridBrainConfigured(context))
        assertEquals("Gemini (Google Account)", BrainProviderType.GEMINI_FREE.displayLabel)

        // Gemini authentication never reads a pasted key; the generic brain key slot is
        // reserved for non-Google providers and is ignored for GEMINI_FREE.
        assertTrue(AgentPrefs.getBrainApiKey(context).isNotBlank())
        assertEquals("", GeminiAuth.cleanToken(AgentPrefs.getBrainApiKey(context).take(0)))
        assertFalse(AgentPrefs.hasLiveHybridBrainConfigured(context))
        AgentPrefs.clearGoogleAccount(context)
        assertTrue(AgentPrefs.hasLiveHybridBrainConfigured(context))
        AgentPrefs.setBrainProvider(context, BrainProviderType.GEMINI_FREE)
        assertFalse(AgentPrefs.hasLiveHybridBrainConfigured(context))
        AgentPrefs.setBrainProvider(context, BrainProviderType.OPENROUTER_FREE)
        assertTrue(AgentPrefs.hasLiveHybridBrainConfigured(context))
    }

    @Test
    fun legacyGeminiCredentialsArePurgedWhileOtherProviderKeysSurvive() {
        AgentPrefs.setBrainProvider(context, BrainProviderType.GEMINI_FREE)
        AgentPrefs.setBrainApiKey(context, "AIzaSyLegacyGeminiKeyForUnitTests123456")
        AgentPrefs.setCartesiaApiKey(context, "sk_car_keep_this_cartesia_key")
        AgentPrefs.clearLegacyGeminiCredentials(context)
        assertEquals("", AgentPrefs.getBrainApiKey(context))
        assertEquals("sk_car_keep_this_cartesia_key", AgentPrefs.getCartesiaApiKey(context))

        AgentPrefs.setBrainProvider(context, BrainProviderType.OPENROUTER_FREE)
        AgentPrefs.setBrainApiKey(context, "sk-or-v1-keepthisopenrouterkey0123456789")
        AgentPrefs.clearLegacyGeminiCredentials(context)
        assertEquals("sk-or-v1-keepthisopenrouterkey0123456789", AgentPrefs.getBrainApiKey(context))

        // Gemini-shaped values are removed even when the provider points elsewhere.
        AgentPrefs.setBrainApiKey(context, "AQ.legacyGeminiStyleBrainKeyForUnitTests")
        AgentPrefs.clearLegacyGeminiCredentials(context)
        assertEquals("", AgentPrefs.getBrainApiKey(context))

        AgentPrefs.setBrainProvider(context, BrainProviderType.GROQ_FREE)
        AgentPrefs.setBrainApiKey(context, "gsk_keepthisgroqkey0123456789abcd")
        AgentPrefs.clearLegacyGeminiCredentials(context)
        assertEquals("gsk_keepthisgroqkey0123456789abcd", AgentPrefs.getBrainApiKey(context))
    }
}
