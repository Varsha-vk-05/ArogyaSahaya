package com.example.arogyasahaya.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun GradientBackground(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")

    // Define 3 shifting colors for the gradient
    val color1 by infiniteTransition.animateColor(
        initialValue = Color(0xFFE3F2FD), // Light Blue
        targetValue = Color(0xFFF1F8E9), // Light Green
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c1"
    )

    val color2 by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFF9C4), // Light Yellow
        targetValue = Color(0xFFF3E5F5), // Light Purple
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c2"
    )

    val color3 by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFEBEE), // Light Pink
        targetValue = Color(0xFFE0F2F1), // Light Teal
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "c3"
    )

    // Animated Offset for the gradient movement
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(color1, color2, color3),
                    start = androidx.compose.ui.geometry.Offset(offset, offset),
                    end = androidx.compose.ui.geometry.Offset(offset + 1000f, offset + 1000f)
                )
            )
    ) {
        content()
    }
}
