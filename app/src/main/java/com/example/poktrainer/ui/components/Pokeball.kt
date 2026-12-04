package com.example.poktrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun Pokeball(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.08f
        val radius = (size.minDimension - strokeWidth) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Mitad superior roja
        drawArc(
            color = Color(0xFFE53935),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )

        // Mitad inferior blanca
        drawArc(
            color = Color.White,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )

        drawLine(
            color = Color(0xFF212121),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = strokeWidth,
        )

        drawCircle(
            color = Color(0xFF212121),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )

        drawCircle(
            color = Color.White,
            radius = radius * 0.28f,
            center = center,
        )
        drawCircle(
            color = Color(0xFF212121),
            radius = radius * 0.28f,
            center = center,
            style = Stroke(width = strokeWidth * 0.85f),
        )
    }
}