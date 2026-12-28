package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.glass.LIQUID_GLASS_SHADER
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CanonicalCanvasSecondaryDark
import com.example.ui.theme.CanonicalGlassFillBaseDark
import com.example.ui.theme.CanonicalGlassFillElevatedDark
import com.example.ui.theme.LocalAppColors
import com.skydoves.cloudy.cloudy
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.min

enum class MaterialVariant {
    Regular,
    Prominent,
    Subtle,
    Elevated
}

typealias LiquidGlassVariant = MaterialVariant

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalLiquidGlassContainerSpacing = staticCompositionLocalOf<Dp> { 12.dp }

fun Modifier.liquidGlassRim(
    shape: Shape = RoundedCornerShape(20.dp),
    isDark: Boolean = true,
    borderWidth: Dp = 0.85.dp,
    strokeWidth: Dp = borderWidth,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    interactiveProgress: Float = 0f
): Modifier = this.drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = Path().apply {
        when (outline) {
            is Outline.Rectangle -> addRect(outline.rect)
            is Outline.Rounded -> addRoundRect(outline.roundRect)
            is Outline.Generic -> addPath(outline.path)
        }
    }
    val boost = if (variant == MaterialVariant.Prominent || variant == MaterialVariant.Elevated) 0.14f else 0f
    val touchBoost = 0.12f * interactiveProgress.coerceIn(0f, 1f)
    val strokePx = strokeWidth.toPx()
    val rimColors = if (isDark) {
        listOf(
            (tint ?: Color.White).copy(alpha = (0.36f + boost + touchBoost).coerceIn(0f, 1f)),
            Color.White.copy(alpha = (0.14f + touchBoost * 0.4f).coerceIn(0f, 1f)),
            Color.White.copy(alpha = 0.08f)
        )
    } else {
        listOf(
            (tint ?: Color.White).copy(alpha = (0.78f + boost * 0.4f + touchBoost).coerceIn(0f, 1f)),
            Color(0xFF3E2C23).copy(alpha = 0.11f),
            Color(0xFF3E2C23).copy(alpha = 0.07f)
        )
    }
    val brush = Brush.verticalGradient(rimColors, 0f, size.height.coerceAtLeast(1f))
    onDrawWithContent {
        drawContent()
        drawPath(path = path, brush = brush, style = Stroke(width = strokePx))
    }
}

