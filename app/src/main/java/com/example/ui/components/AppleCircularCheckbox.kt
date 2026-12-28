package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.instantPointerScale
import com.example.ui.theme.LocalAppColors
import com.example.util.VibrationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Apple Design + DesignBookmark Checkbox List circular checkbox:
 * Frame-0 pointer-down compression, pop spring, smooth color fill, progressive checkmark stroke
 * draw via PathMeasure, and same-frame causal haptic feedback.
 */
@Composable
fun AppleCircularCheckbox(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  accentColor: Color = LocalAppColors.current.pillBackgroundDark,
  contentDescription: String = "Completion",
  playHaptic: Boolean = true
) {
  val colors = LocalAppColors.current
  val context = LocalContext.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val interactionSource = remember { MutableInteractionSource() }
  val scope = rememberCoroutineScope()

  val popScale = remember { Animatable(1f) }
  val drawProgress = remember { Animatable(if (checked) 1f else 0f) }
  var hasInitialized by remember { mutableStateOf(false) }

  LaunchedEffect(checked, reduceMotion) {
    if (!hasInitialized) {
      hasInitialized = true
      drawProgress.snapTo(if (checked) 1f else 0f)
      popScale.snapTo(1f)
      return@LaunchedEffect
    }
    if (reduceMotion) {
      drawProgress.snapTo(if (checked) 1f else 0f)
      popScale.snapTo(1f)
      return@LaunchedEffect
    }
    if (checked) {
      launch {
        popScale.snapTo(0.76f)
        popScale.animateTo(1f, AppleMotionSpecs.CheckboxPop)
      }
      launch {
        drawProgress.snapTo(0f)
        delay(45L)
        drawProgress.animateTo(1f, AppleMotionSpecs.CheckboxDraw)
      }
    } else {
      launch {
        popScale.snapTo(0.88f)
        popScale.animateTo(1f, AppleMotionSpecs.CheckboxFill)
      }
      launch {
        drawProgress.animateTo(0f, AppleMotionSpecs.MenuReveal)
      }
    }
  }

  val bgColor by animateColorAsState(
    targetValue = if (checked) accentColor else Color.Transparent,
    animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.appleSpring(dampingRatio = 0.76f, response = 0.33f),
    label = "checkBg"
  )
  val borderColor by animateColorAsState(
    targetValue = if (checked) accentColor else colors.inkSecondary,
    animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.appleSpring(dampingRatio = 0.76f, response = 0.33f),
    label = "checkBorder"
  )

  val checkTint = colors.pillTextDark
  val fullCheckPath = remember { Path() }
  val partialCheckPath = remember { Path() }
  val pathMeasure = remember { PathMeasure() }

  Box(
    modifier = modifier
      .size(48.dp)
      .glassFocusRing(interactionSource, CircleShape)
      .instantPointerScale(pressedScale = 0.88f)
      .semantics { this.contentDescription = contentDescription }
      .toggleable(
        value = checked,
        role = Role.Checkbox,
        interactionSource = interactionSource,
        indication = null,
        onValueChange = { next ->
          if (playHaptic) {
            if (next) VibrationHelper.success(context) else VibrationHelper.click(context)
          }
          scope.launch {
            if (!reduceMotion && !next) {
              popScale.snapTo(0.88f)
              popScale.animateTo(1f, AppleMotionSpecs.CheckboxFill)
            }
          }
          onCheckedChange(next)
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(size)
        .scale(popScale.value)
        .clip(CircleShape)
        .border(1.6.dp, borderColor, CircleShape)
        .background(bgColor, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      val progress = drawProgress.value.coerceIn(0f, 1f)
      if (progress > 0.01f) {
        Canvas(modifier = Modifier.size(size)) {
          val w = this.size.width
          val h = this.size.height
          fullCheckPath.reset()
          fullCheckPath.moveTo(w * 0.27f, h * 0.52f)
          fullCheckPath.lineTo(w * 0.44f, h * 0.68f)
          fullCheckPath.lineTo(w * 0.74f, h * 0.34f)
          pathMeasure.setPath(fullCheckPath, false)
          partialCheckPath.reset()
          pathMeasure.getSegment(0f, pathMeasure.length * progress, partialCheckPath, true)
          drawPath(
            path = partialCheckPath,
            color = checkTint,
            style = Stroke(
              width = (w * 0.115f).coerceAtLeast(1.8.dp.toPx()),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round
            )
          )
        }
      }
    }
  }
}
