package com.example.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.components.isReducedMotionEnabled
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Apple WWDC Fluid Interface + DesignBookmark Motion Physics Primitives.
 * Replaces arbitrary duration tweens with interruptible, velocity-preserving springs,
 * exponential momentum projection, continuous boundary rubber-banding, and area-preserving motion stretch.
 */
object AppleMotionSpecs {
  fun appleStiffness(responseSeconds: Float): Float {
    val safeResponse = responseSeconds.coerceAtLeast(0.05f)
    val omega = (2.0 * PI) / safeResponse
    return (omega * omega).toFloat()
  }

  fun <T> appleSpring(
    dampingRatio: Float = 1.0f,
    response: Float = 0.35f,
    visibilityThreshold: T? = null
  ): SpringSpec<T> = spring(
    dampingRatio = dampingRatio.coerceAtLeast(0.15f),
    stiffness = appleStiffness(response),
    visibilityThreshold = visibilityThreshold
  )

  fun <T> appleMomentumSpring(
    dampingRatio: Float = 0.8f,
    response: Float = 0.35f,
    visibilityThreshold: T? = null
  ): SpringSpec<T> = appleSpring(
    dampingRatio = dampingRatio,
    response = response,
    visibilityThreshold = visibilityThreshold
  )

  /**
   * Non-glass `QUICK` tempo presets (open <= 250ms, close <= 200ms).
   * Critically damped (1.0f) for menus, sheets, and toggles; 0.85f settle is reserved for drag/gesture release.
   */
  object QUICK {
    const val openMs: Int = 250
    const val closeMs: Int = 200
    const val openResponse: Float = 0.25f
    const val closeResponse: Float = 0.20f

    fun <T> open(
      reducedMotion: Boolean = false,
      visibilityThreshold: T? = null
    ): FiniteAnimationSpec<T> =
      if (reducedMotion) snap()
      else appleSpring(dampingRatio = 1.0f, response = openResponse, visibilityThreshold = visibilityThreshold)

    fun <T> close(
      reducedMotion: Boolean = false,
      visibilityThreshold: T? = null
    ): FiniteAnimationSpec<T> =
      if (reducedMotion) snap()
      else appleSpring(dampingRatio = 1.0f, response = closeResponse, visibilityThreshold = visibilityThreshold)

    fun <T> settle(
      reducedMotion: Boolean = false,
      visibilityThreshold: T? = null
    ): FiniteAnimationSpec<T> =
      if (reducedMotion) snap()
      else appleSpring(dampingRatio = 0.85f, response = 0.4f, visibilityThreshold = visibilityThreshold)
  }

  /**
   * Size-weighted bar physics constants matched to liquidglass.onemorethink.dev `TAB_BAR` motion
   * (tactile springs only — zero glass optics).
   */
  data class TabBarWeight(
    val scale: Float,
    val threshold: Float,
    val holdResponse: Float,
    val holdDamping: Float,
    val releaseResponse: Float,
    val releaseDamping: Float,
    val hold: SpringSpec<Float>,
    val release: SpringSpec<Float>
  )

