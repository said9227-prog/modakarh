package com.waraq.notes.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline
    val accentColor = MaterialTheme.colorScheme.primary
    val mutedLine = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Minimal stacked paper sheets illustration
        Canvas(modifier = Modifier.size(120.dp)) {
            val w = size.width
            val h = size.height

            rotate(degrees = -7f, pivot = Offset(w * 0.48f, h * 0.52f)) {
                drawRoundRect(
                    color = surfaceColor,
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.52f, h * 0.66f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.52f, h * 0.66f),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 2.5f)
                )
            }

            rotate(degrees = 4f, pivot = Offset(w * 0.54f, h * 0.52f)) {
                drawRoundRect(
                    color = surfaceColor,
                    topLeft = Offset(w * 0.26f, h * 0.20f),
                    size = Size(w * 0.52f, h * 0.66f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(w * 0.26f, h * 0.20f),
                    size = Size(w * 0.52f, h * 0.66f),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 2.5f)
                )
                drawLine(
                    color = accentColor,
                    start = Offset(w * 0.36f, h * 0.38f),
                    end = Offset(w * 0.66f, h * 0.38f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = mutedLine,
                    start = Offset(w * 0.36f, h * 0.50f),
                    end = Offset(w * 0.62f, h * 0.50f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = mutedLine,
                    start = Offset(w * 0.36f, h * 0.61f),
                    end = Offset(w * 0.54f, h * 0.61f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
