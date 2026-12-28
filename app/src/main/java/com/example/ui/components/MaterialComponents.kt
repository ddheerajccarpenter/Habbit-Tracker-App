package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.AppDestination
import com.example.ui.glass.PILL_LENS_SHADER
import com.example.ui.theme.CanonicalCanvasSecondaryDark
import com.example.ui.theme.CocaNoir
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.StrongFontFamily
import com.example.util.HapticManager
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

private const val PILL_WIDTH_RATIO = 0.84f
private const val NAV_PILL_LIFT_SCALE = 0.16f
private const val NAV_LIFT_HOLD_MS = 140L

@Composable
fun MaterialSurface(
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
fun MaterialCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    cornerRadius: Dp? = null,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 0.85.dp,
    elevation: Dp = 0.dp,
    hazeState: HazeState? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val resolvedShape = if (cornerRadius != null) RoundedCornerShape(cornerRadius) else shape
    AppSurface(
        modifier = modifier,
        shape = resolvedShape,
        variant = variant,
        tint = tint,
        borderWidth = borderWidth,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        elevation = elevation,
        hazeState = hazeState ?: LocalHazeState.current,
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    cornerRadius: Dp? = null,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 0.85.dp,
    elevation: Dp = 0.dp,
    hazeState: HazeState? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    MaterialCard(
        modifier = modifier,
        shape = shape,
        cornerRadius = cornerRadius,
        variant = variant,
        tint = tint,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        elevation = elevation,
        hazeState = hazeState,
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassCapsule(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 0.85.dp,
    hazeState: HazeState? = null,
    content: @Composable BoxScope.() -> Unit
) {
    AppSurface(
        modifier = modifier,
        shape = shape,
        variant = variant,
        tint = tint,
        borderWidth = borderWidth,
        hazeState = hazeState ?: LocalHazeState.current,
        content = content
    )
}

@Composable
fun MaterialSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val colors = LocalAppColors.current
    val isDark = colors.isDark
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val selectItem by rememberUpdatedState(onItemSelected)
    val clampedIndex = selectedIndex.coerceIn(0, items.lastIndex)

    val trackShape = RoundedCornerShape(percent = 50)
    val pillShape = RoundedCornerShape(percent = 50)
    val trackBackdrop = rememberLayerBackdrop()
    val hazeState = LocalHazeState.current

    val indicatorPos = remember { Animatable(clampedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var dragTargetPos by remember { mutableFloatStateOf(clampedIndex.toFloat()) }
    var lastHapticIndex by remember { mutableIntStateOf(clampedIndex) }

    LaunchedEffect(clampedIndex, isDragging, reduceMotion) {
        if (!isDragging) {
            if (reduceMotion) {
                indicatorPos.snapTo(clampedIndex.toFloat())
            } else {
                indicatorPos.animateTo(
                    targetValue = clampedIndex.toFloat(),
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 560f)
                )
            }
        }
    }

    val actionProgress by animateFloatAsState(
        targetValue = if (!reduceMotion && (isDragging || isPressed)) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "segmentedActionProgress"
    )

    var jiggleOffset by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isDragging) {
        if (!isDragging) {
            jiggleOffset = 0f
            return@LaunchedEffect
        }
        var lastNanos = withFrameNanos { it }
        var elapsed = 0f
        while (isDragging) {
            var nextPos: Float? = null
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                elapsed += dt
                jiggleOffset = kotlin.math.sin(elapsed * 26f) * 1.4f * actionProgress
                val factor = if (reduceMotion) 1f else 1f - exp(-dt * 38f)
                nextPos = indicatorPos.value + (dragTargetPos - indicatorPos.value) * factor
            }
            nextPos?.let { indicatorPos.snapTo(it) }
        }
        jiggleOffset = 0f
    }

    val lensShader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember {
            try { RuntimeShader(PILL_LENS_SHADER) } catch (_: Throwable) { null }
        }
    } else null
    val lensRenderEffect = remember(lensShader) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && lensShader != null) {
            try { RenderEffect.createRuntimeShaderEffect(lensShader, "content").asComposeRenderEffect() } catch (_: Throwable) { null }
        } else null
    }

    val trackBg = if (isDark) Color.White.copy(alpha = 0.08f) else CocaNoir.copy(alpha = 0.07f)
    val pillBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.11f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.80f)))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val sideInset = 4.dp
        val slotWidth = ((maxWidth - sideInset * 2) / items.size).coerceAtLeast(1.dp)
        val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
        val pillWidthPx = slotWidthPx * PILL_WIDTH_RATIO
        val startInsetPx = with(density) { sideInset.toPx() } + (slotWidthPx - pillWidthPx) / 2f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(trackBackdrop)
                .clip(trackShape)
        ) {
            if (hazeState != null) {
                LiquidGlassBackdrop(
                    hazeState = hazeState,
                    shape = trackShape,
                    isDark = isDark,
                    variant = MaterialVariant.Regular,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(Modifier.matchParentSize().background(trackBg))
            }
            LiquidGlassHighlight(
                shape = trackShape,
                isDark = isDark,
                variant = MaterialVariant.Regular,
                borderWidth = 0.75.dp,
                tapFlareProgress = actionProgress,
                modifier = Modifier.matchParentSize()
            )
        }

        val currentVisualSlot = if (isRtl) (items.size - 1 - indicatorPos.value) else indicatorPos.value
        val stretch = if (reduceMotion) 1f else (1f + abs(dragTargetPos - indicatorPos.value) * 0.12f).coerceIn(1f, 1.24f)
        val liftScale = 1f + 0.08f * actionProgress

        Box(
            modifier = Modifier
                .width(with(density) { pillWidthPx.toDp() })
                .height(40.dp)
                .drawBackdrop(
                    backdrop = trackBackdrop,
                    shape = { pillShape },
                    effects = {
                        vibrancy()
                        lens(10.dp.toPx(), 18.dp.toPx(), chromaticAberration = false)
                    },
                    highlight = { Highlight.Default.copy(alpha = 0.25f + 0.45f * actionProgress) },
                    innerShadow = { InnerShadow(radius = 4.dp, alpha = 0.12f) },
                    layerBlock = {
                        translationX = startInsetPx + currentVisualSlot * slotWidthPx + jiggleOffset
                        scaleX = stretch * liftScale
                        scaleY = liftScale
                        shadowElevation = (3.dp.toPx() + 6.dp.toPx() * actionProgress)
                        spotShadowColor = if (isDark) Color.Black.copy(alpha = 0.50f) else CocaNoir.copy(alpha = 0.16f)
                        ambientShadowColor = if (isDark) Color.Black.copy(alpha = 0.22f) else CocaNoir.copy(alpha = 0.08f)
                        shape = pillShape
                    },
                    onDrawSurface = { drawRect(brush = pillBrush) }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlassRim(pillShape, isDark, 0.75.dp, variant = MaterialVariant.Prominent)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sideInset)
                .selectableGroup()
                .pointerInput(items.size, isRtl) {
                    val sideInsetPx = sideInset.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isPressed = true
                            isDragging = true
                            val rawPos = ((offset.x - sideInsetPx) / slotWidthPx - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                            val logical = if (isRtl) (items.size - 1) - rawPos else rawPos
                            dragTargetPos = logical
                            lastHapticIndex = logical.roundToInt().coerceIn(0, items.lastIndex)
                        },
                        onDragEnd = {
                            isDragging = false
                            isPressed = false
                            val finalIdx = dragTargetPos.roundToInt().coerceIn(0, items.lastIndex)
                            HapticManager.sliderSnap(context)
                            selectItem(finalIdx)
                        },
                        onDragCancel = {
                            isDragging = false
                            isPressed = false
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val rawPos = ((change.position.x - sideInsetPx) / slotWidthPx - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                            val logical = if (isRtl) (items.size - 1) - rawPos else rawPos
                            dragTargetPos = logical
                            val hovered = logical.roundToInt().coerceIn(0, items.lastIndex)
                            if (hovered != lastHapticIndex) {
                                lastHapticIndex = hovered
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, label ->
                val isSelected = index == clampedIndex
                val lensMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && lensShader != null && lensRenderEffect != null) {
                    Modifier.graphicsLayer {
                        val centerPx = (startInsetPx + currentVisualSlot * slotWidthPx + pillWidthPx * 0.5f) - (sideInset.toPx() + (if (isRtl) (items.size - 1 - index) else index) * slotWidthPx)
                        if (size.width > 1f && size.height > 1f) {
                            lensShader.setFloatUniform("uCenter", centerPx, size.height * 0.5f)
                            lensShader.setFloatUniform("uHalf", pillWidthPx * 0.5f, size.height * 0.42f)
                            lensShader.setFloatUniform("uZoom", 0.08f + 0.08f * actionProgress)
                            lensShader.setFloatUniform("uChroma", 0.25f * actionProgress)
                            renderEffect = lensRenderEffect
                        }
                    }
                } else Modifier

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(lensMod)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                            onClick(label = "Select $label") {
                                selectItem(index)
                                true
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            HapticManager.sliderSnap(context)
                            selectItem(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = StrongFontFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.inkPrimary else colors.inkSecondary
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    MaterialSegmentedControl(
        items = items,
        selectedIndex = selectedIndex,
        onItemSelected = onItemSelected,
        modifier = modifier
    )
}

@Composable
fun GlassSegmented(
    options: List<String>,
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSegmentedControl(
        items = options,
        selectedIndex = value,
        onItemSelected = onChange,
        modifier = modifier
    )
}

@Composable
fun MaterialButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "liquidBtnScale"
    )

    AppSurface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                HapticManager.buttonTap(context)
                onClick()
            },
        shape = shape,
        variant = variant,
        tint = tint,
        borderWidth = 0.85.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            content()
        }
    }
}

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    MaterialButton(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        variant = variant,
        tint = tint,
        enabled = enabled,
        icon = icon,
        content = content
    )
}

