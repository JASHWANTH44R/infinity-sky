package ai.infinitysky.agent.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AboutVersionHistoryScreen(deviceInfo: AboutDeviceInfo) {
    AboutSubPage {
        AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
            AboutCardHeader(
                icon = Icons.Rounded.History,
                title = "App Version History",
                subtitle = "Release highlights from the project changelog"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AboutPill(
                    text = "Installed · Version ${deviceInfo.versionName} (Build ${deviceInfo.versionCode})",
                    icon = Icons.Rounded.Verified,
                    accent = AboutColors.Primary,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            Text(
                text = "These highlights summarize published changelog and release notes for Infinity Sky. Version and build shown above are read live from this installation.",
                style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 19.sp, color = AboutColors.TextSecondary)
            )
        }

        AboutVersions.entries.forEach { entry ->
            val isCurrent = AboutVersions.matchesInstalled(entry.version, deviceInfo.versionName)
            AboutGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accent = if (isCurrent) AboutColors.Primary else Color(0xFF6C6884),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AboutPill(
                        text = "v${entry.version}",
                        accent = if (isCurrent) AboutColors.Primary else AboutColors.Sky
                    )
                    if (isCurrent) {
                        AboutPill(
                            text = "Installed",
                            icon = Icons.Rounded.CheckCircle,
                            accent = AboutColors.Success
                        )
                    }
                }
                Text(
                    text = entry.headline,
                    style = AboutTitleStyle.copy(fontSize = 16.sp, lineHeight = 21.sp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    entry.highlights.forEach { highlight ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(AboutSoftGradientBrush)
                            )
                            Text(
                                text = highlight,
                                style = AboutBodyStyle.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 19.5.sp,
                                    color = AboutColors.TextSecondary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = AboutInfo.COPYRIGHT,
            style = AboutLabelStyle.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = AboutColors.TextMuted
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

@Composable
internal fun AboutUpdatesScreen(
    deviceInfo: AboutDeviceInfo,
    onOpenUrl: (String) -> Unit,
    notify: (String) -> Unit
) {
    var trigger by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<AboutUpdateResult?>(null) }

    LaunchedEffect(trigger) {
        loading = true
        result = null
        result = AboutUpdateChecker.checkForUpdates(deviceInfo.versionName)
        loading = false
    }

    AboutSubPage {
        AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
            AboutCardHeader(
                icon = Icons.Rounded.SystemUpdate,
                title = "Check for Updates",
                subtitle = "Official GitHub releases · JASHWANTH44R/infinity-sky"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AboutUpdateMiniCell(
                    modifier = Modifier.weight(1f),
                    label = "Installed Version",
                    value = "Version ${deviceInfo.versionName}"
                )
                AboutUpdateMiniCell(
                    modifier = Modifier.weight(1f),
                    label = "Build Number",
                    value = "Build ${deviceInfo.versionCode}"
                )
            }
            Text(
                text = "Infinity Sky compares this installed build with the latest public release or tag on GitHub.",
                style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 19.sp, color = AboutColors.TextSecondary)
            )
        }

        AboutUpdatesStatusCard(loading = loading, result = result)

        Button(
            onClick = { trigger += 1 },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AboutColors.PrimaryDeep,
                contentColor = Color.White,
                disabledContainerColor = Color.White.copy(alpha = 0.08f),
                disabledContentColor = AboutColors.TextMuted
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = "Checking GitHub…",
                    style = AboutLabelStyle.copy(fontSize = 14.5.sp, color = Color.White)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (result == null) "Check for Updates" else "Check Again",
                    style = AboutLabelStyle.copy(fontSize = 14.5.sp, color = Color.White)
                )
            }
        }

        val available = result
        if (!loading && available != null && available.status == AboutUpdateStatus.UPDATE_AVAILABLE) {
            Button(
                onClick = {
                    val url = available.releaseUrl
                    if (url.isNullOrBlank()) {
                        notify("No release link is available for this update.")
                    } else {
                        onOpenUrl(url)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AboutColors.Sky.copy(alpha = 0.24f),
                    contentColor = AboutColors.TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NewReleases,
                    contentDescription = null,
                    tint = AboutColors.Sky,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "View Latest Release",
                    style = AboutLabelStyle.copy(fontSize = 14.sp, color = AboutColors.TextPrimary)
                )
            }
        }

        OutlinedButton(
            onClick = { onOpenUrl(AboutInfo.RELEASES_PAGE_URL) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AboutColors.TextPrimary),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NewReleases,
                contentDescription = null,
                tint = AboutColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Open GitHub Releases Page",
                style = AboutLabelStyle.copy(fontSize = 13.5.sp, color = AboutColors.TextPrimary)
            )
        }

        Text(
            text = "Update checks contact GitHub's public API and need an internet connection. Infinity Sky never downloads or installs updates automatically — you stay in control.",
            style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 18.sp, color = AboutColors.TextMuted),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun AboutUpdateMiniCell(modifier: Modifier = Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = AboutBodyStyle.copy(fontSize = 10.5.sp, lineHeight = 14.sp, color = AboutColors.TextMuted)
        )
        Text(
            text = value,
            style = AboutLabelStyle.copy(fontSize = 13.5.sp, lineHeight = 18.sp, color = AboutColors.TextPrimary)
        )
    }
}

