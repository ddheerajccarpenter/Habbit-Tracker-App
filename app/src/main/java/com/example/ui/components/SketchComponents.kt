package com.example.ui.components

import com.skydoves.cloudy.cloudy

import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.IntOffset
import com.example.ui.theme.SpecialFontFamily
import com.example.ui.theme.StrongFontFamily
import com.example.ui.theme.SeramondeFontFamily
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalViewConfiguration
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.AppleOdometerText
import com.example.ui.motion.areaPreservingStretch
import com.example.ui.motion.nearestSlotIndex
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberBand
import com.example.ui.motion.rubberClamp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.ui.theme.OuterCornerRadius
import com.example.ui.theme.InnerCornerRadius
import com.example.ui.theme.OuterCornerShape
import com.example.ui.theme.InnerCornerShape
import com.example.ui.theme.InkWashIvoryElevated
import com.example.ui.theme.LightGlassSpecular
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.PrimaryAccentLime
import com.example.ui.theme.PrimaryDarkCanvas
import com.example.ui.theme.MobbinInk
import com.example.ui.theme.MobbinField
import com.example.ui.theme.MobbinCanvasSoft
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import kotlinx.coroutines.launch
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.example.util.VibrationHelper
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperDotColor
import com.example.ui.theme.PillBackgroundDark
import com.example.ui.theme.PillTextDark
import com.example.ui.theme.ProgressBarTrack
import com.example.ui.theme.ProgressBarFilled
import com.example.ui.theme.InkWashCharcoal
import com.example.ui.theme.InkWashMist
import com.example.ui.theme.InkWashIvory
import com.example.ui.theme.InkWashCharcoalDeep
import com.example.ui.theme.InkWashCharcoalSurface
import com.example.ui.theme.InkWashCharcoalElevated
import com.example.ui.theme.InkWashCharcoalBorder
import com.example.ui.theme.InkWashIvoryPaper
import com.example.ui.theme.InkWashIvoryCard

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.material3.HorizontalDivider
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.OklchIndigo
import com.example.ui.theme.OklchIndigoSoft
import com.example.ui.theme.OklchEmerald
import com.example.ui.theme.OklchEmeraldSoft
import com.example.ui.theme.OklchAmber
import com.example.ui.theme.OklchAmberSoft
import com.example.ui.theme.OklchCoral
import com.example.ui.theme.OklchCoralSoft
import com.example.ui.theme.OklchCyan
import com.example.ui.theme.OklchCyanSoft
import com.example.ui.theme.OklchPurple
import com.example.ui.theme.OklchPurpleSoft

import com.example.ui.theme.LocalAppColors
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Flat monochrome base canvas: pure black in dark mode and white in light mode.
 * Glass surfaces provide depth separately from the page background.
 */
@Composable
fun Modifier.paperDotBackground(): Modifier {
  return this.drawBehind {
    drawRect(color = Color(0xFF000000))
  }
}

/**
 * Inset-aware dynamic content bottom clearance for all scrolling screens above the floating navigation dock.
 * Calculates clearance from the 64dp dock shell, its vertical padding, system gesture inset,
 * and a content gap so the bottom-most card remains reachable above the glass edge band.
 */
val FloatingNavContentBottomPadding: Dp
  @Composable get() {
    val navInsets = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return 64.dp + 16.dp + navInsets + 36.dp
  }

/**
 * Centralized Physical Motion Token System (20 Standardized Tokens).
 * Fast, responsive, subtle, physically believable, and purposeful.
 * Free of cartoon wobbles, multiple oscillations, and artificial delays.
 */
object PhysicalMotionSpecs {
  // 1. Tactile Micro-Interactions (toggles, chips, small micro-states)
  val MotionMicro = spring<Float>(dampingRatio = 0.85f, stiffness = 800f)

  // 2. Button Press (touch down elastic compression)
  val MotionButtonPress = spring<Float>(dampingRatio = 0.65f, stiffness = 500f)

  // 3. Button Release (Kern Society snappy elastic rebound)
  val MotionButtonRelease = spring<Float>(dampingRatio = 0.54f, stiffness = 450f)

  // 4. Icon Morph (plus-to-X rotation, star favorite pop, filter tilt)
  val MotionIconMorph = spring<Float>(dampingRatio = 0.60f, stiffness = 420f)

  // 5. Selection (fluid segmented pill & tab sliding indicator)
  val MotionSelection = spring<Float>(dampingRatio = 0.72f, stiffness = 400f)
  val MotionSelectionDp = spring<Dp>(dampingRatio = 0.72f, stiffness = 400f)

  // 6. Navigation (Horizontal pager screen transitions)
  val MotionNavigation = spring<Float>(dampingRatio = 0.78f, stiffness = 420f)

  // 7. Screen Enter
  val MotionScreenEnter = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
  val MotionScreenEnterOffset = tween<IntOffset>(durationMillis = 220, easing = FastOutSlowInEasing)

  // 8. Screen Exit
  val MotionScreenExit = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)
  val MotionScreenExitOffset = tween<IntOffset>(durationMillis = 180, easing = FastOutSlowInEasing)

  // 9. Sheet Enter (modal bottom sheet slide-up)
  val MotionSheetEnter = spring<Float>(dampingRatio = 0.80f, stiffness = 380f)
  val MotionSheetEnterOffset = spring<IntOffset>(dampingRatio = 0.80f, stiffness = 380f)

  // 10. Sheet Exit (modal bottom sheet slide-down)
  val MotionSheetExit = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
  val MotionSheetExitOffset = tween<IntOffset>(durationMillis = 200, easing = FastOutSlowInEasing)

  // 11. List Insert (item addition with slide-up and fade)
  val MotionListInsert = spring<Float>(dampingRatio = 0.75f, stiffness = 380f)

  // 12. List Remove (item removal height collapse)
  val MotionListRemove = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)

  // 13. Completion (checkmark drawing and pop)
  val MotionCompletion = spring<Float>(dampingRatio = 0.52f, stiffness = 440f)

  // 14. Progress (progress bar and circular gauge fill)
  val MotionProgress = spring<Float>(dampingRatio = 0.82f, stiffness = 320f)

  // 15. Counter (streak and count numeric increment pop)
  val MotionCounter = spring<Float>(dampingRatio = 0.48f, stiffness = 480f)

  // 16. Expand (accordion and dropdown expansion)
  val MotionExpand = spring<Float>(dampingRatio = 0.78f, stiffness = 360f)

  // 17. Collapse (accordion and dropdown collapse)
  val MotionCollapse = tween<Float>(durationMillis = 180, easing = FastOutSlowInEasing)

  // 18. Refresh (continuous linear rotation strictly while refreshing)
  val MotionRefresh = tween<Float>(durationMillis = 750, easing = LinearEasing)

  // 19. Success (one-shot checkmark or copy badge confirmation)
  val MotionSuccess = spring<Float>(dampingRatio = 0.55f, stiffness = 420f)

  // 20. Error (shake / validation warning)
  val MotionError = spring<Float>(dampingRatio = 0.45f, stiffness = 600f)

  // Backward-compatible aliases for existing components
  val TactilePress = MotionButtonPress
  val SpatialSlide = MotionNavigation
  val SpatialSlideDp = MotionSelectionDp
  val Settle = spring<Float>(dampingRatio = 0.80f, stiffness = 320f)
  val SpringPop = MotionSuccess
  val SpringElastic = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
  val ModalSheetEntrance = MotionSheetEnter
  val DialogPopEntrance = spring<Float>(dampingRatio = 0.68f, stiffness = 440f)
  val KernKineticOvershoot = MotionButtonRelease
  val KernSquashSnap = MotionCounter
  val DheerajTiltSpring = spring<Float>(dampingRatio = 0.68f, stiffness = 380f)
}