@Composable
fun MaterialIconButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    icon: @Composable () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "liquidIconBtnScale"
    )

    AppSurface(
        modifier = modifier
            .size(size)
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .semantics {
                role = Role.Button
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) {
                HapticManager.buttonTap(context)
                onClick()
            },
        shape = shape,
        variant = variant,
        tint = tint,
        borderWidth = 0.85.dp
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            icon()
        }
    }
}

@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    icon: @Composable () -> Unit
) {
    MaterialIconButton(
        onClick = onClick,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        variant = variant,
        tint = tint,
        enabled = enabled,
        shape = shape,
        icon = icon
    )
}

@Composable
fun LiquidGlassNavigationDock(
    destinations: List<AppDestination>,
    selectedTab: Int,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    externalPageOffsetProvider: (() -> Float)? = null,
    externalPageOffset: Float? = null,
    onDragOffset: ((fraction: Float) -> Unit)? = null,
    onDragReleased: ((targetIndex: Int) -> Unit)? = null
) {
    val activeDestinations = destinations.take(4)
    if (activeDestinations.isEmpty()) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val colors = LocalAppColors.current
    val isDark = colors.isDark
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val selectDestination by rememberUpdatedState(onDestinationSelected)
    val dragOffsetCallback by rememberUpdatedState(onDragOffset)
    val dragReleasedCallback by rememberUpdatedState(onDragReleased)
    val reduceMotion = remember { isReducedMotionEnabled(context) }

    val totalSlots = activeDestinations.size
    val clampedTab = selectedTab.coerceIn(0, totalSlots - 1)
    val resolvedHaze = hazeState ?: LocalHazeState.current
    val trackShape = RoundedCornerShape(percent = 50)
    val pillShape = RoundedCornerShape(percent = 50)
    val trackBackdrop = rememberLayerBackdrop()

    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var isLifted by remember { mutableStateOf(false) }
    var dragTargetPos by remember { mutableFloatStateOf(clampedTab.toFloat()) }
    var lastHapticIndex by remember { mutableIntStateOf(clampedTab) }
    val tapPopAnim = remember { Animatable(0f) }
    val travelingShineAnim = remember { Animatable(0f) }

    LaunchedEffect(clampedTab) {
        if (!reduceMotion) {
            travelingShineAnim.snapTo(0f)
            travelingShineAnim.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(isPressed, isDragging) {
        if (isDragging) {
            isLifted = true
        } else if (isPressed) {
            delay(NAV_LIFT_HOLD_MS)
            if (isPressed) isLifted = true
        } else {
            isLifted = false
        }
    }

    val lift by animateFloatAsState(
        targetValue = if (!reduceMotion && isLifted) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "navDockLift"
    )

    val pillBrush = remember(isDark, colors.oklchPrimary) {
        Brush.verticalGradient(
            if (isDark) listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f))
            else listOf(colors.oklchPrimary.copy(alpha = 0.22f), colors.oklchPrimary.copy(alpha = 0.11f))
        )
    }
    val liftGlowColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.28f)
    val trackTint = if (isDark) CanonicalCanvasSecondaryDark.copy(alpha = 0.48f) else Color(0x88FFFFFF)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val sideInset = 4.dp
        val slotWidth = ((maxWidth - sideInset * 2) / totalSlots).coerceAtLeast(1.dp)
        val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
        val pillWidthPx = slotWidthPx * PILL_WIDTH_RATIO
        val pillWidthDp = with(density) { pillWidthPx.toDp() }
        val startInsetPx = with(density) { sideInset.toPx() } + (slotWidthPx - pillWidthPx) / 2f

        val leftEdge = remember(slotWidthPx) { Animatable(clampedTab * slotWidthPx + startInsetPx) }
        val rightEdge = remember(slotWidthPx) { Animatable(clampedTab * slotWidthPx + startInsetPx + pillWidthPx) }

        val targetSlotProvider = externalPageOffsetProvider ?: { externalPageOffset ?: clampedTab.toFloat() }
        val liveTargetSlot = targetSlotProvider().coerceIn(0f, (totalSlots - 1).toFloat())

        LaunchedEffect(clampedTab, liveTargetSlot, isDragging, reduceMotion) {
            if (isDragging) return@LaunchedEffect
            val pos = if (externalPageOffsetProvider != null || externalPageOffset != null) liveTargetSlot else clampedTab.toFloat()
            val visualPos = if (isRtl) (totalSlots - 1 - pos) else pos
            val targetLeft = visualPos * slotWidthPx + startInsetPx
            val targetRight = targetLeft + pillWidthPx
            if (reduceMotion || (externalPageOffsetProvider != null && abs(pos - clampedTab) > 0.005f)) {
                leftEdge.snapTo(targetLeft)
                rightEdge.snapTo(targetRight)
            } else {
                val movingRight = targetLeft > leftEdge.value
                val lead = spring<Float>(dampingRatio = 0.62f, stiffness = 900f)
                val trail = spring<Float>(dampingRatio = 0.85f, stiffness = 340f)
                launch { leftEdge.animateTo(targetLeft, if (movingRight) trail else lead) }
                launch { rightEdge.animateTo(targetRight, if (movingRight) lead else trail) }
            }
        }

        LaunchedEffect(isDragging) {
            if (!isDragging) return@LaunchedEffect
            var lastNanos = withFrameNanos { it }
            while (isDragging) {
                var nextLeft = leftEdge.value
                var nextRight = rightEdge.value
                withFrameNanos { now ->
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    lastNanos = now
                    val visualPos = if (isRtl) (totalSlots - 1 - dragTargetPos) else dragTargetPos
                    val targetLeft = visualPos * slotWidthPx + startInsetPx
                    val targetRight = targetLeft + pillWidthPx
                    val movingRight = targetLeft + targetRight > leftEdge.value + rightEdge.value
                    val fast = 1f - exp(-dt * 42f)
                    val slow = 1f - exp(-dt * 16f)
                    nextLeft = leftEdge.value + (targetLeft - leftEdge.value) * (if (movingRight) slow else fast)
                    nextRight = rightEdge.value + (targetRight - rightEdge.value) * (if (movingRight) fast else slow)
                }
                leftEdge.snapTo(nextLeft)
                rightEdge.snapTo(nextRight)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isDark) 14.dp else 10.dp,
                    shape = trackShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.10f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.14f)
                )
                .layerBackdrop(trackBackdrop)
                .clip(trackShape)
        ) {
            if (resolvedHaze != null) {
                LiquidGlassBackdrop(
                    hazeState = resolvedHaze,
                    shape = trackShape,
                    isDark = isDark,
                    variant = MaterialVariant.Prominent,
                    tintColor = trackTint,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(Modifier.matchParentSize().background(trackTint))
            }
            LiquidGlassHighlight(
                shape = trackShape,
                isDark = isDark,
                borderWidth = 0.85.dp,
                variant = MaterialVariant.Prominent,
                travelingShineProgress = travelingShineAnim.value,
                tapFlareProgress = lift,
                modifier = Modifier.matchParentSize()
            )
        }

        Box(
            modifier = Modifier
                .width(pillWidthDp)
                .height(48.dp)
                .drawBackdrop(
                    backdrop = trackBackdrop,
                    shape = { pillShape },
                    effects = {
                        vibrancy()
                        lens(10.dp.toPx(), 18.dp.toPx(), chromaticAberration = false)
                    },
                    highlight = { Highlight.Default.copy(alpha = 0.24f + 0.50f * lift) },
                    innerShadow = { InnerShadow(radius = 4.dp, alpha = 0.12f) },
                    layerBlock = {
                        val l = leftEdge.value
                        val r = rightEdge.value
                        translationX = (l + r) / 2f - pillWidthPx / 2f
                        val stretch = ((r - l) / pillWidthPx).coerceIn(0.75f, 1.48f)
                        val liftScale = 1f + NAV_PILL_LIFT_SCALE * lift + 0.06f * tapPopAnim.value
                        scaleX = stretch * liftScale
                        scaleY = liftScale
                        shadowElevation = (4.dp.toPx() + 8.dp.toPx() * lift)
                        spotShadowColor = if (isDark) Color.Black.copy(alpha = 0.50f) else CocaNoir.copy(alpha = 0.18f)
                        ambientShadowColor = if (isDark) Color.Black.copy(alpha = 0.20f) else CocaNoir.copy(alpha = 0.08f)
                        shape = pillShape
                    },
                    onDrawSurface = { drawRect(brush = pillBrush) }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = lift }
                    .background(liftGlowColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlassRim(pillShape, isDark, 0.85.dp, variant = MaterialVariant.Prominent)
            )
        }

        val scope = rememberCoroutineScope()
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sideInset)
                .selectableGroup()
                .pointerInput(totalSlots, isRtl) {
                    val sideInsetPx = sideInset.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        var movedFar = false
                        val startX = down.position.x
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUpIgnoreConsumed()) {
                                change.consume()
                                break
                            }
                            if (change.positionChanged()) {
                                if (!movedFar && abs(change.position.x - startX) > 10f) {
                                    movedFar = true
                                    isDragging = true
                                }
                                if (isDragging) {
                                    change.consume()
                                    val raw = ((change.position.x - sideInsetPx) / slotWidthPx - 0.5f)
                                        .coerceIn(0f, (totalSlots - 1).toFloat())
                                    val logical = if (isRtl) (totalSlots - 1 - raw) else raw
                                    dragTargetPos = logical
                                    dragOffsetCallback?.invoke(logical)
                                    val idx = logical.roundToInt().coerceIn(0, totalSlots - 1)
                                    if (idx != lastHapticIndex) {
                                        lastHapticIndex = idx
                                        HapticManager.sliderSnap(context)
                                    }
                                }
                            }
                        }
                        val wasDragging = isDragging
                        isDragging = false
                        isPressed = false
                        if (wasDragging) {
                            val targetIdx = dragTargetPos.roundToInt().coerceIn(0, totalSlots - 1)
                            HapticManager.buttonTap(context)
                            dragReleasedCallback?.invoke(targetIdx)
                            selectDestination(activeDestinations[targetIdx])
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeDestinations.forEachIndexed { index, destination ->
                val isSelected = index == clampedTab
                LiquidGlassNavItem(
                    destination = destination,
                    isSelected = isSelected,
                    onClick = {
                        HapticManager.buttonTap(context)
                        scope.launch {
                            tapPopAnim.snapTo(1f)
                            tapPopAnim.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 500f))
                        }
                        selectDestination(destination)
                    },
                    onPressedChange = { itemPressed ->
                        if (itemPressed) isPressed = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LiquidGlassNavItem(
    destination: AppDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPressedChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalAppColors.current
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val notifyPressed by rememberUpdatedState(onPressedChange)
    LaunchedEffect(pressed) { notifyPressed(pressed) }

    val selectedColor = if (colors.isDark) colors.inkPrimary else colors.oklchPrimary
    val unselectedColor = colors.inkSecondary

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else unselectedColor,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 180),
        label = "navIconColor"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected && !reduceMotion) 1.14f else 1.0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "navIconScale"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 180),
        label = "navIconFillAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .testTag("nav_${destination.name.lowercase()}")
            .glassFocusRing(interactions, CircleShape)
            .semantics { contentDescription = destination.label }
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                interactionSource = interactions,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            contentAlignment = Alignment.Center
        ) {
            if (fillAlpha < 0.99f) {
                Icon(
                    imageVector = destination.iconOutlined,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = 1f - fillAlpha }
                )
            }
            if (fillAlpha > 0.01f) {
                Icon(
                    imageVector = destination.iconFilled,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = fillAlpha }
                )
            }
        }
    }
}

