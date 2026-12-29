package com.example.ui.components

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AppColorTag
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.areaPreservingStretch
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberClamp
import com.example.ui.theme.OuterCornerShape
import com.example.util.VibrationHelper
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Solid Material 3 screen canvas background.
 */
@Composable
fun Modifier.paperDotBackground(): Modifier {
  return this.background(MaterialTheme.colorScheme.background)
}

/**
 * Inset-aware bottom clearance above the floating brown navigation pill and Quick Create FAB.
 */
val FloatingNavContentBottomPadding: Dp
  @Composable get() {
    val navInsets = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return navInsets + 108.dp
  }

object PhysicalMotionSpecs {
  val MotionMicro = spring<Float>(dampingRatio = 0.85f, stiffness = 800f)
  val MotionButtonPress = spring<Float>(dampingRatio = 0.78f, stiffness = 520f)
  val MotionButtonRelease = spring<Float>(dampingRatio = 0.72f, stiffness = 480f)
  val MotionIconMorph = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)
  val MotionSelection = spring<Float>(dampingRatio = 0.82f, stiffness = 420f)
  val MotionSelectionDp = spring<Dp>(dampingRatio = 0.82f, stiffness = 420f)
  val MotionNavigation = spring<Float>(dampingRatio = 0.85f, stiffness = 420f)
  val MotionScreenEnter = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
  val MotionScreenEnterOffset = tween<IntOffset>(durationMillis = 220, easing = FastOutSlowInEasing)
  val MotionScreenExit = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionScreenExitOffset = tween<IntOffset>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionSheetEnter = spring<Float>(dampingRatio = 0.88f, stiffness = 400f)
  val MotionSheetEnterOffset = spring<IntOffset>(dampingRatio = 0.88f, stiffness = 400f)
  val MotionSheetExit = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionSheetExitOffset = tween<IntOffset>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionListInsert = spring<Float>(dampingRatio = 0.85f, stiffness = 400f)
  val MotionListRemove = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionCompletion = spring<Float>(dampingRatio = 0.75f, stiffness = 440f)
  val MotionProgress = spring<Float>(dampingRatio = 0.85f, stiffness = 320f)
  val MotionCounter = spring<Float>(dampingRatio = 0.75f, stiffness = 480f)
  val MotionExpand = spring<Float>(dampingRatio = 0.82f, stiffness = 380f)
  val MotionCollapse = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionRefresh = tween<Float>(durationMillis = 750, easing = LinearEasing)
  val MotionSuccess = spring<Float>(dampingRatio = 0.75f, stiffness = 420f)
  val MotionError = spring<Float>(dampingRatio = 0.65f, stiffness = 600f)

  val TactilePress = MotionButtonPress
  val SpatialSlide = MotionNavigation
  val SpatialSlideDp = MotionSelectionDp
  val Settle = spring<Float>(dampingRatio = 0.85f, stiffness = 340f)
  val SpringPop = MotionSuccess
  val SpringElastic = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
  val ModalSheetEntrance = MotionSheetEnter
  val DialogPopEntrance = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val KernKineticOvershoot = MotionButtonRelease
  val KernSquashSnap = MotionCounter
  val DheerajTiltSpring = spring<Float>(dampingRatio = 0.80f, stiffness = 380f)
}

object AppleSpringSpecs {
  val Bouncy = PhysicalMotionSpecs.SpringPop
  val Gentle = PhysicalMotionSpecs.Settle
  val Responsive = PhysicalMotionSpecs.TactilePress
  val Snappy = PhysicalMotionSpecs.TactilePress
}

@Composable
fun Modifier.staggeredEntrance(
  index: Int,
  maxStagger: Int = 8,
  delayPerItem: Int = 24,
  durationMs: Int = 200,
  slideOffsetDp: Int = 12
): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  val clampedIndex = index.coerceAtMost(maxStagger)
  val delay = clampedIndex * delayPerItem
  val slideOffsetPx = with(LocalDensity.current) { slideOffsetDp.dp.toPx() }
  var hasAppeared by rememberSaveable(index) { mutableStateOf(false) }
  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = durationMs, delayMillis = delay, easing = FastOutSlowInEasing),
    label = "staggerAlpha_$index"
  )
  val offsetY by animateFloatAsState(
    targetValue = if (hasAppeared) 0f else slideOffsetPx,
    animationSpec = tween(durationMillis = durationMs, delayMillis = delay, easing = FastOutSlowInEasing),
    label = "staggerOffset_$index"
  )
  LaunchedEffect(Unit) { hasAppeared = true }
  return this.graphicsLayer {
    this.alpha = alpha
    translationY = offsetY
  }
}

@Composable
fun Modifier.heroEntrance(delayMs: Int = 40): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  var hasAppeared by rememberSaveable { mutableStateOf(false) }
  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = 200, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "heroAlpha"
  )
  LaunchedEffect(Unit) { hasAppeared = true }
  return this.graphicsLayer { this.alpha = alpha }
}

@Composable
fun Modifier.sectionEntrance(delayMs: Int = 0): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  var hasAppeared by rememberSaveable { mutableStateOf(false) }
  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = 180, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "sectionAlpha"
  )
  LaunchedEffect(Unit) { hasAppeared = true }
  return this.graphicsLayer { this.alpha = alpha }
}

