package ai.infinitysky.agent.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.infinitysky.agent.ui.theme.ManropeDisplayFamily
import ai.infinitysky.agent.ui.theme.ManropeLabelFamily

/** Forced-dark visual language for the About & Developer Information screen. */
internal object AboutColors {
    val Background = Color(0xFF050508)
    val CardTop = Color(0xFF17131F)
    val CardBottom = Color(0xFF0C0B12)
    val SurfaceGlass = Color(0xFF14121C)
    val Primary = Color(0xFF9B7BFF)
    val PrimaryDeep = Color(0xFF6D3DF5)
    val Accent = Color(0xFFE879F9)
    val Sky = Color(0xFF7DD3FC)
    val TextPrimary = Color(0xFFF7F5FF)
    val TextSecondary = Color(0xFFB9B3CE)
    val TextMuted = Color(0xFF8B86A3)
    val Success = Color(0xFF4ADE80)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFFB7185)
}

internal val AboutCardShape = RoundedCornerShape(26.dp)
internal val AboutGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7), Color(0xFFE879F9))
)
internal val AboutSoftGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF8B5CF6), Color(0xFFC084FC), Color(0xFF7DD3FC))
)

internal val AboutTitleStyle = TextStyle(
    fontFamily = ManropeDisplayFamily,
    fontWeight = FontWeight.Bold,
    color = AboutColors.TextPrimary
)

internal val AboutLabelStyle = TextStyle(
    fontFamily = ManropeLabelFamily,
    fontWeight = FontWeight.SemiBold
)

internal val AboutBodyStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 22.sp,
    color = AboutColors.TextSecondary
)

@Composable
internal fun AboutBackdrop(modifier: Modifier = Modifier) {
    Box(modifier.background(AboutColors.Background)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x883F1D96), Color(0x332A1466), Color.Transparent),
                    center = Offset(w * 0.5f, -h * 0.03f),
                    radius = w * 0.95f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55A21CAF), Color.Transparent),
                    center = Offset(w * 0.06f, h * 0.46f),
                    radius = w * 0.72f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x442563EB), Color.Transparent),
                    center = Offset(w * 0.98f, h * 0.22f),
                    radius = w * 0.68f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3328B5C8), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.92f),
                    radius = w * 0.7f
                )
            )
            // Subtle tech dot grid, kept very faint so the cards stay dominant.
            val spacing = 26.dp.toPx()
            val dot = 1.05.dp.toPx()
            var y = spacing * 0.5f
            while (y < h) {
                var x = spacing * 0.5f
                while (x < w) {
                    drawCircle(Color.White.copy(alpha = 0.035f), radius = dot, center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }
        }
    }
}

@Composable
internal fun AboutGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = AboutCardShape,
    accent: Color = AboutColors.Primary,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(14.dp),
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = remember(accent) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.22f),
                accent.copy(alpha = 0.38f),
                Color.White.copy(alpha = 0.05f)
            ),
            start = Offset.Zero,
            end = Offset(900f, 700f)
        )
    }
    val base = modifier
        .shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = accent.copy(alpha = 0.24f),
            spotColor = accent.copy(alpha = 0.30f)
        )
        .clip(shape)
        .background(Brush.verticalGradient(listOf(AboutColors.CardTop, AboutColors.CardBottom)))
        .border(1.dp, borderBrush, shape)
    val interactive = if (onClick != null) {
        base.clickable(
            enabled = enabled,
            role = Role.Button,
            onClickLabel = onClickLabel,
            onClick = onClick
        )
    } else {
        base
    }
    Column(
        modifier = interactive.padding(contentPadding),
        verticalArrangement = verticalArrangement,
        content = content
    )
}

@Composable
internal fun AboutTopBar(
    title: String,
    subtitle: String? = null,
    backDescription: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.07f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.13f)),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = backDescription,
                    tint = AboutColors.TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = AboutTitleStyle.copy(fontSize = 19.sp, lineHeight = 24.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = AboutLabelStyle.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.4.sp,
                        color = AboutColors.TextMuted
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        action?.invoke()
    }
}

/** Circular glass icon button used in the About top bar. */
@Composable
internal fun AboutIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.13f)),
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = AboutColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun AboutSectionLabel(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(width = 4.dp, height = 14.dp)
                .clip(CircleShape)
                .background(AboutGradientBrush)
        )
        Text(
            text = text.uppercase(),
            style = AboutLabelStyle.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.7.sp,
                color = AboutColors.TextSecondary
            )
        )
    }
}

@Composable
internal fun AboutCardHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    accent: Color = AboutColors.Primary
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.12f))
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = AboutTitleStyle.copy(fontSize = 16.5.sp, lineHeight = 21.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = AboutBodyStyle.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = AboutColors.TextMuted
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Small rounded status pill used across About cards. */
@Composable
internal fun AboutPill(
    text: String,
    icon: ImageVector? = null,
    accent: Color = AboutColors.Primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            }
            Text(
                text = text,
                style = AboutLabelStyle.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                    color = AboutColors.TextPrimary
                )
            )
        }
    }
}

