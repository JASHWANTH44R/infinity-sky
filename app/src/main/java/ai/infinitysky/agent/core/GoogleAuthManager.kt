package ai.infinitysky.agent.core

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Looper
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** Result of a Google Identity Services authorization attempt. */
sealed class GoogleAuthOutcome {
    data class Success(
        val accessToken: String,
        val email: String,
        val displayName: String,
        val photoUrl: String
    ) : GoogleAuthOutcome()

    data class NeedsResolution(val pendingIntent: PendingIntent) : GoogleAuthOutcome()

    data class Failure(val message: String, val statusCode: Int? = null) : GoogleAuthOutcome()
}

/**
 * Google Sign-In + OAuth access-token manager for Gemini.
 *
 * Uses Google Identity Services on Android
 * ([com.google.android.gms.auth.api.identity.AuthorizationClient]) with the app's own
 * registered Android OAuth client (package name + signing certificate SHA-1). No API key
 * is pasted, stored, or sent by the app.
 *
 * Access tokens are kept in memory only (they are short-lived, ~1 hour). The signed-in
 * account's email/name/photo are kept in [AgentPrefs] so the token can be refreshed
 * silently for the same account and the UI can show who is connected. If Google requires
 * fresh consent (revoked grant, password change, scope change), callers receive
 * [GoogleAuthOutcome.NeedsResolution] and launch [GoogleAuthOutcome.NeedsResolution.pendingIntent].
 */
object GoogleAuthManager {
    private const val SCOPE_USERINFO_EMAIL = "https://www.googleapis.com/auth/userinfo.email"
    private const val SCOPE_USERINFO_PROFILE = "https://www.googleapis.com/auth/userinfo.profile"
    private const val SCOPE_GENERATIVE_LANGUAGE = "https://www.googleapis.com/auth/generative-language"
    private const val SCOPE_GENERATIVE_LANGUAGE_RETRIEVER = "https://www.googleapis.com/auth/generative-language.retriever"

    /** Scopes requested from the user for sign-in and Gemini Developer API access. */
    val SCOPES: List<String> = listOf(
        SCOPE_USERINFO_EMAIL,
        SCOPE_USERINFO_PROFILE,
        SCOPE_GENERATIVE_LANGUAGE,
        SCOPE_GENERATIVE_LANGUAGE_RETRIEVER
    )
    private val GOOGLE_SCOPES: List<Scope> = SCOPES.map { Scope(it) }

    private const val TOKEN_LIFETIME_MS = 58 * 60_000L
    private const val REFRESH_MARGIN_MS = 5 * 60_000L
    private const val BLOCKING_REFRESH_TIMEOUT_SECONDS = 8L

    private val refreshLock = Any()
    private val refreshInFlight = AtomicBoolean(false)

    @Volatile private var cachedToken: String = ""
    @Volatile private var tokenIssuedAtMs: Long = 0L
    @Volatile private var tokenExpiresAtMs: Long = 0L
    @Volatile private var needsReconnectFlag: Boolean = false

    private val json = Json { ignoreUnknownKeys = true }

    private data class GoogleProfile(
        val email: String,
        val name: String,
        val picture: String
    )

    // ---------------------------------------------------------------------
    // Token access
    // ---------------------------------------------------------------------

    /**
     * Resolves a valid Gemini OAuth access token.
     *
     * Off the main thread this transparently performs a silent refresh for the stored
     * account when the in-memory token is missing or expired. On the main thread it never
     * blocks: it triggers a background refresh and returns the current cached token (if any).
     */
    fun getAccessToken(context: Context): String {
        val app = context.applicationContext
        val now = System.currentTimeMillis()
        val current = cachedToken
        if (current.isNotBlank() && now < tokenExpiresAtMs) {
            if (now >= tokenExpiresAtMs - REFRESH_MARGIN_MS) {
                refreshAsync(app, force = true)
            }
            return current
        }
        if (!AgentPrefs.isGoogleAccountConnected(app)) return ""
        if (Looper.myLooper() == Looper.getMainLooper()) {
            refreshAsync(app, force = true)
            return ""
        }
        return refreshBlocking(app, force = true)
    }

