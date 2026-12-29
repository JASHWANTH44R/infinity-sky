package ai.infinitysky.agent.ui

import android.content.Context
import android.graphics.drawable.ColorDrawable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import ai.infinitysky.agent.R

/**
 * Full-screen About & Developer Information route. Presented as a full-screen dialog so it
 * reliably covers the app in every theme while keeping its own forced-dark styling.
 */
@Composable
internal fun AboutInfinitySkyDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val deviceInfo = remember { readAboutDeviceInfo(context) }
    var destinationName by rememberSaveable { mutableStateOf(AboutDestination.HOME.name) }
    var notice by remember { mutableStateOf<String?>(null) }
    var bannerText by remember { mutableStateOf("") }
    var entered by remember { mutableStateOf(false) }
    val destination = AboutDestination.fromName(destinationName)
    val enterAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(260),
        label = "about_enter_alpha"
    )
    val enterOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 56f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "about_enter_slide"
    )

    LaunchedEffect(Unit) { entered = true }
    LaunchedEffect(notice) {
        val current = notice
        if (current != null) {
            bannerText = current
            delay(2800)
            if (notice == current) notice = null
        }
    }

    val navigate: (AboutDestination) -> Unit = { destinationName = it.name }
    val goBack: () -> Unit = {
        if (destination == AboutDestination.HOME) onDismiss()
        else destinationName = AboutDestination.HOME.name
    }
    val notify: (String) -> Unit = { notice = it }

    Dialog(
        onDismissRequest = goBack,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        AboutDialogWindowStyler()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AboutColors.Background)
                .graphicsLayer {
                    alpha = enterAlpha
                    translationY = enterOffset
                }
        ) {
            AboutBackdrop(Modifier.matchParentSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                AboutTopBar(
                    title = if (destination == AboutDestination.HOME) {
                        AboutInfo.APP_NAME
                    } else {
                        destination.title
                    },
                    subtitle = if (destination == AboutDestination.HOME) {
                        "About & Developer Information"
                    } else {
                        "About Infinity Sky"
                    },
                    backDescription = if (destination == AboutDestination.HOME) {
                        "Close About and return to the app"
                    } else {
                        "Back to About"
                    },
                    onBack = goBack,
                    action = if (destination == AboutDestination.HOME) {
                        {
                            AboutIconButton(
                                icon = Icons.Rounded.Share,
                                contentDescription = "Share Infinity Sky app information"
                            ) {
                                val shared = AboutLinkOpener.shareText(
                                    context = context,
                                    text = AboutInfo.shareText(),
                                    chooserTitle = "Share Infinity Sky"
                                )
                                if (!shared) {
                                    notify("Couldn't open the share sheet — app info copied to clipboard.")
                                }
                            }
                        }
                    } else {
                        null
                    }
                )
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val direction = if (forward) 1 else -1
                        (
                            slideInHorizontally(
                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                initialOffsetX = { width -> direction * width / 5 }
                            ) + fadeIn(tween(220))
                            ) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                targetOffsetX = { width -> -direction * width / 6 }
                            ) + fadeOut(tween(170))
                            )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    label = "about_destination"
                ) { current ->
                    when (current) {
                        AboutDestination.HOME -> AboutLandingScreen(
                            deviceInfo = deviceInfo,
                            onOpen = navigate,
                            notify = notify
                        )
                        AboutDestination.PRIVACY -> AboutPrivacyScreen()
                        AboutDestination.TERMS -> AboutTermsScreen()
                        AboutDestination.LICENSES -> AboutLicensesScreen(
                            onOpenUrl = { url -> openAboutUrl(context, url, notify) }
                        )
                        AboutDestination.SUPPORT -> AboutSupportScreen(
                            deviceInfo = deviceInfo,
                            onOpenUrl = { url -> openAboutUrl(context, url, notify) },
                            onOpenYouTube = { openAboutYouTube(context, notify) },
                            notify = notify
                        )
                        AboutDestination.FEEDBACK -> AboutFeedbackScreen(
                            deviceInfo = deviceInfo,
                            notify = notify
                        )
                        AboutDestination.VERSION_HISTORY -> AboutVersionHistoryScreen(deviceInfo)
                        AboutDestination.UPDATES -> AboutUpdatesScreen(
                            deviceInfo = deviceInfo,
                            onOpenUrl = { url -> openAboutUrl(context, url, notify) },
                            notify = notify
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = notice != null,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF221C33),
                    border = BorderStroke(1.dp, AboutColors.Primary.copy(alpha = 0.45f)),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = AboutColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = bannerText,
                            style = AboutLabelStyle.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = AboutColors.TextPrimary
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutDialogWindowStyler() {
    val view = LocalView.current
    SideEffect {
        runCatching {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@runCatching
            window.setBackgroundDrawable(ColorDrawable(0xFF050508.toInt()))
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }
}

private fun openAboutUrl(context: Context, url: String?, notify: (String) -> Unit) {
    if (url.isNullOrBlank()) {
        notify("No link is available for this item.")
        return
    }
    val opened = AboutLinkOpener.openUrl(context, url)
    if (!opened) notify("Couldn't open a browser — link copied to clipboard.")
}

private fun openAboutYouTube(context: Context, notify: (String) -> Unit) {
    val opened = AboutLinkOpener.openYouTube(context)
    if (!opened) notify("Couldn't open YouTube — link copied to clipboard.")
}

// ---------------------------------------------------------------------------------------------
// Landing page
// ---------------------------------------------------------------------------------------------

@Composable
private fun AboutLandingScreen(
    deviceInfo: AboutDeviceInfo,
    onOpen: (AboutDestination) -> Unit,
    notify: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AboutHero(deviceInfo)
            Spacer(Modifier.height(2.dp))
            AboutAppInfoCard(deviceInfo)
            AboutSectionLabel("Developer")
            AboutDeveloperCard()
            AboutSectionLabel("Official channels")
            AboutSocialLinks(
                onGitHub = { openAboutUrl(context, AboutInfo.GITHUB_URL, notify) },
                onYouTube = { openAboutYouTube(context, notify) }
            )
            AboutSectionLabel("About the app")
            AboutDescriptionCard()
            AboutCreditsCard()
            AboutSectionLabel("Information & support")
            AboutQuickLinksGrid(onOpen)
            AboutUpdatesCta(deviceInfo) { onOpen(AboutDestination.UPDATES) }
            AboutFooter()
        }
    }
}

@Composable
private fun AboutHero(info: AboutDeviceInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        InfinitySkyLogo(size = 118.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = AboutInfo.APP_NAME,
            style = AboutTitleStyle.copy(
                fontSize = 36.sp,
                lineHeight = 42.sp,
                letterSpacing = (-0.6).sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = AboutInfo.TAGLINE,
            style = AboutLabelStyle.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.1.sp,
                color = Color(0xFFC4B5FD)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        AboutPill(
            text = "Version ${info.versionName}  ·  Build ${info.versionCode}",
            icon = Icons.Rounded.Verified,
            accent = AboutColors.Primary
        )
    }
}

@Composable
private fun InfinitySkyLogo(size: Dp = 118.dp) {
    val transition = rememberInfiniteTransition(label = "about_logo_glow")
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "about_logo_pulse"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clearAndSetSemantics { contentDescription = "Infinity Sky glowing infinity logo" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6).copy(alpha = 0.44f * pulse),
                        Color(0xFF6D28D9).copy(alpha = 0.16f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1C1630), Color(0xFF090710)),
                    startY = cy - w * 0.42f,
                    endY = cy + w * 0.42f
                ),
                radius = w * 0.42f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6),
                        Color(0x55FFFFFF),
                        Color(0xFFE879F9),
                        Color(0x668B5CF6),
                        Color(0xFF8B5CF6)
                    ),
                    center = Offset(cx, cy)
                ),
                radius = w * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.024f)
            )

            val rx = w * 0.225f
            val ry = h * 0.15f
            val infinity = Path().apply {
                moveTo(cx, cy)
                cubicTo(
                    cx - rx * 0.28f, cy - ry * 1.55f,
                    cx - rx * 1.35f, cy - ry * 1.35f,
                    cx - rx * 1.35f, cy
                )
                cubicTo(
                    cx - rx * 1.35f, cy + ry * 1.35f,
                    cx - rx * 0.28f, cy + ry * 1.55f,
                    cx, cy
                )
                cubicTo(
                    cx + rx * 0.28f, cy - ry * 1.55f,
                    cx + rx * 1.35f, cy - ry * 1.35f,
                    cx + rx * 1.35f, cy
                )
                cubicTo(
                    cx + rx * 1.35f, cy + ry * 1.35f,
                    cx + rx * 0.28f, cy + ry * 1.55f,
                    cx, cy
                )
            }
            val strokeBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF7DD3FC), Color(0xFFA78BFA), Color(0xFFE879F9)),
                start = Offset(cx - rx * 1.4f, cy - ry),
                end = Offset(cx + rx * 1.4f, cy + ry)
            )
            drawPath(
                path = infinity,
                brush = strokeBrush,
                alpha = 0.16f * pulse,
                style = Stroke(width = w * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = infinity,
                brush = strokeBrush,
                alpha = 0.34f * pulse,
                style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = infinity,
                brush = strokeBrush,
                style = Stroke(width = w * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.024f,
                center = Offset(cx, cy)
            )
        }
    }
}

