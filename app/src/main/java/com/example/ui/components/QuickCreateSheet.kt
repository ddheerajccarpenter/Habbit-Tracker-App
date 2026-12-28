package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.example.data.model.Task
import com.example.util.NaturalLanguageTaskParser
import java.time.format.DateTimeFormatter
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberBand
import com.example.ui.navigation.PredictiveBackGestureState
import com.example.ui.navigation.PredictiveBackTarget
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.StrongFontFamily
import com.example.util.VibrationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Apple Design + DesignBookmark Dynamic Menu / Quick Create Morphing Sheet.
 * - Anchors TransformOrigin to the bottom-right FAB trigger rather than fading flatly from center.
 * - Interruptible 1:1 vertical drag-to-dismiss with upward rubber-banding and velocity momentum projection.
 * - Staggered item entrance and Predictive Back gesture integration.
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
  gestureState: PredictiveBackGestureState? = null,
  hazeState: dev.chrisbanes.haze.HazeState? = null
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val colors = LocalAppColors.current
  val isDark = colors.isDark
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val scope = rememberCoroutineScope()

  val menuShape = RoundedCornerShape(24.dp)
  val isPredictingBack = gestureState?.isPredictingBack == true && gestureState.targetKind == PredictiveBackTarget.OVERLAY
  val gestureProgress = gestureState?.animProgress?.value ?: 0f

  val dragOffsetY = remember { Animatable(0f) }
  var isDraggingSheet by remember { mutableStateOf(false) }
  LaunchedEffect(visible) {
    if (visible) dragOffsetY.snapTo(0f)
  }

  val dismissThresholdPx = with(density) { 112.dp.toPx() }
  val dragFraction = (dragOffsetY.value / (dismissThresholdPx * 2.2f)).coerceIn(0f, 1f)
  val combinedProgress = maxOf(gestureProgress, dragFraction)

  val animatedScrimAlpha by animateFloatAsState(
    targetValue = if (visible) 0.38f else 0f,
    animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(180),
    label = "scrimAlpha"
  )
  val scrimAlpha = if (isPredictingBack || isDraggingSheet || dragOffsetY.value > 1f) {
    (0.38f * (1f - combinedProgress)).coerceIn(0f, 0.38f)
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
      contentAlignment = Alignment.Center
    ) {
      // 1. Ambient Backdrop Scrim
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = scrimAlpha))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
          ) {
            onDismissRequest()
          }
      )

      // 2. Liquid Glass Card Container with anchored FAB origin + 1:1 vertical drag-to-dismiss
      val translationYPx = with(density) { (220.dp * gestureProgress).toPx() } + dragOffsetY.value
      val activeScale = (1f - combinedProgress * 0.12f).coerceIn(0.88f, 1f)
      val activeAlpha = (1f - combinedProgress * 1.15f).coerceIn(0f, 1f)

      AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
          initialScale = 0.72f,
          transformOrigin = TransformOrigin(0.88f, 0.88f),
          animationSpec = AppleMotionSpecs.MenuReveal
        ) + fadeIn(tween(150)),
        exit = scaleOut(
          targetScale = 0.78f,
          transformOrigin = TransformOrigin(0.88f, 0.88f),
          animationSpec = AppleMotionSpecs.MenuReveal
        ) + fadeOut(tween(120))
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .graphicsLayer {
              translationY = translationYPx
              scaleX = activeScale
              scaleY = activeScale
              alpha = activeAlpha
              shape = menuShape
              clip = false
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
                          rubberBand(dy, dimension = 180f, constant = 0.55f)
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
                          AppleMotionSpecs.SheetThrow,
                          initialVelocity = velY
                        )
                      }
                    }
                  }
                }
              }
            }
            .clip(menuShape)
        ) {
          LiquidGlassBackdrop(
            hazeState = hazeState,
            shape = menuShape,
            isDark = isDark,
            variant = MaterialVariant.Elevated,
            modifier = Modifier.matchParentSize()
          )
          LiquidGlassHighlight(
            shape = menuShape,
            variant = MaterialVariant.Elevated,
            isDark = isDark,
            borderWidth = 0.85.dp,
            modifier = Modifier.matchParentSize()
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Drag Indicator Handle
            Box(
              modifier = Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(CircleShape)
                .background(if (isDark) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.18f))
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Header Row: Clean Title
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Start,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Quick Create",
                fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = if (isDark) Color.White else Color(0xFF1C1C1E)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Smart Natural Language Quick Capture Box
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f),
                  RoundedCornerShape(16.dp)
                )
                .liquidGlassRim(RoundedCornerShape(16.dp), isDark, 0.75.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = if (isDark) Color(0xFF64D2FF) else Color(0xFF007AFF),
                  modifier = Modifier.size(20.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                  if (quickText.isEmpty()) {
                    Text(
                      text = "Try 'Gym tomorrow 7am !high'...",
                      style = TextStyle(
                        fontSize = 14.sp,
                        color = if (isDark) Color.White.copy(alpha = 0.38f) else Color.Black.copy(alpha = 0.38f)
                      )
                    )
                  }
                  BasicTextField(
                    value = quickText,
                    onValueChange = { quickText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Medium,
                      color = if (isDark) Color.White else Color(0xFF1C1C1E)
                    ),
                    cursorBrush = SolidColor(if (isDark) Color.White else Color.Black),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                      onDone = {
                        if (quickText.isNotBlank() && onQuickCaptureTask != null) {
                          VibrationHelper.tick(context)
                          val task = parsedTask.toTask()
                          onQuickCaptureTask(task)
                          quickText = ""
                        }
                      }
                    ),
                    modifier = Modifier.fillMaxWidth()
                  )
                }

                if (quickText.isNotBlank()) {
                  Box(
                    modifier = Modifier
                      .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                      .bounceClick {
                        if (onQuickCaptureTask != null) {
                          VibrationHelper.tick(context)
                          val task = parsedTask.toTask()
                          onQuickCaptureTask(task)
                          quickText = ""
                        }
                      },
                    contentAlignment = Alignment.Center
                  ) {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF0A84FF) else Color(0xFF007AFF)),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Create Task",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                      )
                    }
                  }
                }
              }
            }

            // Live parsed token pills
            if (quickText.isNotBlank()) {
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                if (parsedTask.hasExplicitDate) {
                  QuickTokenPill(
                    text = "📅 " + parsedTask.dueDate.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                    isDark = isDark
                  )
                }
                if (parsedTask.hasExplicitTime) {
                  QuickTokenPill(
                    text = "⏰ " + (parsedTask.dueTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: ""),
                    isDark = isDark
                  )
                }
                if (parsedTask.hasExplicitCategory) {
                  QuickTokenPill(
                    text = "🏷️ " + parsedTask.category,
                    isDark = isDark
                  )
                }
                if (parsedTask.hasExplicitPriority) {
                  QuickTokenPill(
                    text = "🚩 " + parsedTask.priority.displayName,
                    isDark = isDark
                  )
                }
                if (parsedTask.isShortTerm) {
                  QuickTokenPill(
                    text = "⚡ Scratch",
                    isDark = isDark
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle divider
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(modifier = Modifier.weight(1f).height(0.5.dp).background(if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)))
              Text(
                text = "OR CHOOSE FORM",
                style = TextStyle(
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.35f),
                  letterSpacing = 0.8.sp
                )
              )
              Box(modifier = Modifier.weight(1f).height(0.5.dp).background(if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action 1: New Task (Dynamic Menu staggered rise)
            LiquidGlassMenuItem(
              icon = Icons.Rounded.Checklist,
              title = "New Task",
              subtitle = "Actionable to-do with due dates & subtasks",
              isDark = isDark,
              index = 0,
              onClick = {
                VibrationHelper.tick(context)
                onNewTask()
              }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action 2: New Habit
            LiquidGlassMenuItem(
              icon = Icons.Default.CalendarToday,
              title = "New Habit",
              subtitle = "Track daily routines & maintain momentum",
              isDark = isDark,
              index = 1,
              onClick = {
                VibrationHelper.tick(context)
                onNewHabit()
              }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action 3: Short-Term Task
            LiquidGlassMenuItem(
              icon = Icons.Default.Check,
              title = "Short-term Task",
              subtitle = "Stored locally • Auto-clears when complete",
              isDark = isDark,
              index = 2,
              onClick = {
                VibrationHelper.tick(context)
                onShortTermTask()
              }
            )

            if (onOpenTools != null) {
              Spacer(modifier = Modifier.height(10.dp))

              // Action 4: Productivity Utilities
              LiquidGlassMenuItem(
                icon = Icons.Rounded.Handyman,
                title = "Productivity Calculators",
                subtitle = "15 practical offline tools & finance helpers",
                isDark = isDark,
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
private fun LiquidGlassMenuItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  isDark: Boolean,
  index: Int = 0,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val density = LocalDensity.current
  val riseProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

  LaunchedEffect(index, reduceMotion) {
    if (!reduceMotion) {
      delay(index * 36L)
      riseProgress.animateTo(1f, AppleMotionSpecs.MenuReveal)
    }
  }

  val itemShape = RoundedCornerShape(16.dp)
  val itemBg = if (isDark) {
    Color.White.copy(alpha = 0.07f)
  } else {
    Color.White.copy(alpha = 0.70f)
  }
  val riseOffsetPx = with(density) { ((1f - riseProgress.value) * 14.dp.toPx()) }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        alpha = riseProgress.value.coerceIn(0f, 1f)
        translationY = riseOffsetPx
      }
      .bounceClick { onClick() }
      .background(itemBg, itemShape)
      .liquidGlassRim(itemShape, isDark, 0.75.dp)
      .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isDark) Color.White else Color(0xFF1C1C1E),
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = if (isDark) Color.White else Color(0xFF1C1C1E)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
          fontSize = 12.sp,
          color = if (isDark) Color.White.copy(alpha = 0.55f) else Color(0xFF6B6E76),
          lineHeight = 16.sp
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = if (isDark) Color.White.copy(alpha = 0.35f) else Color(0xFF8E8E93),
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

@Composable
private fun QuickTokenPill(
  text: String,
  isDark: Boolean,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .background(
        if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f),
        RoundedCornerShape(8.dp)
      )
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Text(
      text = text,
      style = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isDark) Color(0xFFF2F2F2) else Color(0xFF111111)
      )
    )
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
  onQuickCaptureTask: ((com.example.data.model.Task) -> Unit)? = null,
  gestureState: PredictiveBackGestureState? = null,
  hazeState: dev.chrisbanes.haze.HazeState? = null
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
    gestureState = gestureState,
    hazeState = hazeState
  )
}