// Backward-compatible alias
object AppleSpringSpecs {
  val Bouncy = PhysicalMotionSpecs.SpringPop
  val Gentle = PhysicalMotionSpecs.Settle
  val Responsive = PhysicalMotionSpecs.TactilePress
  val Snappy = PhysicalMotionSpecs.TactilePress
}

/**
 * Reusable staggered entrance animation for list items and cards.
 * Each item fades in + slides up with a configurable stagger delay.
 * Respects reduced motion; when enabled, items appear instantly.
 *
 * @param index The item's position in the list (0-based). Higher indices animate later.
 * @param maxStagger Maximum number of items to stagger (items beyond this appear together).
 * @param delayPerItem Milliseconds of delay between each item's animation start.
 * @param durationMs Total animation duration per item.
 * @param slideOffsetDp How many dp the item slides up from below.
 */
@Composable
fun Modifier.staggeredEntrance(
  index: Int,
  maxStagger: Int = 12,
  delayPerItem: Int = 35,
  durationMs: Int = 260,
  slideOffsetDp: Int = 24
): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  val clampedIndex = index.coerceAtMost(maxStagger)
  val delay = clampedIndex * delayPerItem
  val density = LocalDensity.current
  val slideOffsetPx = with(density) { slideOffsetDp.dp.toPx() }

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

  LaunchedEffect(Unit) {
    hasAppeared = true
  }

  return this.graphicsLayer {
    this.alpha = alpha
    translationY = offsetY
  }
}

/**
 * Spring-based entrance for hero cards and featured content.
 * Provides a subtle scale-up + fade with organic spring physics.
 */
@Composable
fun Modifier.heroEntrance(
  delayMs: Int = 80
): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  var hasAppeared by rememberSaveable { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0.92f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
    label = "heroScale"
  )
  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = 240, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "heroAlpha"
  )

  LaunchedEffect(Unit) {
    if (delayMs > 0) kotlinx.coroutines.delay(delayMs.toLong())
    hasAppeared = true
  }

  return this.graphicsLayer {
    scaleX = scale
    scaleY = scale
    this.alpha = alpha
  }
}

/**
 * Animated section header with slide-from-left entrance.
 * Used for section titles like "TODAY'S TASKS", "TODAY'S HABITS".
 */
@Composable
fun Modifier.sectionEntrance(
  delayMs: Int = 0
): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  var hasAppeared by rememberSaveable { mutableStateOf(false) }
  val density = LocalDensity.current
  val slideOffsetPx = with(density) { 16.dp.toPx() }

  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = 220, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "sectionAlpha"
  )
  val offsetX by animateFloatAsState(
    targetValue = if (hasAppeared) 0f else -slideOffsetPx,
    animationSpec = tween(durationMillis = 220, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "sectionSlide"
  )

  LaunchedEffect(Unit) {
    hasAppeared = true
  }

  return this.graphicsLayer {
    this.alpha = alpha
    translationX = offsetX
  }
}

/**
 * Subtle spring pulse entrance on appearance for celebratory items like streak badges.
 * Provides micro-feedback without being overly dramatic.
 */
@Composable
fun Modifier.pulseEntrance(
  delayMs: Int = 120
): Modifier {
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }
  if (isReduced) return this

  var hasAppeared by rememberSaveable { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0.8f,
    animationSpec = spring(dampingRatio = 0.58f, stiffness = 340f),
    label = "pulseScale"
  )
  val alpha by animateFloatAsState(
    targetValue = if (hasAppeared) 1f else 0f,
    animationSpec = tween(durationMillis = 200, delayMillis = delayMs, easing = FastOutSlowInEasing),
    label = "pulseAlpha"
  )

  LaunchedEffect(Unit) {
    if (delayMs > 0) kotlinx.coroutines.delay(delayMs.toLong())
    hasAppeared = true
  }

  return this.graphicsLayer {
    scaleX = scale
    scaleY = scale
    this.alpha = alpha
  }
}

/**
 * Motion hierarchy to avoid making every component bounce equally.
 * Large CTA / FAB: MEDIUM (0.92f)
 * Standard Buttons / Cards / Checkboxes: SMALL (0.94f)
 * Icon Buttons / Chips / Small Controls: MICRO (0.97f)
 * Navigation Items: MINIMAL (0.985f)
 */
enum class InteractionLevel(val scaleDown: Float, val pressedAlpha: Float) {
  MICRO(scaleDown = 0.98f, pressedAlpha = 0.96f),
  SMALL(scaleDown = 0.96f, pressedAlpha = 0.94f),
  MEDIUM(scaleDown = 0.93f, pressedAlpha = 0.90f),
  MINIMAL(scaleDown = 0.99f, pressedAlpha = 0.98f)
}

/**
 * Checks system-level accessibility setting for reduced motion.
 */
fun isReducedMotionEnabled(context: Context): Boolean {
  return try {
    val durationScale = android.provider.Settings.Global.getFloat(
      context.contentResolver,
      android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
      1.0f
    )
    durationScale == 0f
  } catch (_: Exception) {
    false
  }
}

/**
 * Clean no-ops for decorative AI-slop animations, preserving API compatibility
 * while keeping the interface completely calm, physically grounded, and GPU-conscious.
 */
fun Modifier.shimmerBadge(
  highlightColor: Color? = null,
  durationMillis: Int = 2400
): Modifier = this

