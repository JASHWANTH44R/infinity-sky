package ai.infinitysky.agent

import ai.infinitysky.agent.ui.AboutDestination
import ai.infinitysky.agent.ui.AboutDeviceInfo
import ai.infinitysky.agent.ui.AboutInfo
import ai.infinitysky.agent.ui.AboutLegalTexts
import ai.infinitysky.agent.ui.AboutLicenses
import ai.infinitysky.agent.ui.AboutUpdateChecker
import ai.infinitysky.agent.ui.AboutUpdateResult
import ai.infinitysky.agent.ui.AboutUpdateStatus
import ai.infinitysky.agent.ui.AboutVersions
import ai.infinitysky.agent.ui.PrefPage
import ai.infinitysky.agent.ui.buildGitHubFeedbackUrl
import ai.infinitysky.agent.ui.mainPages
import ai.infinitysky.agent.ui.searchPages
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutInfinitySkyTest {

    @Test fun brandingAndCreditCopyIsExact() {
        assertEquals("Infinity Sky", AboutInfo.APP_NAME)
        assertEquals("Arepally Jashwanth", AboutInfo.DEVELOPER_NAME)
        assertEquals("Innovation Beyond Limits", AboutInfo.TAGLINE)
        assertEquals("Independent Project", AboutInfo.PROJECT_TYPE)
        assertEquals("OpenAI SkyDive", AboutInfo.INSPIRATION)
        assertEquals("© 2026 Infinity Sky. All Rights Reserved.", AboutInfo.COPYRIGHT)
        assertEquals(
            "Infinity Sky is an independently developed application focused on bringing innovative AI-powered experiences and modern technology together.",
            AboutInfo.ABOUT_DESCRIPTION
        )
        assertEquals(
            "Inspired by the concepts and experience of OpenAI SkyDive. Independently designed and developed by Arepally Jashwanth.",
            AboutInfo.CREDITS
        )
        assertTrue(AboutInfo.INDEPENDENCE_DISCLAIMER.contains("not affiliated", ignoreCase = true))
        assertTrue(AboutInfo.INDEPENDENCE_DISCLAIMER.contains("endorsed", ignoreCase = true))
        assertTrue(AboutInfo.INDEPENDENCE_DISCLAIMER.contains("OpenAI", ignoreCase = true))
    }

    @Test fun socialDestinationsAreRealAndOfficial() {
        assertEquals("GitHub Profile", AboutInfo.GITHUB_LABEL)
        assertEquals("AREPALLYJASHWANTH", AboutInfo.GITHUB_USERNAME)
        assertEquals("https://github.com/AREPALLYJASHWANTH/", AboutInfo.GITHUB_URL)
        assertEquals("YouTube Channel", AboutInfo.YOUTUBE_LABEL)
        assertEquals("InfinityCodeLabOfficial", AboutInfo.YOUTUBE_CHANNEL)
        assertEquals("https://www.youtube.com/@InfinityCodeLabOfficial", AboutInfo.YOUTUBE_URL)
        assertEquals("https://github.com/JASHWANTH44R/infinity-sky", AboutInfo.REPOSITORY_URL)
        assertEquals("https://github.com/JASHWANTH44R/infinity-sky/issues", AboutInfo.ISSUES_URL)
        assertEquals("https://github.com/JASHWANTH44R/infinity-sky/issues/new", AboutInfo.NEW_ISSUE_URL)
        assertTrue(AboutInfo.RELEASES_API_URL.startsWith("https://api.github.com/repos/JASHWANTH44R/infinity-sky/releases"))
        assertTrue(AboutInfo.TAGS_API_URL.startsWith("https://api.github.com/repos/JASHWANTH44R/infinity-sky/tags"))

        val urls = listOf(
            AboutInfo.GITHUB_URL,
            AboutInfo.YOUTUBE_URL,
            AboutInfo.REPOSITORY_URL,
            AboutInfo.ISSUES_URL,
            AboutInfo.NEW_ISSUE_URL,
            AboutInfo.RELEASES_PAGE_URL,
            AboutInfo.RELEASES_API_URL,
            AboutInfo.TAGS_API_URL
        ) + AboutLicenses.entries.mapNotNull { it.url }
        urls.forEach { url ->
            assertTrue("Expected https URL: $url", url.startsWith("https://"))
            assertFalse("Placeholder-like URL found: $url", url.contains("example.com", ignoreCase = true))
            assertFalse("Placeholder-like URL found: $url", url.contains("your-", ignoreCase = true))
            assertFalse("Placeholder-like URL found: $url", url.contains("placeholder", ignoreCase = true))
            assertFalse("No mailto destinations allowed: $url", url.startsWith("mailto:"))
        }
    }

    @Test fun versionAndBuildComeFromBuildConfig() {
        assertEquals("Version ${BuildConfig.VERSION_NAME} | Build ${BuildConfig.VERSION_CODE}", AboutInfo.installedVersionLabel)
        val info = AboutDeviceInfo(
            versionName = "9.8.7",
            versionCode = 987,
            androidRelease = "16",
            sdkInt = 36,
            manufacturer = "Samsung",
            model = "SM-S918B",
            packageName = "ai.infinitysky.agent",
            buildType = "debug",
            flavor = "sideload"
        )
        assertEquals("Version 9.8.7 | Build 987", info.versionLabel)
        assertEquals("Android 16 (API 36)", info.platformLabel)
        assertEquals("Samsung SM-S918B", info.deviceLabel)
        assertEquals("Debug · Sideload", info.buildLabel)
        val diagnostics = info.feedbackDiagnostics
        assertTrue(diagnostics.contains("9.8.7"))
        assertTrue(diagnostics.contains("Build 987"))
        assertTrue(diagnostics.contains("Android 16"))
        assertTrue(diagnostics.contains("Samsung SM-S918B"))
        assertTrue(diagnostics.contains("ai.infinitysky.agent"))

        // A model that already starts with the manufacturer must not be duplicated.
        val duplicate = info.copy(model = "Samsung Galaxy S24")
        assertEquals("Samsung Galaxy S24", duplicate.deviceLabel)
    }

    @Test fun versionComparisonHandlesCommonFormats() {
        assertEquals(listOf(4, 6, 3), AboutUpdateChecker.normalizeVersion("v4.6.3"))
        assertEquals(listOf(4, 6, 3), AboutUpdateChecker.normalizeVersion(" 4.6.3-beta+2 "))
        assertTrue(AboutUpdateChecker.normalizeVersion("").isEmpty())
        assertEquals(0, AboutUpdateChecker.compareVersions("4.6.3", "v4.6.3"))
        assertEquals(0, AboutUpdateChecker.compareVersions("4.6.3", "4.6.3-rc1"))
        assertEquals(0, AboutUpdateChecker.compareVersions("4.6", "4.6.0"))
        assertTrue(AboutUpdateChecker.compareVersions("4.7.0", "4.6.3") > 0)
        assertTrue(AboutUpdateChecker.compareVersions("4.6.10", "4.6.3") > 0)
        assertTrue(AboutUpdateChecker.compareVersions("4.6.2", "4.6.3") < 0)
        assertTrue(AboutUpdateChecker.compareVersions("5", "4.9.9") > 0)
        assertTrue(AboutUpdateChecker.isRemoteNewer("v4.7.0", "4.6.3"))
        assertFalse(AboutUpdateChecker.isRemoteNewer("v4.6.3", "4.6.3"))
        assertFalse(AboutUpdateChecker.isRemoteNewer("v4.5.0", "4.6.3"))
    }

    @Test fun releaseParsingSkipsDraftsAndPrereleases() {
        val json = """
            [
              {"tag_name":"v5.0.0-beta","draft":false,"prerelease":true,"html_url":"https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v5.0.0-beta"},
              {"tag_name":"v4.9.0","draft":true,"prerelease":false,"html_url":"https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.9.0"},
              {"tag_name":" v4.7.0 ","draft":false,"prerelease":false,"html_url":"https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.7.0"}
            ]
        """.trimIndent()
        val release = AboutUpdateChecker.parseLatestRelease(json)
        assertNotNull(release)
        assertEquals("v4.7.0", release!!.tag)
        assertEquals("https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.7.0", release.url)
        assertNull(AboutUpdateChecker.parseLatestRelease("[]"))
        assertNull(AboutUpdateChecker.parseLatestRelease("not json"))
        assertNull(AboutUpdateChecker.parseLatestRelease("""[{"tag_name":"v1","draft":true}]"""))
        assertNull(AboutUpdateChecker.parseLatestTag("not json"))
        assertEquals("v4.8.0", AboutUpdateChecker.parseLatestTag("""[{"name":"v4.8.0"},{"name":"v4.7.0"}]"""))
        assertNull(AboutUpdateChecker.parseLatestTag("[]"))
    }

    @Test fun feedbackIssueUrlEncodesTitleAndBody() {
        val url = buildGitHubFeedbackUrl(
            title = "Bug report — Infinity Sky 4.6.3",
            body = "Line 1\nLine 2 & more"
        )
        assertTrue(url.startsWith(AboutInfo.NEW_ISSUE_URL + "?title="))
        assertTrue(url.contains("Bug%20report%20%E2%80%94%20Infinity%20Sky%204.6.3"))
        assertTrue(url.contains("%0ALine%202%20%26%20more"))
        assertFalse("Spaces must be %20, not +", url.contains("+"))
    }

    @Test fun licensesAndVersionHistoryAreSubstantive() {
        assertTrue(AboutLicenses.entries.size >= 5)
        AboutLicenses.entries.forEach { entry ->
            assertTrue(entry.name.isNotBlank())
            assertTrue(entry.owner.isNotBlank())
            assertTrue(entry.license.isNotBlank())
            assertTrue(entry.description.isNotBlank())
        }
        assertTrue(AboutVersions.entries.size >= 3)
        AboutVersions.entries.forEach { entry ->
            assertTrue(entry.version.isNotBlank())
            assertTrue(entry.headline.isNotBlank())
            assertTrue(entry.highlights.isNotEmpty())
            entry.highlights.forEach { assertTrue(it.isNotBlank()) }
        }
    }

    @Test fun legalCopyIsComplete() {
        assertTrue(AboutLegalTexts.privacyIntro.contains(BuildConfig.VERSION_NAME))
        assertTrue(AboutLegalTexts.privacyIntro.contains("Arepally Jashwanth"))
        assertTrue(AboutLegalTexts.privacySections.size >= 6)
        AboutLegalTexts.privacySections.forEach {
            assertTrue(it.heading.isNotBlank())
            assertTrue(it.body.length > 60)
        }
        assertTrue(AboutLegalTexts.termsSections.size >= 6)
        AboutLegalTexts.termsSections.forEach {
            assertTrue(it.heading.isNotBlank())
            assertTrue(it.body.length > 40)
        }
        val termsText = AboutLegalTexts.termsSections.joinToString(" ") { "${it.heading} ${it.body}" }
        assertTrue(termsText.contains("not affiliated", ignoreCase = true))
        assertTrue(termsText.contains("OpenAI SkyDive", ignoreCase = true))
    }

    @Test fun aboutEntryIsReachableFromSettingsSearch() {
        assertTrue(mainPages.contains(PrefPage.ABOUT))
        assertEquals(PrefPage.GUIDE, mainPages.last())
        assertTrue(searchPages("about developer").contains(PrefPage.ABOUT))
        assertTrue(searchPages("privacy policy").contains(PrefPage.ABOUT))
        assertTrue(searchPages("open source licenses").contains(PrefPage.ABOUT))
        assertTrue(searchPages("version history").contains(PrefPage.ABOUT))
        assertTrue(searchPages("check for updates").contains(PrefPage.ABOUT))
    }

    @Test fun updateResultDescribesOutcomesHonestly() {
        val upToDate = AboutUpdateResult(
            status = AboutUpdateStatus.UP_TO_DATE,
            latestVersion = "v4.6.3",
            releaseUrl = AboutInfo.REPOSITORY_URL,
            message = "You're up to date."
        )
        assertEquals(AboutUpdateStatus.UP_TO_DATE, upToDate.status)
        assertTrue(upToDate.message.contains("up to date"))

        val noReleases = AboutUpdateResult(
            status = AboutUpdateStatus.NO_RELEASES,
            latestVersion = null,
            releaseUrl = AboutInfo.REPOSITORY_URL,
            message = "No published releases or tags were found on GitHub yet."
        )
        assertNull(noReleases.latestVersion)
        assertTrue(noReleases.message.contains("No published releases"))
    }

    @Test fun versionRangeAndCurrentEntryMatchInstalledBuilds() {
        assertTrue(AboutVersions.matchesInstalled("4.6.0 – 4.6.2", "4.6.0"))
        assertTrue(AboutVersions.matchesInstalled("4.6.0 – 4.6.2", "4.6.1"))
        assertTrue(AboutVersions.matchesInstalled("4.6.0 – 4.6.2", "4.6.2"))
        assertFalse(AboutVersions.matchesInstalled("4.6.0 – 4.6.2", "4.6.3"))
        assertFalse(AboutVersions.matchesInstalled("4.6.0 – 4.6.2", "4.5.9"))
        assertTrue(AboutVersions.matchesInstalled("4.6.4", "v4.6.4"))
        assertTrue(AboutVersions.matchesInstalled("4.6.5", "v4.6.5"))
        assertFalse(AboutVersions.matchesInstalled("4.6.5", "4.6.4"))
        assertFalse(AboutVersions.matchesInstalled("4.6.4", "4.6.5"))
        assertEquals("4.7.0", AboutVersions.currentEntry()?.version)
    }

    @Test fun buildLabelIsHumanReadableForEveryFlavor() {
        val base = AboutDeviceInfo(
            versionName = "4.6.3",
            versionCode = 70,
            androidRelease = "16",
            sdkInt = 36,
            manufacturer = "Samsung",
            model = "SM-S918B",
            packageName = "ai.infinitysky.agent",
            buildType = "release",
            flavor = "playStore"
        )
        assertEquals("Release · Play Store", base.buildLabel)
        assertEquals("Release · Voice Lite", base.copy(flavor = "voiceLite").buildLabel)
        assertEquals("Debug · Sideload", base.copy(buildType = "debug", flavor = "sideload").buildLabel)
        assertEquals("Release", base.copy(flavor = "").buildLabel)
    }

    @Test fun tagParsingPicksHighestSemanticVersionRegardlessOfOrder() {
        assertEquals(
            "v4.10.0",
            AboutUpdateChecker.parseLatestTag("""[{"name":"v4.7.0"},{"name":"v4.10.0"},{"name":"v4.8.0"}]""")
        )
        assertEquals(
            "v4.8.0",
            AboutUpdateChecker.parseLatestTag("""[{"name":"nightly"},{"name":"v4.8.0"}]""")
        )
        assertEquals(
            "v4.8.0",
            AboutUpdateChecker.parseLatestTag("""[{"name":"v4.8.0"},{"name":"v4.8.0"}]""")
        )
    }

    @Test fun destinationLookupAndShareText() {
        AboutDestination.entries.forEach { assertEquals(it, AboutDestination.fromName(it.name)) }
        assertEquals(AboutDestination.HOME, AboutDestination.fromName(null))
        assertEquals(AboutDestination.HOME, AboutDestination.fromName("NOT_A_DESTINATION"))

        val shareText = AboutInfo.shareText()
        assertTrue(shareText.contains(AboutInfo.APP_NAME))
        assertTrue(shareText.contains(AboutInfo.TAGLINE))
        assertTrue(shareText.contains(AboutInfo.ABOUT_DESCRIPTION))
        assertTrue(shareText.contains(AboutInfo.REPOSITORY_URL))
    }

    @Test fun checkForUpdatesCoversEveryOutcome() = runBlocking {
        val installed = "4.6.3"
        val releaseJson = """[
            {"tag_name":"v4.7.0","draft":false,"prerelease":false,"html_url":"https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.7.0"}
        ]"""

        val available = AboutUpdateChecker.checkForUpdates(installed) { url ->
            if (url == AboutInfo.RELEASES_API_URL) releaseJson else "[]"
        }
        assertEquals(AboutUpdateStatus.UPDATE_AVAILABLE, available.status)
        assertEquals("v4.7.0", available.latestVersion)
        assertEquals("https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.7.0", available.releaseUrl)
        assertTrue(available.message.contains("v4.7.0"))
        assertTrue(available.message.contains("Build ${BuildConfig.VERSION_CODE}"))

        val tagAvailable = AboutUpdateChecker.checkForUpdates(installed) { url ->
            when (url) {
                AboutInfo.RELEASES_API_URL -> "[]"
                AboutInfo.TAGS_API_URL -> """[{"name":"v4.6.3"},{"name":"v4.9.0"}]"""
                else -> null
            }
        }
        assertEquals(AboutUpdateStatus.UPDATE_AVAILABLE, tagAvailable.status)
        assertEquals("v4.9.0", tagAvailable.latestVersion)
        assertEquals(AboutInfo.RELEASES_PAGE_URL, tagAvailable.releaseUrl)

        val upToDate = AboutUpdateChecker.checkForUpdates(installed) { url ->
            when (url) {
                AboutInfo.RELEASES_API_URL -> "[]"
                AboutInfo.TAGS_API_URL -> """[{"name":"v4.6.2"},{"name":"v4.6.3"}]"""
                else -> null
            }
        }
        assertEquals(AboutUpdateStatus.UP_TO_DATE, upToDate.status)
        assertEquals("v4.6.3", upToDate.latestVersion)
        assertTrue(upToDate.message.contains("up to date", ignoreCase = true))

        val noReleases = AboutUpdateChecker.checkForUpdates(installed) { "[]" }
        assertEquals(AboutUpdateStatus.NO_RELEASES, noReleases.status)
        assertNull(noReleases.latestVersion)
        assertEquals(AboutInfo.REPOSITORY_URL, noReleases.releaseUrl)
        assertTrue(noReleases.message.contains("No published releases"))

        var calls = 0
        val unreachable = AboutUpdateChecker.checkForUpdates(installed) {
            calls += 1
            null
        }
        assertEquals(AboutUpdateStatus.ERROR, unreachable.status)
        assertEquals(1, calls)
        assertNull(unreachable.releaseUrl)

        val draftOnly = AboutUpdateChecker.checkForUpdates(installed) { url ->
            when (url) {
                AboutInfo.RELEASES_API_URL -> """[{"tag_name":"v9.0.0","draft":true,"prerelease":false}]"""
                else -> null
            }
        }
        assertEquals(AboutUpdateStatus.ERROR, draftOnly.status)
    }
}