private data class AboutInfoCellSpec(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val caption: String?,
    val accent: Color
)

@Composable
private fun AboutAppInfoCard(info: AboutDeviceInfo) {
    val cells = listOf(
        AboutInfoCellSpec(
            icon = Icons.Rounded.NewReleases,
            label = "Installed Version",
            value = "Version ${info.versionName}",
            caption = "Build ${info.versionCode}",
            accent = AboutColors.Primary
        ),
        AboutInfoCellSpec(
            icon = Icons.Rounded.Layers,
            label = "Android Platform",
            value = "Android ${info.androidRelease}",
            caption = "API level ${info.sdkInt}",
            accent = AboutColors.Sky
        ),
        AboutInfoCellSpec(
            icon = Icons.Rounded.Devices,
            label = "Device",
            value = info.deviceLabel.ifBlank { "Unknown device" },
            caption = info.manufacturer.takeIf { it.isNotBlank() },
            accent = AboutColors.Accent
        ),
        AboutInfoCellSpec(
            icon = Icons.Rounded.Verified,
            label = "Build Type",
            value = info.buildLabel,
            caption = "Detected at runtime",
            accent = AboutColors.Success
        )
    )
    AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
        AboutCardHeader(
            icon = Icons.Rounded.Devices,
            title = "App Information",
            subtitle = "${info.packageName} · ${info.buildLabel}"
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val twoColumns = maxWidth >= 270.dp
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (twoColumns) {
                    cells.chunked(2).forEach { rowCells ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCells.forEach { spec ->
                                AboutInfoCell(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    spec = spec
                                )
                            }
                            if (rowCells.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    cells.forEach { spec ->
                        AboutInfoCell(modifier = Modifier.fillMaxWidth(), spec = spec)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutInfoCell(
    modifier: Modifier = Modifier,
    spec: AboutInfoCellSpec
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        color = Color.White.copy(alpha = 0.045f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(spec.icon, null, Modifier.size(14.dp), tint = spec.accent)
                Text(
                    text = spec.label,
                    style = AboutBodyStyle.copy(fontSize = 10.5.sp, lineHeight = 13.sp, color = AboutColors.TextMuted),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = spec.value,
                style = AboutLabelStyle.copy(fontSize = 14.sp, lineHeight = 18.sp, color = AboutColors.TextPrimary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!spec.caption.isNullOrBlank()) {
                Text(
                    text = spec.caption,
                    style = AboutBodyStyle.copy(fontSize = 11.sp, lineHeight = 14.sp, color = AboutColors.TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AboutDeveloperCard() {
    AboutGlassCard(modifier = Modifier.fillMaxWidth(), accent = AboutColors.Accent) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DeveloperAvatar(size = 78.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "DEVELOPER",
                    style = AboutLabelStyle.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = AboutColors.Primary
                    )
                )
                Text(
                    text = AboutInfo.DEVELOPER_NAME,
                    style = AboutTitleStyle.copy(fontSize = 21.sp, lineHeight = 26.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = AboutInfo.ROLE,
                    style = AboutBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, color = Color(0xFFD8CCFF)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AboutMetaRow(Icons.Rounded.Person, "Role", AboutInfo.ROLE)
            AboutMetaRow(Icons.Rounded.AutoAwesome, "Brand", AboutInfo.BRAND)
            AboutMetaRow(Icons.Rounded.Verified, "Project Type", AboutInfo.PROJECT_TYPE)
            AboutMetaRow(Icons.Rounded.NewReleases, "Inspiration", AboutInfo.INSPIRATION)
        }
    }
}

@Composable
private fun AboutMetaRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = AboutColors.Primary)
        Text(
            text = label,
            style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 17.sp, color = AboutColors.TextMuted),
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            style = AboutLabelStyle.copy(fontSize = 13.5.sp, lineHeight = 18.sp, color = AboutColors.TextPrimary),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeveloperAvatar(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clearAndSetSemantics {
                contentDescription = "Avatar of Arepally Jashwanth with initials AJ"
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x99A855F7),
                    spotColor = Color(0x77E879F9)
                )
                .clip(CircleShape)
                .background(AboutGradientBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF261C44), Color(0xFF120D20)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x558B5CF6), Color.Transparent),
                        center = Offset(this.size.width * 0.3f, this.size.height * 0.25f),
                        radius = this.size.width * 0.75f
                    ),
                    radius = this.size.width * 0.75f,
                    center = Offset(this.size.width * 0.3f, this.size.height * 0.25f)
                )
            }
            Text(
                text = "AJ",
                style = AboutTitleStyle.copy(
                    fontSize = (size.value * 0.34f).sp,
                    lineHeight = (size.value * 0.40f).sp,
                    letterSpacing = 1.sp
                )
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(size * 0.29f)
                .clip(CircleShape)
                .background(AboutGradientBrush)
                .border(2.dp, AboutColors.Background, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.17f)
            )
        }
    }
}

@Composable
private fun AboutSocialLinks(onGitHub: () -> Unit, onYouTube: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AboutGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            accent = Color(0xFFE2E8F0),
            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 13.dp),
            onClick = onGitHub,
            onClickLabel = "Open GitHub Profile for ${AboutInfo.GITHUB_USERNAME}"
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
                        .background(Color(0xFF1F2430))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_about_github),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = AboutInfo.GITHUB_LABEL,
                        style = AboutLabelStyle.copy(fontSize = 14.5.sp, color = AboutColors.TextPrimary)
                    )
                    Text(
                        text = AboutInfo.GITHUB_USERNAME,
                        style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 17.sp, color = AboutColors.TextSecondary),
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
        AboutGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            accent = Color(0xFFFF6B81),
            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 13.dp),
            onClick = onYouTube,
            onClickLabel = "Open YouTube Channel ${AboutInfo.YOUTUBE_CHANNEL}"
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
                        .background(Color(0xFF2A1218))
                        .border(1.dp, Color(0xFFFF0033).copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_about_youtube),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(27.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = AboutInfo.YOUTUBE_LABEL,
                        style = AboutLabelStyle.copy(fontSize = 14.5.sp, color = AboutColors.TextPrimary)
                    )
                    Text(
                        text = AboutInfo.YOUTUBE_CHANNEL,
                        style = AboutBodyStyle.copy(fontSize = 12.5.sp, lineHeight = 17.sp, color = AboutColors.TextSecondary),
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
}