/**
 * Tactile spring press feedback modifier following restrained physical motion principles.
 * Provides subtle scale compression, gentle opacity response, and instant haptic tick.
 * Avoids cartoon wobbling and exaggerated scaling.
 */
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
    val coroutineScope = rememberCoroutineScope()
    val isReduced = remember { isReducedMotionEnabled(context) }
    val effectiveScale = if (isReduced) 1.0f else scaleDown
    val effectiveAlpha = level.pressedAlpha

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isInstantPressed by remember { mutableStateOf(false) }
    val effectivePressed = isInstantPressed || isPressed
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val isHovered by interactionSource.collectIsHoveredAsState()
    val density = LocalDensity.current
    val scale by animateFloatAsState(
      targetValue = if (effectivePressed) effectiveScale else if (isHovered && !isReduced) 1.02f else 1f,
      animationSpec = if (isReduced) snap() else AppleMotionSpecs.Press,
      label = "springScale"
    )
    val translateY by animateFloatAsState(
      targetValue = if (isHovered && !effectivePressed && !isReduced) -with(density) { 2.dp.toPx() } else 0f,
      animationSpec = if (isReduced) snap() else AppleMotionSpecs.Press,
      label = "hoverLift"
    )
    val alpha by animateFloatAsState(
      targetValue = if (effectivePressed) effectiveAlpha else 1f,
      animationSpec = if (isReduced) snap() else AppleMotionSpecs.Press,
      label = "springAlpha"
    )
    val isDark = LocalAppColors.current.isDark

    // On-click shine with exact 0.3s fade-out (white for dark mode, dark for light mode)
    val clickShine = remember { Animatable(0f) }

    val shineBrush = remember(isDark) {
      if (isDark) {
        Brush.linearGradient(
          colors = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.20f), Color.Transparent),
          start = Offset(0f, 0f),
          end = Offset(600f, 600f)
        )
      } else {
        Brush.linearGradient(
          colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.08f), Color.Transparent),
          start = Offset(0f, 0f),
          end = Offset(600f, 600f)
        )
      }
    }

    val pressShine = if (shine && effectivePressed) 0.18f else if (shine && isHovered) 0.04f else 0f
    val totalShine = (clickShine.value * 0.40f) + pressShine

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
        this.scaleX = scale
        this.scaleY = scale
        this.translationY = translateY
      }
      .alpha(alpha)
      .drawWithContent {
        drawContent()
        if (shine && totalShine > 0.001f && size.width > 0f && size.height > 0f) {
          if (shape != null) {
            val outline = shape.createOutline(size, layoutDirection, this)
            drawOutline(outline, brush = shineBrush, alpha = totalShine)
          } else {
            // Default to rounded pill or rounded rectangle matching element size (never sharp 90-degree rectangle!)
            val cornerRadius = CornerRadius(minOf(size.width, size.height) * 0.25f)
            drawRoundRect(
              brush = shineBrush,
              alpha = totalShine,
              cornerRadius = cornerRadius
            )
          }
        }
      }
      .glassFocusRing(interactionSource, shape ?: RoundedCornerShape(12.dp))
      .combinedClickable(
        interactionSource = interactionSource,
        indication = null,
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
          if (shine && !isReduced) {
            coroutineScope.launch {
              clickShine.snapTo(1f)
              clickShine.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing)
              )
            }
          }
          onClick?.invoke()
        }
      )
  }
}

/**
 * Universal Bouncy Press Modifier (Hallmark & Apple Liquid Glass).
 * Immediate tactile compression (0.95f) on touch down with MotionButtonPress,
 * and snappy elastic rebound (1.0f) on release with MotionButtonRelease.
 * Uses GPU graphicsLayer to prevent relayout / remeasurement churn.
 */
/**
 * Optimized scroll modifier with zero GPU fill-rate overhead.
 * Removes heavy Skia Gaussian blur re-allocations to guarantee rock-solid 120 FPS scrolling.
 */
@Composable
fun Modifier.motionBlurOnScroll(
  isScrollInProgress: Boolean,
  velocityFraction: Float = 0f
): Modifier = this

/**
 * Lightweight Floating Undo Confirmation Pill.
 * Pops up after completing or deleting a task, offering instant restore before auto-dismissing.
 */
@Composable
fun UndoConfirmationPill(
  visible: Boolean,
  message: String = "Task completed",
  onUndo: () -> Unit,
  modifier: Modifier = Modifier
) {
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
    AppSurface(
      shape = CircleShape,
      variant = MaterialVariant.Elevated,
      borderWidth = 0.85.dp,
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
          tint = InkPrimary,
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = message,
          style = TextStyle(
            fontFamily = StrongFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = InkPrimary
          )
        )
        Box(
          modifier = Modifier
            .bounceClick(scaleDown = 0.985f) { onUndo() }
            .background(LocalAppColors.current.oklchPrimary.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(
            text = "Undo",
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = LocalAppColors.current.oklchPrimary
            )
          )
        }
      }
    }
  }
}

/**
 * Kern Society Kinetic Elastic Stretch & Squash press modifier (Priority 2).
 * Simulates variable font elasticity & volume conservation on touch down:
 * expands along the horizontal axis (X) while compressing vertically (Y),
 * then snaps back with a high-tension spring overshoot on release.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.elasticStretchPress(
  horizontalStretch: Float = 1.015f,
  verticalSquash: Float = 0.99f,
  shineShape: Shape? = null,
  enabled: Boolean = true,
  onLongClick: (() -> Unit)? = null,
  onClick: (() -> Unit)? = null
): Modifier {
  if (!enabled || (onClick == null && onLongClick == null)) return this
  return composed {
    val context = LocalContext.current
    val isReduced = remember { isReducedMotionEnabled(context) }
    val targetScaleX = if (isReduced) 1.0f else horizontalStretch
    val targetScaleY = if (isReduced) 1.0f else verticalSquash

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleX by animateFloatAsState(
      targetValue = if (isPressed) targetScaleX else 1f,
      animationSpec = spring(
        dampingRatio = 0.54f,
        stiffness = 450f
      ),
      label = "kernScaleX"
    )
    val scaleY by animateFloatAsState(
      targetValue = if (isPressed) targetScaleY else 1f,
      animationSpec = spring(
        dampingRatio = 0.54f,
        stiffness = 450f
      ),
      label = "kernScaleY"
    )
    val alpha by animateFloatAsState(
      targetValue = if (isPressed) 0.97f else 1f,
      animationSpec = if (isReduced) androidx.compose.animation.core.snap() else spring(dampingRatio = 0.75f, stiffness = 560f),
      label = "kernAlpha"
    )
    val shineAmount by animateFloatAsState(
      targetValue = if (isPressed) 0.18f else 0f,
      animationSpec = if (isReduced) androidx.compose.animation.core.snap() else tween(120),
      label = "glassElasticPressShine"
    )

    this
      .graphicsLayer {
        this.scaleX = scaleX
        this.scaleY = scaleY
        this.alpha = alpha
      }
      .drawWithContent {
        drawContent()
        if (shineAmount > 0.001f) {
          val shine = Brush.linearGradient(
            colors = listOf(Color.White, Color.White.copy(alpha = 0.28f), Color.Transparent),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
          )
          if (shineShape != null) {
            when (val outline = shineShape.createOutline(size, layoutDirection, this)) {
              is androidx.compose.ui.graphics.Outline.Rectangle ->
                drawRect(brush = shine, topLeft = outline.rect.topLeft, size = outline.rect.size, alpha = shineAmount)
              is androidx.compose.ui.graphics.Outline.Rounded ->
                drawRoundRect(
                  brush = shine,
                  topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
                  size = androidx.compose.ui.geometry.Size(outline.roundRect.width, outline.roundRect.height),
                  cornerRadius = outline.roundRect.topLeftCornerRadius,
                  alpha = shineAmount
                )
              is androidx.compose.ui.graphics.Outline.Generic ->
                drawPath(path = outline.path, brush = shine, alpha = shineAmount)
            }
          } else {
            drawRect(brush = shine, alpha = shineAmount)
          }
        }
      }
      .combinedClickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        onLongClick = if (onLongClick != null) {
          {
            VibrationHelper.tick(context)
            onLongClick()
          }
        } else null,
        onClick = {
          VibrationHelper.click(context)
          onClick?.invoke()
        }
      )
  }
}

/**
 * Canonical Fluid Lensed Glass Modifier.
 * Implements authentic Apple-style optical lensing:
 * 1. Convex Refraction Body: Multi-stop optical fill simulating real light transmission through a curved lens.
 * 2. Overhead Radial Caustic Dome: Smooth radial gradient focal highlight curving across the surface width.
 * 3. Specular Meniscus Rim: Dual-boundary hairline border with overhead light gathering.
 * 4. Ambient Bounce: Soft lower edge bounce illumination.
 * 5. Kinetic Fluid Elasticity: Volume-conserving squash & stretch (scaleX 1.04f, scaleY 0.96f) on press.
 */