@Composable
fun AppSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 0.85.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 0.dp,
    hazeState: HazeState? = LocalHazeState.current,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalAppColors.current.isDark
    val defaultBorder = CardBorder
    val effectiveTint = tint?.takeIf { it != Color.Unspecified }
        ?: backgroundColor?.takeIf { it != Color.Unspecified && it.alpha in 0.01f..0.45f }
    val customWash = backgroundColor?.takeIf {
        it != Color.Unspecified && it != effectiveTint
    }
    val customBorder = borderColor?.takeIf { it != Color.Unspecified && it != defaultBorder }

    val clickModifier = if (onClick != null) {
        Modifier.bounceClick(shine = true, shape = shape, onClick = onClick)
    } else Modifier

    val shadowModifier = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.22f else 0.07f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.28f else 0.10f)
        )
    } else Modifier

    Box(
        modifier = modifier
            .then(shadowModifier)
            .then(clickModifier)
            .clip(shape)
    ) {
        LiquidGlassBackdrop(
            hazeState = hazeState,
            shape = shape,
            isDark = isDark,
            variant = variant,
            tintColor = effectiveTint,
            modifier = Modifier.matchParentSize()
        )
        if (customWash != null) {
            Box(Modifier.matchParentSize().background(customWash))
        }
        LiquidGlassHighlight(
            shape = shape,
            variant = variant,
            isDark = isDark,
            borderWidth = borderWidth,
            tint = effectiveTint,
            modifier = Modifier.matchParentSize()
        )
        if (customBorder != null) {
            Box(Modifier.matchParentSize().border(borderWidth, customBorder, shape))
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 0.85.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 0.dp,
    hazeState: HazeState? = LocalHazeState.current,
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
        hazeState = hazeState,
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassBackdrop(
    shape: Shape,
    variant: MaterialVariant = MaterialVariant.Regular,
    isDark: Boolean = LocalAppColors.current.isDark,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHazeState.current,
    tintColor: Color? = null,
    interactiveProgress: Float = 0f
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val resolvedTint = tintColor ?: when (variant) {
        MaterialVariant.Prominent, MaterialVariant.Elevated ->
            if (isDark) CanonicalGlassFillElevatedDark.copy(alpha = 0.56f) else Color.White.copy(alpha = 0.72f)
        MaterialVariant.Subtle ->
            if (isDark) CanonicalCanvasSecondaryDark.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.42f)
        MaterialVariant.Regular ->
            if (isDark) CanonicalGlassFillBaseDark.copy(alpha = 0.44f) else Color.White.copy(alpha = 0.58f)
    }

    val fallbackFill = when (variant) {
        MaterialVariant.Prominent, MaterialVariant.Elevated ->
            if (isDark) CanonicalGlassFillElevatedDark.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f)
        MaterialVariant.Subtle ->
            if (isDark) CanonicalCanvasSecondaryDark.copy(alpha = 0.74f) else Color.White.copy(alpha = 0.76f)
        MaterialVariant.Regular ->
            if (isDark) CanonicalGlassFillBaseDark.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.84f)
    }

    val shader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember {
            try {
                RuntimeShader(LIQUID_GLASS_SHADER)
            } catch (_: Throwable) {
                null
            }
        }
    } else null

    val renderEffect = remember(shader) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
            try {
                RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
            } catch (_: Throwable) {
                null
            }
        } else null
    }

    val refractionModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null && renderEffect != null) {
        val bandPx = with(density) { (18.dp - 2.dp * interactiveProgress).toPx() }
        val dispPx = with(density) { (7.dp + 2.dp * interactiveProgress).toPx() }
        val baseFresnel = when (variant) {
            MaterialVariant.Prominent, MaterialVariant.Elevated -> if (isDark) 0.26f else 0.14f
            MaterialVariant.Subtle -> if (isDark) 0.14f else 0.06f
            MaterialVariant.Regular -> if (isDark) 0.20f else 0.10f
        }
        val fresnel = baseFresnel + 0.08f * interactiveProgress

        Modifier.graphicsLayer {
            val outline = shape.createOutline(size, layoutDirection, density)
            val radiusPx = when (outline) {
                is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
                else -> 0f
            }.coerceIn(0f, min(size.width, size.height) * 0.5f)
            if (size.width > 1f && size.height > 1f) {
                shader.setFloatUniform("uSize", size.width, size.height)
                shader.setFloatUniform("uRadius", radiusPx)
                shader.setFloatUniform("uBand", bandPx)
                shader.setFloatUniform("uDisp", dispPx)
                shader.setFloatUniform("uFresnel", fresnel)
                this.renderEffect = renderEffect
            }
            clip = false
        }
    } else Modifier

    val blurModifier = if (hazeState != null) {
        Modifier.hazeEffect(state = hazeState) {
            blurRadius = when (variant) {
                MaterialVariant.Prominent, MaterialVariant.Elevated -> 24.dp
                MaterialVariant.Subtle -> 16.dp
                MaterialVariant.Regular -> 20.dp
            }
            noiseFactor = if (isDark) 0.03f else 0f
            tints = listOf(HazeTint(resolvedTint))
            fallbackTint = HazeTint(fallbackFill)
        }
    } else {
        Modifier
            .cloudy(radius = 18)
            .background(fallbackFill)
    }

    Box(
        modifier = modifier
            .then(refractionModifier)
            .clip(shape)
            .then(blurModifier)
            .then(
                if (tintColor != null && hazeState == null) {
                    Modifier.background(tintColor.copy(alpha = if (variant == MaterialVariant.Prominent) 0.28f else 0.14f))
                } else Modifier
            )
    )
}

@Composable
fun LiquidGlassHighlight(
    shape: Shape,
    variant: MaterialVariant = MaterialVariant.Regular,
    isDark: Boolean = LocalAppColors.current.isDark,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 0.85.dp,
    tint: Color? = null,
    interactiveProgress: Float = 0f,
    travelingShineProgress: Float = 0f,
    tapFlareProgress: Float = 0f
) {
    val sheenTop = when (variant) {
        MaterialVariant.Prominent, MaterialVariant.Elevated -> if (isDark) 0.14f else 0.34f
        MaterialVariant.Subtle -> if (isDark) 0.04f else 0.14f
        MaterialVariant.Regular -> if (isDark) 0.08f else 0.22f
    }

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val sheenBrush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = (sheenTop + 0.06f * interactiveProgress).coerceIn(0f, 1f)),
                    0.5f to Color.White.copy(alpha = if (isDark) 0.02f else 0.08f),
                    1f to Color.White.copy(alpha = if (isDark) 0.05f else 0.04f)
                )
                val travelingX = size.width * travelingShineProgress
                val shineBrush = if (travelingShineProgress > 0.01f && travelingShineProgress < 0.99f) {
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = if (isDark) 0.16f else 0.32f), Color.Transparent),
                        start = Offset(travelingX - size.width * 0.28f, 0f),
                        end = Offset(travelingX + size.width * 0.28f, size.height)
                    )
                } else null
                onDrawWithContent {
                    drawRect(sheenBrush)
                    if (shineBrush != null) {
                        drawRect(shineBrush)
                    }
                    if (tapFlareProgress > 0.01f) {
                        drawRect(Color.White.copy(alpha = tapFlareProgress * 0.14f))
                    }
                    drawContent()
                }
            }
            .liquidGlassRim(
                shape = shape,
                isDark = isDark,
                borderWidth = borderWidth,
                variant = variant,
                tint = tint,
                interactiveProgress = interactiveProgress
            )
    )
}

@Composable
internal fun rememberPressedProgress(
    onClick: (() -> Unit)?
): Pair<Modifier, Boolean> {
    if (onClick == null) return Modifier to false
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    return Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick) to isPressed
}
