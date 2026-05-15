package com.surakshasetu.v2.ui.screens.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.surakshasetu.v2.ui.screens.dashboard.components.*
import com.surakshasetu.v2.service.ai.ShakeDetectionService
import com.surakshasetu.v2.service.ai.VoiceSOSManager
import com.surakshasetu.v2.ui.screens.ai.VoiceActivationOverlay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToGuardians: () -> Unit = {},
    onNavigateToResponseGrid: () -> Unit = {},
    onNavigateToEnlist: () -> Unit = {},
    onNavigateToAI: () -> Unit = {}
) {
    val context = LocalContext.current
    var showCountdown by remember { mutableStateOf(false) }
    var isEmergencyActive by remember { mutableStateOf(false) }
    var isVoiceListening by remember { mutableStateOf(false) }

    val backgroundColor by animateColorAsState(
        targetValue = if (isEmergencyActive) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) 
                      else MaterialTheme.colorScheme.background,
        animationSpec = tween(durationMillis = 1000),
        label = "bg_color"
    )

    DisposableEffect(context) {
        val shakeService = ShakeDetectionService(context) {
            if (!isEmergencyActive) showCountdown = true
        }
        val voiceService = VoiceSOSManager(context) { keyword ->
            if (!isEmergencyActive) {
                isVoiceListening = true
                showCountdown = true
            }
        }
        
        shakeService.startListening()
        voiceService.startListening()

        onDispose {
            shakeService.stopListening()
            voiceService.stopListening()
            isVoiceListening = false
        }
    }

    if (showCountdown) {
        EmergencyCountdownDialog(
            onDismiss = { 
                showCountdown = false 
                isVoiceListening = false
            },
            onCountdownComplete = {
                showCountdown = false
                isVoiceListening = false
                isEmergencyActive = true
                EmergencyManager.startEmergency(context)
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            if (isEmergencyActive) "EMERGENCY ACTIVE" else "COMMAND CENTER",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isEmergencyActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            letterSpacing = androidx.compose.ui.unit.TextUnit(1f, androidx.compose.ui.unit.TextUnitType.Sp)
                        )
                    },
                    actions = {
                        TextButton(onClick = onNavigateToEnlist) {
                            Text("ENLIST", color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            containerColor = backgroundColor
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Section: Live Location & Radar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SafetyRadar()
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        LiveLocationCard()
                    }
                }

                // Middle Section: Floating SOS Orb (The core feature)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    FloatingSOSOrb(
                        onSOSPressed = {
                            if (isEmergencyActive) {
                                // Turn off emergency
                                isEmergencyActive = false
                                EmergencyManager.stopEmergency(context)
                            } else {
                                showCountdown = true
                            }
                        }
                    )
                }

                // Bottom Section: Guardian Network and AI
                GuardianNetwork(onClick = onNavigateToGuardians)
                
                Box(modifier = Modifier.clickable { onNavigateToResponseGrid() }) {
                    ResponseGrid()
                }

                Box(modifier = Modifier.clickable { onNavigateToAI() }) {
                    AISafetyAssistant()
                }
            }
        }

        // Voice Overlay renders over Scaffold if listening is detected
        VoiceActivationOverlay(isListening = isVoiceListening)
    }
}