@Composable
fun Modifier.fluidLensedGlass(
  shape: androidx.compose.ui.graphics.Shape = OuterCornerShape,
  elevation: Dp = 2.dp,
  borderWidth: Dp = 0.75.dp,
  isElevated: Boolean = false,
  isInteractive: Boolean = false,
  customBackgroundColor: Color? = null,
  customBorderColor: Color? = null,
  onClick: (() -> Unit)? = null
): Modifier {
  val isDark = LocalAppColors.current.isDark
  val hazeState = LocalHazeState.current
  val defaultCardBg = CardBackground
  val defaultCardBrd = CardBorder
  val glassFill = when {
    customBackgroundColor != null && customBackgroundColor != Color.Unspecified && customBackgroundColor != defaultCardBg ->
      customBackgroundColor.copy(alpha = if (isDark) 0.14f else 0.10f)
    isDark -> Color.White.copy(alpha = if (isElevated) 0.07f else 0.05f)
    else -> Color.White.copy(alpha = if (isElevated) 0.38f else 0.30f)
  }
  val hazeModifier = hazeState?.let { state ->
    Modifier.hazeEffect(state = state) {
      blurRadius = if (isElevated) 20.dp else 14.dp
      noiseFactor = if (isDark) 0.04f else 0f
      tints = listOf(
        HazeTint(
          if (isDark) com.example.ui.theme.CanonicalGlassFillBaseDark.copy(alpha = 0.34f)
          else Color.White.copy(alpha = 0.45f)
        )
      )
      fallbackTint = HazeTint(
        if (isDark) com.example.ui.theme.CanonicalGlassFillBaseDark.copy(alpha = 0.80f)
        else Color.White.copy(alpha = 0.86f)
      )
    }
  } ?: Modifier

  return this
    .then(hazeModifier)
    .then(if (isInteractive) Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp) else Modifier)
    .clip(shape)
    .then(
      if (isInteractive && onClick != null) {
        Modifier.elasticStretchPress(
          horizontalStretch = 1.015f,
          verticalSquash = 0.99f,
          shineShape = shape,
          onClick = onClick
        )
      } else Modifier
    )
    .drawBehind {
      drawRect(color = glassFill)
    }
    .liquidGlassRim(
      shape = shape,
      isDark = isDark,
      borderWidth = borderWidth,
      variant = if (isElevated) LiquidGlassVariant.Prominent else LiquidGlassVariant.Regular,
      tint = customBackgroundColor
    )
    .then(
      if (customBorderColor != null && customBorderColor != Color.Unspecified && customBorderColor != defaultCardBrd) {
        Modifier.border(borderWidth, customBorderColor.copy(alpha = 0.45f), shape)
      } else Modifier
    )
}

/**
 * Optical specular shining sweep modifier.
 * Creates a soft 20-degree light band traversing smoothly across surfaces,
 * providing genuine specular glass reflection without heavy blur.
 */
/**
 * Physically-grounded specular highlight for Liquid Glass surfaces.
 * Replaces fake infinite looping shine with authentic overhead ambient light capture.
 */
@Composable
fun Modifier.glassSheen(
  enabled: Boolean = true,
  sheenColor: Color = LightGlassSpecular,
  shape: androidx.compose.ui.graphics.Shape = OuterCornerShape
): Modifier {
  if (!enabled) return this
  return this
    .clip(shape)
    .drawWithContent {
      drawContent()
      drawLine(
        color = sheenColor.copy(alpha = 0.38f),
        start = Offset(12.dp.toPx(), 1.dp.toPx()),
        end = Offset((size.width - 12.dp.toPx()).coerceAtLeast(12.dp.toPx()), 1.dp.toPx()),
        strokeWidth = 1.dp.toPx()
      )
    }
}

/**
 * Canonical GlassCard composable implementing authentic Apple Liquid Glass material.
 * Completely free of opaque painted metallic shine and chrome bevels.
 * Optical translucency lets background environment softly illuminate content.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = OuterCornerRadius,
  backgroundColor: Color = CardBackground,
  borderColor: Color = CardBorder,
  borderWidth: Dp = 0.75.dp,
  elevation: Dp = 2.dp,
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

/**
 * Apple-Style Liquid Glass Button — Icon with Visible Label Pattern.
 * Mandatory pattern: <GlassButton icon={<PlusIcon />}>Add Task</GlassButton>
 * Renders an authentic optical translucent glass stadium pill with spring press.
 */
@Composable
fun GlassButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: (@Composable () -> Unit)? = null,
  enabled: Boolean = true,
  content: @Composable () -> Unit
) {
  Box(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .fluidLensedGlass(
        shape = CircleShape,
        elevation = 2.dp,
        borderWidth = 0.75.dp,
        isElevated = true,
        isInteractive = enabled,
        onClick = if (enabled) onClick else null
      )
      .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (icon != null) {
        icon()
      }
      content()
    }
  }
}

/**
 * Apple-Style Liquid Glass Button — Circular Icon-Only Pattern.
 * Mandatory pattern: <GlassButton icon={<PlusIcon />} aria-label="Add" />
 * Accessible name (contentDescription) is required.
 */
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
  // 48dp touch target with a smaller visible glass circle (designglass §05).
  val visualSize = size.coerceIn(32.dp, 48.dp)
  Box(
    modifier = modifier
      .size(48.dp)
      .then(if (enabled) Modifier.bounceClick { onClick() } else Modifier),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(visualSize)
        .fluidLensedGlass(
          shape = CircleShape,
          elevation = 2.dp,
          borderWidth = 0.75.dp,
          isElevated = true
        ),
      contentAlignment = Alignment.Center
    ) {
      icon()
    }
  }
}

enum class GlassButtonVariant {
  FILLED, TINTED, PLAIN
}

