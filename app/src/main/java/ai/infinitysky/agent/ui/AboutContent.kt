package ai.infinitysky.agent.ui

import ai.infinitysky.agent.BuildConfig
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.browser.customtabs.CustomTabsIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Single source of truth for the About & Developer Information section.
 * Installed version and build number always come from [BuildConfig], never hardcoded.
 */
object AboutInfo {
    const val APP_NAME = "Infinity Sky"
    const val DEVELOPER_NAME = "Arepally Jashwanth"
    const val TAGLINE = "Innovation Beyond Limits"
    const val BRAND = "Infinity Sky"
    const val ROLE = "Developer & Creator"
    const val PROJECT_TYPE = "Independent Project"
    const val INSPIRATION = "OpenAI SkyDive"
    const val COPYRIGHT = "© 2026 Infinity Sky. All Rights Reserved."
    const val ABOUT_DESCRIPTION =
        "Infinity Sky is an independently developed application focused on bringing innovative AI-powered experiences and modern technology together."
    const val CREDITS =
        "Inspired by the concepts and experience of OpenAI SkyDive. Independently designed and developed by Arepally Jashwanth."
    const val INDEPENDENCE_DISCLAIMER =
        "OpenAI SkyDive is referenced for inspiration only. Infinity Sky is an independent project and is not affiliated with, endorsed by, sponsored by, or partnered with OpenAI."

    const val GITHUB_LABEL = "GitHub Profile"
    const val GITHUB_USERNAME = "AREPALLYJASHWANTH"
    const val GITHUB_URL = "https://github.com/AREPALLYJASHWANTH/"

    const val YOUTUBE_LABEL = "YouTube Channel"
    const val YOUTUBE_CHANNEL = "InfinityCodeLabOfficial"
    const val YOUTUBE_URL = "https://www.youtube.com/@InfinityCodeLabOfficial"
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    const val REPOSITORY_URL = "https://github.com/JASHWANTH44R/infinity-sky"
    const val ISSUES_URL = "https://github.com/JASHWANTH44R/infinity-sky/issues"
    const val NEW_ISSUE_URL = "https://github.com/JASHWANTH44R/infinity-sky/issues/new"
    const val RELEASES_PAGE_URL = "https://github.com/JASHWANTH44R/infinity-sky/releases"
    const val RELEASES_API_URL =
        "https://api.github.com/repos/JASHWANTH44R/infinity-sky/releases?per_page=10"
    const val TAGS_API_URL =
        "https://api.github.com/repos/JASHWANTH44R/infinity-sky/tags?per_page=20"

    val installedVersionLabel: String
        get() = "Version ${BuildConfig.VERSION_NAME} | Build ${BuildConfig.VERSION_CODE}"

    fun shareText(): String =
        "$APP_NAME — $TAGLINE\n$ABOUT_DESCRIPTION\n\n$REPOSITORY_URL"
}