@Composable
private fun AboutUpdatesStatusCard(loading: Boolean, result: AboutUpdateResult?) {
    val status = result?.status
    val accent = when {
        loading -> AboutColors.Primary
        status == null -> AboutColors.TextMuted
        status == AboutUpdateStatus.UP_TO_DATE -> AboutColors.Success
        status == AboutUpdateStatus.UPDATE_AVAILABLE -> AboutColors.Sky
        status == AboutUpdateStatus.NO_RELEASES -> AboutColors.Warning
        else -> AboutColors.Danger
    }
    val title = when {
        loading -> "Checking for updates"
        result == null -> "Ready to check"
        status == AboutUpdateStatus.UP_TO_DATE -> "You're up to date"
        status == AboutUpdateStatus.UPDATE_AVAILABLE -> "Update available"
        status == AboutUpdateStatus.NO_RELEASES -> "No published releases yet"
        else -> "Couldn't check for updates"
    }
    val message = when {
        loading -> "Contacting GitHub to find the latest published release…"
        result == null -> "Tap Check for Updates to compare this build with GitHub."
        else -> result.message
    }
    AboutGlassCard(modifier = Modifier.fillMaxWidth(), accent = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f))
                    .border(1.dp, accent.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = accent,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = updatesStatusIcon(result),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = AboutTitleStyle.copy(fontSize = 16.sp, lineHeight = 21.sp)
                )
                Text(
                    text = message,
                    style = AboutBodyStyle.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = AboutColors.TextSecondary
                    )
                )
            }
        }
        val latest = result?.latestVersion
        if (!loading && result != null && !latest.isNullOrBlank()) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Latest version found on GitHub",
                    style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp, color = AboutColors.TextMuted),
                    modifier = Modifier.weight(1f)
                )
                AboutPill(text = latest, icon = Icons.Rounded.Verified, accent = accent)
            }
        }
    }
}

private fun updatesStatusIcon(result: AboutUpdateResult?): androidx.compose.ui.graphics.vector.ImageVector =
    when (result?.status) {
        AboutUpdateStatus.UP_TO_DATE -> Icons.Rounded.CheckCircle
        AboutUpdateStatus.UPDATE_AVAILABLE -> Icons.Rounded.NewReleases
        AboutUpdateStatus.NO_RELEASES -> Icons.Rounded.Info
        AboutUpdateStatus.ERROR -> Icons.Rounded.CloudOff
        null -> Icons.Rounded.SystemUpdate
    }