    fun cachedAccessToken(): String {
        val now = System.currentTimeMillis()
        return if (cachedToken.isNotBlank() && now < tokenExpiresAtMs) cachedToken else ""
    }

    fun needsReconnect(): Boolean = needsReconnectFlag

    fun invalidateCachedToken() {
        cachedToken = ""
        tokenIssuedAtMs = 0L
        tokenExpiresAtMs = 0L
        needsReconnectFlag = true
    }

    /** Called once from [ai.infinitysky.agent.InfinitySkyApplication.onCreate]. */
    fun bootstrap(context: Context) {
        val app = context.applicationContext
        runCatching { AgentPrefs.clearLegacyGeminiCredentials(app) }
        if (AgentPrefs.isGoogleAccountConnected(app)) {
            refreshAsync(app, force = true)
        } else {
            cachedToken = ""
            tokenExpiresAtMs = 0L
            needsReconnectFlag = false
        }
    }

    /**
     * Schedules a silent background refresh. Safe to call from the main thread.
     * Any consent requirement surfaces the next time the user starts a Google flow in UI.
     */
    fun refreshAsync(context: Context, force: Boolean = true) {
        val app = context.applicationContext
        if (!AgentPrefs.isGoogleAccountConnected(app)) return
        if (!refreshInFlight.compareAndSet(false, true)) return
        Thread({
            try {
                refreshBlocking(app, force = force)
            } catch (_: Throwable) {
                // Silent refresh failures never crash the app; user-visible actions will prompt reconnect.
            } finally {
                refreshInFlight.set(false)
            }
        }, "InfinitySkyGoogleAuthRefresh").apply {
            isDaemon = true
            start()
        }
    }

    private fun refreshBlocking(app: Context, force: Boolean): String {
        synchronized(refreshLock) {
            val now = System.currentTimeMillis()
            if (cachedToken.isNotBlank() && now < tokenExpiresAtMs) {
                if (!force || now - tokenIssuedAtMs < 60_000L) return cachedToken
            }
            val email = AgentPrefs.getGoogleAccountEmail(app)
            if (email.isBlank()) return ""
            val client = try {
                Identity.getAuthorizationClient(app)
            } catch (_: Throwable) {
                return ""
            }
            val request = buildRequest(email = email, selectAccount = false)
            val result = try {
                Tasks.await(client.authorize(request), BLOCKING_REFRESH_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            } catch (e: Exception) {
                val cause = (e as? ExecutionException)?.cause ?: e
                if (cause is ApiException) needsReconnectFlag = true
                return ""
            }
            if (result.hasResolution()) {
                // Silent refresh needs fresh interactive consent; the UI will request it.
                needsReconnectFlag = true
                return ""
            }
            val token = result.accessToken?.trim().orEmpty()
            if (token.isBlank()) {
                needsReconnectFlag = true
                return ""
            }
            if (!hasGenerativeScope(result)) {
                needsReconnectFlag = true
                return ""
            }
            cacheToken(token)
            needsReconnectFlag = false
            return token
        }
    }

    // ---------------------------------------------------------------------
    // Interactive authorization
    // ---------------------------------------------------------------------

    /**
     * Requests authorization for the Gemini scopes.
     *
     * When [selectAccount] is true, the user is shown the Google account chooser
     * (used by "Switch account"). Otherwise the stored account is reused for silent
     * re-consent, or the account picker is shown on first sign-in.
     */
    suspend fun authorize(context: Context, selectAccount: Boolean = false): GoogleAuthOutcome =
        withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val client = try {
                Identity.getAuthorizationClient(app)
            } catch (e: Throwable) {
                return@withContext failureFor(e, app)
            }
            val storedEmail = AgentPrefs.getGoogleAccountEmail(app)
            val requestEmail = if (selectAccount) "" else storedEmail
            val request = buildRequest(email = requestEmail, selectAccount = selectAccount)
            val result = try {
                client.authorize(request).awaitTask()
            } catch (e: Throwable) {
                val failure = failureFor(e, app)
                // A revoked grant or removed account cannot be authorized silently for the
                // stored email; fall back to the interactive account chooser instead of
                // trapping the user in a permanent "Reconnect" loop.
                if (!selectAccount && requestEmail.isNotBlank() &&
                    failure.statusCode != STATUS_DEVELOPER_ERROR &&
                    failure.statusCode != STATUS_CANCELED
                ) {
                    return@withContext authorize(app, selectAccount = true)
                }
                return@withContext failure
            }
            val forceProfile = selectAccount || storedEmail.isBlank() || !AgentPrefs.isGoogleAccountConnected(app)
            handleAuthorizationResult(
                app = app,
                result = result,
                knownEmail = requestEmail,
                forceProfileFetch = forceProfile
            )
        }