@Composable
private fun AboutDescriptionCard() {
    AboutGlassCard(modifier = Modifier.fillMaxWidth()) {
        AboutCardHeader(
            icon = Icons.Rounded.Info,
            title = "About Infinity Sky",
            subtitle = "Independent Project · ${AboutInfo.TAGLINE}"
        )
        Text(
            text = AboutInfo.ABOUT_DESCRIPTION,
            style = AboutBodyStyle.copy(fontSize = 14.5.sp, lineHeight = 23.sp, color = AboutColors.TextPrimary)
        )
    }
}

@Composable
private fun AboutCreditsCard() {
    AboutGlassCard(modifier = Modifier.fillMaxWidth(), accent = AboutColors.Accent) {
        AboutCardHeader(
            icon = Icons.Rounded.AutoAwesome,
            title = "Credits",
            subtitle = "Inspiration & acknowledgement",
            accent = AboutColors.Accent
        )
        Text(
            text = AboutInfo.CREDITS,
            style = AboutBodyStyle.copy(fontSize = 14.5.sp, lineHeight = 23.sp, color = AboutColors.TextPrimary)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.045f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = AboutColors.Primary,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(15.dp)
                )
                Text(
                    text = AboutInfo.INDEPENDENCE_DISCLAIMER,
                    style = AboutBodyStyle.copy(fontSize = 12.sp, lineHeight = 18.sp, color = AboutColors.TextSecondary)
                )
            }
        }
    }
}

