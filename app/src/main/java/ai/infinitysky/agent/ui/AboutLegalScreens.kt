package ai.infinitysky.agent.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.infinitysky.agent.BuildConfig

@Composable
internal fun AboutSubPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
internal fun AboutIntroCard(
    text: String,
    badge: String? = null,
    accent: Color = AboutColors.Primary
) {
    AboutGlassCard(modifier = Modifier.fillMaxWidth(), accent = accent) {
        if (!badge.isNullOrBlank()) {
            AboutPill(text = badge, icon = Icons.Rounded.Verified, accent = accent)
        }
        Text(
            text = text,
            style = AboutBodyStyle.copy(
                fontSize = 13.5.sp,
                lineHeight = 21.sp,
                color = AboutColors.TextSecondary
            )
        )
    }
}

@Composable
private fun AboutLegalSectionCard(
    number: Int,
    section: AboutLegalSection,
    accent: Color
) {
    AboutGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accent = accent,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = AboutLabelStyle.copy(
                        fontSize = if (number >= 10) 10.5.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                )
            }
            Text(
                text = section.heading,
                style = AboutTitleStyle.copy(fontSize = 15.5.sp, lineHeight = 20.sp),
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = section.body,
            style = AboutBodyStyle.copy(
                fontSize = 13.5.sp,
                lineHeight = 21.5.sp,
                color = AboutColors.TextSecondary
            )
        )
    }
}

@Composable
internal fun AboutPrivacyScreen() {
    AboutSubPage {
        AboutIntroCard(
            text = AboutLegalTexts.privacyIntro,
            badge = "Applies to Infinity Sky ${BuildConfig.VERSION_NAME}",
            accent = AboutColors.Primary
        )
        Text(
            text = "Privacy Policy",
            style = AboutTitleStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        AboutLegalTexts.privacySections.forEachIndexed { index, section ->
            AboutLegalSectionCard(
                number = index + 1,
                section = section,
                accent = if (index % 2 == 0) AboutColors.Primary else AboutColors.Sky
            )
        }
        AboutPrivacyFooter()
    }
}

@Composable
private fun AboutPrivacyFooter() {
    AboutGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accent = AboutColors.Primary,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = AboutColors.Primary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Your privacy controls",
                style = AboutLabelStyle.copy(fontSize = 13.5.sp, color = AboutColors.TextPrimary)
            )
        }
        Text(
            text = "You can review or revoke microphone, notification, screen control and other permissions at any time in Android Settings. Privacy questions can be raised through Contact Support on the About page.",
            style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 19.sp, color = AboutColors.TextSecondary)
        )
    }
}

@Composable
internal fun AboutTermsScreen() {
    AboutSubPage {
        AboutIntroCard(
            text = "These Terms & Conditions govern your use of Infinity Sky ${BuildConfig.VERSION_NAME}. Please read them together with the Privacy Policy and the open-source licenses listed in the About page.",
            badge = "Effective with Infinity Sky ${BuildConfig.VERSION_NAME}",
            accent = AboutColors.Sky
        )
        Text(
            text = "Terms & Conditions",
            style = AboutTitleStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        AboutLegalTexts.termsSections.forEachIndexed { index, section ->
            AboutLegalSectionCard(
                number = index + 1,
                section = section,
                accent = if (index % 2 == 0) AboutColors.Sky else AboutColors.Accent
            )
        }
        Text(
            text = AboutInfo.INDEPENDENCE_DISCLAIMER,
            style = AboutBodyStyle.copy(
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = AboutColors.TextMuted
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
internal fun AboutLicensesScreen(onOpenUrl: (String) -> Unit) {
    AboutSubPage {
        AboutIntroCard(
            text = "Infinity Sky is built with open-source libraries and bundled fonts. Each component remains under its own license. Tap a project to open its license or homepage in your browser.",
            badge = "Open-source notices",
            accent = AboutColors.Success
        )
        Text(
            text = "Open-source Licenses",
            style = AboutTitleStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        AboutLicenses.entries.forEachIndexed { index, entry ->
            val accent = when (index % 3) {
                0 -> AboutColors.Success
                1 -> AboutColors.Sky
                else -> AboutColors.Primary
            }
            AboutLicenseCard(entry = entry, accent = accent, onOpenUrl = onOpenUrl)
        }
        AboutGlassCard(
            modifier = Modifier.fillMaxWidth(),
            accent = AboutColors.TextMuted,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = AboutColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Bundled font license texts",
                    style = AboutLabelStyle.copy(fontSize = 13.sp, color = AboutColors.TextPrimary)
                )
            }
            Text(
                text = "Full license texts for the bundled font families are included inside the app package under assets/ (manrope-license.txt, spacegrotesk-license.txt and tomorrow-license.txt).",
                style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 18.sp, color = AboutColors.TextSecondary)
            )
        }
    }
}

@Composable
private fun AboutLicenseCard(
    entry: AboutLicenseEntry,
    accent: Color,
    onOpenUrl: (String) -> Unit
) {
    AboutGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accent = accent,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = entry.name,
                style = AboutTitleStyle.copy(fontSize = 15.5.sp, lineHeight = 20.sp)
            )
            Text(
                text = entry.owner,
                style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp, color = AboutColors.TextMuted)
            )
        }
        AboutPill(text = entry.license, accent = accent)
        Text(
            text = entry.description,
            style = AboutBodyStyle.copy(fontSize = 13.sp, lineHeight = 20.sp, color = AboutColors.TextSecondary)
        )
        val url = entry.url
        if (!url.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(13.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Open license or project page for ${entry.name}"
                    ) { onOpenUrl(url) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "View license & project",
                    style = AboutLabelStyle.copy(fontSize = 12.5.sp, color = accent),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