  object TAB_BAR {
    val settle: SpringSpec<Float> = appleSpring(dampingRatio = 0.85f, response = 0.4f)
    val follow: SpringSpec<Float> = appleSpring(dampingRatio = 0.85f, response = 0.2f)
    val size: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, response = 0.25f)
    val rise: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, response = 0.25f)
    val fade: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, response = 0.4f)
    const val hangSeconds: Float = 0.22f
    const val nearDp: Float = 8f
    const val pullDp: Float = 32f

    fun weigh(widthPx: Float, heightPx: Float): TabBarWeight {
      val safeW = if (widthPx.isFinite()) widthPx.coerceAtLeast(0f) else 0f
      val safeH = if (heightPx.isFinite()) heightPx.coerceAtLeast(0f) else 0f
      val longEdge = maxOf(safeW, safeH)
      val shortEdge = minOf(safeW, safeH)
      val small = longEdge < 120f
      val t = if (small) 0f else ((shortEdge - 44f) / 116f).coerceIn(0f, 1f)
      val s = if (small) 0f else ((longEdge - 44f) / 116f).coerceIn(0f, 1f)
      val holdResponse = 0.262f + 0.052f * s
      val holdDamping = 0.625f
      val releaseResponse = 0.4f - 0.04f * s
      val releaseDamping = 0.375f + 0.225f * s
      return TabBarWeight(
        scale = if (longEdge > 0f) 1f + (16f - 12f * t) / longEdge else 1f,
        threshold = if (small) 2000f else 6000f + 18000f * t,
        holdResponse = holdResponse,
        holdDamping = holdDamping,
        releaseResponse = releaseResponse,
        releaseDamping = releaseDamping,
        hold = appleSpring(dampingRatio = holdDamping, response = holdResponse),
        release = appleSpring(dampingRatio = releaseDamping, response = releaseResponse)
      )
    }
  }

  // Critically damped default (QUICK tempo <= 250ms, no unsolicited overshoot on menus, sheets, or toggles)
  val DefaultUi: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, response = QUICK.openResponse)
  val MenuReveal: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, response = QUICK.openResponse)
  val Press: SpringSpec<Float> = appleSpring(dampingRatio = 0.88f, response = 0.16f)

  // Momentum-driven settle (0.85f settle reserved for drag/gesture release with velocity)
  val MomentumThrow: SpringSpec<Float> = appleMomentumSpring(dampingRatio = 0.85f, response = 0.34f)
  val SheetThrow: SpringSpec<Float> = appleMomentumSpring(dampingRatio = 0.85f, response = 0.30f)

  // DesignBookmark Motion curated component springs (mass = 1 equivalents)
  val DockLead: SpringSpec<Float> = spring(dampingRatio = 0.751f, stiffness = 640f)
  val DockTrail: SpringSpec<Float> = spring(dampingRatio = 0.653f, stiffness = 150f)
  val DockDragLead: SpringSpec<Float> = spring(dampingRatio = 0.844f, stiffness = 1100f)
  val DockDragTrail: SpringSpec<Float> = spring(dampingRatio = 0.727f, stiffness = 320f)
  val DockPop: SpringSpec<Float> = spring(dampingRatio = 0.56f, stiffness = 520f)

  val SegmentedSlide: SpringSpec<Float> = spring(dampingRatio = 0.78f, stiffness = 340f)

  val TogglePosition: SpringSpec<Float> = spring(dampingRatio = 0.72f, stiffness = 360f)
  val ToggleStretch: SpringSpec<Float> = spring(dampingRatio = 0.58f, stiffness = 300f)

  val JellyFollow: SpringSpec<Float> = spring(dampingRatio = 0.833f, stiffness = 900f)
  val JellyDrop: SpringSpec<Float> = spring(dampingRatio = 0.58f, stiffness = 420f)
  val JellyRelease: SpringSpec<Float> = spring(dampingRatio = 0.62f, stiffness = 320f)

  val CheckboxFill: SpringSpec<Float> = spring(dampingRatio = 0.76f, stiffness = 360f)
  val CheckboxPop: SpringSpec<Float> = spring(dampingRatio = 0.55f, stiffness = 520f)
  val CheckboxDraw: SpringSpec<Float> = spring(dampingRatio = 0.84f, stiffness = 240f)
  val StrikeSweep: SpringSpec<Float> = spring(dampingRatio = 0.92f, stiffness = 200f)

  val OdometerRoll: SpringSpec<Float> = spring(dampingRatio = 0.84f, stiffness = 280f)
  val ChartPoint: SpringSpec<Float> = spring(dampingRatio = 0.68f, stiffness = 220f)
}

/**
 * Apple WWDC 2018 exponential deceleration endpoint projection:
 *   projected = current + (velocityPerSec / 1000) * d / (1 - d)
 */
fun projectMomentum(
  position: Float,
  velocityPerSecond: Float,
  decelerationRate: Float = 0.995f
): Float {
  if (!position.isFinite() || !velocityPerSecond.isFinite()) return position
  val d = decelerationRate.coerceIn(0.85f, 0.9995f)
  return position + (velocityPerSecond / 1000f) * d / (1f - d)
}

/**
 * Progressive boundary resistance (WWDC rubber-banding):
 *   (overshoot * dimension * c) / (dimension + c * |overshoot|)
 */
fun rubberBand(
  overshoot: Float,
  dimension: Float,
  constant: Float = 0.55f
): Float {
  if (!overshoot.isFinite() || !dimension.isFinite() || dimension <= 0f || overshoot == 0f) return 0f
  val mag = abs(overshoot)
  val sign = if (overshoot < 0f) -1f else 1f
  return sign * (mag * dimension * constant) / (dimension + constant * mag)
}

/**
 * Clamps inside [min, max] cleanly and applies continuous rubber-band resistance beyond either edge.
 */
fun rubberClamp(
  value: Float,
  min: Float,
  max: Float,
  dimension: Float,
  constant: Float = 0.55f
): Float = when {
  value < min -> min + rubberBand(value - min, dimension, constant)
  value > max -> max + rubberBand(value - max, dimension, constant)
  else -> value
}

