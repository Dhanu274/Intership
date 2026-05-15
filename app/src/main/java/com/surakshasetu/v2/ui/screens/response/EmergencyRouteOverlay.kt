package com.surakshasetu.v2.ui.screens.response

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun EmergencyRouteOverlay(isPulsing: Boolean) {
    val errorColor = MaterialTheme.colorScheme.error
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        
        if (isPulsing) {
            drawCircle(
                color = errorColor.copy(alpha = 0.1f),
                radius = size.width * 0.4f,
                center = center
            )
            drawCircle(
                color = errorColor.copy(alpha = 0.3f),
                radius = size.width * 0.2f,
                center = center
            )
            drawCircle(
                color = errorColor,
                radius = 15f,
                center = center,
                style = Stroke(width = 4f)
            )
        }
    }
}