@Composable
fun Modifier.pulseEntrance(delayMs: Int = 80): Modifier = heroEntrance(delayMs)

enum class InteractionLevel(val scaleDown: Float, val pressedAlpha: Float) {
  MICRO(scaleDown = 0.97f, pressedAlpha = 0.96f),
  SMALL(scaleDown = 0.955f, pressedAlpha = 0.94f),
  MEDIUM(scaleDown = 0.94f, pressedAlpha = 0.92f),
  MINIMAL(scaleDown = 0.985f, pressedAlpha = 0.97f)
}

fun isReducedMotionEnabled(context: Context): Boolean {
  return try {
    android.provider.Settings.Global.getFloat(
      context.contentResolver,
      android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
      1.0f
    ) == 0f
  } catch (_: Exception) {
    false
  }
}

fun Modifier.shimmerBadge(
  highlightColor: Color? = null,
  durationMillis: Int = 2400
): Modifier = this

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.bounceClick(
  level: InteractionLevel = InteractionLevel.SMALL,
  scaleDown: Float = level.scaleDown,
  shine: Boolean = false,
  shape: Shape? = null,
  enabled: Boolean = true,
  onLongClick: (() -> Unit)? = null,
  onClick: (() -> Unit)? = null
): Modifier {
  if (!enabled || (onClick == null && onLongClick == null)) return this
  return composed {
    val context = LocalContext.current
    val isReduced = remember { isReducedMotionEnabled(context) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isInstantPressed by remember { mutableStateOf(false) }
    val effectivePressed = isInstantPressed || isPressed
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val targetScale = if (effectivePressed && !isReduced) scaleDown.coerceIn(0.86f, 0.995f) else 1f
    val targetAlpha = if (effectivePressed) level.pressedAlpha else 1f
    val scale by animateFloatAsState(
      targetValue = targetScale,
      animationSpec = if (isReduced) snap() else AppleMotionSpecs.Press,
      label = "softPillowScale"
    )
    val pressAlpha by animateFloatAsState(
      targetValue = targetAlpha,
      animationSpec = if (isReduced) snap() else AppleMotionSpecs.Press,
      label = "softPillowAlpha"
    )
    val clipShape = shape ?: RoundedCornerShape(14.dp)

    this
      .pointerInput(enabled, touchSlop) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          isInstantPressed = true
          val startPos = down.position
          try {
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed || (change.position - startPos).getDistance() > touchSlop) {
                break
              }
            }
          } finally {
            isInstantPressed = false
          }
        }
      }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = pressAlpha
      }
      .clip(clipShape)
      .glassFocusRing(interactionSource, clipShape)
      .combinedClickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        enabled = enabled,
        onLongClick = if (onLongClick != null) {
          {
            VibrationHelper.tick(context)
            onLongClick()
          }
        } else null,
        onClick = {
          VibrationHelper.click(context)
          com.example.util.SoundManager.playTapSound(context)
          onClick?.invoke()
        }
      )
  }
}

@Composable
fun Modifier.motionBlurOnScroll(
  isScrollInProgress: Boolean,
  velocityFraction: Float = 0f
): Modifier = this

@Composable
fun UndoConfirmationPill(
  visible: Boolean,
  message: String = "Task completed",
  onUndo: () -> Unit,
  modifier: Modifier = Modifier
) {
  val scheme = MaterialTheme.colorScheme
  androidx.compose.animation.AnimatedVisibility(
    visible = visible,
    enter = androidx.compose.animation.slideInVertically(
      initialOffsetY = { it },
      animationSpec = PhysicalMotionSpecs.MotionSheetEnterOffset
    ) + androidx.compose.animation.fadeIn(animationSpec = PhysicalMotionSpecs.MotionScreenEnter),
    exit = androidx.compose.animation.slideOutVertically(
      targetOffsetY = { it },
      animationSpec = PhysicalMotionSpecs.MotionSheetExitOffset
    ) + androidx.compose.animation.fadeOut(animationSpec = PhysicalMotionSpecs.MotionScreenExit),
    modifier = modifier
  ) {
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = scheme.inverseSurface,
      contentColor = scheme.inverseOnSurface,
      shadowElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = scheme.inverseOnSurface,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = scheme.inverseOnSurface
            )
          )
        }
        TextButton(onClick = onUndo) {
          Text(
            text = "Undo",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.SemiBold,
              color = scheme.inversePrimary
            )
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.elasticStretchPress(
  horizontalStretch: Float = 1f,
  verticalSquash: Float = 1f,
  shineShape: Shape? = null,
  enabled: Boolean = true,
  onLongClick: (() -> Unit)? = null,
  onClick: (() -> Unit)? = null
): Modifier = bounceClick(
  enabled = enabled,
  shape = shineShape,
  onLongClick = onLongClick,
  onClick = onClick
)

/**
 * Replaces the legacy lensed glass modifier with a clean solid Material 3 tonal surface.
 */
@Composable
fun Modifier.fluidLensedGlass(
  shape: Shape = OuterCornerShape,
  elevation: Dp = 0.dp,
  borderWidth: Dp = 1.dp,
  isElevated: Boolean = false,
  isInteractive: Boolean = false,
  customBackgroundColor: Color? = null,
  customBorderColor: Color? = null,
  onClick: (() -> Unit)? = null
): Modifier {
  val scheme = MaterialTheme.colorScheme
  val fill = customBackgroundColor?.takeIf { it != Color.Unspecified && it.alpha >= 0.9f }
    ?: if (isElevated) scheme.surfaceContainer else scheme.surfaceContainerLow
  val borderCol = customBorderColor?.takeIf { it != Color.Unspecified } ?: scheme.outlineVariant

  return this
    .then(if (isInteractive) Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp) else Modifier)
    .clip(shape)
    .background(fill, shape)
    .then(if (borderWidth > 0.dp && borderCol.alpha > 0f) Modifier.border(borderWidth, borderCol, shape) else Modifier)
    .then(
      if (isInteractive && onClick != null) {
        Modifier.clickable(onClick = onClick)
      } else Modifier
    )
}

