package com.surakshasetu.v2.ui.screens.ai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

@Composable
fun SafetyHeatmap(dangerIndex: Int) {
    val errorColor = MaterialTheme.colorScheme.error
    val safeColor = MaterialTheme.colorScheme.primary
    
    val intensityColor = if (dangerIndex > 50) errorColor else safeColor

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        
        drawCircle(
            color = intensityColor.copy(alpha = 0.1f),
            radius = size.width * 0.4f,
            center = center
        )
        drawCircle(
            color = intensityColor.copy(alpha = 0.3f),
            radius = size.width * 0.2f,
            center = center
        )
        drawCircle(
            color = intensityColor,
            radius = size.width * 0.05f,
            center = center
        )
    }
}