    /** Completes an interactive flow launched from [GoogleAuthOutcome.NeedsResolution]. */
    suspend fun completeAuthorization(context: Context, data: Intent?): GoogleAuthOutcome =
        withContext(Dispatchers.IO) {
            val app = context.applicationContext
            if (data == null) {
                return@withContext GoogleAuthOutcome.Failure("Google sign-in was canceled.", STATUS_CANCELED)
            }
            val client = try {
                Identity.getAuthorizationClient(app)
            } catch (e: Throwable) {
                return@withContext failureFor(e, app)
            }
            val result = try {
                client.getAuthorizationResultFromIntent(data)
            } catch (e: Throwable) {
                return@withContext failureFor(e, app)
            }
            handleAuthorizationResult(
                app = app,
                result = result,
                knownEmail = "",
                forceProfileFetch = true
            )
        }

    private fun buildRequest(email: String, selectAccount: Boolean): AuthorizationRequest {
        val builder = AuthorizationRequest.Builder()
            .setRequestedScopes(GOOGLE_SCOPES)
        if (selectAccount) {
            builder.setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
        } else if (email.isNotBlank()) {
            builder.setAccount(Account(email, "com.google"))
        }
        return builder.build()
    }

    private suspend fun handleAuthorizationResult(
        app: Context,
        result: AuthorizationResult,
        knownEmail: String,
        forceProfileFetch: Boolean
    ): GoogleAuthOutcome {
        if (result.hasResolution()) {
            val pendingIntent = result.pendingIntent
                ?: return GoogleAuthOutcome.Failure(
                    "Google Sign-In needs your permission but did not return a consent screen. Please try again."
                )
            return GoogleAuthOutcome.NeedsResolution(pendingIntent)
        }
        val token = result.accessToken?.trim().orEmpty()
        if (token.isBlank()) {
            return GoogleAuthOutcome.Failure("Google did not return an access token. Please try again.", 10)
        }
        if (!hasGenerativeScope(result)) {
            return GoogleAuthOutcome.Failure(
                "Gemini permission wasn't granted. Reconnect and allow access to the Generative Language API.",
                403
            )
        }
        cacheToken(token)
        needsReconnectFlag = false

        if (forceProfileFetch) {
            val profile = fetchUserInfo(token)
                ?: return GoogleAuthOutcome.Failure(
                    "Signed in, but couldn't read your Google profile. Check your connection and try again."
                )
            AgentPrefs.saveGoogleAccount(app, profile.email, profile.name, profile.picture)
            runCatching { AgentPrefs.clearLegacyGeminiCredentials(app) }
            return GoogleAuthOutcome.Success(token, profile.email, profile.name, profile.picture)
        }

        val email = knownEmail.ifBlank { AgentPrefs.getGoogleAccountEmail(app) }
        return GoogleAuthOutcome.Success(
            accessToken = token,
            email = email,
            displayName = AgentPrefs.getGoogleAccountName(app),
            photoUrl = AgentPrefs.getGoogleAccountPhotoUrl(app)
        )
    }