/**
 * Apple-Style Liquid Glass Button (@zakisheriff/liquid-glass).
 * Mandatory pattern: <GlassButton variant="filled" onClick={() => save()} disabled={saving}>Save</GlassButton>
 */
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
  val isDark = LocalAppColors.current.isDark
  val shape = RoundedCornerShape(12.dp)
  val colors = LocalAppColors.current

  val surfaceModifier = when (variant) {
    GlassButtonVariant.FILLED -> {
      val fillBg = if (destructive) {
        AccentRed.copy(alpha = if (isDark) 0.85f else 0.90f)
      } else if (isDark) {
        Color.White.copy(alpha = 0.18f)
      } else {
        Color.White.copy(alpha = 0.88f)
      }
      Modifier
        .clip(shape)
        .background(fillBg)
        .border(0.75.dp, if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f), shape)
    }
    GlassButtonVariant.TINTED -> {
      val tintBg = if (destructive) {
        AccentRed.copy(alpha = 0.15f)
      } else {
        colors.oklchPrimary.copy(alpha = 0.15f)
      }
      Modifier
        .clip(shape)
        .background(tintBg)
        .border(0.75.dp, colors.oklchPrimary.copy(alpha = 0.35f), shape)
    }
    GlassButtonVariant.PLAIN -> {
      Modifier
        .clip(shape)
        .border(0.75.dp, if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.10f), shape)
    }
  }

  Box(
    modifier = modifier
      .defaultMinSize(minHeight = 44.dp)
      .then(surfaceModifier)
      .bounceClick(
        shape = shape,
        enabled = enabled,
        onClick = onClick
      )
      .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (icon != null) {
        icon()
      }
      androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides when {
          destructive -> AccentRed
          variant == GlassButtonVariant.FILLED && isDark -> Color.White
          variant == GlassButtonVariant.FILLED && !isDark -> Color(0xFF1C1C1E)
          else -> InkPrimary
        }
      ) {
        content()
      }
    }
  }
}

/**
 * Data item for declarative GlassMenu.
 */
data class GlassMenuItemData(
  val label: String,
  val icon: (@Composable () -> Unit)? = null,
  val checked: Boolean = false,
  val destructive: Boolean = false,
  val onSelect: () -> Unit
)

/**
 * Declarative Apple-Style Liquid Glass Menu Popup (@zakisheriff/liquid-glass).
 * Anchored directly to trigger icon, blooming outward with authentic spring physics.
 */
@Composable
fun GlassMenu(
  icon: @Composable () -> Unit,
  items: List<GlassMenuItemData>,
  modifier: Modifier = Modifier,
  contentDescription: String = "More",
  buttonSize: Dp = 40.dp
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

/**
 * Anchored Floating Liquid Glass Menu Container with Apple spring physics.
 */
@Composable
fun GlassMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
  val isDark = LocalAppColors.current.isDark
  val density = LocalDensity.current
  val hazeState = LocalHazeState.current
  val coroutineScope = rememberCoroutineScope()

  var isMounted by remember { mutableStateOf(false) }
  val animProgress = remember { Animatable(0f) }

  LaunchedEffect(expanded) {
    if (expanded) {
      isMounted = true
      // OPEN spring: dampingRatio = 0.74f, stiffness = 380f
      animProgress.animateTo(1f, spring(dampingRatio = 0.74f, stiffness = 380f))
    } else if (isMounted) {
      // CLOSE spring: dampingRatio = 0.66f, stiffness = 480f
      animProgress.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = 480f))
      isMounted = false
    }
  }

  if (isMounted || animProgress.value > 0.01f) {
    val positionProvider = remember {
      object : PopupPositionProvider {
        override fun calculatePosition(
          anchorBounds: IntRect,
          windowSize: IntSize,
          layoutDirection: LayoutDirection,
          popupContentSize: IntSize
        ): IntOffset {
          val marginPx = (8 * density.density).toInt()
          val x = (anchorBounds.right - popupContentSize.width).coerceIn(marginPx, windowSize.width - popupContentSize.width - marginPx)
          val spaceBelow = windowSize.height - anchorBounds.bottom
          val y = if (spaceBelow >= popupContentSize.height + marginPx) {
            anchorBounds.bottom + (4 * density.density).toInt()
          } else {
            (anchorBounds.top - popupContentSize.height - (4 * density.density).toInt()).coerceAtLeast(marginPx)
          }
          return IntOffset(x, y)
        }
      }
    }

    Popup(
      popupPositionProvider = positionProvider,
      onDismissRequest = {
        coroutineScope.launch {
          animProgress.animateTo(0f, spring(dampingRatio = 0.66f, stiffness = 480f))
          onDismissRequest()
        }
      },
      properties = PopupProperties(
        focusable = true,
        dismissOnBackPress = true,
        dismissOnClickOutside = true
      )
    ) {
      val progress = animProgress.value
      val scale = 0.35f + 0.65f * progress
      val alpha = (progress / 0.22f).coerceIn(0f, 1f)
      val cornerRadius = (16.dp + (6.dp * progress)).coerceIn(16.dp, 22.dp)
      val menuShape = RoundedCornerShape(cornerRadius)

      val hazeModifier = if (hazeState != null) {
        Modifier.clip(menuShape).hazeEffect(state = hazeState) {
          blurRadius = 24.dp
          noiseFactor = if (isDark) 0.03f else 0f
          tints = buildList {
            if (isDark) {
              add(dev.chrisbanes.haze.HazeTint(com.example.ui.theme.CanonicalGlassFillElevatedDark.copy(alpha = 0.85f)))
            } else {
              add(dev.chrisbanes.haze.HazeTint(Color(0xFFFAFAFC).copy(alpha = 0.90f)))
            }
          }
        }
      } else {
        Modifier.clip(menuShape).cloudy(radius = 24)
      }

      val fallbackBg = if (isDark) {
        Brush.verticalGradient(listOf(com.example.ui.theme.CanonicalGlassFillElevatedDark, com.example.ui.theme.CanonicalGlassFillBaseDark))
      } else {
        Brush.verticalGradient(listOf(Color(0xF5FFFFFF), Color(0xFAF4F5F7)))
      }

      Box(
        modifier = modifier
          .widthIn(min = 200.dp, max = 280.dp)
          .graphicsLayer {
            this.scaleX = scale
            this.scaleY = scale
            this.alpha = alpha
            this.transformOrigin = TransformOrigin(1f, 0f)
            this.shadowElevation = (if (isDark) 20.dp else 14.dp).toPx() * progress
            this.spotShadowColor = if (isDark) Color.Black.copy(alpha = 0.60f) else Color.Black.copy(alpha = 0.16f)
            this.ambientShadowColor = if (isDark) Color.Black.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.06f)
            this.shape = menuShape
            this.clip = false
          }
          .then(hazeModifier)
          .background(fallbackBg, menuShape)
          .liquidGlassRim(
            shape = menuShape,
            isDark = isDark,
            borderWidth = 0.75.dp,
            variant = LiquidGlassVariant.Regular
          )
          .padding(6.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(2.dp),
          content = content
        )
      }
    }
  }
}

/**
 * Single item inside a GlassMenu with optional checkmark indicator.
 */