@Composable
fun Modifier.glassSheen(
  enabled: Boolean = true,
  sheenColor: Color = Color.Transparent,
  shape: Shape = OuterCornerShape
): Modifier = this

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 16.dp,
  backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  borderWidth: Dp = 1.dp,
  elevation: Dp = 0.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  LiquidGlassCard(
    modifier = modifier,
    cornerRadius = cornerRadius,
    backgroundColor = backgroundColor,
    borderColor = borderColor,
    borderWidth = borderWidth,
    elevation = elevation,
    onClick = onClick
  ) {
    content()
  }
}

@Composable
fun GlassButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: (@Composable () -> Unit)? = null,
  enabled: Boolean = true,
  content: @Composable () -> Unit
) {
  FilledTonalButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.defaultMinSize(minHeight = 48.dp)
  ) {
    if (icon != null) {
      icon()
      Spacer(modifier = Modifier.width(8.dp))
    }
    content()
  }
}

@Composable
fun GlassButton(
  onClick: () -> Unit,
  contentDescription: String,
  modifier: Modifier = Modifier,
  buttonSize: Dp = 48.dp,
  size: Dp = buttonSize,
  enabled: Boolean = true,
  icon: @Composable () -> Unit
) {
  IconButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier
      .size(48.dp)
      .semantics { this.contentDescription = contentDescription }
  ) {
    icon()
  }
}

enum class GlassButtonVariant {
  FILLED, TINTED, PLAIN
}

@Composable
fun GlassButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  variant: GlassButtonVariant = GlassButtonVariant.FILLED,
  enabled: Boolean = true,
  destructive: Boolean = false,
  icon: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  when (variant) {
    GlassButtonVariant.FILLED -> {
      Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        colors = if (destructive) {
          ButtonDefaults.buttonColors(
            containerColor = scheme.error,
            contentColor = scheme.onError
          )
        } else {
          ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary
          )
        }
      ) {
        if (icon != null) {
          icon()
          Spacer(modifier = Modifier.width(8.dp))
        }
        content()
      }
    }
    GlassButtonVariant.TINTED -> {
      FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        colors = if (destructive) {
          ButtonDefaults.filledTonalButtonColors(
            containerColor = scheme.errorContainer,
            contentColor = scheme.onErrorContainer
          )
        } else {
          ButtonDefaults.filledTonalButtonColors(
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer
          )
        }
      ) {
        if (icon != null) {
          icon()
          Spacer(modifier = Modifier.width(8.dp))
        }
        content()
      }
    }
    GlassButtonVariant.PLAIN -> {
      OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        border = BorderStroke(1.dp, if (destructive) scheme.error else scheme.outline),
        colors = if (destructive) {
          ButtonDefaults.outlinedButtonColors(contentColor = scheme.error)
        } else {
          ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurface)
        }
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

data class GlassMenuItemData(
  val label: String,
  val icon: (@Composable () -> Unit)? = null,
  val checked: Boolean = false,
  val destructive: Boolean = false,
  val onSelect: () -> Unit
)

@Composable
fun GlassMenu(
  icon: @Composable () -> Unit,
  items: List<GlassMenuItemData>,
  modifier: Modifier = Modifier,
  contentDescription: String = "More",
  buttonSize: Dp = 48.dp
) {
  LiquidGlassMenu(
    icon = icon,
    items = items.map {
      LiquidGlassMenuItemData(
        label = it.label,
        icon = it.icon,
        checked = it.checked,
        destructive = it.destructive,
        onSelect = it.onSelect
      )
    },
    modifier = modifier,
    contentDescription = contentDescription,
    buttonSize = buttonSize
  )
}

@Composable
fun GlassMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  androidx.compose.material3.DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismissRequest,
    modifier = modifier
      .widthIn(min = 200.dp, max = 280.dp)
      .background(scheme.surfaceContainerHigh),
    containerColor = scheme.surfaceContainerHigh,
    shape = RoundedCornerShape(12.dp),
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, scheme.outlineVariant),
    content = content
  )
}

