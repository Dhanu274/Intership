package com.surakshasetu.v2.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.surakshasetu.v2.service.ai.EmergencyPredictionModel
import com.surakshasetu.v2.service.ai.RiskAnalyzer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAnalyticsDashboard(onNavigateBack: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val riskAnalyzer = remember { RiskAnalyzer() }
    var prediction by remember { mutableStateOf<EmergencyPredictionModel?>(null) }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            // Mock coordinates
            prediction = riskAnalyzer.analyzeLocationRisk(12.9716, 77.5946)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI SAFETY ENGINE", color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            prediction?.let { model ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("LOCATION: ${model.locationName}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("DANGER INDEX: ", color = MaterialTheme.colorScheme.onSurface)
                            Text("${model.dangerIndex}/100", color = if (model.dangerIndex > 50) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        }
                        
                        Text("PREDICTION TREND: ${model.predictedTrend}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("RECENT INCIDENTS: ${model.recentIncidents}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("NIGHT RISK MULTIPLIER: ${model.timeOfDayRiskFactor}x", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("AI HEATMAP RENDERING...", color = MaterialTheme.colorScheme.primary)
                SafetyHeatmap(dangerIndex = model.dangerIndex)
            } ?: CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