@Composable
fun GlassMenuItem(
  label: String,
  checked: Boolean = false,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
  destructive: Boolean = false,
  icon: (@Composable () -> Unit)? = null
) {
  val isDark = LocalAppColors.current.isDark
  val context = LocalContext.current
  val itemShape = RoundedCornerShape(12.dp)

  val itemContentColor = when {
    destructive -> AccentRed
    checked -> InkPrimary
    else -> InkSecondary
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(itemShape)
      .defaultMinSize(minHeight = 44.dp)
      .bounceClick(shine = false) {
        VibrationHelper.tick(context)
        onSelect()
      }
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (icon != null) {
        Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
          icon()
        }
      }
      Text(
        text = label,
        style = TextStyle(
          fontSize = 15.sp,
          fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
          color = itemContentColor
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    if (checked) {
      Icon(
        imageVector = Icons.Default.Check,
        contentDescription = "Selected",
        tint = if (destructive) AccentRed else LocalAppColors.current.oklchPrimary,
        modifier = Modifier.size(17.dp)
      )
    }
  }
}

/**
 * Apple-Style Liquid Glass Switch Toggle (@zakisheriff/liquid-glass).
 * Synced to app dark & light theme colors, with elastic sliding white glass thumb pill.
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
  val isDark = LocalAppColors.current.isDark
  val context = LocalContext.current
  val density = LocalDensity.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val interactionSource = remember { MutableInteractionSource() }
  val scope = rememberCoroutineScope()
  val checkedState by rememberUpdatedState(checked)
  val onCheckedChangeState by rememberUpdatedState(onCheckedChange)

  val appThemeTint = if (isDark) {
    LocalAppColors.current.oklchPrimary
  } else {
    Color(0xFF2C2C2E)
  }
  val activeTint = tint ?: appThemeTint

  val trackWidth = 51.dp
  val trackHeight = 31.dp
  val thumbSize = 27.dp
  val thumbPadding = 2.dp
  val maxThumbOffset = with(density) { (trackWidth - thumbSize - (thumbPadding * 2)).toPx() }.coerceAtLeast(1f)
  val maxStretchPx = with(density) { 8.dp.toPx() }

  // DesignBookmark Toggle Switch: position spring + directional stretch spring + 1:1 horizontal drag
  val progressAnim = remember { Animatable(if (checked) 1f else 0f) }
  val stretchAnim = remember { Animatable(0f) }
  var isDragging by remember { mutableStateOf(false) }
  var isPressed by remember { mutableStateOf(false) }
  var travelDirection by remember { mutableStateOf(if (checked) 1f else -1f) }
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
          stretchAnim.animateTo(0f, AppleMotionSpecs.ToggleStretch, initialVelocity = 6.2f)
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
    targetValue = if ((isPressed || isDragging) && !reduceMotion) 0.96f else 1f,
    animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
    label = "glassSwitchPressScale"
  )
  val swellScaleY by animateFloatAsState(
    targetValue = if ((isPressed || isDragging) && !reduceMotion) 0.96f else 1f,
    animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
    label = "glassSwitchThumbSwell"
  )

  val pClamped = progressAnim.value.coerceIn(0f, 1f)
  val offTrackColor = if (isDark) com.example.ui.theme.CanonicalGlassFillElevatedDark.copy(alpha = 0.22f) else Color(0x33000000)
  val trackBgColor = lerpColor(offTrackColor, activeTint, pClamped)
  val offBorderColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.20f)
  val trackBorderColor = lerpColor(offBorderColor, activeTint.copy(alpha = 0.95f), pClamped)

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

  Box(
    modifier = modifier
      .size(width = trackWidth, height = 48.dp)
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
        if (ariaLabel != null) {
          contentDescription = ariaLabel
        }
      },
    contentAlignment = Alignment.Center
  ) {
    // 1. Outer Pill Track with Hairline Specular Border
    Box(
      modifier = Modifier
        .size(trackWidth, trackHeight)
        .clip(CircleShape)
        .background(trackBgColor)
        .border(1.dp, trackBorderColor, CircleShape)
        .padding(thumbPadding),
      contentAlignment = Alignment.CenterStart
    ) {
      // 2. High-specular stretchy oblong glass thumb
      Box(
        modifier = Modifier
          .graphicsLayer {
            translationX = thumbTranslationX
            scaleY = swellScaleY
            shadowElevation = if (checked) with(density) { 3.dp.toPx() } else with(density) { 1.5.dp.toPx() }
            shape = CircleShape
            clip = false
            spotShadowColor = Color.Black.copy(alpha = 0.40f)
            ambientShadowColor = Color.Black.copy(alpha = 0.18f)
          }
          .size(width = thumbSize + growDp, height = thumbSize)
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              listOf(
                Color.White,
                Color(0xFFF2F2F7)
              )
            )
          )
          .border(
            0.5.dp,
            Brush.verticalGradient(
              listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.50f)
              )
            ),
            CircleShape
          )
      )
    }
  }
}

/**
 * Apple-Style Liquid Glass Input Field (@zakisheriff/liquid-glass).
 * Supports text, search, and form inputs with a translucent glass background,
 * trailing action support (clear / mic), and clear focus state without dark smudges.
 */
@Composable
fun GlassInput(
  value: String = "",
  onValueChange: (String) -> Unit = {},
  modifier: Modifier = Modifier,
  query: String = value,
  onQueryChange: ((String) -> Unit)? = null,
  placeholder: String = "Search",
  type: String = "search",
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
  val isDark = LocalAppColors.current.isDark
  var isFocused by remember { mutableStateOf(false) }
  val resolvedStyle = textStyle ?: TextStyle(
    fontSize = 15.sp,
    color = InkPrimary
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 48.dp)
      .fluidLensedGlass(
        shape = RoundedCornerShape(14.dp),
        elevation = 1.dp,
        borderWidth = if (isFocused) 1.dp else 0.75.dp,
        isElevated = false
      )
      .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 10.dp)
      .semantics {
        if (ariaLabel != null) {
          contentDescription = ariaLabel
        }
      }
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.CenterStart
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (leadingIcon != null) {
        leadingIcon()
      } else if (isSearch) {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = null,
          tint = InkMuted,
          modifier = Modifier.size(18.dp)
        )
      }

      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (activeValue.isEmpty()) {
          Text(
            text = placeholder,
            style = resolvedStyle.copy(color = InkMuted)
          )
        }
        BasicTextField(
          value = activeValue,
          onValueChange = activeChange,
          enabled = enabled,
          textStyle = resolvedStyle,
          cursorBrush = SolidColor(if (isDark) Color.White else Color.Black),
          singleLine = singleLine,
          minLines = minLines,
          keyboardOptions = keyboardOptions,
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
        )
      }

      if (activeValue.isNotEmpty() && onClear != null) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .bounceClick { onClear() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = "Clear",
            tint = InkMuted,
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

/**
 * Apple-Style Liquid Glass Bottom Sheet / Modal.
 * Renders a floating modal sheet with translucent glass material,
 * centered drag handle pill, and back-press handling.
 */
@Composable
fun GlassSheet(
  visible: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
  if (visible) {
    Dialog(onDismissRequest = onDismissRequest) {
      val isDark = LocalAppColors.current.isDark
      AnimatedDialogContent(transformOrigin = TransformOrigin(0.85f, 1.0f)) {
        Box(
          modifier = modifier
            .fillMaxWidth()
            .fluidLensedGlass(
              shape = OuterCornerShape,
              elevation = 12.dp,
              borderWidth = 0.75.dp,
              isElevated = true
            )
            .padding(20.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Drag handle pill
            Box(
              modifier = Modifier
                .size(width = 38.dp, height = 4.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0x35FFFFFF) else Color(0x30000000))
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
          }
        }
      }
    }
  }
}

/**
 * Unified Top Header System across all TDlxHT screens.
 * Strict structure: [Left Action (Back / Nav)] [Page Title (Centered / Anchored)] [Right Action (Primary Action)]
 * Guarantees identical typography (28.sp Bold), vertical rhythm, baseline alignment, and touch targets everywhere.
 */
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
  LiquidGlassTopAppBar(
    title = title,
    modifier = modifier,
    shape = RoundedCornerShape(22.dp),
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
 * Standardized Liquid Glass Filter Chip across Tasks, Habits, Tools, Calendar (glass.md).
 * Understated, refined translucent fluid glass stadium pill with hairline rim and crisp text.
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
  val isDark = LocalAppColors.current.isDark

  val textCol by animateColorAsState(
    targetValue = if (active) {
      if (isDark) Color.White else Color(0xFF111113)
    } else InkSecondary,
    animationSpec = tween(180, easing = FastOutSlowInEasing),
    label = "chipText"
  )

  Box(
    modifier = modifier
      .height(48.dp)
      .fluidLensedGlass(
        shape = CircleShape,
        elevation = if (active) 2.dp else 0.dp,
        borderWidth = if (active) 0.85.dp else 0.65.dp,
        isElevated = active,
        isInteractive = true,
        onClick = onClick
      )
      .padding(horizontal = 14.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 13.sp,
        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
        color = textCol
      )
    )
  }
}