@Composable
fun GlassMenuItem(
  label: String,
  checked: Boolean = false,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
  destructive: Boolean = false,
  icon: (@Composable () -> Unit)? = null
) {
  val scheme = MaterialTheme.colorScheme
  val context = LocalContext.current
  val contentColor = when {
    destructive -> scheme.error
    checked -> scheme.primary
    else -> scheme.onSurface
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 48.dp)
      .clickable {
        VibrationHelper.tick(context)
        onSelect()
      }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (icon != null) {
        Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
          CompositionLocalProvider(LocalContentColor provides contentColor) { icon() }
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
          color = contentColor
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    if (checked) {
      Icon(
        imageVector = Icons.Default.Check,
        contentDescription = "Selected",
        tint = if (destructive) scheme.error else scheme.primary,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

/**
 * Expressive Material Design 3 spring switch with 1:1 horizontal swipe & soft-pillow compression.
 */
@Composable
fun GlassSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  tint: Color? = null,
  enabled: Boolean = true,
  ariaLabel: String? = null
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val interactionSource = remember { MutableInteractionSource() }
  val scope = rememberCoroutineScope()
  val checkedState by rememberUpdatedState(checked)
  val onCheckedChangeState by rememberUpdatedState(onCheckedChange)

  val activeTrackColor = tint?.takeIf { it != Color.Unspecified } ?: scheme.primary
  val offTrackColor = scheme.surfaceContainerHighest
  val offBorderColor = scheme.outline

  val trackWidth = 52.dp
  val trackHeight = 32.dp
  val baseThumbSize = 24.dp
  val thumbPadding = 4.dp
  val maxThumbOffset = with(density) { (trackWidth - baseThumbSize - (thumbPadding * 2)).toPx() }.coerceAtLeast(1f)
  val maxStretchPx = with(density) { 6.dp.toPx() }

  val progressAnim = remember { Animatable(if (checked) 1f else 0f) }
  val stretchAnim = remember { Animatable(0f) }
  var isDragging by remember { mutableStateOf(false) }
  var isPressed by remember { mutableStateOf(false) }
  var travelDirection by remember { mutableFloatStateOf(if (checked) 1f else -1f) }
  var releaseVelocityUnit by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(checked, isDragging, reduceMotion) {
    if (isDragging) return@LaunchedEffect
    val target = if (checked) 1f else 0f
    if (reduceMotion) {
      progressAnim.snapTo(target)
      stretchAnim.snapTo(0f)
      releaseVelocityUnit = 0f
    } else {
      val prev = progressAnim.value
      travelDirection = if (target >= prev) 1f else -1f
      val initVel = releaseVelocityUnit
      releaseVelocityUnit = 0f
      if (abs(target - prev) > 0.01f) {
        launch {
          stretchAnim.animateTo(0f, AppleMotionSpecs.ToggleStretch, initialVelocity = 6.0f)
        }
      }
      progressAnim.animateTo(
        targetValue = target,
        animationSpec = if (abs(initVel) > 0.3f) AppleMotionSpecs.MomentumThrow else AppleMotionSpecs.TogglePosition,
        initialVelocity = initVel
      )
    }
  }

  val pressScale by animateFloatAsState(
    targetValue = if ((isPressed || isDragging) && enabled && !reduceMotion) 0.94f else 1f,
    animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
    label = "switchPillowScale"
  )

  val pClamped = progressAnim.value.coerceIn(0f, 1f)
  val trackBgColor = lerpColor(offTrackColor, activeTrackColor, pClamped)
  val trackBorderColor = lerpColor(offBorderColor, activeTrackColor, pClamped)
  val thumbColor = lerpColor(scheme.outline, scheme.onPrimary, pClamped)

  val speedFraction = (abs(progressAnim.velocity) / 7f).coerceIn(0f, 0.55f)
  val stretchFactor = if (reduceMotion) 0f else (stretchAnim.value.coerceIn(0f, 1f) + speedFraction).coerceIn(0f, 1f)
  val growPx = stretchFactor * maxStretchPx
  val growDp = with(density) { growPx.toDp() }
  val baseTranslationX = pClamped * maxThumbOffset
  val thumbTranslationX = if (travelDirection > 0f) {
    (baseTranslationX - growPx * pClamped).coerceIn(0f, maxThumbOffset)
  } else {
    baseTranslationX.coerceIn(0f, maxThumbOffset)
  }
  val thumbSizeOffset = if (isPressed || isDragging) 2.dp else 0.dp

  Box(
    modifier = modifier
      .size(width = trackWidth, height = 48.dp)
      .alpha(if (enabled) 1f else 0.42f)
      .graphicsLayer {
        scaleX = pressScale
        scaleY = pressScale
      }
      .pointerInput(enabled, maxThumbOffset) {
        if (!enabled) return@pointerInput
        val tracker = VelocityTracker()
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
          tracker.resetTracking()
          val down = awaitFirstDown(requireUnconsumed = false)
          isPressed = true
          val startX = down.position.x
          val initialProgress = progressAnim.value
          var movedDrag = false
          try {
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (change.changedToUpIgnoreConsumed()) {
                if (movedDrag) change.consume()
                break
              }
              if (change.positionChanged()) {
                tracker.addPointerInputChange(change)
                val dx = change.position.x - startX
                if (!movedDrag && abs(dx) > touchSlop) {
                  movedDrag = true
                  isDragging = true
                }
                if (movedDrag) {
                  change.consume()
                  val nextProgress = (initialProgress + dx / maxThumbOffset).coerceIn(0f, 1f)
                  travelDirection = if (nextProgress >= progressAnim.value) 1f else -1f
                  scope.launch { progressAnim.snapTo(nextProgress) }
                }
              }
            }
          } finally {
            val wasDragged = isDragging
            isDragging = false
            isPressed = false
            if (wasDragged) {
              val velUnitPerSec = tracker.calculateVelocity().x / maxThumbOffset
              val projected = projectMomentum(progressAnim.value, velUnitPerSec, decelerationRate = 0.990f)
              val nextChecked = projected >= 0.5f
              releaseVelocityUnit = velUnitPerSec
              if (nextChecked != checkedState) {
                VibrationHelper.tick(context)
                onCheckedChangeState(nextChecked)
              } else if (!reduceMotion) {
                scope.launch {
                  progressAnim.animateTo(
                    if (nextChecked) 1f else 0f,
                    AppleMotionSpecs.MomentumThrow,
                    initialVelocity = velUnitPerSec
                  )
                }
              }
            }
          }
        }
      }
      .glassFocusRing(interactionSource, CircleShape)
      .toggleable(
        value = checked,
        enabled = enabled,
        role = Role.Switch,
        interactionSource = interactionSource,
        indication = null
      ) { newValue ->
        VibrationHelper.tick(context)
        onCheckedChange(newValue)
      }
      .semantics {
        if (ariaLabel != null) contentDescription = ariaLabel
      },
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(trackWidth, trackHeight)
        .clip(CircleShape)
        .background(trackBgColor)
        .border(1.2.dp, trackBorderColor, CircleShape)
        .padding(thumbPadding),
      contentAlignment = Alignment.CenterStart
    ) {
      Box(
        modifier = Modifier
          .offset { IntOffset(x = thumbTranslationX.roundToInt(), y = 0) }
          .size(width = baseThumbSize + growDp + thumbSizeOffset, height = baseThumbSize + thumbSizeOffset)
          .clip(CircleShape)
          .background(thumbColor)
      )
    }
  }
}