/**
 * Normalizes raw px/s or units/s velocity for unit-space 0..1 animations when distance is nonzero.
 */
fun normalizeRelativeVelocity(
  velocity: Float,
  current: Float,
  target: Float
): Float {
  val span = target - current
  if (!velocity.isFinite() || abs(span) < 0.001f) return 0f
  return velocity / span
}

/**
 * Picks the nearest discrete index from a projected floating-point slot coordinate.
 */
fun nearestSlotIndex(projectedSlot: Float, count: Int): Int {
  if (count <= 1 || !projectedSlot.isFinite()) return 0
  return projectedSlot.roundToInt().coerceIn(0, count - 1)
}

/**
 * DesignBookmark area-preserving squash & stretch driven by instantaneous speed:
 * expands along axis of motion while compressing perpendicular axis by 1 / sqrt(stretch).
 */
fun areaPreservingStretch(
  velocity: Float,
  maxStretch: Float = 0.22f,
  velocityScale: Float = 1400f
): Pair<Float, Float> {
  if (!velocity.isFinite()) return 1f to 1f
  val stretch = (abs(velocity) / velocityScale.coerceAtLeast(1f)).coerceIn(0f, maxStretch.coerceAtLeast(0f))
  val scaleMajor = 1f + stretch
  val scaleMinor = 1f / sqrt(scaleMajor)
  return scaleMajor to scaleMinor
}

/**
 * Immediate frame-0 pointer-down compression tracker that does NOT suffer from Android/Compose
 * 100ms scrollable-container tapTimeout delay, and yields gracefully as soon as the finger drags.
 */
fun Modifier.instantPointerScale(
  pressedScale: Float = 0.96f,
  enabled: Boolean = true,
  onPressedChange: ((Boolean) -> Unit)? = null
): Modifier {
  if (!enabled) return this
  return composed {
    val context = LocalContext.current
    val reduceMotion = remember { isReducedMotionEnabled(context) }
    val touchSlop = LocalViewConfiguration.current.touchSlop
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
      targetValue = if (isPressed && !reduceMotion) pressedScale else 1f,
      animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.Press,
      label = "instantPointerScale"
    )

    this
      .pointerInput(enabled, touchSlop) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          isPressed = true
          onPressedChange?.invoke(true)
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
            isPressed = false
            onPressedChange?.invoke(false)
          }
        }
      }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
  }
}

/**
 * DesignBookmark Odometer counter: each digit column rolls on its own spring,
 * with cascading stagger from right to left so carries ripple naturally across columns.
 */
@Composable
fun AppleOdometerText(
  value: Int,
  style: TextStyle,
  modifier: Modifier = Modifier,
  prefix: String = "",
  suffix: String = "",
  staggerPerColumnMs: Long = 45L
) {
  val context = LocalContext.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val formatted = remember(value) { value.toString() }
  val fontVariantStyle = remember(style) {
    style.copy(fontFeatureSettings = "tnum")
  }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Start
  ) {
    if (prefix.isNotEmpty()) {
      Text(text = prefix, style = fontVariantStyle, maxLines = 1, softWrap = false)
    }

    if (reduceMotion) {
      Text(text = formatted, style = fontVariantStyle, maxLines = 1, softWrap = false)
    } else {
      val len = formatted.length
      for (idx in formatted.indices) {
        val ch = formatted[idx]
        val digit = ch.digitToIntOrNull()
        val columnFromRight = (len - 1) - idx
        if (digit != null) {
          OdometerDigitColumn(
            targetDigit = digit,
            columnFromRight = columnFromRight,
            staggerMs = columnFromRight * staggerPerColumnMs,
            style = fontVariantStyle
          )
        } else {
          Text(text = ch.toString(), style = fontVariantStyle, maxLines = 1, softWrap = false)
        }
      }
    }

    if (suffix.isNotEmpty()) {
      Text(text = suffix, style = fontVariantStyle, maxLines = 1, softWrap = false)
    }
  }
}

