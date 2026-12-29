package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.util.VibrationHelper

/**
 * Material 3 circular completion checkbox with a 48dp accessible touch target.
 */
@Composable
fun AppleCircularCheckbox(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  contentDescription: String = "Completion",
  playHaptic: Boolean = true
) {
  val scheme = MaterialTheme.colorScheme
  val context = LocalContext.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val interactionSource = remember { MutableInteractionSource() }

  val drawProgress = remember { Animatable(if (checked) 1f else 0f) }
  var hasInitialized by remember { mutableStateOf(false) }

  LaunchedEffect(checked, reduceMotion) {
    if (!hasInitialized) {
      hasInitialized = true
      drawProgress.snapTo(if (checked) 1f else 0f)
      return@LaunchedEffect
    }
    if (reduceMotion) {
      drawProgress.snapTo(if (checked) 1f else 0f)
      return@LaunchedEffect
    }
    drawProgress.animateTo(
      targetValue = if (checked) 1f else 0f,
      animationSpec = tween(durationMillis = if (checked) 180 else 120)
    )
  }

  val bgColor by animateColorAsState(
    targetValue = if (checked) accentColor else Color.Transparent,
    animationSpec = if (reduceMotion) snap() else tween(durationMillis = 150),
    label = "checkBg"
  )
  val borderColor by animateColorAsState(
    targetValue = if (checked) accentColor else scheme.outline,
    animationSpec = if (reduceMotion) snap() else tween(durationMillis = 150),
    label = "checkBorder"
  )
  val checkTint = if (accentColor == scheme.primary) scheme.onPrimary else Color.White

  val fullCheckPath = remember { Path() }
  val partialCheckPath = remember { Path() }
  val pathMeasure = remember { PathMeasure() }

  Box(
    modifier = modifier
      .size(48.dp)
      .glassFocusRing(interactionSource, CircleShape)
      .semantics { this.contentDescription = contentDescription }
      .toggleable(
        value = checked,
        role = Role.Checkbox,
        interactionSource = interactionSource,
        indication = ripple(bounded = false, radius = 24.dp),
        onValueChange = { next ->
          if (playHaptic) {
            if (next) VibrationHelper.success(context) else VibrationHelper.click(context)
          }
          onCheckedChange(next)
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .background(bgColor, CircleShape)
        .border(width = 2.dp, color = borderColor, shape = CircleShape),
      contentAlignment = Alignment.Center
    ) {
      val progress = drawProgress.value.coerceIn(0f, 1f)
      if (progress > 0.01f) {
        Canvas(modifier = Modifier.size(size)) {
          val w = this.size.width
          val h = this.size.height
          fullCheckPath.reset()
          fullCheckPath.moveTo(w * 0.25f, h * 0.52f)
          fullCheckPath.lineTo(w * 0.43f, h * 0.70f)
          fullCheckPath.lineTo(w * 0.76f, h * 0.33f)
          pathMeasure.setPath(fullCheckPath, false)
          partialCheckPath.reset()
          pathMeasure.getSegment(0f, pathMeasure.length * progress, partialCheckPath, true)
          drawPath(
            path = partialCheckPath,
            color = checkTint,
            style = Stroke(
              width = (w * 0.12f).coerceAtLeast(2.dp.toPx()),
              cap = StrokeCap.Round,
              join = StrokeJoin.Round
            )
          )
        }
      }
    }
  }
}
