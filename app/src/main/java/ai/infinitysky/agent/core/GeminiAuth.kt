package ai.infinitysky.agent.core

import ai.infinitysky.agent.BuildConfig
import java.net.HttpURLConnection

/**
 * OAuth 2.0 bearer authentication helper for Gemini Developer API requests.
 *
 * Access tokens are short-lived Google OAuth tokens obtained through
 * [GoogleAuthManager] (Google Identity Services AuthorizationClient). No Gemini
 * API key is ever read from user input or persisted by the app.
 */
object GeminiAuth {
    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_USER_PROJECT = "x-goog-user-project"

    fun cleanToken(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.equals("Bearer", ignoreCase = true) -> ""
            trimmed.startsWith("Bearer ", ignoreCase = true) -> trimmed.substring(7).trim()
            else -> trimmed
        }
    }

    fun authorizationValue(rawToken: String): String? {
        val clean = cleanToken(rawToken)
        return if (clean.isEmpty()) null else "Bearer $clean"
    }

    fun userProjectId(): String = BuildConfig.GOOGLE_CLOUD_PROJECT_ID.trim()

    fun headers(rawToken: String): Map<String, String> = buildMap {
        authorizationValue(rawToken)?.let { put(HEADER_AUTHORIZATION, it) }
        val project = userProjectId()
        if (project.isNotEmpty()) put(HEADER_USER_PROJECT, project)
    }

    /** Applies `Authorization: Bearer` and (when configured) `x-goog-user-project`. */
    fun apply(conn: HttpURLConnection, rawToken: String) {
        val clean = cleanToken(rawToken)
        if (clean.isNotEmpty()) {
            conn.setRequestProperty(HEADER_AUTHORIZATION, "Bearer $clean")
        }
        val project = userProjectId()
        if (project.isNotEmpty()) {
            conn.setRequestProperty(HEADER_USER_PROJECT, project)
        }
    }
}
