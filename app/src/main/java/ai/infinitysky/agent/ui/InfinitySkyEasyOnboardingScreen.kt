package ai.infinitysky.agent.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.infinitysky.agent.core.AgentPrefs
import ai.infinitysky.agent.core.BrainProviderType
import ai.infinitysky.agent.core.GoogleAuthOutcome
import ai.infinitysky.agent.core.RelationshipBond
import ai.infinitysky.agent.service.VoiceOrbState
import ai.infinitysky.agent.ui.theme.SoftCoral
import ai.infinitysky.agent.ui.theme.SoftGreen
import ai.infinitysky.agent.ui.theme.pressBounce
import ai.infinitysky.agent.voice.DetectedKeyKind
import ai.infinitysky.agent.voice.SmartVoiceKeyHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InfinitySkyEasyOnboardingScreen(
    micGranted: Boolean,
    characterId: String,
    onRequestMic: () -> Unit,
    onSelectCharacter: (String) -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f

    var nameInput by rememberSaveable { mutableStateOf(AgentPrefs.getUserName(context)) }
    var selectedBond by remember { mutableStateOf(AgentPrefs.getRelationshipBond(context)) }
    var googleConnected by remember { mutableStateOf(AgentPrefs.isGoogleAccountConnected(context)) }
    var googleEmail by remember { mutableStateOf(AgentPrefs.getGoogleAccountEmail(context)) }
    var googleStatus by remember { mutableStateOf<String?>(null) }
    var googleIsError by remember { mutableStateOf(false) }

    var showCartesiaInput by remember { mutableStateOf(false) }
    var cartesiaInput by rememberSaveable { mutableStateOf("") }
    var cartesiaBusy by remember { mutableStateOf(false) }
    var cartesiaStatus by remember { mutableStateOf<String?>(null) }
    var cartesiaIsError by remember { mutableStateOf(false) }
    var cartesiaConnected by remember { mutableStateOf(AgentPrefs.hasCartesiaConfigured(context)) }

    val googleAuth = rememberGoogleAuthFlow(verifyGemini = true) { outcome ->
        when (outcome) {
            is GoogleAuthOutcome.Success -> {
                googleConnected = true
                googleEmail = outcome.email
                googleIsError = false
                // Apply the default Gemini voice immediately unless Cartesia voice is already active.
                val existingVoice = AgentPrefs.getGeminiVoiceName(context)
                val defaultSpeaker = SmartVoiceKeyHub.GEMINI_SPEAKERS.firstOrNull { it.id == existingVoice }
                    ?: SmartVoiceKeyHub.GEMINI_SPEAKERS.firstOrNull { it.id == AgentPrefs.DEFAULT_GEMINI_VOICE }
                    ?: SmartVoiceKeyHub.GEMINI_SPEAKERS.first()
                if (AgentPrefs.hasCartesiaConfigured(context) &&
                    AgentPrefs.getActiveVoiceProvider(context) == "cartesia"
                ) {
                    AgentPrefs.setBrainProvider(context, BrainProviderType.GEMINI_FREE)
                } else {
                    SmartVoiceKeyHub.activateGeminiSpeaker(context, defaultSpeaker)
                }
                googleStatus = "Connected as ${outcome.email}. Gemini is ready — change the voice anytime in Settings."
            }
            is GoogleAuthOutcome.NeedsResolution -> {
                googleIsError = true
                googleStatus = "Google needs permission to continue. Tap Continue with Google again."
            }
            is GoogleAuthOutcome.Failure -> {
                googleConnected = AgentPrefs.isGoogleAccountConnected(context)
                googleEmail = AgentPrefs.getGoogleAccountEmail(context)
                googleIsError = true
                googleStatus = outcome.message
            }
        }
    }

    fun connectCartesia(raw: String) {
        val cleaned = SmartVoiceKeyHub.cleanPastedKey(raw)
        if (cleaned.isEmpty() || cartesiaBusy) return
        if (SmartVoiceKeyHub.detectProvider(cleaned) != DetectedKeyKind.CARTESIA) {
            cartesiaIsError = true
            cartesiaStatus = "Paste a Cartesia voice key starting with sk_car_…"
            return
        }
        cartesiaBusy = true
        cartesiaIsError = false
        cartesiaStatus = "Connecting Cartesia Sonic 3.6…"
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                SmartVoiceKeyHub.verifyAndLoadSpeakers(context, cleaned)
            }
            cartesiaBusy = false
            if (res.ok && res.speakers.isNotEmpty()) {
                val chosen = res.speakers.first()
                SmartVoiceKeyHub.applyAndActivateSelection(context, cleaned, chosen)
                cartesiaConnected = true
                cartesiaIsError = false
                cartesiaStatus = "Cartesia voice ready (${chosen.name})."
                cartesiaInput = ""
            } else {
                cartesiaIsError = true
                cartesiaStatus = res.message
            }
        }
    }

    val keyConnected = googleConnected || cartesiaConnected

    LiquidAuroraStudioBackdrop(modifier = Modifier.fillMaxSize(), darkMode = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                InfinitySkyRobotCompanion(
                    modifier = Modifier.size(144.dp),
                    characterId = characterId,
                    orbState = if (googleAuth.busy || cartesiaBusy) VoiceOrbState.THINKING else VoiceOrbState.IDLE,
                    greetingLabel = if (nameInput.isNotBlank()) "Hi ${nameInput.trim().substringBefore(' ')}!" else "Hi!",
                    showStatusJewel = false
                )

                Text(
                    text = "Welcome to Infinity Sky",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Talk, ask questions or control your phone. Choose what you want to set up now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Step 1: Warm Personal Identity + Bond
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    darkMode = isDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                nameInput = it
                                AgentPrefs.setUserName(context, it)
                            },
                            label = { Text("What should I call you? (optional)") },
                            placeholder = { Text("e.g. Dipesh, Priya, Alex") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "How should Infinity Sky talk with you?",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RelationshipBond.entries) { bond ->
                                val active = selectedBond == bond
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.pressBounce {
                                        selectedBond = bond
                                        AgentPrefs.setRelationshipBond(context, bond)
                                    }
                                ) {
                                    Text(
                                        text = bond.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 2: Single Safe Permission (Microphone ONLY — never blocked by Android 13-16)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (micGranted) SoftGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressBounce { if (!micGranted) onRequestMic() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (micGranted) Icons.Rounded.CheckCircle else Icons.Rounded.Mic,
                            contentDescription = "Microphone",
                            tint = if (micGranted) SoftGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (micGranted) "Microphone Ready" else "Allow Microphone",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (micGranted) "You can talk in Nepali, Hindi, English, or any language."
                                else "1-tap normal permission — zero restricted settings needed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                ImportantContactsCard()

                // Step 3: Optional Google Sign-In for Gemini (with separate optional Cartesia key)
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    darkMode = isDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (keyConnected) "Live AI Ready" else "Connect Gemini with Google (optional)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (keyConnected) SoftGreen else MaterialTheme.colorScheme.onSurface
                            )
                            if (keyConnected) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SoftGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (googleConnected) {
                            Text(
                                text = "Google account connected\n$googleEmail",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGreen
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.pressBounce { if (!googleAuth.busy) googleAuth.switchAccount() }
                                ) {
                                    Text(
                                        text = if (googleAuth.busy) "Connecting…" else "Switch account",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.pressBounce { if (!googleAuth.busy) googleAuth.reconnect() }
                                ) {
                                    Text(
                                        text = "Reconnect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Sign in once to unlock Gemini Live calls, chat, and 30 Gemini voices. No API key to paste or store.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (googleAuth.busy) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .pressBounce { if (!googleAuth.busy) googleAuth.signIn() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (googleAuth.busy) "Connecting to Google…" else "Continue with Google",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (googleAuth.busy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = !googleStatus.isNullOrBlank()) {
                            Text(
                                text = googleStatus.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (googleIsError) SoftCoral else SoftGreen
                            )
                        }

                        if (!googleConnected && !cartesiaConnected) {
                            TextButton(
                                onClick = { showCartesiaInput = !showCartesiaInput },
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = if (showCartesiaInput) "Hide Cartesia voice key" else "Have a Cartesia voice key?",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AnimatedVisibility(visible = showCartesiaInput && !googleConnected && !cartesiaConnected) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cartesiaInput,
                                    onValueChange = { cartesiaInput = it },
                                    label = { Text("Cartesia voice key (optional)") },
                                    placeholder = { Text("sk_car_…") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.pressBounce {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                            if (clip.isNotBlank()) {
                                                cartesiaInput = clip
                                                connectCartesia(clip)
                                            } else {
                                                cartesiaIsError = true
                                                cartesiaStatus = "Clipboard is empty — copy your Cartesia key first."
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = "Paste key",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.pressBounce {
                                            if (!cartesiaBusy) connectCartesia(cartesiaInput)
                                        }
                                    ) {
                                        Text(
                                            text = if (cartesiaBusy) "Connecting Cartesia…" else "Connect Cartesia Voice",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = !cartesiaStatus.isNullOrBlank()) {
                                    Text(
                                        text = cartesiaStatus.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (cartesiaIsError) SoftCoral else SoftGreen
                                    )
                                }
                            }
                        }

                        if (cartesiaConnected) {
                            Text(
                                text = "Cartesia Sonic 3.6 voice active",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGreen
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Primary Human CTA — Zero Friction
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .pressBounce {
                            if (!micGranted) {
                                onRequestMic()
                            } else {
                                AgentPrefs.setSetupComplete(context, true)
                                AgentPrefs.setPermissionsCompletedOnce(context, true)
                                AgentPrefs.setVoiceSetupDoneOnce(context, true)
                                onFinish()
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (!micGranted) "Allow Microphone & Start" else "Start Talking to Infinity Sky",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                if (!micGranted) {
                    TextButton(onClick = {
                        AgentPrefs.setSetupComplete(context, true)
                        AgentPrefs.setVoiceSetupDoneOnce(context, true)
                        onFinish()
                    }) {
                        Text(
                            "Continue in Chat Only",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