private data class AboutQuickTileSpec(
    val destination: AboutDestination,
    val title: String,
    val hint: String,
    val icon: ImageVector,
    val accent: Color
)

private val aboutQuickTiles = listOf(
    AboutQuickTileSpec(
        AboutDestination.PRIVACY,
        "Privacy Policy",
        "How your data and permissions are handled",
        Icons.Rounded.PrivacyTip,
        Color(0xFF9B7BFF)
    ),
    AboutQuickTileSpec(
        AboutDestination.TERMS,
        "Terms & Conditions",
        "Rules and terms for using Infinity Sky",
        Icons.Rounded.Gavel,
        Color(0xFF7DD3FC)
    ),
    AboutQuickTileSpec(
        AboutDestination.LICENSES,
        "Open-source Licenses",
        "Libraries and fonts used in this app",
        Icons.Rounded.Description,
        Color(0xFF4ADE80)
    ),
    AboutQuickTileSpec(
        AboutDestination.SUPPORT,
        "Contact Support",
        "Official channels to reach the developer",
        Icons.Rounded.Forum,
        Color(0xFFFBBF24)
    ),
    AboutQuickTileSpec(
        AboutDestination.FEEDBACK,
        "Send Feedback",
        "Share a bug report, idea or review",
        Icons.Rounded.Feedback,
        Color(0xFFF472B6)
    ),
    AboutQuickTileSpec(
        AboutDestination.VERSION_HISTORY,
        "App Version History",
        "Release highlights and improvements",
        Icons.Rounded.History,
        Color(0xFFC084FC)
    )
)

