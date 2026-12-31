package ai.infinitysky.agent.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import ai.infinitysky.agent.core.AgentPrefs
import ai.infinitysky.agent.core.GoogleAuthManager
import ai.infinitysky.agent.core.GoogleAuthOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Actions returned by [rememberGoogleAuthFlow]. */
class GoogleAuthFlow(
    val busy: Boolean,
    /** First sign-in (shows the account chooser when no account is stored yet). */
    val signIn: () -> Unit,
    /** Always shows the Google account chooser so the user can pick another account. */
    val switchAccount: () -> Unit,
    /** Reuses the stored account; triggers silent refresh or a consent screen if needed. */
    val reconnect: () -> Unit
)

/**
 * Compose bridge for Google Identity Services authorization.
 *
 * Handles the three-step OAuth flow:
 *  1. `GoogleAuthManager.authorize(...)` using the stored account (or account chooser).
 *  2. Launching the consent `PendingIntent` returned as `NeedsResolution`.
 *  3. Completing with `getAuthorizationResultFromIntent(...)` and (optionally) verifying
 *     that the token can actually call the Gemini Developer API.
 *
 * Every terminal path delivers exactly one [GoogleAuthOutcome] on the main thread.
 */
@Composable
fun rememberGoogleAuthFlow(
    verifyGemini: Boolean = true,
    onResult: (GoogleAuthOutcome) -> Unit
): GoogleAuthFlow {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val latestOnResult by rememberUpdatedState(onResult)
    val latestVerify by rememberUpdatedState(verifyGemini)

    fun finish(outcome: GoogleAuthOutcome) {
        busy = false
        latestOnResult(outcome)
    }

    suspend fun verifyIfNeeded(outcome: GoogleAuthOutcome): GoogleAuthOutcome {
        if (outcome !is GoogleAuthOutcome.Success || !latestVerify) return outcome
        val error = withContext(Dispatchers.IO) {
            runCatching { GoogleAuthManager.verifyGeminiAccess(outcome.accessToken) }
                .getOrElse { it.message ?: "Couldn't verify Gemini API access. Please try again." }
        }
        return if (error == null) outcome else GoogleAuthOutcome.Failure(error, 403)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        if (activityResult.resultCode != Activity.RESULT_OK) {
            finish(GoogleAuthOutcome.Failure("Google sign-in was canceled.", 16))
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val outcome = runCatching {
                val completed = GoogleAuthManager.completeAuthorization(context, activityResult.data)
                if (completed is GoogleAuthOutcome.NeedsResolution) {
                    GoogleAuthOutcome.Failure(
                        "Google needs one more permission step. Tap Continue with Google again.",
                        403
                    )
                } else {
                    completed
                }
            }.getOrElse {
                GoogleAuthOutcome.Failure(it.message ?: "Google sign-in failed. Please try again.")
            }
            finish(verifyIfNeeded(outcome))
        }
    }

    fun start(selectAccount: Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            val first = runCatching {
                GoogleAuthManager.authorize(context, selectAccount = selectAccount)
            }.getOrElse {
                GoogleAuthOutcome.Failure(it.message ?: "Google sign-in failed. Please try again.")
            }
            when (first) {
                is GoogleAuthOutcome.NeedsResolution -> {
                    val request = IntentSenderRequest.Builder(first.pendingIntent.intentSender).build()
                    runCatching { launcher.launch(request) }.onFailure {
                        finish(
                            GoogleAuthOutcome.Failure(
                                "Couldn't open Google Sign-In. Please try again.",
                                null
                            )
                        )
                    }
                }
                is GoogleAuthOutcome.Success -> finish(verifyIfNeeded(first))
                is GoogleAuthOutcome.Failure -> finish(first)
            }
        }
    }

    return GoogleAuthFlow(
        busy = busy,
        signIn = { start(selectAccount = !AgentPrefs.isGoogleAccountConnected(context)) },
        switchAccount = { start(selectAccount = true) },
        reconnect = { start(selectAccount = false) }
    )
}
