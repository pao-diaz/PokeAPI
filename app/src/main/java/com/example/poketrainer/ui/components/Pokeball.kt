package com.example.poketrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Pokeball(modifier: Modifier = Modifier, diameter: Dp = 72.dp) {
    Canvas(modifier.size(diameter)) {
        val r = this.size.minDimension / 2f
        drawCircle(Color.White, r, Offset(this.size.width / 2, this.size.height / 2))
        drawArc(Color(0xFFCC2936), 180f, 180f, true)
        drawLine(Color.Black, Offset(0f, this.size.height / 2), Offset(this.size.width, this.size.height / 2), 5f)
        drawCircle(Color.Black, r, style = Stroke(4f))
        drawCircle(Color.White, r * .22f, style = Stroke(5f))
        drawCircle(Color.Black, r * .12f)
    }
}