@Composable
private fun AboutQuickLinksGrid(onOpen: (AboutDestination) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val twoColumns = maxWidth >= 310.dp
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (twoColumns) {
                aboutQuickTiles.chunked(2).forEach { rowTiles ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowTiles.forEach { spec ->
                            AboutQuickTile(
                                spec = spec,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) { onOpen(spec.destination) }
                        }
                        if (rowTiles.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                aboutQuickTiles.forEach { spec ->
                    AboutQuickTile(spec = spec, modifier = Modifier.fillMaxWidth()) {
                        onOpen(spec.destination)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutQuickTile(spec: AboutQuickTileSpec, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AboutGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        accent = spec.accent,
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
        onClick = onClick,
        onClickLabel = "Open ${spec.title}"
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(
                        listOf(spec.accent.copy(alpha = 0.32f), spec.accent.copy(alpha = 0.10f))
                    )
                )
                .border(1.dp, spec.accent.copy(alpha = 0.32f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(spec.icon, contentDescription = null, tint = spec.accent, modifier = Modifier.size(21.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = spec.title,
                style = AboutTitleStyle.copy(fontSize = 14.5.sp, lineHeight = 18.5.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.hint,
                style = AboutBodyStyle.copy(fontSize = 11.5.sp, lineHeight = 15.5.sp, color = AboutColors.TextSecondary),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AboutUpdatesCta(deviceInfo: AboutDeviceInfo, onClick: () -> Unit) {
    AboutGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        accent = AboutColors.Primary,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 15.dp),
        onClick = onClick,
        onClickLabel = "Check for updates"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(AboutGradientBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Check for Updates",
                    style = AboutTitleStyle.copy(fontSize = 15.5.sp, lineHeight = 20.sp)
                )
                Text(
                    text = "Installed ${deviceInfo.versionLabel} · Check GitHub releases",
                    style = AboutBodyStyle.copy(fontSize = 11.5.sp, lineHeight = 15.sp, color = AboutColors.TextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AboutColors.TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AboutFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            Modifier
                .width(38.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(AboutGradientBrush)
        )
        Text(
            text = AboutInfo.COPYRIGHT,
            style = AboutLabelStyle.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = AboutColors.TextMuted
            ),
            textAlign = TextAlign.Center
        )
    }
}