/**
 * Solid Material Design 3 text/search input field.
 */
@Composable
fun GlassInput(
  value: String = "",
  onValueChange: (String) -> Unit = {},
  modifier: Modifier = Modifier,
  query: String = value,
  onQueryChange: ((String) -> Unit)? = null,
  placeholder: String = "Search",
  type: String = "text",
  isSearch: Boolean = type == "search",
  singleLine: Boolean = true,
  minLines: Int = 1,
  textStyle: TextStyle? = null,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailing: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = trailing,
  ariaLabel: String? = null,
  enabled: Boolean = true,
  testTag: String? = null,
  onClear: (() -> Unit)? = null
) {
  val activeValue = if (onQueryChange != null) query else value
  val activeChange: (String) -> Unit = onQueryChange ?: onValueChange
  val scheme = MaterialTheme.colorScheme
  var isFocused by remember { mutableStateOf(false) }
  val shape = if (isSearch) RoundedCornerShape(percent = 50) else RoundedCornerShape(12.dp)
  val resolvedStyle = (textStyle ?: MaterialTheme.typography.bodyLarge).copy(color = scheme.onSurface)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 52.dp)
      .semantics { if (ariaLabel != null) contentDescription = ariaLabel }
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = shape,
    color = scheme.surfaceContainerHighest,
    contentColor = scheme.onSurface,
    border = BorderStroke(
      width = if (isFocused) 1.5.dp else 1.dp,
      color = if (isFocused) scheme.primary else scheme.outlineVariant
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = if (singleLine) 0.dp else 12.dp),
      verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (leadingIcon != null) {
        leadingIcon()
      } else if (isSearch) {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = null,
          tint = scheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp)
        )
      }

      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
      ) {
        if (activeValue.isEmpty()) {
          Text(
            text = placeholder,
            style = resolvedStyle.copy(color = scheme.onSurfaceVariant)
          )
        }
        BasicTextField(
          value = activeValue,
          onValueChange = activeChange,
          enabled = enabled,
          textStyle = resolvedStyle,
          cursorBrush = SolidColor(scheme.primary),
          singleLine = singleLine,
          minLines = minLines,
          keyboardOptions = keyboardOptions,
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
        )
      }

      if (activeValue.isNotEmpty() && onClear != null) {
        IconButton(onClick = onClear, modifier = Modifier.size(40.dp)) {
          Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = "Clear",
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
          )
        }
      } else if (trailing != null) {
        trailing()
      } else if (trailingIcon != null) {
        trailingIcon()
      }
    }
  }
}

@Composable
fun GlassSheet(
  visible: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit
) {
  if (!visible) return
  val scheme = MaterialTheme.colorScheme
  Dialog(onDismissRequest = onDismissRequest) {
    AnimatedDialogContent(transformOrigin = TransformOrigin.Center) {
      Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shadowElevation = 8.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          content()
        }
      }
    }
  }
}

