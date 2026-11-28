package com.paymentreminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.paymentreminder.ui.theme.LocalAppColors

/** Corner radius shared by every glass surface. */
val GlassShape = RoundedCornerShape(24.dp)

/**
 * Extra bottom space a screen must leave so its last item can scroll above the floating
 * glass navigation bar. Zero on screens that have no navigation bar.
 */
val LocalNavBarInset = compositionLocalOf { 0.dp }

/**
 * Soft gradient backdrop with three blurred colour glows. Every screen draws on top of it, so
 * the translucent glass cards pick up its colour.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(colors.backdropTop, colors.backdropBottom)))
            .drawBehind {
                fun glow(color: Color, center: Offset, radius: Float) = drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = 0f)),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
                val w = size.width
                val h = size.height
                glow(colors.glowA, Offset(w * 0.05f, h * 0.08f), w * 0.95f)
                glow(colors.glowB, Offset(w * 1.0f, h * 0.42f), w * 0.85f)
                glow(colors.glowC, Offset(w * 0.15f, h * 0.95f), w * 0.9f)
            },
        content = content
    )
}

/** Modifier that turns any element into a frosted glass panel. */
fun Modifier.glass(
    fill: Brush,
    border: Brush,
    shape: Shape = GlassShape,
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(fill, shape)
    .border(borderWidth, border, shape)

@Composable
fun Modifier.glass(shape: Shape = GlassShape, tint: Color? = null): Modifier {
    val colors = LocalAppColors.current
    val fill = if (tint == null) {
        Brush.verticalGradient(listOf(colors.glassFillTop, colors.glassFillBottom))
    } else {
        Brush.linearGradient(listOf(tint.copy(alpha = 0.30f), tint.copy(alpha = 0.10f)))
    }
    return glass(
        fill = fill,
        border = Brush.linearGradient(listOf(colors.glassBorderLight, colors.glassBorderDark)),
        shape = shape
    )
}

/** Frosted card: translucent fill, light top-left edge, rounded corners. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = GlassShape,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.glass(shape, tint), content = content)
}

/** Small rounded pill with a coloured dot, used for payment status. */
@Composable
fun StatusPill(label: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.size(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

/** Section title used above glass cards. */
@Composable
fun GlassSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 8.dp)
    )
}

/** Text field colours that let the glass behind a field show through. */
@Composable
fun glassTextFieldColors(): TextFieldColors {
    val colors = LocalAppColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.glassFillTop,
        unfocusedContainerColor = colors.glassFillBottom,
        errorContainerColor = colors.glassFillBottom,
        unfocusedBorderColor = colors.glassBorderLight,
        focusedBorderColor = MaterialTheme.colorScheme.primary
    )
}

val GlassFieldShape = RoundedCornerShape(16.dp)
