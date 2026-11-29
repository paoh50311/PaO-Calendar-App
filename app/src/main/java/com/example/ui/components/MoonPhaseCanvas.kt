package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.MoonPhase
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.NewMoonIndigo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

@Composable
fun MoonPhaseCanvas(
    monthDay: Int,
    monthLength: Int,
    moonPhase: MoonPhase,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    contentDescriptionText: String = "Moon phase"
) {
    val litHighlight = Color(0xFFFFF4C8)
    val litCore = FullMoonGold
    val litShadow = Color(0xFFA96E05)
    val darkHighlight = Color(0xFF546387)
    val darkCore = NewMoonIndigo
    val darkDeep = Color(0xFF1E2434)
    val rimColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val moonRadius = radius * 0.80f

        // Drop shadow beneath the 3D lunar sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(center.x + radius * 0.08f, center.y + radius * 0.14f),
                radius = moonRadius * 1.15f
            ),
            radius = moonRadius * 1.15f,
            center = Offset(center.x + radius * 0.08f, center.y + radius * 0.14f)
        )

        // Radiant volumetric halo for Full Moon
        if (moonPhase == MoonPhase.FULL_MOON) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(litCore.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = radius * 1.25f
                ),
                radius = radius * 1.25f,
                center = center
            )
        }

        // 3D Dark Side Sphere Shading
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(darkHighlight, darkCore, darkDeep),
                center = Offset(center.x - moonRadius * 0.28f, center.y - moonRadius * 0.28f),
                radius = moonRadius * 1.45f
            ),
            radius = moonRadius,
            center = center
        )

        val phaseFraction = when (moonPhase) {
            MoonPhase.FULL_MOON -> 0.5f
            MoonPhase.NEW_MOON -> 0.0f
            MoonPhase.WAXING -> (monthDay.toFloat() / 15f) * 0.5f
            MoonPhase.WANING -> 0.5f + ((monthDay - 15).toFloat() / (monthLength - 15).coerceAtLeast(1)) * 0.5f
        }

        val litSphereBrush = Brush.radialGradient(
            colors = listOf(litHighlight, litCore, litShadow),
            center = Offset(center.x - moonRadius * 0.32f, center.y - moonRadius * 0.32f),
            radius = moonRadius * 1.45f
        )

        if (moonPhase == MoonPhase.FULL_MOON) {
            drawCircle(brush = litSphereBrush, radius = moonRadius, center = center)
        } else if (moonPhase != MoonPhase.NEW_MOON) {
            val angle = phaseFraction * 2.0 * PI
            val terminatorScale = abs(cos(angle)).toFloat()
            val isWaxing = phaseFraction < 0.5f

            val litPath = Path().apply {
                val ovalRect = Rect(
                    center.x - moonRadius,
                    center.y - moonRadius,
                    center.x + moonRadius,
                    center.y + moonRadius
                )
                if (isWaxing) {
                    arcTo(ovalRect, -90f, 180f, true)
                    val innerRx = moonRadius * terminatorScale
                    val innerRect = Rect(
                        center.x - innerRx,
                        center.y - moonRadius,
                        center.x + innerRx,
                        center.y + moonRadius
                    )
                    if (phaseFraction < 0.25f) {
                        arcTo(innerRect, 90f, -180f, false)
                    } else {
                        arcTo(innerRect, 90f, 180f, false)
                    }
                } else {
                    arcTo(ovalRect, 90f, 180f, true)
                    val innerRx = moonRadius * terminatorScale
                    val innerRect = Rect(
                        center.x - innerRx,
                        center.y - moonRadius,
                        center.x + innerRx,
                        center.y + moonRadius
                    )
                    if (phaseFraction < 0.75f) {
                        arcTo(innerRect, -90f, 180f, false)
                    } else {
                        arcTo(innerRect, -90f, -180f, false)
                    }
                }
                close()
            }
            drawPath(path = litPath, brush = litSphereBrush)
        }

        // Subtle 3D lunar crater & specular gloss dots
        drawCircle(
            color = Color.White.copy(alpha = 0.26f),
            radius = moonRadius * 0.14f,
            center = Offset(center.x - moonRadius * 0.34f, center.y - moonRadius * 0.34f)
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.08f),
            radius = moonRadius * 0.10f,
            center = Offset(center.x + moonRadius * 0.24f, center.y + moonRadius * 0.18f)
        )

        // Rim light border
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.65f), rimColor),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height)
            ),
            radius = moonRadius,
            center = center,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun PaoWovenDiamondStrip(
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.secondary
) {
    Canvas(modifier = modifier) {
        val h = size.height
        val step = h * 1.4f
        var x = 0f
        var index = 0
        while (x < size.width) {
            val midX = x + step / 2f
            val midY = h / 2f
            val halfW = step * 0.36f
            val halfH = h * 0.42f
            val path = Path().apply {
                moveTo(midX, midY - halfH)
                lineTo(midX + halfW, midY)
                lineTo(midX, midY + halfH)
                lineTo(midX - halfW, midY)
                close()
            }
            drawPath(
                path = path,
                color = if (index % 2 == 0) primaryColor.copy(alpha = 0.35f) else accentColor.copy(alpha = 0.42f)
            )
            x += step
            index++
        }
    }
}
