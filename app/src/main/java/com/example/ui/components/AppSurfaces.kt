package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MaterialVariant {
    Regular,
    Prominent,
    Subtle,
    Elevated
}

typealias LiquidGlassVariant = MaterialVariant

val LocalLiquidGlassContainerSpacing = staticCompositionLocalOf<Dp> { 12.dp }

/**
 * Replaces the legacy specular glass rim with a clean solid Material 3 outline border.
 */
@Composable
fun Modifier.liquidGlassRim(
    shape: Shape = RoundedCornerShape(16.dp),
    isDark: Boolean = true,
    borderWidth: Dp = 1.dp,
    strokeWidth: Dp = borderWidth,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    interactiveProgress: Float = 0f
): Modifier {
    val color = tint?.takeIf { it != Color.Unspecified && it.alpha > 0.1f }?.copy(alpha = 0.35f)
        ?: MaterialTheme.colorScheme.outlineVariant
    return this.border(width = strokeWidth, color = color, shape = shape)
}

@Composable
fun AppSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 1.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val defaultContainer = when (variant) {
        MaterialVariant.Subtle -> scheme.surfaceContainerLowest
        MaterialVariant.Regular -> scheme.surfaceContainerLow
        MaterialVariant.Prominent -> scheme.surfaceContainer
        MaterialVariant.Elevated -> scheme.surfaceContainerHigh
    }
    val resolvedContainer = when {
        backgroundColor != null && backgroundColor != Color.Unspecified && backgroundColor.alpha >= 0.9f -> backgroundColor
        tint != null && tint != Color.Unspecified && variant == MaterialVariant.Prominent && tint == scheme.error -> scheme.errorContainer
        else -> defaultContainer
    }
    val resolvedBorderColor = when {
        borderColor != null && borderColor != Color.Unspecified -> borderColor
        tint != null && tint != Color.Unspecified && tint.alpha > 0.2f -> tint.copy(alpha = 0.4f)
        variant == MaterialVariant.Elevated && elevation > 0.dp -> Color.Transparent
        else -> scheme.outlineVariant
    }
    val border = if (borderWidth > 0.dp && resolvedBorderColor.alpha > 0f) {
        BorderStroke(borderWidth, resolvedBorderColor)
    } else null

    val shadowElev = when {
        elevation > 0.dp -> elevation.coerceAtMost(6.dp)
        else -> 0.dp
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = resolvedContainer,
            contentColor = scheme.onSurface,
            tonalElevation = 0.dp,
            shadowElevation = shadowElev,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = resolvedContainer,
            contentColor = scheme.onSurface,
            tonalElevation = 0.dp,
            shadowElevation = shadowElev,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 1.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    AppSurface(
        modifier = modifier,
        shape = shape,
        variant = variant,
        tint = tint,
        borderWidth = borderWidth,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        elevation = elevation,
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassBackdrop(
    shape: Shape,
    variant: MaterialVariant = MaterialVariant.Regular,
    isDark: Boolean = true,
    modifier: Modifier = Modifier,
    tintColor: Color? = null,
    interactiveProgress: Float = 0f
) {
    val scheme = MaterialTheme.colorScheme
    val fill = tintColor?.takeIf { it != Color.Unspecified && it.alpha >= 0.9f } ?: when (variant) {
        MaterialVariant.Subtle -> scheme.surfaceContainerLowest
        MaterialVariant.Regular -> scheme.surfaceContainerLow
        MaterialVariant.Prominent -> scheme.surfaceContainer
        MaterialVariant.Elevated -> scheme.surfaceContainerHigh
    }
    Box(modifier = modifier.background(fill, shape))
}

@Composable
fun LiquidGlassHighlight(
    shape: Shape,
    variant: MaterialVariant = MaterialVariant.Regular,
    isDark: Boolean = true,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.dp,
    tint: Color? = null,
    interactiveProgress: Float = 0f,
    travelingShineProgress: Float = 0f,
    tapFlareProgress: Float = 0f
) {
    // Solid M3 surfaces do not draw specular sheen overlays.
    if (borderWidth > 0.dp) {
        val color = tint?.takeIf { it != Color.Unspecified && it.alpha > 0.2f }?.copy(alpha = 0.4f)
            ?: MaterialTheme.colorScheme.outlineVariant
        Box(modifier = modifier.border(borderWidth, color, shape))
    }
}

@Composable
internal fun rememberPressedProgress(
    onClick: (() -> Unit)?
): Pair<Modifier, Boolean> {
    if (onClick == null) return Modifier to false
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    return Modifier.clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick) to isPressed
}
