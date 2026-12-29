package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.AppDestination
import com.example.util.HapticManager
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun MaterialSurface(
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
fun MaterialCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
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
    shape: Shape = RoundedCornerShape(16.dp),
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
 * Solid Material 3 tonal segmented selector supporting both tap and RTL-aware horizontal drag.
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
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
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
                .clip(trackShape)
                .background(scheme.secondaryContainer, trackShape)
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
                    targetValue = if (isSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                    animationSpec = if (reduceMotion) snap() else tween(150),
                    label = "segLabelColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(trackShape)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                            onClick(label = "Select $label") {
                                selectItem(index)
                                true
                            }
                        }
                        .clickable {
                            HapticManager.sliderSnap(context)
                            selectItem(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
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
    shape: Shape = RoundedCornerShape(12.dp),
    variant: MaterialVariant = MaterialVariant.Regular,
    tint: Color? = null,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val isDestructive = tint != null && (tint == scheme.error || tint == Color(0xFFDC2626))
    val container = when {
        !enabled -> scheme.onSurface.copy(alpha = 0.12f)
        isDestructive && variant == MaterialVariant.Prominent -> scheme.errorContainer
        variant == MaterialVariant.Prominent -> scheme.primaryContainer
        variant == MaterialVariant.Elevated -> scheme.surfaceContainerHigh
        variant == MaterialVariant.Subtle -> Color.Transparent
        else -> scheme.surfaceContainerLow
    }
    val contentColor = when {
        !enabled -> scheme.onSurface.copy(alpha = 0.38f)
        isDestructive -> scheme.onErrorContainer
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
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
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
    shape: Shape = RoundedCornerShape(12.dp),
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
        modifier = modifier
            .size(size.coerceAtLeast(48.dp))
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
 * Standard docked Material Design 3 NavigationBar.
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
    val scheme = MaterialTheme.colorScheme
    val clampedTab = selectedTab.coerceIn(0, activeDestinations.lastIndex)

    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp
    ) {
        activeDestinations.forEachIndexed { index, destination ->
            val isSelected = index == clampedTab
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    HapticManager.buttonTap(context)
                    onDestinationSelected(destination)
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) destination.iconFilled else destination.iconOutlined,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = scheme.onSecondaryContainer,
                    selectedTextColor = scheme.onSurface,
                    indicatorColor = scheme.secondaryContainer,
                    unselectedIconColor = scheme.onSurfaceVariant,
                    unselectedTextColor = scheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .testTag("nav_${destination.name.lowercase()}")
                    .semantics { contentDescription = destination.label }
            )
        }
    }
}

/**
 * Standalone Material 3 navigation item with keyboard focus and accessibility semantics.
 */
@Composable
fun LiquidGlassNavItem(
    destination: AppDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPressedChange: (Boolean) -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 150),
        label = "navIconColor"
    )
    val pillColor by animateColorAsState(
        targetValue = if (isSelected) scheme.secondaryContainer else Color.Transparent,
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
                indication = ripple(bounded = false, radius = 28.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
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
 * Standard Material Design 3 FloatingActionButton.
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

    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 45f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 180),
        label = "fabRotation"
    )

    FloatingActionButton(
        onClick = {
            HapticManager.buttonTap(context)
            onClick()
        },
        modifier = modifier.semantics {
            role = Role.Button
            contentDescription = if (isOpen) "Close create sheet" else "Quick Create"
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 3.dp,
            pressedElevation = 6.dp
        )
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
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
