package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.SeramondeFontFamily
import com.example.ui.theme.StrongFontFamily

@Composable
fun MaterialTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onBack: (() -> Unit)? = null,
    backLabel: String = "Back",
    actionIcon: ImageVector? = null,
    actionText: String? = null,
    actionContentDescription: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null,
    leftContent: (@Composable () -> Unit)? = null,
    rightContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val isDark = colors.isDark
    val hazeState = LocalHazeState.current

    AppSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = shape,
        variant = MaterialVariant.Elevated,
        borderWidth = 0.85.dp,
        hazeState = hazeState
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.widthIn(min = 48.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (leftContent != null) {
                    leftContent()
                } else if (onBack != null) {
                    LiquidGlassIconButton(
                        onClick = onBack,
                        contentDescription = backLabel,
                        size = 42.dp,
                        variant = MaterialVariant.Regular,
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Text(
                text = title,
                style = TextStyle(
                    fontFamily = SeramondeFontFamily,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            Box(
                modifier = Modifier.widthIn(min = 48.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (rightContent != null) {
                    LiquidGlassEffectContainer(spacing = 8.dp) {
                        rightContent()
                    }
                } else if (actionText != null && onActionClick != null) {
                    val actionButtonTextColor = if (isDark) colors.blueHorizonAccent else colors.oklchPrimary
                    LiquidGlassButton(
                        onClick = onActionClick,
                        variant = MaterialVariant.Prominent,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(36.dp)
                            .then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier)
                    ) {
                        Text(
                            text = actionText,
                            style = TextStyle(
                                fontFamily = StrongFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = actionButtonTextColor
                            )
                        )
                    }
                } else if (actionIcon != null && onActionClick != null) {
                    LiquidGlassIconButton(
                        onClick = onActionClick,
                        contentDescription = actionContentDescription,
                        size = 42.dp,
                        variant = MaterialVariant.Regular,
                        shape = CircleShape,
                        modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier
                    ) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = null,
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidGlassTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onBack: (() -> Unit)? = null,
    backLabel: String = "Back",
    actionIcon: ImageVector? = null,
    actionText: String? = null,
    actionContentDescription: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null,
    leftContent: (@Composable () -> Unit)? = null,
    rightContent: (@Composable () -> Unit)? = null
) {
    MaterialTopAppBar(
        title = title,
        modifier = modifier,
        shape = shape,
        onBack = onBack,
        backLabel = backLabel,
        actionIcon = actionIcon,
        actionText = actionText,
        actionContentDescription = actionContentDescription,
        onActionClick = onActionClick,
        actionTestTag = actionTestTag,
        leftContent = leftContent,
        rightContent = rightContent
    )
}

@Composable
fun MaterialLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    shape: Shape = RoundedCornerShape(percent = 50),
    trackColor: Color? = null,
    progressColor: Color? = null
) {
    val colors = LocalAppColors.current
    val isDark = colors.isDark
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "liquidGlassLinearProgress"
    )

    val resolvedTrack = trackColor ?: colors.progressBarTrack
    val resolvedProgress = progressColor ?: colors.progressBarFilled

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(resolvedTrack)
            .liquidGlassRim(shape = shape, isDark = isDark, borderWidth = 0.65.dp, variant = MaterialVariant.Subtle)
    ) {
        if (animatedProgress > 0f) {
            val fluidBrush = Brush.horizontalGradient(
                listOf(resolvedProgress.copy(alpha = 0.85f), resolvedProgress)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(fluidBrush)
                    .drawWithCache {
                        val sheen = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.42f),
                            0.5f to Color.White.copy(alpha = 0.10f),
                            1f to Color.Transparent
                        )
                        onDrawWithContent {
                            drawContent()
                            drawRect(sheen)
                        }
                    }
            )
        }
    }
}

@Composable
fun LiquidGlassLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    shape: Shape = RoundedCornerShape(percent = 50),
    trackColor: Color? = null,
    progressColor: Color? = null
) {
    MaterialLinearProgress(
        progress = progress,
        modifier = modifier,
        height = height,
        shape = shape,
        trackColor = trackColor,
        progressColor = progressColor
    )
}

@Composable
fun MaterialEffectContainer(
    spacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLiquidGlassContainerSpacing provides spacing) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
fun LiquidGlassEffectContainer(
    spacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    MaterialEffectContainer(spacing = spacing, content = content)
}