/** Runtime device + build metadata shown in the App Information card. */
data class AboutDeviceInfo(
    val versionName: String,
    val versionCode: Int,
    val androidRelease: String,
    val sdkInt: Int,
    val manufacturer: String,
    val model: String,
    val packageName: String,
    val buildType: String,
    val flavor: String
) {
    val versionLabel: String get() = "Version $versionName | Build $versionCode"
    val platformLabel: String get() = "Android $androidRelease (API $sdkInt)"
    val deviceLabel: String
        get() = when {
            model.isBlank() -> manufacturer
            manufacturer.isBlank() || model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
    val buildLabel: String
        get() = listOf(buildType, flavor)
            .filter { it.isNotBlank() }
            .joinToString(" · ") { token ->
                when (token.lowercase(Locale.ROOT)) {
                    "debug" -> "Debug"
                    "release" -> "Release"
                    "sideload" -> "Sideload"
                    "playstore" -> "Play Store"
                    "voicelite" -> "Voice Lite"
                    else -> token.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                }
            }

    val fullVersionInfo: String
        get() = "${AboutInfo.APP_NAME} $versionName (Build $versionCode) • $platformLabel • $deviceLabel"

    /** Plain-text block appended to feedback when diagnostics are enabled. */
    val feedbackDiagnostics: String
        get() = buildString {
            appendLine("App: ${AboutInfo.APP_NAME} $versionName (Build $versionCode, $buildType)")
            appendLine("Platform: $platformLabel")
            appendLine("Device: $deviceLabel")
            append("Package: $packageName")
        }
}

fun readAboutDeviceInfo(context: Context): AboutDeviceInfo {
    fun titleCase(raw: String?): String =
        raw.orEmpty().trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

    val manufacturer = titleCase(Build.MANUFACTURER)
    val model = Build.MODEL.orEmpty().trim()
    return AboutDeviceInfo(
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        androidRelease = Build.VERSION.RELEASE?.takeIf { it.isNotBlank() } ?: "Unknown",
        sdkInt = Build.VERSION.SDK_INT,
        manufacturer = manufacturer,
        model = model,
        packageName = context.packageName,
        buildType = BuildConfig.BUILD_TYPE,
        flavor = BuildConfig.FLAVOR
    )
}

/** In-screen destinations reachable from the About landing page. */
enum class AboutDestination(val title: String) {
    HOME("About"),
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    LICENSES("Open-source Licenses"),
    SUPPORT("Contact Support"),
    FEEDBACK("Send Feedback"),
    VERSION_HISTORY("App Version History"),
    UPDATES("Check for Updates");

    companion object {
        fun fromName(raw: String?): AboutDestination =
            entries.firstOrNull { it.name == raw } ?: HOME
    }
}

data class AboutLicenseEntry(
    val name: String,
    val owner: String,
    val license: String,
    val description: String,
    val url: String? = null
)

object AboutLicenses {
    val entries: List<AboutLicenseEntry> = listOf(
        AboutLicenseEntry(
            name = "Kotlin, Coroutines & kotlinx.serialization",
            owner = "JetBrains",
            license = "Apache License 2.0",
            description = "Language runtime, asynchronous coroutines and JSON serialization.",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        ),
        AboutLicenseEntry(
            name = "AndroidX Core, Lifecycle & Activity",
            owner = "The Android Open Source Project",
            license = "Apache License 2.0",
            description = "Android compatibility, lifecycle-aware components and Compose activity integration.",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        ),
        AboutLicenseEntry(
            name = "Jetpack Compose",
            owner = "The Android Open Source Project",
            license = "Apache License 2.0",
            description = "Declarative UI toolkit, Material 3 components and Material Icons Extended.",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        ),
        AboutLicenseEntry(
            name = "AndroidX Browser (Custom Tabs)",
            owner = "The Android Open Source Project",
            license = "Apache License 2.0",
            description = "Opens external links in a fast, customized in-app browser tab.",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        ),
        AboutLicenseEntry(
            name = "Google AI Edge LiteRT-LM",
            owner = "Google LLC",
            license = "Apache License 2.0",
            description = "On-device large language model inference engine.",
            url = "https://github.com/google-ai-edge/LiteRT-LM"
        ),
        AboutLicenseEntry(
            name = "Google ML Kit",
            owner = "Google LLC",
            license = "Google APIs Terms of Service",
            description = "On-device text recognition (Latin & Devanagari) and subject segmentation.",
            url = "https://developers.google.com/ml-kit/terms"
        ),
        AboutLicenseEntry(
            name = "Bundled fonts",
            owner = "The Manrope, Montserrat, Playfair Display, Noto, Space Mono, Space Grotesk & Tomorrow project authors",
            license = "SIL Open Font License 1.1",
            description = "Manrope, Montserrat, Playfair Display, Noto Sans Devanagari, Space Mono, Space Grotesk and Tomorrow.",
            url = "https://openfontlicense.org"
        )
    )
}

data class AboutVersionEntry(
    val version: String,
    val headline: String,
    val highlights: List<String>
)

object AboutVersions {
    val entries: List<AboutVersionEntry> = listOf(
        AboutVersionEntry(
            version = "4.7.0",
            headline = "Google Sign-In for Gemini",
            highlights = listOf(
                "Gemini now authenticates with your Google account — no pasted Gemini API keys to manage or store.",
                "Short-lived OAuth access tokens stay in memory, with one-tap connect, switch account, reconnect and disconnect.",
                "Bearer OAuth auth across Gemini chat, Live voice, transcription, TTS, vision and grounded research.",
                "Existing pasted Gemini keys are purged on startup while optional Cartesia, OpenRouter and Groq keys remain supported."
            )
        ),
        AboutVersionEntry(
            version = "4.6.5",
            headline = "Release refresh & verification",
            highlights = listOf(
                "Maintenance release with the Material 3 redesign, new Infinity Sky logo and automation feature set from 4.6.4.",
                "Rebuilt and verified by the GitHub Actions release workflow with 16 KB alignment and APK signature checks.",
                "Refreshed version history and release documentation for 4.6.5."
            )
        ),
        AboutVersionEntry(
            version = "4.6.4",
            headline = "Material 3 redesign & new Infinity Sky logo",
            highlights = listOf(
                "New Infinity Sky cloud-infinity launcher icon, themed monochrome icon, notification glyph and About emblem.",
                "Full Material 3 typography, shape and color-role foundation with System, Light and Dark appearance settings.",
                "Material 3 controls across chat, macros, live calls, permissions, settings and onboarding.",
                "Macros promoted to a top-level home tab with wrapping palette, font and model pickers."
            )
        ),
        AboutVersionEntry(
            version = "4.6.3",
            headline = "Permission experience & Android 13–16 hardening",
            highlights = listOf(
                "Added the 3-step Restricted Settings unlock helper for Screen Control.",
                "Permanently denied runtime permissions now open App info → Permissions with clear guidance.",
                "Added Android 14+ Selected Photos access for photo-based tools.",
                "Refreshed installation guidance and APK naming across the app."
            )
        ),
        AboutVersionEntry(
            version = "4.6.0 – 4.6.2",
            headline = "Faster screen actions, six 3D companions & voice stability",
            highlights = listOf(
                "3×–5× faster screen taps and replies with reused Accessibility trees and tighter timing.",
                "Six Blender Cycles 3D companions: aura, winged_visor, aero, nova, lumi and pulse.",
                "Universal zero-hardcoding voice tap with cross-script matching and phonetic tolerance.",
                "Gemini Live reliability: turn-stall watchdog, HTTP 429 fallback, memory restore and SQLite WAL fixes."
            )
        ),
        AboutVersionEntry(
            version = "3.6",
            headline = "Full automation build & Play-safe distribution notes",
            highlights = listOf(
                "Guided setup for Google Sign-In, AntiGem connection, permissions and Screen Control.",
                "Clarified update and signing behavior for file-installed builds.",
                "Documented the Play Store bundle alongside the full sideload build."
            )
        ),
        AboutVersionEntry(
            version = "3.0.0",
            headline = "Streaming hybrid brain, visual ink & Play-safe 64-bit build",
            highlights = listOf(
                "Streaming Hybrid Brain over SSE for Google AI Studio, OpenRouter, Groq and local models.",
                "Cross-script English/Hindi matcher with normalized tap grounding.",
                "Contrast-safe 3-pass visual ink, numbered badges and Safety Floor approval tokens.",
                "Play Store compliance improvements with 64-bit / 16 KB alignment readiness."
            )
        ),
        AboutVersionEntry(
            version = "2.0.0",
            headline = "Reliability overhaul & zero-cost expansion",
            highlights = listOf(
                "Fixed stop-phrase hijacking, volume/brightness arguments and media controls.",
                "Added sensitive-tool confirmation flow and the portable AntiGem bridge.",
                "Offline intent ordering, missing system panels and Android 14/15 hardening.",
                "Floating HUD quick actions, Macro Studio, bilingual OCR, flashlight, alarms and Notification Reader."
            )
        )
    )

    /**
     * Whether a version-history entry covers [installedVersion]. Entries are either a single
     * version (e.g. "4.6.3") or an inclusive range written with an en dash ("4.6.0 – 4.6.2").
     */
    fun matchesInstalled(entryVersion: String, installedVersion: String): Boolean {
        val bounds = entryVersion.split('–').map { it.trim() }.filter { it.isNotEmpty() }
        return if (bounds.size == 2) {
            AboutUpdateChecker.compareVersions(installedVersion, bounds[0]) >= 0 &&
                AboutUpdateChecker.compareVersions(installedVersion, bounds[1]) <= 0
        } else {
            AboutUpdateChecker.compareVersions(entryVersion, installedVersion) == 0
        }
    }

    /** Entry that corresponds to the build that is actually installed, when listed. */
    fun currentEntry(): AboutVersionEntry? =
        entries.firstOrNull { matchesInstalled(it.version, BuildConfig.VERSION_NAME) }
}

data class AboutLegalSection(val heading: String, val body: String)

object AboutLegalTexts {
    val privacyIntro: String =
        "This policy explains how Infinity Sky ${BuildConfig.VERSION_NAME} handles information. Infinity Sky is an independent project developed by Arepally Jashwanth and is not affiliated with, endorsed by, or sponsored by OpenAI."

    val privacySections: List<AboutLegalSection> = listOf(
        AboutLegalSection(
            "Voice, chat and microphone",
            "When you start a voice or chat session, Infinity Sky processes your messages and microphone audio to understand your request and speak replies. Live calls can continue while you use other apps until you mute or end the call. You can revoke microphone access at any time in Android Settings."
        ),
        AboutLegalSection(
            "Cloud providers and on-device models",
            "The features you choose determine which providers receive data. When you configure an online AI provider such as Google Gemini, relevant audio, text, conversation context or selected images are sent to that provider to generate a response. Optional speech, search and model-download services receive only the data needed for that feature. On-device models run locally on your phone. Each third-party provider applies its own privacy policy and retention rules."
        ),
        AboutLegalSection(
            "Screen, notifications and device actions",
            "If you enable Screen Control, Notification Access, Contacts, Phone or SMS features, Infinity Sky uses those permissions only to carry out commands you request, such as reading interface text, tapping controls, summarizing notifications or drafting a message. Sensitive actions require your confirmation. You can turn these features off in Android Settings."
        ),
        AboutLegalSection(
            "Share sheet, files and links",
            "When you share text, links or photos to Infinity Sky, or open a link through the app, the selected content is used for the feature you requested. Photos sent for cloud image processing are transmitted to the provider you configured. Files you export remain on your device or are shared only with the destination you choose."
        ),
        AboutLegalSection(
            "Paired assistants and local bridge",
            "The optional local MCP bridge lets a paired assistant, such as AntiGem, send requests and use available tools. Pairing information and tokens can grant access to that bridge, so keep them private. You can stop the bridge or rotate its token at any time in the app."
        ),
        AboutLegalSection(
            "Data stored on your device",
            "Preferences, conversation history, saved memories, automation settings and content flags are stored locally on your phone. Sensitive credentials such as API keys and pairing tokens are protected with Android Keystore when available. Automatic Android backups are disabled for Infinity Sky."
        ),
        AboutLegalSection(
            "Your choices and deletion",
            "You can clear chat history, remove memories, revoke permissions or delete local data by clearing Infinity Sky's storage or uninstalling the app. To delete data already sent to a third-party provider, use that provider's privacy controls."
        ),
        AboutLegalSection(
            "Updates and contact",
            "This policy may be updated as Infinity Sky changes. The current version is always available from the About screen. Privacy questions can be raised through the developer's GitHub profile or the project issue tracker listed under Contact Support."
        )
    )

    val termsSections: List<AboutLegalSection> = listOf(
        AboutLegalSection(
            "Acceptance",
            "By installing or using Infinity Sky, you agree to these Terms & Conditions. Infinity Sky is an independent project created and maintained by Arepally Jashwanth."
        ),
        AboutLegalSection(
            "Independent project & no affiliation",
            "Infinity Sky is inspired by the concepts and experience of OpenAI SkyDive, but it is an independent product. OpenAI SkyDive is referenced for inspiration only. Infinity Sky is not affiliated with, endorsed by, sponsored by, or partnered with OpenAI, and no OpenAI code, branding or assets are included."
        ),
        AboutLegalSection(
            "Licence to use",
            "You may use Infinity Sky for personal, lawful purposes. Open-source components included with the app remain under their respective licences listed under Open-source Licenses. You may not redistribute modified versions in a way that misrepresents their origin or violates applicable law."
        ),
        AboutLegalSection(
            "AI outputs and user responsibility",
            "Infinity Sky uses AI and automation that can make mistakes. Answers, summaries, translations and suggested actions may be inaccurate or incomplete. Review important information and confirm sensitive actions such as messages, calls, purchases or deletions. You are responsible for how you use the app and for complying with the terms of other apps and services you interact with."
        ),
        AboutLegalSection(
            "Third-party services",
            "Features that connect to third-party AI providers, speech services, model repositories, websites or paired assistants are subject to those providers' terms and policies. You are responsible for any API keys or accounts you configure and for any charges they may incur."
        ),
        AboutLegalSection(
            "Acceptable use",
            "Do not use Infinity Sky to break the law, harm others, bypass security controls, or violate the rights of others. Do not use automation features in ways that breach the terms of another application or service."
        ),
        AboutLegalSection(
            "Availability and changes",
            "Features may be added, changed or removed over time. The app is provided on an \"as is\" and \"as available\" basis without warranties of any kind to the extent permitted by law."
        ),
        AboutLegalSection(
            "Limitation of liability",
            "To the maximum extent permitted by law, the developer is not liable for indirect, incidental or consequential damages, loss of data, or losses arising from reliance on AI outputs or use of the app."
        ),
        AboutLegalSection(
            "Intellectual property",
            "The Infinity Sky name, design, logo and original content belong to their respective creator. Third-party names, trademarks and open-source components belong to their respective owners. OpenAI and OpenAI SkyDive are referenced solely for inspiration and credit."
        ),
        AboutLegalSection(
            "Contact",
            "For questions about these terms, use Contact Support to reach the developer through GitHub. Updates to these terms are reflected in new app versions."
        )
    )
}

data class AboutRelease(val tag: String, val url: String?)

enum class AboutUpdateStatus {
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    NO_RELEASES,
    ERROR
}

data class AboutUpdateResult(
    val status: AboutUpdateStatus,
    val latestVersion: String?,
    val releaseUrl: String?,
    val message: String
)

/**
 * Real update check against the public GitHub repository for Infinity Sky.
 * Uses the Releases API first and falls back to repository tags when no release is published.
 */
object AboutUpdateChecker {
    fun normalizeVersion(raw: String): List<Int> {
        val core = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .substringBefore(' ')
        if (core.isEmpty()) return emptyList()
        return core.split('.').map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
    }

    fun compareVersions(a: String, b: String): Int {
        val pa = normalizeVersion(a)
        val pb = normalizeVersion(b)
        if (pa.isEmpty() && pb.isEmpty()) return 0
        val count = maxOf(pa.size, pb.size)
        for (i in 0 until count) {
            val x = pa.getOrElse(i) { 0 }
            val y = pb.getOrElse(i) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }

    fun isRemoteNewer(remoteVersion: String, installedVersion: String): Boolean =
        compareVersions(remoteVersion, installedVersion) > 0

    fun parseLatestRelease(json: String): AboutRelease? = runCatching {
        Json.parseToJsonElement(json).jsonArray.firstNotNullOfOrNull { item ->
            val obj = item.jsonObject
            val draft = obj["draft"]?.jsonPrimitive?.booleanOrNull == true
            val prerelease = obj["prerelease"]?.jsonPrimitive?.booleanOrNull == true
            if (draft || prerelease) return@firstNotNullOfOrNull null
            val tag = obj["tag_name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (tag.isBlank()) return@firstNotNullOfOrNull null
            val url = obj["html_url"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
            AboutRelease(tag, url)
        }
    }.getOrNull()

    fun parseLatestTag(json: String): String? = runCatching {
        val tags = Json.parseToJsonElement(json).jsonArray.mapNotNull { item ->
            item.jsonObject["name"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
        }
        // GitHub's tags endpoint does not guarantee version ordering, so pick the highest
        // semantic version. Ties keep the first tag returned by the API.
        tags.reduceOrNull { best, candidate ->
            if (compareVersions(candidate, best) > 0) candidate else best
        }
    }.getOrNull()

    suspend fun checkForUpdates(
        installedVersion: String = BuildConfig.VERSION_NAME,
        fetch: (String) -> String? = { fetchJson(it) }
    ): AboutUpdateResult = withContext(Dispatchers.IO) {
        val releasesBody = fetch(AboutInfo.RELEASES_API_URL)
            ?: return@withContext AboutUpdateResult(
                status = AboutUpdateStatus.ERROR,
                latestVersion = null,
                releaseUrl = null,
                message = "Couldn't reach GitHub. Check your internet connection and try again."
            )

        val release = parseLatestRelease(releasesBody)
        val latest: AboutRelease? = if (release != null) {
            release
        } else {
            val tagsBody = fetch(AboutInfo.TAGS_API_URL)
                ?: return@withContext AboutUpdateResult(
                    status = AboutUpdateStatus.ERROR,
                    latestVersion = null,
                    releaseUrl = null,
                    message = "Couldn't reach GitHub. Check your internet connection and try again."
                )
            parseLatestTag(tagsBody)?.let { AboutRelease(it, null) }
        }

        val installedBuild = "v$installedVersion (Build ${BuildConfig.VERSION_CODE})"
        when {
            latest == null -> AboutUpdateResult(
                status = AboutUpdateStatus.NO_RELEASES,
                latestVersion = null,
                releaseUrl = AboutInfo.REPOSITORY_URL,
                message = "No published releases or tags were found on GitHub yet. You're running $installedBuild."
            )
            isRemoteNewer(latest.tag, installedVersion) -> AboutUpdateResult(
                status = AboutUpdateStatus.UPDATE_AVAILABLE,
                latestVersion = latest.tag,
                releaseUrl = latest.url ?: AboutInfo.RELEASES_PAGE_URL,
                message = "Version ${latest.tag} is available on GitHub. You're running $installedBuild."
            )
            else -> AboutUpdateResult(
                status = AboutUpdateStatus.UP_TO_DATE,
                latestVersion = latest.tag,
                releaseUrl = latest.url ?: AboutInfo.REPOSITORY_URL,
                message = "You're up to date. Installed $installedBuild is the latest version found."
            )
        }
    }

    private fun fetchJson(url: String): String? {
        val connection = try {
            (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "InfinitySky-Android/${BuildConfig.VERSION_NAME}")
            }
        } catch (_: Throwable) {
            return null
        }
        return try {
            if (connection.responseCode !in 200..299) {
                null
            } else {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { connection.disconnect() }
        }
    }
}

/** Builds the real GitHub issue URL used by the feedback composer. */
fun buildGitHubFeedbackUrl(title: String, body: String): String {
    val encodedTitle = URLEncoder.encode(title, "UTF-8").replace("+", "%20")
    val encodedBody = URLEncoder.encode(body, "UTF-8").replace("+", "%20")
    return "${AboutInfo.NEW_ISSUE_URL}?title=$encodedTitle&body=$encodedBody"
}

/**
 * Opens links in Android Custom Tabs when a browser supports them, then falls back to any
 * installed app that can handle the URL, and finally copies the link to the clipboard so a
 * tap never fails silently.
 */
object AboutLinkOpener {
    fun openUrl(context: Context, url: String): Boolean {
        val clean = url.trim()
        if (clean.isBlank()) return false

        val customTabOpened = runCatching {
            val customTabs = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setUrlBarHidingEnabled(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                .build()
            customTabs.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            customTabs.launchUrl(context, Uri.parse(clean))
            true
        }.getOrDefault(false)
        if (customTabOpened) return true

        val viewOpened = runCatching {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (viewIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(viewIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (viewOpened) return true

        copyToClipboard(context, "Infinity Sky link", clean)
        return false
    }

    /** Prefers the installed YouTube app, then falls back to Custom Tabs / browser. */
    fun openYouTube(context: Context, url: String = AboutInfo.YOUTUBE_URL): Boolean {
        val clean = url.trim()
        if (clean.isBlank()) return false
        val appOpened = runCatching {
            val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                setPackage(AboutInfo.YOUTUBE_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (appIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(appIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (appOpened) return true
        return openUrl(context, clean)
    }

    fun openFeedbackIssue(context: Context, title: String, body: String): Boolean =
        openUrl(context, buildGitHubFeedbackUrl(title, body))

    fun shareText(context: Context, text: String, chooserTitle: String): Boolean = runCatching {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, chooserTitle)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
        true
    }.getOrElse {
        copyToClipboard(context, chooserTitle, text)
        false
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return
            manager.setPrimaryClip(ClipData.newPlainText(label, text))
        }
    }
}