@Composable
fun FloatingLiquidGlassActionButton(
    isOpen: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalAppColors.current
    val isDark = colors.isDark
    val hazeState = LocalHazeState.current
    val trackBackdrop = rememberLayerBackdrop()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = remember { isReducedMotionEnabled(context) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.92f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "fabScale"
    )
    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 45f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.68f, stiffness = 460f),
        label = "fabRotation"
    )

    val trackColor = if (isDark) CanonicalCanvasSecondaryDark.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.78f)
    val selectedColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.75f)

    Box(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isDark) 12.dp else 8.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                HapticManager.buttonTap(context)
                onClick()
            }
            .semantics {
                role = Role.Button
                contentDescription = if (isOpen) "Close create sheet" else "Quick Create"
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .layerBackdrop(trackBackdrop)
                .clip(CircleShape)
        ) {
            if (hazeState != null) {
                LiquidGlassBackdrop(
                    hazeState = hazeState,
                    shape = CircleShape,
                    isDark = isDark,
                    variant = MaterialVariant.Prominent,
                    tintColor = trackColor,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(Modifier.matchParentSize().background(trackColor))
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBackdrop(
                    backdrop = trackBackdrop,
                    shape = { CircleShape },
                    effects = {
                        vibrancy()
                        blur(4f.dp.toPx())
                        lens(14f.dp.toPx(), 24f.dp.toPx(), chromaticAberration = false)
                    },
                    highlight = { Highlight.Default.copy(alpha = if (isDark) 0.45f else 0.35f) },
                    innerShadow = { InnerShadow(radius = 4.dp, alpha = if (isDark) 0.22f else 0.06f) },
                    onDrawSurface = { drawRect(selectedColor) }
                )
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .liquidGlassRim(CircleShape, isDark, 0.85.dp, variant = MaterialVariant.Prominent)
        )

        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = colors.inkPrimary,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer(rotationZ = rotation)
        )
    }
}

@Composable
fun LiquidGlassFloatingActionButton(
    onClick: () -> Unit,
    isOpen: Boolean = false,
    modifier: Modifier = Modifier
) {
    FloatingLiquidGlassActionButton(
        isOpen = isOpen,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun LiquidGlassProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    trackColor: Color? = null,
    progressColor: Color? = null
) {
    val colors = LocalAppColors.current
    val resolvedTrack = trackColor ?: colors.progressBarTrack
    val resolvedProgress = progressColor ?: colors.progressBarFilled
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "liquidProgressRing"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val arcSize = size.minDimension - strokePx
            val topLeft = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)

            drawArc(
                color = resolvedTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0f) {
                drawArc(
                    color = resolvedProgress,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Text(
            text = "${(animatedProgress * 100).toInt()}%",
            style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.inkPrimary
            )
        )
    }
}
