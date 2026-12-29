package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppDestination
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.areaPreservingStretch
import com.example.ui.motion.nearestSlotIndex
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberClamp
import com.example.ui.theme.EspressoNavActiveContentDark
import com.example.ui.theme.EspressoNavActiveContentLight
import com.example.ui.theme.EspressoNavBorderDark
import com.example.ui.theme.EspressoNavBorderLight
import com.example.ui.theme.EspressoNavContainerDark
import com.example.ui.theme.EspressoNavContainerLight
import com.example.ui.theme.EspressoNavInactiveContentDark
import com.example.ui.theme.EspressoNavInactiveContentLight
import com.example.ui.theme.EspressoNavPillDark
import com.example.ui.theme.EspressoNavPillLight
import com.example.ui.theme.LocalAppColors
import com.example.util.HapticManager
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val NAV_PILL_WIDTH_RATIO = 0.88f

@Composable
fun MaterialSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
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
fun MaterialCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    cornerRadius: Dp? = null,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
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
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    cornerRadius: Dp? = null,
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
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
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassCapsule(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(percent = 50),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    AppSurface(
        modifier = modifier,
        shape = shape,
        variant = variant,
        tint = tint,
        borderWidth = borderWidth,
        content = content
    )
}

/**
 * Expressive Material 3 segmented control with spring-sliding indicator,
 * subtle horizontal stretch, and soft-pillow tactile response.
 */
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
    val scheme = MaterialTheme.colorScheme
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val selectItem by rememberUpdatedState(onItemSelected)
    val clampedIndex = selectedIndex.coerceIn(0, items.lastIndex)

    val trackShape = RoundedCornerShape(percent = 50)
    val indicatorPos = remember { Animatable(clampedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticIndex by remember { mutableIntStateOf(clampedIndex) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(clampedIndex, isDragging, reduceMotion) {
        if (!isDragging) {
            if (reduceMotion) {
                indicatorPos.snapTo(clampedIndex.toFloat())
            } else {
                indicatorPos.animateTo(
                    targetValue = clampedIndex.toFloat(),
                    animationSpec = AppleMotionSpecs.SegmentedSlide
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(trackShape)
            .background(scheme.surfaceContainerHigh, trackShape)
            .border(1.dp, scheme.outlineVariant, trackShape),
        contentAlignment = Alignment.CenterStart
    ) {
        val inset = 4.dp
        val insetPx = with(density) { inset.toPx() }
        val innerWidthPx = with(density) { (maxWidth - inset * 2).toPx() }.coerceAtLeast(1f)
        val slotWidthPx = (innerWidthPx / items.size).coerceAtLeast(1f)
        val slotWidthDp = with(density) { slotWidthPx.toDp() }
        val visualSlot = if (isRtl) (items.size - 1 - indicatorPos.value) else indicatorPos.value
        val (stretchX, stretchY) = if (reduceMotion) {
            1f to 1f
        } else {
            areaPreservingStretch(abs(indicatorPos.velocity) * 280f, maxStretch = 0.08f, velocityScale = 1400f)
        }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (insetPx + visualSlot * slotWidthPx).roundToInt(),
                        y = 0
                    )
                }
                .width(slotWidthDp)
                .height(40.dp)
                .graphicsLayer {
                    scaleX = if (isDragging) 1.04f else stretchX
                    scaleY = if (isDragging) 0.96f else stretchY
                }
                .clip(trackShape)
                .background(scheme.primaryContainer, trackShape)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = inset)
                .selectableGroup()
                .pointerInput(items.size, isRtl) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val pos = tabPositionAt(offset.x - insetPx, slotWidthPx, items.size, isRtl)
                            lastHapticIndex = pos.roundToInt().coerceIn(0, items.lastIndex)
                            scope.launch { indicatorPos.snapTo(pos) }
                        },
                        onDragEnd = {
                            val finalIdx = indicatorPos.value.roundToInt().coerceIn(0, items.lastIndex)
                            isDragging = false
                            HapticManager.sliderSnap(context)
                            selectItem(finalIdx)
                        },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val pos = tabPositionAt(change.position.x - insetPx, slotWidthPx, items.size, isRtl)
                            val hovered = pos.roundToInt().coerceIn(0, items.lastIndex)
                            if (hovered != lastHapticIndex) {
                                lastHapticIndex = hovered
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            scope.launch { indicatorPos.snapTo(pos) }
                        }
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, label ->
                val isSelected = index == clampedIndex
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    animationSpec = if (reduceMotion) snap() else tween(150),
                    label = "segLabelColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .bounceClick(level = InteractionLevel.MICRO, shape = trackShape) {
                            HapticManager.sliderSnap(context)
                            selectItem(index)
                        }
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                            onClick(label = "Select $label") {
                                selectItem(index)
                                true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
    MaterialSegmentedControl(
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
    shape: Shape = RoundedCornerShape(16.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) 0.955f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "matBtnPillowScale"
    )
    val isDestructive = tint != null && (tint == scheme.error || tint == Color(0xFFDC2626))
    val container = when {
        !enabled -> scheme.onSurface.copy(alpha = 0.12f)
        isDestructive && variant == MaterialVariant.Prominent -> scheme.errorContainer
        tint != null && tint != Color.Unspecified && variant == MaterialVariant.Prominent -> scheme.primary
        variant == MaterialVariant.Prominent -> scheme.primaryContainer
        variant == MaterialVariant.Elevated -> scheme.surfaceContainerHigh
        variant == MaterialVariant.Subtle -> Color.Transparent
        else -> scheme.surfaceContainerLow
    }
    val contentColor = when {
        !enabled -> scheme.onSurface.copy(alpha = 0.38f)
        isDestructive -> scheme.onErrorContainer
        tint != null && tint != Color.Unspecified && variant == MaterialVariant.Prominent -> scheme.onPrimary
        variant == MaterialVariant.Prominent -> scheme.onPrimaryContainer
        else -> scheme.onSurface
    }
    val border = when {
        variant == MaterialVariant.Regular -> BorderStroke(1.dp, scheme.outlineVariant)
        isDestructive && variant != MaterialVariant.Prominent -> BorderStroke(1.dp, scheme.error.copy(alpha = 0.5f))
        else -> null
    }

    Surface(
        onClick = {
            if (enabled) {
                HapticManager.buttonTap(context)
                onClick()
            }
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = shape,
        color = container,
        contentColor = contentColor,
        border = border
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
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
}

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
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
    val scheme = MaterialTheme.colorScheme
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) 0.91f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "matIconBtnPillowScale"
    )
    val container = when (variant) {
        MaterialVariant.Prominent -> scheme.primaryContainer
        MaterialVariant.Elevated -> scheme.surfaceContainerHigh
        else -> Color.Transparent
    }
    val contentColor = when {
        !enabled -> scheme.onSurface.copy(alpha = 0.38f)
        tint != null && tint != Color.Unspecified -> tint
        variant == MaterialVariant.Prominent -> scheme.onPrimaryContainer
        else -> scheme.onSurface
    }

    Surface(
        onClick = {
            if (enabled) {
                HapticManager.buttonTap(context)
                onClick()
            }
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .size(size.coerceAtLeast(48.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.Button
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        shape = shape,
        color = container,
        contentColor = contentColor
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

/**
 * Floating Espresso-Brown Rubber-Dock Navigation Pill keeping smooth hold-and-slide capsule physics,
 * momentum projection, area-preserving stretch, icon pop, and soft-pillow press response
 * (solid Material 3 surfaces, zero liquid glass optics/refraction).
 */
@Composable
fun LiquidGlassNavigationDock(
    destinations: List<AppDestination>,
    selectedTab: Int,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    externalPageOffsetProvider: (() -> Float)? = null,
    externalPageOffset: Float? = null,
    onDragOffset: ((fraction: Float) -> Unit)? = null,
    onDragReleased: ((targetIndex: Int) -> Unit)? = null
) {
    val activeDestinations = destinations.take(4)
    if (activeDestinations.isEmpty()) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val isDark = LocalAppColors.current.isDark
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val selectDestination by rememberUpdatedState(onDestinationSelected)
    val dragOffsetCallback by rememberUpdatedState(onDragOffset)
    val dragReleasedCallback by rememberUpdatedState(onDragReleased)
    val reduceMotion = remember { isReducedMotionEnabled(context) }

    val totalSlots = activeDestinations.size
    val clampedTab = selectedTab.coerceIn(0, totalSlots - 1)
    val trackShape = RoundedCornerShape(percent = 50)
    val pillShape = RoundedCornerShape(percent = 50)

    val containerColor = if (isDark) EspressoNavContainerDark else EspressoNavContainerLight
    val containerBorder = if (isDark) EspressoNavBorderDark else EspressoNavBorderLight
    val pillColor = if (isDark) EspressoNavPillDark else EspressoNavPillLight
    val activeContentColor = if (isDark) EspressoNavActiveContentDark else EspressoNavActiveContentLight
    val inactiveContentColor = if (isDark) EspressoNavInactiveContentDark else EspressoNavInactiveContentLight

    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var dragTargetPos by remember { mutableFloatStateOf(clampedTab.toFloat()) }
    var dockNudgeTargetPx by remember { mutableFloatStateOf(0f) }
    var dragReleaseVelPx by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(clampedTab) }
    val tapPopAnim = remember { Animatable(0f) }
    val dockNudgeX = remember { Animatable(0f) }

    LaunchedEffect(dockNudgeTargetPx, isDragging, reduceMotion) {
        if (isDragging && !reduceMotion) {
            dockNudgeX.snapTo(dockNudgeTargetPx)
        } else if (reduceMotion) {
            dockNudgeX.snapTo(0f)
        } else {
            dockNudgeX.animateTo(0f, AppleMotionSpecs.MomentumThrow)
        }
    }

    val isLifted = isDragging || isPressed
    val dockPillowScale by animateFloatAsState(
        targetValue = if (!reduceMotion && isPressed && !isDragging) 0.978f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "navDockPillowScale"
    )
    val lift by animateFloatAsState(
        targetValue = if (!reduceMotion && isLifted) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "navDockLift"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                translationX = dockNudgeX.value
                scaleX = dockPillowScale
                scaleY = dockPillowScale
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val sideInset = 6.dp
        val slotWidth = ((maxWidth - sideInset * 2) / totalSlots).coerceAtLeast(1.dp)
        val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
        val pillWidthPx = slotWidthPx * NAV_PILL_WIDTH_RATIO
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
                dragReleaseVelPx = 0f
                leftEdge.snapTo(targetLeft)
                rightEdge.snapTo(targetRight)
            } else {
                val initVelPx = dragReleaseVelPx
                dragReleaseVelPx = 0f
                val movingRight = targetLeft > leftEdge.value
                val lead = AppleMotionSpecs.DockLead
                val trail = AppleMotionSpecs.DockTrail
                launch { leftEdge.animateTo(targetLeft, if (movingRight) trail else lead, initialVelocity = initVelPx) }
                launch { rightEdge.animateTo(targetRight, if (movingRight) lead else trail, initialVelocity = initVelPx) }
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
                    val fast = 1f - exp(-dt * 48f)
                    val slow = 1f - exp(-dt * 18f)
                    nextLeft = leftEdge.value + (targetLeft - leftEdge.value) * (if (movingRight) slow else fast)
                    nextRight = rightEdge.value + (targetRight - rightEdge.value) * (if (movingRight) fast else slow)
                }
                leftEdge.snapTo(nextLeft)
                rightEdge.snapTo(nextRight)
            }
        }

        // Solid floating warm brown pill shell
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isDark) 12.dp else 10.dp,
                    shape = trackShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.35f)
                )
                .clip(trackShape)
                .background(containerColor, trackShape)
                .border(1.dp, containerBorder, trackShape)
        )

        // Sliding cream/caramel capsule indicator inside the brown pill
        Box(
            modifier = Modifier
                .width(pillWidthDp)
                .height(52.dp)
                .graphicsLayer {
                    val l = leftEdge.value
                    val r = rightEdge.value
                    translationX = (l + r) / 2f - pillWidthPx / 2f
                    val stretch = ((r - l) / pillWidthPx).coerceIn(0.84f, 1.44f)
                    val liftScale = 1f + 0.03f * lift + 0.05f * tapPopAnim.value
                    scaleX = stretch * liftScale
                    scaleY = (liftScale / sqrt(stretch)).coerceIn(0.82f, 1.18f)
                    shape = pillShape
                    clip = true
                }
                .clip(pillShape)
                .background(pillColor, pillShape)
        )

        val scope = rememberCoroutineScope()
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = sideInset)
                .selectableGroup()
                .pointerInput(totalSlots, isRtl) {
                    val sideInsetPx = sideInset.toPx()
                    val tracker = VelocityTracker()
                    awaitEachGesture {
                        tracker.resetTracking()
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        var movedFar = false
                        val startX = down.position.x
                        val currentVisual = if (isRtl) (totalSlots - 1 - clampedTab) else clampedTab
                        val currentCenterX = sideInsetPx + (currentVisual + 0.5f) * slotWidthPx
                        val grabOffsetPx = if (abs(startX - currentCenterX) <= slotWidthPx * 0.65f) (startX - currentCenterX) else 0f

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUpIgnoreConsumed()) {
                                change.consume()
                                break
                            }
                            if (change.positionChanged()) {
                                tracker.addPointerInputChange(change)
                                if (!movedFar && abs(change.position.x - startX) > 10f) {
                                    movedFar = true
                                    isDragging = true
                                }
                                if (isDragging) {
                                    change.consume()
                                    val raw = (change.position.x - grabOffsetPx - sideInsetPx) / slotWidthPx - 0.5f
                                    val logicalRaw = if (isRtl) (totalSlots - 1 - raw) else raw
                                    val clamped = rubberClamp(logicalRaw, 0f, (totalSlots - 1).toFloat(), dimension = 0.45f)
                                    dragTargetPos = clamped
                                    val clampedZeroMax = clamped.coerceIn(0f, (totalSlots - 1).toFloat())
                                    val overshootVisual = if (isRtl) -(clamped - clampedZeroMax) else (clamped - clampedZeroMax)
                                    dockNudgeTargetPx = overshootVisual * slotWidthPx * 0.30f
                                    dragOffsetCallback?.invoke(clampedZeroMax)
                                    val idx = clampedZeroMax.roundToInt().coerceIn(0, totalSlots - 1)
                                    if (idx != lastHapticIndex) {
                                        lastHapticIndex = idx
                                        HapticManager.sliderSnap(context)
                                    }
                                }
                            }
                        }
                        val wasDragging = isDragging
                        val velPx = if (wasDragging) tracker.calculateVelocity().x else 0f
                        dockNudgeTargetPx = 0f
                        isDragging = false
                        isPressed = false
                        if (wasDragging) {
                            val logicalVelSlots = (if (isRtl) -velPx else velPx) / slotWidthPx
                            val projectedSlot = projectMomentum(
                                position = dragTargetPos,
                                velocityPerSecond = logicalVelSlots,
                                decelerationRate = 0.992f
                            )
                            val targetIdx = nearestSlotIndex(projectedSlot, totalSlots)
                            dragReleaseVelPx = velPx
                            HapticManager.buttonTap(context)
                            dragReleasedCallback?.invoke(targetIdx)
                            if (targetIdx == clampedTab && !reduceMotion) {
                                val visualPos = if (isRtl) (totalSlots - 1 - clampedTab) else clampedTab
                                val tLeft = visualPos * slotWidthPx + startInsetPx
                                val tRight = tLeft + pillWidthPx
                                scope.launch { leftEdge.animateTo(tLeft, AppleMotionSpecs.DockTrail, initialVelocity = velPx) }
                                scope.launch { rightEdge.animateTo(tRight, AppleMotionSpecs.DockLead, initialVelocity = velPx) }
                            } else {
                                selectDestination(activeDestinations[targetIdx])
                            }
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeDestinations.forEachIndexed { index, destination ->
                val isSelected = index == clampedTab
                BrownFloatingNavItem(
                    destination = destination,
                    isSelected = isSelected,
                    activeColor = activeContentColor,
                    inactiveColor = inactiveContentColor,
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
private fun BrownFloatingNavItem(
    destination: AppDestination,
    isSelected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPressedChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val notifyPressed by rememberUpdatedState(onPressedChange)
    LaunchedEffect(pressed) { notifyPressed(pressed) }

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 160),
        label = "brownNavContentColor"
    )
    val iconScale = remember { Animatable(1f) }
    LaunchedEffect(isSelected, reduceMotion) {
        if (reduceMotion) {
            iconScale.snapTo(1f)
        } else if (isSelected) {
            iconScale.snapTo(0.82f)
            iconScale.animateTo(1.10f, AppleMotionSpecs.DockPop)
        } else {
            iconScale.animateTo(1f, AppleMotionSpecs.DefaultUi)
        }
    }
    val pillowScale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.90f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "brownNavPillow"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .testTag("nav_${destination.name.lowercase()}")
            .glassFocusRing(interactions, RoundedCornerShape(percent = 50))
            .semantics { contentDescription = destination.label }
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                interactionSource = interactions,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) destination.iconFilled else destination.iconOutlined,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier
                .size(21.dp)
                .graphicsLayer {
                    val combined = iconScale.value * pillowScale
                    scaleX = combined
                    scaleY = combined
                }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Standalone Material 3 navigation item with soft-pillow press and keyboard semantics.
 */
@Composable
fun LiquidGlassNavItem(
    destination: AppDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPressedChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val pillowScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.92f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "standaloneNavPillow"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 150),
        label = "navIconColor"
    )
    val pillColor by animateColorAsState(
        targetValue = if (isSelected) scheme.primaryContainer else Color.Transparent,
        animationSpec = tween(durationMillis = 150),
        label = "navPillColor"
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
                .size(width = 64.dp, height = 34.dp)
                .graphicsLayer {
                    scaleX = pillowScale
                    scaleY = pillowScale
                }
                .clip(CircleShape)
                .background(pillColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) destination.iconFilled else destination.iconOutlined,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Rounded Material Design 3 Floating Action Button with soft-pillow press shrink & spring rotation.
 */
@Composable
fun FloatingLiquidGlassActionButton(
    isOpen: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 45f else 0f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.MenuReveal,
        label = "fabRotation"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.90f else 1f,
        animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
        label = "fabPillowScale"
    )

    FloatingActionButton(
        onClick = {
            HapticManager.buttonTap(context)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics {
                role = Role.Button
                contentDescription = if (isOpen) "Close create sheet" else "Quick Create"
            },
        shape = RoundedCornerShape(percent = 50),
        containerColor = scheme.primary,
        contentColor = scheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 5.dp,
            pressedElevation = 8.dp
        )
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier
                .size(26.dp)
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
    val scheme = MaterialTheme.colorScheme
    val resolvedTrack = trackColor ?: scheme.surfaceContainerHighest
    val resolvedProgress = progressColor ?: scheme.primary
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "m3RingProgress"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val arcSize = size.minDimension - strokePx
            val topLeft = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)

            drawArc(
                color = resolvedTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0f) {
                drawArc(
                    color = resolvedProgress,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Text(
            text = "${(animatedProgress * 100).roundToInt().coerceIn(0, 100)}%",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
                fontFeatureSettings = "tnum"
            )
        )
    }
}
