package com.surakshasetu.v2.ui.screens.guardian

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.surakshasetu.v2.data.guardian.GuardianMember
import com.surakshasetu.v2.data.guardian.GuardianRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardianNetworkScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { GuardianRepository() }
    
    var guardians by remember { mutableStateOf<List<GuardianMember>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repository.getGuardians().collect { list ->
            guardians = list
        }
    }

    if (showAddDialog) {
        AddGuardianDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newGuardian ->
                coroutineScope.launch {
                    val result = repository.addGuardian(newGuardian)
                    if (result.isFailure) {
                        errorMessage = result.exceptionOrNull()?.message
                    }
                    showAddDialog = false
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GUARDIAN NETWORK", color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Guardian")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // AI Graph Visualization
            Text(
                "AI RELATIONSHIP HEATMAP",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuardianGraphView(guardians)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Warnings & Stats
            if (guardians.size < 5) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "WARNING: Minimum 5 guardians recommended for optimal AI emergency routing. Current: ${guardians.size}/5",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            val trustScore = minOf(100, guardians.size * 20)
            Text(
                "AI TRUST SCORE: $trustScore%",
                style = MaterialTheme.typography.titleMedium,
                color = if (trustScore >= 80) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(16.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(guardians) { guardian ->
                    GuardianAdapter(
                        guardian = guardian,
                        onCallClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${guardian.contactNumber}")
                            }
                            context.startActivity(intent)
                        },
                        onDeleteClick = {
                            coroutineScope.launch {
                                repository.deleteGuardian(guardian.id)
                            }
                        }
                    )
                }
            }
        }
    }
}
