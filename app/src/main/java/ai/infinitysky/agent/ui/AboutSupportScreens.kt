package ai.infinitysky.agent.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.infinitysky.agent.R

@Composable
internal fun AboutSupportScreen(
    deviceInfo: AboutDeviceInfo,
    onOpenUrl: (String) -> Unit,
    onOpenYouTube: () -> Unit,
    notify: (String) -> Unit
) {
    val context = LocalContext.current
    AboutSubPage {
        AboutIntroCard(
            text = "Need help, found a bug, or have a question about Infinity Sky? Reach the developer through these official channels. Every link below opens a real destination — no placeholder contacts.",
            badge = "Official support channels",
            accent = AboutColors.Warning
        )
        Text(
            text = "Contact Support",
            style = AboutTitleStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        AboutSupportChannelCard(
            title = "GitHub Issues",
            subtitle = "Report a bug, request a feature or browse existing reports",
            action = "Open issue tracker",
            accent = AboutColors.Warning,
            onClick = { onOpenUrl(AboutInfo.ISSUES_URL) },
            icon = { modifier ->
                Icon(Icons.Rounded.Feedback, null, modifier, tint = AboutColors.Warning)
            }
        )
        AboutSupportChannelCard(
            title = AboutInfo.GITHUB_LABEL,
            subtitle = AboutInfo.GITHUB_USERNAME,
            action = "Open GitHub profile",
            accent = Color(0xFFE2E8F0),
            onClick = { onOpenUrl(AboutInfo.GITHUB_URL) },
            icon = { modifier ->
                Icon(
                    painter = painterResource(R.drawable.ic_about_github),
                    contentDescription = null,
                    modifier = modifier,
                    tint = Color.White
                )
            }
        )
        AboutSupportChannelCard(
            title = AboutInfo.YOUTUBE_LABEL,
            subtitle = AboutInfo.YOUTUBE_CHANNEL,
            action = "Open YouTube channel",
            accent = Color(0xFFFF6B81),
            onClick = onOpenYouTube,
            icon = { modifier ->
                Icon(
                    painter = painterResource(R.drawable.ic_about_youtube),
                    contentDescription = null,
                    modifier = modifier,
                    tint = Color.Unspecified
                )
            }
        )
        AboutSupportChannelCard(
            title = "Source & Releases",
            subtitle = "JASHWANTH44R/infinity-sky · code, release notes and tags",
            action = "Open GitHub repository",
            accent = AboutColors.Primary,
            onClick = { onOpenUrl(AboutInfo.REPOSITORY_URL) },
            icon = { modifier ->
                Icon(Icons.Rounded.Description, null, modifier, tint = AboutColors.Primary)
            }
        )

        AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
            AboutCardHeader(
                icon = Icons.Rounded.Info,
                title = "Diagnostics for support",
                subtitle = "Share these details when reporting a problem"
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.045f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Text(
                    text = deviceInfo.feedbackDiagnostics,
                    style = AboutBodyStyle.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 18.sp,
                        color = AboutColors.TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AboutColors.Primary.copy(alpha = 0.16f))
                    .border(1.dp, AboutColors.Primary.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
                    .clickableAbout(
                        onClickLabel = "Copy app and device diagnostics",
                        onClick = {
                            AboutLinkOpener.copyToClipboard(
                                context,
                                "Infinity Sky diagnostics",
                                deviceInfo.feedbackDiagnostics
                            )
                            notify("Diagnostic info copied to clipboard.")
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    tint = AboutColors.Primary,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Copy diagnostics",
                    style = AboutLabelStyle.copy(fontSize = 13.sp, color = AboutColors.TextPrimary)
                )
            }
        }

        Text(
            text = "GitHub links open in Custom Tabs or your installed GitHub/browser app. A GitHub account is required to post or comment on issues. YouTube opens in the installed YouTube app when available.",
            style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 18.sp, color = AboutColors.TextMuted),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun AboutSupportChannelCard(
    title: String,
    subtitle: String,
    action: String,
    accent: Color,
    onClick: () -> Unit,
    icon: @Composable (Modifier) -> Unit
) {
    AboutGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        accent = accent,
        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 14.dp),
        onClick = onClick,
        onClickLabel = "$action: $title"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon(Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = AboutTitleStyle.copy(fontSize = 14.5.sp, lineHeight = 19.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.5.sp, color = AboutColors.TextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = action,
                    style = AboutLabelStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = accent),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AboutColors.TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
internal fun AboutFeedbackScreen(
    deviceInfo: AboutDeviceInfo,
    notify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf("General") }
    var title by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var includeDiagnostics by rememberSaveable { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun categoryTitle(): String = when (selectedCategory) {
        "Bug" -> "Bug report"
        "Feature" -> "Feature request"
        else -> "General feedback"
    }

    fun diagnosticsBlock(): String = if (includeDiagnostics) {
        buildString {
            appendLine()
            appendLine("---")
            appendLine("App: ${AboutInfo.APP_NAME} ${deviceInfo.versionName} (Build ${deviceInfo.versionCode}, ${deviceInfo.buildLabel})")
            appendLine("Platform: ${deviceInfo.platformLabel}")
            appendLine("Device: ${deviceInfo.deviceLabel}")
            append("Package: ${deviceInfo.packageName}")
        }
    } else {
        ""
    }

    fun shareText(): String = buildString {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isNotBlank()) appendLine("$trimmedTitle")
        appendLine("${categoryTitle()} · ${AboutInfo.APP_NAME} ${deviceInfo.versionName}")
        appendLine()
        append(message.trim())
        append(diagnosticsBlock())
    }

    fun issueBody(): String = buildString {
        appendLine("**Category:** ${categoryTitle()}")
        appendLine("**App:** ${AboutInfo.APP_NAME} ${deviceInfo.versionName} (Build ${deviceInfo.versionCode})")
        appendLine()
        appendLine(message.trim())
        if (includeDiagnostics) {
            appendLine()
            appendLine("**Diagnostics**")
            appendLine("```")
            appendLine(deviceInfo.feedbackDiagnostics)
            append("```")
        }
    }

    fun validateMessage(): Boolean {
        if (message.isBlank()) {
            error = "Please describe your feedback first."
            return false
        }
        error = null
        return true
    }

    AboutSubPage {
        AboutIntroCard(
            text = "Have feedback, found a bug or have an idea for a new feature? Write it below, then send it through GitHub Issues or your phone's share sheet. Nothing is sent automatically — you choose where it goes.",
            badge = "Send Feedback",
            accent = AboutColors.Accent
        )

        AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
            AboutCardHeader(
                icon = Icons.Rounded.Feedback,
                title = "What is this about?",
                subtitle = "Choose a category for your feedback",
                accent = AboutColors.Accent
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("General", "Bug", "Feature").forEach { option ->
                    val isSelected = selectedCategory == option
                    Surface(
                        onClick = { selectedCategory = option },
                        shape = CircleShape,
                        color = if (isSelected) AboutColors.Accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) AboutColors.Accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = isSelected }
                    ) {
                        Text(
                            text = option,
                            style = AboutLabelStyle.copy(
                                fontSize = 12.sp,
                                color = if (isSelected) AboutColors.TextPrimary else AboutColors.TextSecondary
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(120) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Title (optional)") },
                placeholder = { Text("Short summary of your feedback") },
                shape = RoundedCornerShape(16.dp),
                colors = aboutTextFieldColors()
            )
            OutlinedTextField(
                value = message,
                onValueChange = {
                    message = it.take(2000)
                    if (error != null && message.isNotBlank()) error = null
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                maxLines = 8,
                label = { Text("Message") },
                placeholder = { Text("Describe what happened, what you expected, or your idea…") },
                isError = error != null,
                supportingText = {
                    Text(
                        text = error ?: "${message.length} / 2000 characters",
                        style = AboutBodyStyle.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = if (error != null) AboutColors.Danger else AboutColors.TextMuted
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = aboutTextFieldColors()
            )
        }

        AboutGlassCard(modifier = Modifier.fillMaxWidth(), accent = AboutColors.Sky) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Attach app & device info",
                        style = AboutLabelStyle.copy(fontSize = 14.sp, color = AboutColors.TextPrimary)
                    )
                    Text(
                        text = "Version, build, Android version and device name, so problems are easier to diagnose.",
                        style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 17.sp, color = AboutColors.TextSecondary)
                    )
                }
                Switch(
                    checked = includeDiagnostics,
                    onCheckedChange = { includeDiagnostics = it },
                    modifier = Modifier.semantics {
                        contentDescription = "Attach app and device info"
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AboutColors.PrimaryDeep,
                        uncheckedThumbColor = AboutColors.TextSecondary,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.12f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.22f)
                    )
                )
            }
            if (includeDiagnostics) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.045f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Text(
                        text = deviceInfo.feedbackDiagnostics,
                        style = AboutBodyStyle.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 17.sp,
                            color = AboutColors.TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(13.dp)
                    )
                }
            }
        }

        Button(
            onClick = {
                if (validateMessage()) {
                    val feedbackTitle = title.trim().ifBlank {
                        "${categoryTitle()} — Infinity Sky ${deviceInfo.versionName}"
                    }
                    val opened = AboutLinkOpener.openFeedbackIssue(context, feedbackTitle, issueBody())
                    if (!opened) notify("Couldn't open a browser — issue link copied to clipboard.")
                }
            },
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
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Send via GitHub Issues",
                style = AboutLabelStyle.copy(fontSize = 14.5.sp, color = Color.White)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (validateMessage()) {
                        val shared = AboutLinkOpener.shareText(context, shareText(), "Share feedback")
                        if (!shared) notify("Couldn't open the share sheet — feedback copied to clipboard.")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AboutColors.TextPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Share feedback",
                    style = AboutLabelStyle.copy(fontSize = 12.5.sp, color = AboutColors.TextPrimary),
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = {
                    if (validateMessage()) {
                        AboutLinkOpener.copyToClipboard(context, "Infinity Sky feedback", shareText())
                        notify("Feedback copied to clipboard.")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AboutColors.TextPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Copy feedback",
                    style = AboutLabelStyle.copy(fontSize = 12.5.sp, color = AboutColors.TextPrimary),
                    maxLines = 1
                )
            }
        }

        Text(
            text = "GitHub may ask you to sign in before submitting. Share feedback opens your phone's share sheet so you can send it through any app you prefer. Copy puts the full message on your clipboard.",
            style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 18.sp, color = AboutColors.TextMuted),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun aboutTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AboutColors.TextPrimary,
    unfocusedTextColor = AboutColors.TextPrimary,
    focusedContainerColor = Color.White.copy(alpha = 0.045f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
    cursorColor = AboutColors.Primary,
    focusedBorderColor = AboutColors.Primary,
    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
    focusedLabelColor = AboutColors.Primary,
    unfocusedLabelColor = AboutColors.TextMuted,
    focusedPlaceholderColor = AboutColors.TextMuted,
    unfocusedPlaceholderColor = AboutColors.TextMuted,
    errorBorderColor = AboutColors.Danger,
    errorLabelColor = AboutColors.Danger,
    errorCursorColor = AboutColors.Danger
)

/** Clickable row helper that exposes button semantics + an accessible action label. */
@Composable
internal fun Modifier.clickableAbout(onClickLabel: String, onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(
            role = androidx.compose.ui.semantics.Role.Button,
            onClickLabel = onClickLabel,
            onClick = onClick
        )
    )