@Composable
private fun OdometerDigitColumn(
  targetDigit: Int,
  columnFromRight: Int,
  staggerMs: Long,
  style: TextStyle
) {
  // Continuous integer drum value lets 9 -> 0 advance smoothly upward without jarring backward rewind
  var cumulativeDigit by remember(columnFromRight) { mutableStateOf(targetDigit) }
  val anim = remember(columnFromRight) { Animatable(targetDigit.toFloat()) }

  LaunchedEffect(targetDigit) {
    val currentMod = ((cumulativeDigit % 10) + 10) % 10
    val delta = targetDigit - currentMod
    val nextCumulative = when {
      delta == 0 -> cumulativeDigit
      delta > 5 -> cumulativeDigit + (delta - 10)
      delta < -5 -> cumulativeDigit + (delta + 10)
      else -> cumulativeDigit + delta
    }
    if (nextCumulative != cumulativeDigit) {
      cumulativeDigit = nextCumulative
      if (staggerMs > 0L) delay(staggerMs)
      anim.animateTo(
        targetValue = nextCumulative.toFloat(),
        animationSpec = AppleMotionSpecs.OdometerRoll
      )
    }
  }

  val drumValue = anim.value
  val base = floor(drumValue).toInt()
  val fraction = drumValue - base

  Box(
    modifier = Modifier.clipToBounds(),
    contentAlignment = Alignment.Center
  ) {
    // Invisible sizing baseline keeps width locked strictly to tabular numeral advance
    Text(
      text = "8",
      style = style,
      maxLines = 1,
      softWrap = false,
      modifier = Modifier.graphicsLayer { alpha = 0f }
    )

    for (offset in -1..1) {
      val itemVal = base + offset
      val displayDigit = ((itemVal % 10) + 10) % 10
      val rel = offset - fraction // -1..1 around active slot
      if (abs(rel) < 1.15f) {
        val angle = (rel * 1.15f).coerceIn(-1.45f, 1.45f)
        val cosine = cos(angle).coerceIn(0f, 1f)
        Text(
          text = displayDigit.toString(),
          style = style,
          maxLines = 1,
          softWrap = false,
          modifier = Modifier
            .offset {
              IntOffset(x = 0, y = (rel * 18.dp.toPx()).roundToInt())
            }
            .graphicsLayer {
              scaleY = (0.65f + 0.35f * cosine)
              alpha = (cosine * cosine).coerceIn(0f, 1f)
            }
        )
      }
    }
  }
}

/**
 * DesignBookmark Checkbox List left-to-right animated strike-through sweep across every wrapped line.
 * Sweeps cleanly from start to end after completion check, and snaps cleanly when reduced motion is enabled.
 */
@Composable
fun AnimatedStrikeText(
  text: String,
  struck: Boolean,
  activeColor: Color,
  struckColor: Color,
  style: TextStyle,
  modifier: Modifier = Modifier,
  maxLines: Int = Int.MAX_VALUE,
  overflow: TextOverflow = TextOverflow.Clip
) {
  val context = LocalContext.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }

  val textColor by animateColorAsState(
    targetValue = if (struck) struckColor else activeColor,
    animationSpec = if (reduceMotion) snap() else tween(200),
    label = "strikeTextColor"
  )

  val strikeProgress = remember { Animatable(if (struck) 1f else 0f) }
  LaunchedEffect(struck, reduceMotion) {
    if (reduceMotion) {
      strikeProgress.snapTo(if (struck) 1f else 0f)
    } else if (struck) {
      // Stagger slightly behind checkbox fill + checkmark draw for DesignBookmark Checkbox List cadence
      delay(90L)
      strikeProgress.animateTo(1f, AppleMotionSpecs.StrikeSweep)
    } else {
      strikeProgress.animateTo(0f, AppleMotionSpecs.DefaultUi)
    }
  }

  var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

  Text(
    text = text,
    maxLines = maxLines,
    overflow = overflow,
    onTextLayout = { layoutResult = it },
    style = style.copy(
      color = textColor,
      textDecoration = if (reduceMotion && struck) TextDecoration.LineThrough else TextDecoration.None
    ),
    modifier = modifier.drawWithContent {
      drawContent()
      val layout = layoutResult
      val p = strikeProgress.value.coerceIn(0f, 1f)
      if (!reduceMotion && p > 0.01f && layout != null && layout.lineCount > 0) {
        val lineCount = layout.lineCount
        val totalProgress = p * lineCount
        val strokeWidth = 1.6.dp.toPx()
        for (line in 0 until lineCount) {
          val lineFraction = (totalProgress - line).coerceIn(0f, 1f)
          if (lineFraction <= 0.001f) continue
          val left = layout.getLineLeft(line)
          val right = layout.getLineRight(line)
          if (right <= left) continue
          val y = (layout.getLineTop(line) + layout.getLineBottom(line)) * 0.52f
          val endX = left + (right - left) * lineFraction
          drawLine(
            color = textColor.copy(alpha = 0.85f),
            start = Offset(left, y),
            end = Offset(endX, y),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
          )
        }
      }
    }
  )
}
