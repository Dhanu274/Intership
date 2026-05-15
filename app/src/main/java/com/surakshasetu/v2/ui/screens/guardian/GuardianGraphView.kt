package com.surakshasetu.v2.ui.screens.guardian

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.surakshasetu.v2.data.guardian.GuardianMember
import com.surakshasetu.v2.ui.theme.EmergencyRed
import com.surakshasetu.v2.ui.theme.NeonCyan
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GuardianGraphView(guardians: List<GuardianMember>) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.height * 0.35f

        // Draw central user node
        drawCircle(
            color = primaryColor,
            radius = 30f,
            center = center,
            style = Stroke(width = 4f)
        )
        drawCircle(
            color = primaryColor.copy(alpha = 0.2f),
            radius = 30f,
            center = center
        )

        // Draw guardians nodes
        if (guardians.isNotEmpty()) {
            val angleStep = (2 * Math.PI) / guardians.size
            guardians.forEachIndexed { index, guardian ->
                val angle = index * angleStep
                val x = center.x + radius * cos(angle).toFloat()
                val y = center.y + radius * sin(angle).toFloat()
                val nodeCenter = Offset(x, y)

                val glowColor = when (guardian.priorityLevel) {
                    "Critical" -> EmergencyRed
                    "High" -> Color(0xFFFF9800)
                    "Medium" -> Color(0xFFFFEB3B)
                    else -> NeonCyan
                }

                // Draw connecting line
                drawLine(
                    color = surfaceColor,
                    start = center,
                    end = nodeCenter,
                    strokeWidth = 2f
                )

                // Draw guardian node
                drawCircle(
                    color = glowColor,
                    radius = 20f,
                    center = nodeCenter,
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = glowColor.copy(alpha = 0.2f),
                    radius = 20f,
                    center = nodeCenter
                )
            }
        }
    }
}
