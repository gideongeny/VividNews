package com.gideongeny.scrollable.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass container with layered translucent fill, specular top edge highlight,
 * and hairline glass border. Designed for overlays (Live TV, Weather, Floating Nav)
 * and editorial cards.
 */
@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    alpha: Float = 0.52f,
    darkOverlay: Boolean = isSystemInDarkTheme(),
    borderWidth: Dp = 0.85.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val baseColor = if (darkOverlay) Color(0xFF10141B) else Color(0xFFFFFFFF)
    val topSheen = if (darkOverlay) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.72f)
    val bottomTint = baseColor.copy(alpha = alpha)
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (darkOverlay) 0.34f else 0.75f),
            Color.White.copy(alpha = if (darkOverlay) 0.08f else 0.25f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = (alpha + 0.12f).coerceAtMost(0.92f)),
                        bottomTint
                    )
                )
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(topSheen, Color.Transparent)
                )
            )
            .border(width = borderWidth, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    darkOverlay: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(50)
    val containerColor = if (darkOverlay) {
        Color(0xFF0E1218).copy(alpha = 0.44f)
    } else {
        Color.White.copy(alpha = 0.62f)
    }
    val borderColor = Color.White.copy(alpha = if (darkOverlay) 0.28f else 0.65f)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(0.8.dp, borderColor),
            contentColor = if (darkOverlay) Color.White else MaterialTheme.colorScheme.onSurface
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                content()
            }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(0.8.dp, borderColor),
            contentColor = if (darkOverlay) Color.White else MaterialTheme.colorScheme.onSurface
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                content()
            }
        }
    }
}