@Composable
fun AppHeader(
  title: String,
  modifier: Modifier = Modifier,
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

/**
 * Native Material Design 3 FilterChip.
 */
@Composable
fun GlassFilterChip(
  label: String,
  selected: Boolean = false,
  isSelected: Boolean = selected,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null
) {
  val active = selected || isSelected
  val scheme = MaterialTheme.colorScheme
  FilterChip(
    selected = active,
    onClick = onClick,
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1
      )
    },
    colors = FilterChipDefaults.filterChipColors(
      selectedContainerColor = scheme.secondaryContainer,
      selectedLabelColor = scheme.onSecondaryContainer,
      labelColor = scheme.onSurfaceVariant
    ),
    modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
  )
}

@Composable
fun AppEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String? = null,
  actionText: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val scheme = MaterialTheme.colorScheme
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Surface(
      modifier = Modifier.size(48.dp),
      shape = CircleShape,
      color = scheme.surfaceContainerHigh,
      contentColor = scheme.onSurfaceVariant
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(24.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
        color = scheme.onSurface
      ),
      textAlign = TextAlign.Center
    )

    if (!subtitle.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = scheme.onSurfaceVariant
        ),
        textAlign = TextAlign.Center
      )
    }

    if (actionText != null && onAction != null) {
      Spacer(modifier = Modifier.height(14.dp))
      FilledTonalButton(onClick = onAction) {
        Text(text = actionText)
      }
    }
  }
}

@Composable
fun GlassCheckbox(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  sizeDp: Dp = 22.dp,
  contentDescription: String = "Completion"
) {
  val context = LocalContext.current
  Box(
    modifier = modifier
      .size(48.dp)
      .testTag("task_checkbox"),
    contentAlignment = Alignment.Center
  ) {
    AppleCircularCheckbox(
      checked = checked,
      onCheckedChange = { next ->
        if (next) VibrationHelper.success(context) else VibrationHelper.click(context)
        onCheckedChange(next)
      },
      size = sizeDp,
      contentDescription = contentDescription,
      playHaptic = false
    )
  }
}

/**
 * Native Material Design 3 Slider.
 */