/**
 * Reusable Minimal Empty State pattern.
 */
@Composable
fun AppEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String? = null,
  actionText: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .heroEntrance(delayMs = 60)
      .padding(horizontal = 24.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
        .size(48.dp)
        .border(1.dp, CardBorder, CircleShape)
        .clip(CircleShape)
        .background(CardBackground),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = InkMuted,
        modifier = Modifier.size(22.dp)
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = title,
      style = TextStyle(
        fontFamily = StrongFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary
      ),
      textAlign = TextAlign.Center
    )

    if (!subtitle.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = TextStyle(
          fontFamily = StrongFontFamily,
          fontSize = 13.sp,
          color = InkMuted
        ),
        textAlign = TextAlign.Center
      )
    }

    if (actionText != null && onAction != null) {
      Spacer(modifier = Modifier.height(14.dp))
      GlassButton(
        onClick = onAction
      ) {
        Text(
          text = actionText,
          style = TextStyle(
            fontFamily = StrongFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkPrimary
          )
        )
      }
    }
  }
}

@Composable
fun GlassCheckbox(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  sizeDp: Dp = 24.dp,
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
        if (next) {
          VibrationHelper.success(context)
        } else {
          VibrationHelper.click(context)
        }
        onCheckedChange(next)
      },
      size = sizeDp,
      contentDescription = contentDescription,
      playHaptic = false
    )
  }
}

/**
 * DesignBookmark Jelly Slider:
 * 1:1 responsive thumb with speed-driven area-preserving stretch, edge rubber-banding,
 * floating value teardrop tooltip that lags slightly behind to lean into motion,
 * and discrete scale ticks that light up as the track fill passes them.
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
  val colors = LocalAppColors.current
  val isDark = colors.isDark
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
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp),
      contentAlignment = Alignment.CenterStart
    ) {
      val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(48f)
      val radiusPx = with(density) { 12.dp.toPx() }
      val trackSpanPx = (widthPx - 2f * radiusPx).coerceAtLeast(1f)
      val thumbCenterPx = radiusPx + ratioAnim.value.coerceIn(-0.08f, 1.08f) * trackSpanPx
      val dropCenterPx = radiusPx + dropLagRatio.value.coerceIn(-0.08f, 1.08f) * trackSpanPx
      val speedPx = abs(ratioAnim.velocity) * trackSpanPx
      val (stretchMajor, stretchMinor) = if (reduceMotion) {
        1f to 1f
      } else {
        areaPreservingStretch(speedPx, maxStretch = 0.32f, velocityScale = 2200f)
      }
      val pressScale = if (isDragging && !reduceMotion) 1.14f else 1f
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
                val elasticNorm = rubberClamp(rawNorm, 0f, 1f, dimension = 0.14f)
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
        // Track pill + dynamic fill
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.12f))
        ) {
          Box(
            modifier = Modifier
              .width(with(density) { thumbCenterPx.coerceIn(0f, widthPx).toDp() })
              .fillMaxHeight()
              .clip(CircleShape)
              .background(colors.oklchPrimary)
          )
        }

        // Stretchy liquid thumb
        Box(
          modifier = Modifier
            .offset {
              androidx.compose.ui.unit.IntOffset(
                x = (thumbCenterPx - radiusPx).roundToInt(),
                y = 0
              )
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
            .background(Color.White)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
        )

        // Floating rising value teardrop while dragging
        val dropAlpha = ((dropLift.value - 0.15f) / 0.6f).coerceIn(0f, 1f)
        if (dropAlpha > 0.02f) {
          val tiltDeg = ((dropCenterPx - thumbCenterPx) * 0.9f).coerceIn(-22f, 22f)
          val risePx = with(density) { (-34.dp).toPx() } * dropLift.value
          val bubbleRadiusPx = with(density) { 18.dp.toPx() }
          Box(
            modifier = Modifier
              .offset {
                androidx.compose.ui.unit.IntOffset(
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
              .background(colors.pillBackgroundDark)
              .border(0.75.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = formatValue(currentDisplayValue),
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.pillTextDark,
                fontFeatureSettings = "tnum"
              ),
              maxLines = 1
            )
          }
        }
      }
    }

    if (showTicks) {
      Spacer(modifier = Modifier.height(2.dp))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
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
              .width(1.5.dp)
              .height(if (isMajor) 7.dp else 4.dp)
              .clip(CircleShape)
              .background(
                when {
                  lit -> colors.inkPrimary.copy(alpha = if (isMajor) 0.9f else 0.55f)
                  isMajor -> colors.inkSecondary.copy(alpha = 0.45f)
                  else -> colors.inkSecondary.copy(alpha = 0.22f)
                }
              )
          )
        }
      }
    }
  }
}

/**
 * Smooth physics-based dialog container entrance animation.
 * Replaces abrupt modal popups with organic spring scale + fade entrance.
 */
@Composable
fun AnimatedDialogContent(
  modifier: Modifier = Modifier,
  transformOrigin: TransformOrigin = TransformOrigin.Center,
  content: @Composable () -> Unit
) {
  var isVisible by remember { mutableStateOf(false) }
  val context = LocalContext.current
  val isReduced = remember { isReducedMotionEnabled(context) }

  LaunchedEffect(Unit) {
    isVisible = true
  }

  val scale by animateFloatAsState(
    targetValue = if (isVisible || isReduced) 1f else 0.88f,
    animationSpec = if (isReduced) snap() else AppleMotionSpecs.MenuReveal,
    label = "dialogScale"
  )
  val alpha by animateFloatAsState(
    targetValue = if (isVisible || isReduced) 1f else 0f,
    animationSpec = if (isReduced) snap() else tween(160, easing = FastOutSlowInEasing),
    label = "dialogAlpha"
  )

  Box(
    modifier = modifier
      .graphicsLayer {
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
  Dialog(onDismissRequest = onDismiss) {
    AnimatedDialogContent {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
          .fluidLensedGlass(shape = RoundedCornerShape(22.dp), elevation = 8.dp, isElevated = true)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Red trash icon in glass circular container
          Box(
            modifier = Modifier
              .size(54.dp)
              .fluidLensedGlass(shape = CircleShape, elevation = 2.dp, isElevated = true),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Delete",
              tint = AccentRed,
              modifier = Modifier.size(26.dp)
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = title,
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 22.sp,
              fontWeight = FontWeight.Bold,
              color = InkPrimary
            )
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = message,
            style = TextStyle(
              fontSize = 14.sp,
              color = InkSecondary,
              textAlign = TextAlign.Center,
              lineHeight = 20.sp
            )
          )

          Spacer(modifier = Modifier.height(24.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Cancel button (glass)
            LiquidGlassButton(
              onClick = onDismiss,
              shape = RoundedCornerShape(12.dp),
              variant = LiquidGlassVariant.Regular,
              modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_cancel")
            ) {
              Text(
                text = "Cancel",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = InkPrimary
                )
              )
            }

            // Delete button (destructive glass)
            LiquidGlassButton(
              onClick = onConfirm,
              shape = RoundedCornerShape(12.dp),
              variant = LiquidGlassVariant.Prominent,
              tint = AccentRed,
              modifier = Modifier.weight(1f).height(48.dp).testTag("dialog_delete")
            ) {
              Text(
                text = "Delete",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = AccentRed
                )
              )
            }
          }
        }
      }
    }
  }
}

