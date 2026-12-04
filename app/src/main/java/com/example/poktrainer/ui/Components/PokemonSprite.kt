package com.example.poktrainer.ui.Components
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun PokemonSprite(
    spriteUrl: String?,
    contentDescription: String?,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (spriteUrl.isNullOrBlank()) {
            PokeballPlaceholder(modifier = Modifier.fillMaxSize().padding(8.dp))
        } else {
            AsyncImage(
                model = spriteUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun PokeballPlaceholder(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outline,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.08f
        val radius = (size.minDimension - strokeWidth) / 2f
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

        drawCircle(
            color = color.copy(alpha = 0.5f),
            radius = radius,
            style = Stroke(width = strokeWidth, pathEffect = dash),
        )
        drawLine(
            color = color.copy(alpha = 0.5f),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = strokeWidth,
        )
        drawCircle(
            color = color.copy(alpha = 0.5f),
            radius = radius * 0.25f,
            style = Stroke(width = strokeWidth),
        )
    }
}

@Composable
fun PokeballIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.08f
        val radius = (size.minDimension - strokeWidth) / 2f

        drawArc(
            color = Color(0xFFC62828),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
        )
        drawArc(
            color = Color.White,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
        )
        drawCircle(
            color = Color(0xFF231918),
            radius = radius,
            style = Stroke(width = strokeWidth),
        )
        drawLine(
            color = Color(0xFF231918),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = strokeWidth,
        )
        drawCircle(
            color = Color.White,
            radius = radius * 0.26f,
        )
        drawCircle(
            color = Color(0xFF231918),
            radius = radius * 0.26f,
            style = Stroke(width = strokeWidth),
        )
    }
}
