package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.model.Task
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberBand
import com.example.ui.navigation.PredictiveBackGestureState
import com.example.ui.navigation.PredictiveBackTarget
import com.example.util.NaturalLanguageTaskParser
import com.example.util.VibrationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Material Design 3 Quick Create floating card keeping FAB-anchored bloom,
 * staggered rows, and 1:1 vertical drag-to-dismiss momentum (without liquid glass optics).
 */
@Composable
fun QuickCreateMenu(
  visible: Boolean,
  onDismissRequest: () -> Unit,
  onNewTask: () -> Unit,
  onNewHabit: () -> Unit,
  onShortTermTask: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenTools: (() -> Unit)? = null,
  onQuickCaptureTask: ((Task) -> Unit)? = null,
  gestureState: PredictiveBackGestureState? = null
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val scope = rememberCoroutineScope()

  val sheetShape = RoundedCornerShape(28.dp)
  val isPredictingBack = gestureState?.isPredictingBack == true && gestureState.targetKind == PredictiveBackTarget.OVERLAY
  val gestureProgress = gestureState?.animProgress?.value ?: 0f

  val dragOffsetY = remember { Animatable(0f) }
  var isDraggingSheet by remember { mutableStateOf(false) }
  LaunchedEffect(visible) {
    if (visible) dragOffsetY.snapTo(0f)
  }

  val dismissThresholdPx = with(density) { 108.dp.toPx() }
  val dragFraction = (dragOffsetY.value / (dismissThresholdPx * 2.2f)).coerceIn(0f, 1f)
  val combinedProgress = maxOf(gestureProgress, dragFraction)

  val animatedScrimAlpha by animateFloatAsState(
    targetValue = if (visible) 0.42f else 0f,
    animationSpec = if (reduceMotion) snap() else tween(180),
    label = "m3ScrimAlpha"
  )
  val scrimAlpha = if (isPredictingBack || isDraggingSheet || dragOffsetY.value > 1f) {
    (0.42f * (1f - combinedProgress)).coerceIn(0f, 0.42f)
  } else {
    animatedScrimAlpha
  }

  var quickText by remember { mutableStateOf("") }
  val parsedTask = remember(quickText) { NaturalLanguageTaskParser.parse(quickText) }

  if (visible || isPredictingBack || scrimAlpha > 0.01f) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .imePadding()
        .zIndex(100f),
      contentAlignment = Alignment.BottomCenter
    ) {
      // Soft dimmed backdrop over blurred screen
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = scrimAlpha))
          .clickableWithoutIndication(onDismissRequest)
      )

      val translationYPx = with(density) { (180.dp * gestureProgress).toPx() } + dragOffsetY.value
      val activeScale = (1f - combinedProgress * 0.10f).coerceIn(0.90f, 1f)
      val activeAlpha = (1f - combinedProgress * 1.15f).coerceIn(0f, 1f)

      AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
          initialScale = 0.76f,
          transformOrigin = TransformOrigin(0.88f, 0.92f),
          animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.MenuReveal
        ) + fadeIn(if (reduceMotion) snap() else tween(150)),
        exit = scaleOut(
          targetScale = 0.80f,
          transformOrigin = TransformOrigin(0.88f, 0.92f),
          animationSpec = if (reduceMotion) snap() else AppleMotionSpecs.MenuReveal
        ) + fadeOut(if (reduceMotion) snap() else tween(120))
      ) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .graphicsLayer {
              translationY = translationYPx
              scaleX = activeScale
              scaleY = activeScale
              alpha = activeAlpha
            }
            .pointerInput(dismissThresholdPx) {
              val tracker = VelocityTracker()
              val touchSlop = viewConfiguration.touchSlop
              awaitEachGesture {
                tracker.resetTracking()
                val down = awaitFirstDown(requireUnconsumed = false)
                val startY = down.position.y
                val startX = down.position.x
                var movedVertically = false
                try {
                  while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.changedToUpIgnoreConsumed()) {
                      if (movedVertically) change.consume()
                      break
                    }
                    if (change.positionChanged()) {
                      tracker.addPointerInputChange(change)
                      val dy = change.position.y - startY
                      val dx = change.position.x - startX
                      if (!movedVertically && abs(dy) > touchSlop && abs(dy) > abs(dx)) {
                        movedVertically = true
                        isDraggingSheet = true
                      }
                      if (movedVertically) {
                        change.consume()
                        val targetY = if (dy < 0f) {
                          rubberBand(dy, dimension = 160f, constant = 0.55f)
                        } else {
                          dy
                        }
                        scope.launch { dragOffsetY.snapTo(targetY) }
                      }
                    }
                  }
                } finally {
                  val wasDragging = isDraggingSheet
                  isDraggingSheet = false
                  if (wasDragging) {
                    val velY = tracker.calculateVelocity().y
                    val projectedY = projectMomentum(dragOffsetY.value, velY, decelerationRate = 0.993f)
                    if (projectedY > dismissThresholdPx) {
                      VibrationHelper.tick(context)
                      onDismissRequest()
                    } else {
                      scope.launch {
                        dragOffsetY.animateTo(
                          0f,
                          if (reduceMotion) snap() else AppleMotionSpecs.SheetThrow,
                          initialVelocity = velY
                        )
                      }
                    }
                  }
                }
              }
            },
          shape = sheetShape,
          color = scheme.surfaceContainerLow,
          contentColor = scheme.onSurface,
          tonalElevation = 0.dp,
          shadowElevation = 14.dp,
          border = BorderStroke(1.dp, scheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 12.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Box(
              modifier = Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(CircleShape)
                .background(scheme.onSurfaceVariant.copy(alpha = 0.35f))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Quick create",
              style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Smart Natural-Language Capture Input
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
              shape = RoundedCornerShape(18.dp),
              color = scheme.surfaceContainerHighest,
              contentColor = scheme.onSurface,
              border = BorderStroke(1.dp, scheme.outlineVariant)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = scheme.primary,
                  modifier = Modifier.size(20.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                  if (quickText.isEmpty()) {
                    Text(
                      text = "Try \"Gym tomorrow 7am !high\"",
                      style = MaterialTheme.typography.bodyMedium.copy(
                        color = scheme.onSurfaceVariant
                      )
                    )
                  }
                  BasicTextField(
                    value = quickText,
                    onValueChange = { quickText = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                      color = scheme.onSurface
                    ),
                    cursorBrush = SolidColor(scheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                      onDone = {
                        if (quickText.isNotBlank() && onQuickCaptureTask != null) {
                          VibrationHelper.tick(context)
                          onQuickCaptureTask(parsedTask.toTask())
                          quickText = ""
                        }
                      }
                    ),
                    modifier = Modifier.fillMaxWidth()
                  )
                }

                IconButton(
                  onClick = {
                    if (quickText.isNotBlank() && onQuickCaptureTask != null) {
                      VibrationHelper.tick(context)
                      onQuickCaptureTask(parsedTask.toTask())
                      quickText = ""
                    }
                  },
                  enabled = quickText.isNotBlank() && onQuickCaptureTask != null,
                  colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (quickText.isNotBlank()) scheme.primary else Color.Transparent,
                    contentColor = if (quickText.isNotBlank()) scheme.onPrimary else scheme.onSurfaceVariant.copy(alpha = 0.4f)
                  )
                ) {
                  Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Create task",
                    modifier = Modifier.size(20.dp)
                  )
                }
              }
            }

            if (quickText.isNotBlank()) {
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                if (parsedTask.hasExplicitDate) {
                  QuickTokenPill(
                    icon = Icons.Outlined.Event,
                    text = parsedTask.dueDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
                  )
                }
                if (parsedTask.hasExplicitTime) {
                  QuickTokenPill(
                    icon = Icons.Outlined.Schedule,
                    text = parsedTask.dueTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: ""
                  )
                }
                if (parsedTask.hasExplicitCategory) {
                  QuickTokenPill(
                    icon = Icons.AutoMirrored.Outlined.Label,
                    text = parsedTask.category
                  )
                }
                if (parsedTask.hasExplicitPriority) {
                  QuickTokenPill(
                    icon = Icons.Outlined.Flag,
                    text = parsedTask.priority.displayName
                  )
                }
                if (parsedTask.isShortTerm) {
                  QuickTokenPill(
                    icon = Icons.Outlined.Bolt,
                    text = "Scratch"
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
              color = scheme.outlineVariant,
              modifier = Modifier.padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            QuickCreateRow(
              icon = Icons.Outlined.Checklist,
              title = "New task",
              subtitle = "Actionable to-do with due dates and subtasks",
              index = 0,
              onClick = {
                VibrationHelper.tick(context)
                onNewTask()
              }
            )
            QuickCreateRow(
              icon = Icons.Outlined.CalendarToday,
              title = "New habit",
              subtitle = "Track daily routines and build streaks",
              index = 1,
              onClick = {
                VibrationHelper.tick(context)
                onNewHabit()
              }
            )
            QuickCreateRow(
              icon = Icons.Outlined.CheckCircle,
              title = "Short-term task",
              subtitle = "Stored locally and auto-clears when done",
              index = 2,
              onClick = {
                VibrationHelper.tick(context)
                onShortTermTask()
              }
            )
            if (onOpenTools != null) {
              QuickCreateRow(
                icon = Icons.Outlined.Handyman,
                title = "Productivity calculators",
                subtitle = "15 offline utilities and finance helpers",
                index = 3,
                onClick = {
                  VibrationHelper.tick(context)
                  onOpenTools()
                }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun Modifier.clickableWithoutIndication(onClick: () -> Unit): Modifier {
  val interactionSource = remember { MutableInteractionSource() }
  return this.clickable(
    interactionSource = interactionSource,
    indication = null,
    onClick = onClick
  )
}

@Composable
private fun QuickCreateRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  index: Int = 0,
  onClick: () -> Unit
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val riseProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

  LaunchedEffect(index, reduceMotion) {
    if (!reduceMotion) {
      delay(index * 36L)
      riseProgress.animateTo(1f, AppleMotionSpecs.MenuReveal)
    }
  }

  val riseOffsetPx = with(density) { ((1f - riseProgress.value) * 14.dp.toPx()) }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 2.dp)
      .graphicsLayer {
        alpha = riseProgress.value.coerceIn(0f, 1f)
        translationY = riseOffsetPx
      }
      .bounceClick(level = InteractionLevel.SMALL, shape = RoundedCornerShape(16.dp)) { onClick() }
      .padding(horizontal = 10.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Surface(
      modifier = Modifier.size(44.dp),
      shape = RoundedCornerShape(14.dp),
      color = scheme.primaryContainer,
      contentColor = scheme.onPrimaryContainer
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(22.dp)
        )
      }
    }

    Spacer(modifier = Modifier.width(14.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
          color = scheme.onSurface
        )
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(
          color = scheme.onSurfaceVariant
        )
      )
    }

    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
      contentDescription = null,
      tint = scheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp)
    )
  }
}

@Composable
private fun QuickTokenPill(
  icon: ImageVector,
  text: String,
  modifier: Modifier = Modifier
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = scheme.secondaryContainer,
    contentColor = scheme.onSecondaryContainer
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
      )
    }
  }
}

@Composable
fun LiquidGlassQuickCreateMenu(
  visible: Boolean,
  onDismissRequest: () -> Unit,
  onNewTask: () -> Unit,
  onNewHabit: () -> Unit,
  onShortTermTask: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenTools: (() -> Unit)? = null,
  onQuickCaptureTask: ((Task) -> Unit)? = null,
  gestureState: PredictiveBackGestureState? = null
) {
  QuickCreateMenu(
    visible = visible,
    onDismissRequest = onDismissRequest,
    onNewTask = onNewTask,
    onNewHabit = onNewHabit,
    onShortTermTask = onShortTermTask,
    modifier = modifier,
    onOpenTools = onOpenTools,
    onQuickCaptureTask = onQuickCaptureTask,
    gestureState = gestureState
  )
}