    private fun hasGenerativeScope(result: AuthorizationResult): Boolean {
        val granted = result.grantedScopes.orEmpty()
        if (granted.isEmpty()) return true // Some Play Services builds omit grantedScopes on silent refresh.
        return granted.any { scope ->
            scope == SCOPE_GENERATIVE_LANGUAGE ||
                scope == SCOPE_GENERATIVE_LANGUAGE_RETRIEVER ||
                scope.startsWith("$SCOPE_GENERATIVE_LANGUAGE.")
        }
    }

    private fun cacheToken(token: String) {
        val now = System.currentTimeMillis()
        tokenIssuedAtMs = now
        tokenExpiresAtMs = now + TOKEN_LIFETIME_MS
        cachedToken = token
    }

    private fun fetchUserInfo(token: String): GoogleProfile? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL("https://www.googleapis.com/oauth2/v3/userinfo").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 5_000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            val obj = json.parseToJsonElement(body).jsonObject
            val email = obj["email"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (email.isBlank()) return null
            val name = obj["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                .ifBlank { email.substringBefore('@') }
            val picture = obj["picture"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            GoogleProfile(email, name, picture)
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    // ---------------------------------------------------------------------
    // Gemini API verification
    // ---------------------------------------------------------------------

    /**
     * Confirms that the OAuth token can call the Gemini Developer API.
     * Returns null when access works, or a user-facing error message otherwise.
     */
    suspend fun verifyGeminiAccess(token: String): String? = withContext(Dispatchers.IO) {
        val clean = GeminiAuth.cleanToken(token)
        if (clean.isEmpty()) return@withContext "Missing Google account token. Please sign in again."
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 7_000
                GeminiAuth.apply(this, clean)
            }
            val code = conn.responseCode
            if (code in 200..299) return@withContext null
            val body = runCatching {
                conn.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            val apiMessage = runCatching {
                json.parseToJsonElement(body).jsonObject["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
            }.getOrNull().orEmpty().trim()
            when (code) {
                401 -> {
                    invalidateCachedToken()
                    "Google session expired. Please reconnect your Google account."
                }
                403 -> {
                    val lower = (apiMessage + " " + body).lowercase(Locale.US)
                    when {
                        lower.contains("access_token_scope_insufficient") ||
                            lower.contains("insufficient authentication scopes") ->
                            "Google didn't grant Gemini API permission. Reconnect and allow access to the Generative Language API."
                        lower.contains("service_disabled") ||
                            lower.contains("has not been used") ||
                            lower.contains("accessnotconfigured") ||
                            lower.contains("api is not enabled") ->
                            "The Generative Language API is not enabled for this OAuth project. Enable it in Google Cloud Console, then reconnect."
                        lower.contains("quota") || lower.contains("billing") -> {
                            val detail = if (apiMessage.isNotBlank()) " ($apiMessage)" else ""
                            "Gemini API rejected this project's quota or billing configuration. Enable the Generative Language API and set GOOGLE_CLOUD_PROJECT_ID if required.$detail"
                        }
                        else -> "Gemini API access was denied (403)." +
                            if (apiMessage.isNotBlank()) " $apiMessage" else " Enable the Generative Language API and add this account as a test user."
                    }
                }
                429 -> "Gemini API quota exceeded. Wait a moment or check your project quota."
                else -> "Gemini API unavailable (HTTP $code)." +
                    if (apiMessage.isNotBlank()) " $apiMessage" else " Please try again."
            }
        } catch (_: Throwable) {
            "Couldn't reach Gemini API. Check your internet connection and try again."
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    // ---------------------------------------------------------------------
    // Sign out / disconnect
    // ---------------------------------------------------------------------

    /** Revokes the app's Google grant, clears cached token, and removes stored account info. */
    suspend fun signOut(context: Context) {
        val app = context.applicationContext
        val token = cachedToken
        val email = AgentPrefs.getGoogleAccountEmail(app)
        cachedToken = ""
        tokenIssuedAtMs = 0L
        tokenExpiresAtMs = 0L
        needsReconnectFlag = false
        AgentPrefs.clearGoogleAccount(app)
        runCatching { AgentPrefs.clearLegacyGeminiCredentials(app) }
        withContext(Dispatchers.IO) {
            runCatching {
                val client = Identity.getAuthorizationClient(app)
                if (email.isNotBlank()) {
                    withTimeoutOrNull(4_000L) {
                        runCatching {
                            client.revokeAccess(
                                RevokeAccessRequest.Builder()
                                    .setAccount(Account(email, "com.google"))
                                    .setScopes(GOOGLE_SCOPES)
                                    .build()
                            ).awaitTask()
                        }
                    }
                }
                if (token.isNotBlank()) {
                    withTimeoutOrNull(3_000L) {
                        runCatching {
                            client.clearToken(ClearTokenRequest.Builder().setToken(token).build()).awaitTask()
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Diagnostics / helpers
    // ---------------------------------------------------------------------

    /** SHA-1 of the signing certificate, used only to help diagnose OAuth client setup errors. */
    @Suppress("DEPRECATION")
    fun signingCertificateSha1(context: Context): String {
        return try {
            val pm = context.packageManager
            val pkg = context.packageName
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) {
                        signingInfo.apkContentsSigners.toList()
                    } else {
                        signingInfo.signingCertificateHistory.toList()
                    }
                } else {
                    emptyList()
                }
            } else {
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures?.toList().orEmpty()
            }
            val first = signatures.firstOrNull() ?: return ""
            val digest = MessageDigest.getInstance("SHA-1").digest(first.toByteArray())
            digest.joinToString(":") { "%02X".format(it.toInt() and 0xFF) }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun configurationError(context: Context): String {
        val sha1 = signingCertificateSha1(context)
        return buildString {
            append("Google Sign-In isn't configured for this build. In Google Cloud Console, enable the Generative Language API, configure the OAuth consent screen, and add an Android OAuth client for package ai.infinitysky.agent")
            if (sha1.isNotBlank()) append(" with signing SHA-1 $sha1")
            append(". Then try again.")
        }
    }

    private fun failureFor(t: Throwable, context: Context): GoogleAuthOutcome.Failure {
        val code = (t as? ApiException)?.statusCode
        val raw = t.message.orEmpty()
        val message = when {
            code == STATUS_CANCELED || code == 12501 || raw.contains("cancel", ignoreCase = true) ||
                raw.contains("12501") -> "Google sign-in was canceled."
            code == STATUS_DEVELOPER_ERROR || code == 10 -> configurationError(context)
            code == STATUS_NETWORK_ERROR || code == 7 ->
                "Network error during Google Sign-In. Check your connection and try again."
            code == 12500 -> "Google Sign-In failed. Make sure Google Play Services is updated and try again."
            else -> "Google Sign-In failed" +
                if (raw.isNotBlank()) ": ${raw.take(160)}" else ". Please try again."
        }
        return GoogleAuthOutcome.Failure(message, code)
    }

    private const val STATUS_NETWORK_ERROR = 7
    private const val STATUS_DEVELOPER_ERROR = 10
    private const val STATUS_CANCELED = 16

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnCompleteListener { task ->
            if (!cont.isActive) return@addOnCompleteListener
            if (task.isCanceled) {
                cont.resumeWith(Result.failure(IllegalStateException("Google authorization was canceled.")))
            } else {
                val error = task.exception
                if (error != null) {
                    cont.resumeWith(Result.failure(error))
                } else {
                    cont.resumeWith(Result.success(task.result))
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Test hooks (in-memory only)
    // ---------------------------------------------------------------------

    internal fun primeTokenForTest(token: String, validForMs: Long = TOKEN_LIFETIME_MS) {
        synchronized(refreshLock) {
            tokenIssuedAtMs = System.currentTimeMillis()
            tokenExpiresAtMs = tokenIssuedAtMs + validForMs
            cachedToken = token
            needsReconnectFlag = false
        }
    }

    internal fun resetForTest() {
        synchronized(refreshLock) {
            cachedToken = ""
            tokenIssuedAtMs = 0L
            tokenExpiresAtMs = 0L
            needsReconnectFlag = false
            refreshInFlight.set(false)
        }
    }
}