@Composable
fun GlassJellySlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
  showTicks: Boolean = true,
  formatValue: (Float) -> String = { "${it.roundToInt()}" },
  onValueChangeFinished: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val scope = rememberCoroutineScope()
  val onValueChangeState by rememberUpdatedState(onValueChange)
  val onFinishedState by rememberUpdatedState(onValueChangeFinished)

  val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
  val normalizedTarget = ((value - valueRange.start) / span).coerceIn(0f, 1f)

  val ratioAnim = remember { Animatable(normalizedTarget) }
  val dropLagRatio = remember { Animatable(normalizedTarget) }
  val dropLift = remember { Animatable(0f) }
  var isDragging by remember { mutableStateOf(false) }

  LaunchedEffect(normalizedTarget, isDragging, reduceMotion) {
    if (!isDragging) {
      if (reduceMotion) {
        ratioAnim.snapTo(normalizedTarget)
        dropLagRatio.snapTo(normalizedTarget)
      } else {
        ratioAnim.animateTo(normalizedTarget, AppleMotionSpecs.JellyRelease)
      }
    }
  }

  LaunchedEffect(ratioAnim.value, isDragging, reduceMotion) {
    if (reduceMotion) {
      dropLagRatio.snapTo(ratioAnim.value)
    } else if (isDragging) {
      dropLagRatio.animateTo(ratioAnim.value, AppleMotionSpecs.ToggleStretch)
    } else {
      dropLagRatio.animateTo(ratioAnim.value, AppleMotionSpecs.DefaultUi)
    }
  }

  LaunchedEffect(isDragging, reduceMotion) {
    if (reduceMotion) {
      dropLift.snapTo(if (isDragging) 1f else 0f)
    } else {
      dropLift.animateTo(
        if (isDragging) 1f else 0f,
        if (isDragging) AppleMotionSpecs.JellyDrop else AppleMotionSpecs.DefaultUi
      )
    }
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = formatValue(valueRange.start),
        style = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
      )
      Text(
        text = formatValue(value),
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = FontWeight.Bold,
          color = scheme.primary
        )
      )
      Text(
        text = formatValue(valueRange.endInclusive),
        style = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
      )
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp),
      contentAlignment = Alignment.CenterStart
    ) {
      val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(48f)
      val radiusPx = with(density) { 12.dp.toPx() }
      val trackSpanPx = (widthPx - 2f * radiusPx).coerceAtLeast(1f)
      val thumbCenterPx = radiusPx + ratioAnim.value.coerceIn(-0.04f, 1.04f) * trackSpanPx
      val dropCenterPx = radiusPx + dropLagRatio.value.coerceIn(-0.04f, 1.04f) * trackSpanPx
      val speedPx = abs(ratioAnim.velocity) * trackSpanPx
      val (stretchMajor, stretchMinor) = if (reduceMotion) {
        1f to 1f
      } else {
        areaPreservingStretch(speedPx, maxStretch = 0.24f, velocityScale = 2200f)
      }
      val pressScale = if (isDragging && !reduceMotion) 1.15f else 1f
      val currentDisplayValue = valueRange.start + ratioAnim.value.coerceIn(0f, 1f) * span

      Box(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(valueRange, trackSpanPx) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              isDragging = true
              fun updateFromX(rawX: Float, animateFollow: Boolean) {
                val rawNorm = ((rawX - radiusPx) / trackSpanPx)
                val elasticNorm = rubberClamp(rawNorm, 0f, 1f, dimension = 0.12f)
                val clampedValue = valueRange.start + elasticNorm.coerceIn(0f, 1f) * span
                scope.launch {
                  if (animateFollow && !reduceMotion) {
                    ratioAnim.animateTo(elasticNorm, AppleMotionSpecs.JellyFollow)
                  } else {
                    ratioAnim.snapTo(elasticNorm)
                  }
                }
                onValueChangeState(clampedValue)
              }
              updateFromX(down.position.x, animateFollow = true)
              try {
                while (true) {
                  val event = awaitPointerEvent()
                  val change = event.changes.firstOrNull { it.id == down.id } ?: break
                  if (change.changedToUpIgnoreConsumed()) {
                    change.consume()
                    break
                  }
                  if (change.positionChanged()) {
                    change.consume()
                    updateFromX(change.position.x, animateFollow = false)
                  }
                }
              } finally {
                isDragging = false
                if (!reduceMotion) {
                  scope.launch {
                    ratioAnim.animateTo(ratioAnim.value.coerceIn(0f, 1f), AppleMotionSpecs.JellyRelease)
                  }
                }
                VibrationHelper.tick(context)
                onFinishedState?.invoke()
              }
            }
          },
        contentAlignment = Alignment.CenterStart
      ) {
        // Rounded M3 track with smooth filled active segment
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerHighest)
        ) {
          Box(
            modifier = Modifier
              .width(with(density) { thumbCenterPx.coerceIn(0f, widthPx).toDp() })
              .fillMaxHeight()
              .clip(CircleShape)
              .background(scheme.primary)
          )
        }

        // Solid circular pillow-tactile thumb
        Box(
          modifier = Modifier
            .offset {
              IntOffset(x = (thumbCenterPx - radiusPx).roundToInt(), y = 0)
            }
            .size(24.dp)
            .graphicsLayer {
              scaleX = stretchMajor * pressScale
              scaleY = stretchMinor * pressScale
              shadowElevation = if (isDragging) 8f else 4f
              shape = CircleShape
              clip = false
            }
            .clip(CircleShape)
            .background(scheme.primary)
            .border(2.5.dp, scheme.surfaceContainerLowest, CircleShape)
        )

        // Rising value pill tooltip while dragging
        val dropAlpha = ((dropLift.value - 0.15f) / 0.6f).coerceIn(0f, 1f)
        if (dropAlpha > 0.02f) {
          val tiltDeg = ((dropCenterPx - thumbCenterPx) * 0.85f).coerceIn(-20f, 20f)
          val risePx = with(density) { (-34.dp).toPx() } * dropLift.value
          val bubbleRadiusPx = with(density) { 18.dp.toPx() }
          Box(
            modifier = Modifier
              .offset {
                IntOffset(
                  x = (dropCenterPx - bubbleRadiusPx).roundToInt(),
                  y = risePx.roundToInt()
                )
              }
              .size(36.dp)
              .graphicsLayer {
                alpha = dropAlpha
                val s = 0.6f + 0.4f * dropLift.value
                scaleX = s
                scaleY = s
                rotationZ = tiltDeg
              }
              .clip(CircleShape)
              .background(scheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = formatValue(currentDisplayValue),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimary
              ),
              maxLines = 1
            )
          }
        }
      }
    }

    if (showTicks) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        val currentProgress = ratioAnim.value.coerceIn(0f, 1f)
        for (i in 0..8) {
          val frac = i / 8f
          val lit = frac <= currentProgress && currentProgress > 0.02f
          val isMajor = i % 2 == 0
          Box(
            modifier = Modifier
              .width(2.dp)
              .height(if (isMajor) 7.dp else 4.dp)
              .clip(CircleShape)
              .background(
                when {
                  lit -> scheme.primary
                  isMajor -> scheme.outline
                  else -> scheme.outlineVariant
                }
              )
          )
        }
      }
    }
  }
}

@Composable
fun AnimatedDialogContent(
  modifier: Modifier = Modifier,
  transformOrigin: TransformOrigin = TransformOrigin.Center,
  content: @Composable () -> Unit
) {
  var isVisible by remember { mutableStateOf(false) }
  val isReduced = remember { false }
  LaunchedEffect(Unit) { isVisible = true }
  val scale by animateFloatAsState(
    targetValue = if (isVisible || isReduced) 1f else 0.94f,
    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
    label = "dialogScale"
  )
  val alpha by animateFloatAsState(
    targetValue = if (isVisible || isReduced) 1f else 0f,
    animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
    label = "dialogAlpha"
  )
  Box(
    modifier = modifier.graphicsLayer {
      scaleX = scale
      scaleY = scale
      this.alpha = alpha
      this.transformOrigin = transformOrigin
    }
  ) {
    content()
  }
}

