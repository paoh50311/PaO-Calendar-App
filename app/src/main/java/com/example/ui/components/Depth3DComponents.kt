package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A sculpted 3D-extruded card with a tactile bottom lip, top specular highlight,
 * and optional spring press-down animation.
 */
@Composable
fun Sculpted3DCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    lipColor: Color? = null,
    depth: Dp = 5.dp,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.35f
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && onClick != null) depth * 0.65f else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "3d_card_press"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "3d_card_scale"
    )

    val resolvedLip = lipColor ?: if (isDark) {
        Color.Black.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }

    val topRimColor = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    val bottomRimColor = if (isDark) {
        Color.Black.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (isPressed && onClick != null) elevation / 2 else elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.22f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.18f)
            )
            .clip(shape)
            .background(resolvedLip)
            .padding(bottom = (depth - pressOffset).coerceAtLeast(1.dp))
    ) {
        val baseModifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        containerColor,
                        containerColor.copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(topRimColor, bottomRimColor)
                ),
                shape = shape
            )

        val clickableModifier = if (onClick != null) {
            baseModifier.clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
        } else {
            baseModifier
        }

        Box(
            modifier = clickableModifier,
            content = content
        )
    }
}

/**
 * 3D-shaded directional compass showing Nagahle (Dragon Head direction:
 * 0 = West, 1 = North, 2 = East, 3 = South).
 */
@Composable
fun Nagahle3DCompass(
    direction: Int,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val targetAngle = when (direction) {
        0 -> 270f // West
        1 -> 0f   // North
        2 -> 90f  // East
        else -> 180f // South
    }
    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow),
        label = "compass_angle"
    )

    val primary = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val rimHighlight = Color.White.copy(alpha = 0.5f)
    val rimShadow = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)

        // 3D base disc with radial highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(surfaceColor, surfaceColor.copy(alpha = 0.72f)),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.3f
            ),
            radius = r * 0.92f,
            center = c
        )

        // Beveled 3D outer ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(rimHighlight, rimShadow),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height)
            ),
            radius = r * 0.92f,
            center = c,
            style = Stroke(width = 2.dp.toPx())
        )

        // Cardinal tick marks
        for (i in 0..3) {
            rotate(degrees = i * 90f, pivot = c) {
                drawLine(
                    color = rimShadow,
                    start = Offset(c.x, c.y - r * 0.78f),
                    end = Offset(c.x, c.y - r * 0.64f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Animated 3D Compass Needle
        rotate(degrees = animatedAngle, pivot = c) {
            val northPointer = Path().apply {
                moveTo(c.x, c.y - r * 0.62f)
                lineTo(c.x + r * 0.18f, c.y)
                lineTo(c.x - r * 0.18f, c.y)
                close()
            }
            val southTail = Path().apply {
                moveTo(c.x, c.y + r * 0.52f)
                lineTo(c.x + r * 0.14f, c.y)
                lineTo(c.x - r * 0.14f, c.y)
                close()
            }
            drawPath(northPointer, color = primary)
            drawPath(southTail, color = gold.copy(alpha = 0.65f))
            drawCircle(color = Color.White, radius = r * 0.11f, center = c)
        }
    }
}
