package com.surakshasetu.v2.ui.screens.response

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.surakshasetu.v2.data.response.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResponseGridScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMap: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { ResponseRepository() }
    var responders by remember { mutableStateOf<List<Responder>>(emptyList()) }

    // Mock initial data fetching or real if network is available
    LaunchedEffect(Unit) {
        repository.getActiveResponders().collect { list ->
            if (list.isEmpty()) {
                responders = listOf(
                    Responder(fullName = "Ravi Kumar", emergencySkills = "First Aid, CPR", aiReliabilityScore = 98, isVerified = true, responseRating = 4.9f),
                    Responder(fullName = "Anita Desai", emergencySkills = "Medical Officer", aiReliabilityScore = 95, isVerified = true, responseRating = 4.7f)
                )
            } else {
                responders = ResponseAnalytics.rankResponders(list, 12.9716, 77.5946)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RESPONSE GRID", color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToMap) {
                        Icon(Icons.Default.Map, contentDescription = "Map", tint = MaterialTheme.colorScheme.primary)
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
                .padding(16.dp)
        ) {
            Text(
                "AI TACTICAL RANKING",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(responders) { responder ->
                    ResponderCard(
                        responder = responder,
                        distance = "320m",
                        eta = "2 min",
                        onNavigate = {
                            val uri = Uri.parse("google.navigation:q=${responder.latitude},${responder.longitude}")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            intent.setPackage("com.google.android.apps.maps")
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}