@Composable
fun DeleteConfirmationDialog(
  title: String,
  message: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  Dialog(onDismissRequest = onDismiss) {
    AnimatedDialogContent {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shadowElevation = 6.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = scheme.errorContainer,
            contentColor = scheme.onErrorContainer
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
              color = scheme.onSurface
            ),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = scheme.onSurfaceVariant
            ),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(24.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
          ) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("dialog_cancel")
            ) {
              Text("Cancel")
            }

            Button(
              onClick = onConfirm,
              colors = ButtonDefaults.buttonColors(
                containerColor = scheme.error,
                contentColor = scheme.onError
              ),
              modifier = Modifier.testTag("dialog_delete")
            ) {
              Text("Delete")
            }
          }
        }
      }
    }
  }
}

@Composable
fun GroupedInsetCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 16.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(cornerRadius),
    color = scheme.surfaceContainerLow,
    contentColor = scheme.onSurface
  ) {
    Column(content = content)
  }
}

@Composable
fun GroupedDivider(
  modifier: Modifier = Modifier,
  startIndent: Dp = 16.dp
) {
  HorizontalDivider(
    modifier = modifier.padding(start = startIndent),
    thickness = 1.dp,
    color = MaterialTheme.colorScheme.outlineVariant
  )
}

@Composable
fun BentoHeroCard(
  modifier: Modifier = Modifier,
  accentColor: Color? = null,
  cornerRadius: Dp = 16.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  val shape = RoundedCornerShape(cornerRadius)
  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = shape,
      color = scheme.surfaceContainer,
      contentColor = scheme.onSurface
    ) {
      Column(modifier = Modifier.padding(16.dp), content = content)
    }
  } else {
    Surface(
      modifier = modifier,
      shape = shape,
      color = scheme.surfaceContainer,
      contentColor = scheme.onSurface
    ) {
      Column(modifier = Modifier.padding(16.dp), content = content)
    }
  }
}

@Composable
fun ColorCyclePicker(
  selectedColorTag: String? = null,
  onColorTagSelected: (String?) -> Unit = {},
  selectedTag: String? = selectedColorTag,
  onTagSelected: ((String?) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val activeTag = selectedTag ?: selectedColorTag
  val activeCallback: (String?) -> Unit = onTagSelected ?: onColorTagSelected
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    val isNoneSelected = activeTag == null
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(scheme.surfaceContainerHighest)
        .border(
          width = if (isNoneSelected) 2.dp else 1.dp,
          color = if (isNoneSelected) scheme.primary else scheme.outlineVariant,
          shape = CircleShape
        )
        .clickable { activeCallback(null) },
      contentAlignment = Alignment.Center
    ) {
      if (isNoneSelected) {
        Box(
          Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(scheme.primary)
        )
      }
    }

    AppColorTag.entries.forEach { tag ->
      val isSelected = tag.id.equals(activeTag, ignoreCase = true)
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(tag.color)
          .border(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) scheme.onSurface else Color.Transparent,
            shape = CircleShape
          )
          .clickable { activeCallback(tag.id) },
        contentAlignment = Alignment.Center
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = tag.displayName,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
fun ColorTagBadge(
  colorTag: String?,
  onCycleNext: () -> Unit,
  modifier: Modifier = Modifier
) {
  val tag = AppColorTag.fromId(colorTag)
  val tagColor = tag?.color ?: MaterialTheme.colorScheme.outlineVariant
  Box(
    modifier = modifier
      .size(12.dp)
      .clip(CircleShape)
      .background(tagColor)
      .clickable { onCycleNext() }
  )
}

@Composable
fun CircularProgressGauge(
  progress: Float,
  modifier: Modifier = Modifier,
  strokeWidth: Dp = 8.dp,
  primaryColor: Color? = null,
  secondaryColor: Color? = null,
  centerContent: (@Composable () -> Unit)? = null
) {
  val scheme = MaterialTheme.colorScheme
  val resolvedPrimary = primaryColor ?: scheme.primary
  val resolvedTrack = secondaryColor ?: scheme.surfaceContainerHighest
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
    label = "gaugeProgress"
  )

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
      val diameter = size.minDimension - stroke.width
      val topLeftOffset = Offset(
        (size.width - diameter) / 2f,
        (size.height - diameter) / 2f
      )
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = resolvedTrack,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeftOffset,
        size = arcSize,
        style = stroke
      )

      if (animatedProgress > 0.001f) {
        drawArc(
          color = resolvedPrimary,
          startAngle = -90f,
          sweepAngle = animatedProgress * 360f,
          useCenter = false,
          topLeft = topLeftOffset,
          size = arcSize,
          style = stroke
        )
      }
    }

    if (centerContent != null) {
      centerContent()
    } else {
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
}

@Composable
fun StreakFlameBadge(
  streakCount: Int,
  modifier: Modifier = Modifier
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = scheme.tertiaryContainer,
    contentColor = scheme.onTertiaryContainer
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = null,
        modifier = Modifier.size(14.dp)
      )
      Text(
        text = "$streakCount",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
      )
    }
  }
}