// =========================================================================
// Modern OKLCH Bento & Grouped Inset Components
// =========================================================================

/**
 * Clean grouped inset container inspired by iOS 18 and Linear.
 * Groups related settings or list items into a single rounded card with subtle borders.
 */
@Composable
fun GroupedInsetCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 18.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val isDark = LocalAppColors.current.isDark
  val surfaceColor = if (isDark) InkWashCharcoalSurface else InkWashIvoryCard
  val borderColor = if (isDark) InkWashCharcoalBorder else InkWashMist

  Column(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .background(surfaceColor)
      .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
  ) {
    content()
  }
}

/**
 * Hairline separator for inside grouped inset lists.
 */
@Composable
fun GroupedDivider(
  modifier: Modifier = Modifier,
  startIndent: Dp = 16.dp
) {
  val isDark = LocalAppColors.current.isDark
  val dividerColor = if (isDark) InkWashCharcoalBorder.copy(alpha = 0.5f) else InkWashMist.copy(alpha = 0.6f)
  HorizontalDivider(
    modifier = modifier.padding(start = startIndent),
    thickness = 0.8.dp,
    color = dividerColor
  )
}

/**
 * Bento Hero Card with rich specular highlight gradient and elevation tint.
 */
@Composable
fun BentoHeroCard(
  modifier: Modifier = Modifier,
  accentColor: Color? = null,
  cornerRadius: Dp = 22.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val shape = RoundedCornerShape(cornerRadius)

  Column(
    modifier = modifier
      .fluidLensedGlass(
        shape = shape,
        isElevated = true,
        isInteractive = onClick != null,
        onClick = onClick
      )
      .padding(18.dp)
  ) {
    content()
  }
}

/**
 * Color cycle picker matching user specification (Red, Yellow, Green, Blue, Purple, None).
 */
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
  val isDark = LocalAppColors.current.isDark
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // None / Default option
    val isNoneSelected = activeTag == null
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(
          if (isDark) Color(0x33FFFFFF) else Color(0x1F000000)
        )
        .border(
          width = if (isNoneSelected) 2.dp else 0.75.dp,
          color = if (isNoneSelected) (if (isDark) Color.White else Color.Black) else Color.Transparent,
          shape = CircleShape
        )
        .bounceClick(shape = CircleShape) {
          activeCallback(null)
        },
      contentAlignment = Alignment.Center
    ) {
      if (isNoneSelected) {
        Box(
          Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(if (isDark) Color.White else Color.Black)
        )
      }
    }

    // Color options
    com.example.data.model.AppColorTag.entries.forEach { tag ->
      val isSelected = tag.id.equals(activeTag, ignoreCase = true)
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(tag.color)
          .border(
            width = if (isSelected) 2.5.dp else 0.75.dp,
            color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.20f),
            shape = CircleShape
          )
          .graphicsLayer {
            if (isSelected) {
              scaleX = 1.12f
              scaleY = 1.12f
            }
          }
          .bounceClick(shape = CircleShape) {
            activeCallback(tag.id)
          },
        contentAlignment = Alignment.Center
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = tag.displayName,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

/**
 * Tap-to-cycle color tag badge for task and habit list cards.
 */
@Composable
fun ColorTagBadge(
  colorTag: String?,
  onCycleNext: () -> Unit,
  modifier: Modifier = Modifier
) {
  val tag = com.example.data.model.AppColorTag.fromId(colorTag)
  val isDark = LocalAppColors.current.isDark
  val tagColor = tag?.color ?: if (isDark) Color(0x33FFFFFF) else Color(0x22000000)

  Box(
    modifier = modifier
      .size(12.dp)
      .clip(CircleShape)
      .background(tagColor)
      .border(
        0.5.dp,
        if (isDark) Color.White.copy(alpha = 0.40f) else Color.Black.copy(alpha = 0.20f),
        CircleShape
      )
      .bounceClick(scaleDown = 0.85f, shape = CircleShape) {
        onCycleNext()
      }
  )
}

/**
 * High-precision circular arc gauge drawn with smooth GPU Canvas shaders.
 */
@Composable
fun CircularProgressGauge(
  progress: Float,
  modifier: Modifier = Modifier,
  strokeWidth: Dp = 8.dp,
  primaryColor: Color? = null,
  secondaryColor: Color? = null,
  centerContent: (@Composable () -> Unit)? = null
) {
  val resolvedPrimaryColor = primaryColor ?: LocalAppColors.current.oklchPrimary
  val defaultTrackColor = if (LocalAppColors.current.isDark) Color(0x334A4A4A) else Color(0x33CBCBCB)
  val resolvedSecondaryColor = secondaryColor ?: defaultTrackColor
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f),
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
      val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

      // Background track
      drawArc(
        color = resolvedSecondaryColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeftOffset,
        size = arcSize,
        style = stroke
      )

      // Monochrome progress arc
      if (animatedProgress > 0.001f) {
        val sweep = animatedProgress * 360f
        drawArc(
          color = resolvedPrimaryColor,
          startAngle = -90f,
          sweepAngle = sweep,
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
      AppleOdometerText(
        value = (animatedProgress * 100).roundToInt().coerceIn(0, 100),
        suffix = "%",
        style = TextStyle(
          fontFamily = StrongFontFamily,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = InkPrimary
        )
      )
    }
  }
}

/**
 * Momentum flame streak pill badge with bounce animation.
 */
@Composable
fun StreakFlameBadge(
  streakCount: Int,
  modifier: Modifier = Modifier
) {
  val flameColor = LocalAppColors.current.oklchPrimary
  val bgColor = if (LocalAppColors.current.isDark) InkWashCharcoalSurface else InkWashIvoryCard

  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bgColor)
      .border(1.dp, flameColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
      .padding(horizontal = 9.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Text("🔥", fontSize = 12.sp)
    Text(
      text = "$streakCount",
      style = TextStyle(
        fontFamily = SpecialFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = flameColor
      )
    )
  }
}

