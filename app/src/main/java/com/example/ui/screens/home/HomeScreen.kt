package com.example.ui.screens.home

import com.example.ui.theme.StrongFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.components.AnimatedIcon
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.components.UndoConfirmationPill
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.rounded.Handyman
import com.example.ui.components.InteractionLevel
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassMenu
import com.example.util.DashboardLayoutManager
import com.example.util.DashboardSection
import com.example.ui.theme.OuterCornerRadius
import com.example.ui.theme.InnerCornerRadius
import com.example.ui.theme.OuterCornerShape
import com.example.ui.theme.InnerCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Habit
import com.example.data.model.Task
import com.example.data.model.TaskPriority
import com.example.ui.components.AppEmptyState
import com.example.ui.components.DeleteConfirmationDialog
import com.example.ui.components.FloatingNavContentBottomPadding
import com.example.ui.components.AppleCircularCheckbox
import com.example.ui.components.GlassCheckbox
import com.example.ui.components.LiquidGlassLinearProgress
import com.example.ui.components.LiquidGlassSegmentedControl
import com.example.ui.components.fluidLensedGlass
import com.example.ui.components.paperDotBackground
import com.example.ui.components.bounceClick
import com.example.ui.components.sectionEntrance
import com.example.ui.motion.AnimatedStrikeText
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PrimaryAccentLime
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.DeleteOutline
import com.example.ui.viewmodel.MainViewModel
import com.example.util.AppPreferences
import com.example.ui.screens.calendar.formatTimeDisplay
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
  viewModel: MainViewModel,
  onNavigateToAddTask: () -> Unit,
  onNavigateToAddHabit: () -> Unit,
  onTaskClick: (Task) -> Unit,
  onHabitClick: (Habit) -> Unit,
  modifier: Modifier = Modifier,
  onNavigateToSettings: (() -> Unit)? = null,
  onNavigateToSearch: (() -> Unit)? = null,
  onNavigateToTools: (() -> Unit)? = null,
  onOpenFocusTimer: (() -> Unit)? = null,
  onQuickAdd: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val todayTasksViewMode by AppPreferences.todayTasksViewMode.collectAsStateWithLifecycle()
  val todayHabitsViewMode by AppPreferences.todayHabitsViewMode.collectAsStateWithLifecycle()

  val tasks by viewModel.tasks.collectAsStateWithLifecycle()
  val habits by viewModel.habits.collectAsStateWithLifecycle()
  val completionRecords by viewModel.completionRecords.collectAsStateWithLifecycle()
  val summary by viewModel.dailySummary.collectAsStateWithLifecycle()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Tasks, 2: Habits
  var isDashboardEditMode by remember { mutableStateOf(false) }
  var showHomeMenu by remember { mutableStateOf(false) }
  var showOverview by remember { mutableStateOf(false) }
  var taskToDelete by remember { mutableStateOf<Task?>(null) }
  var habitToDelete by remember { mutableStateOf<Habit?>(null) }

  val sectionOrder by DashboardLayoutManager.sectionOrder.collectAsStateWithLifecycle()
  val sectionVisibility by DashboardLayoutManager.sectionVisibility.collectAsStateWithLifecycle()
  var editOrder by remember(isDashboardEditMode, sectionOrder) { mutableStateOf(sectionOrder) }
  var editVisibility by remember(isDashboardEditMode, sectionVisibility) { mutableStateOf(sectionVisibility) }
  var draggedSectionId by remember { mutableStateOf<String?>(null) }
  var dragAccumulatedY by remember { mutableFloatStateOf(0f) }

  val today = LocalDate.now()
  val todayStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
  val todayFormattedDate = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))

  val todayTasks = remember(tasks, today) {
    tasks.filter { it.isDueToday(today) }
  }

  val todayHabits = remember(habits, today) {
    habits.filter { it.isActive && !it.isArchived && !it.isPaused && it.isScheduledOn(today) }
  }

  val isDark = com.example.ui.theme.LocalAppColors.current.isDark

  val scheduledTasks = remember(todayTasks) {
    todayTasks.filter { it.dueTime.isNotBlank() }
      .sortedBy { it.dueTime }
  }

  val todayHabitRecords by viewModel.todayHabitRecords.collectAsStateWithLifecycle()

  val completedHabitIds = remember(completionRecords, todayStr) {
    completionRecords
      .filter { it.date == todayStr && it.isCompleted }
      .map { it.habitId }
      .toSet()
  }

  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  var showUndoPill by remember { mutableStateOf(false) }
  var lastCompletedTaskId by remember { mutableStateOf<String?>(null) }
  var undoDismissJob by remember { mutableStateOf<Job?>(null) }

  val handleTaskToggle: (Task) -> Unit = { task ->
    val willBeCompleted = !task.isCompleted
    viewModel.toggleTaskCompletion(task.id)
    if (willBeCompleted) {
      lastCompletedTaskId = task.id
      showUndoPill = true
      com.example.util.SoundManager.playTaskComplete(context)
      com.example.util.HapticManager.taskCompleted(context)
      undoDismissJob?.cancel()
      undoDismissJob = coroutineScope.launch {
        delay(3500)
        showUndoPill = false
      }
    }
  }


  Box(
    modifier = modifier
      .fillMaxSize()
      .paperDotBackground()
  ) {
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(
        top = 8.dp,
        bottom = FloatingNavContentBottomPadding
      )
    ) {
      // ── Custom Minimal Header ──
      item {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Today",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 32.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = InkPrimary
                )
              )
              Text(
                text = todayFormattedDate,
                style = TextStyle(
                  fontSize = 14.sp,
                  color = InkSecondary
                ),
                modifier = Modifier.padding(top = 2.dp)
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              if (onNavigateToSearch != null) {
                LiquidGlassIconButton(
                  onClick = { onNavigateToSearch() },
                  contentDescription = "Search",
                  tint = InkSecondary,
                  modifier = Modifier.testTag("home_search_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(21.dp)
                  )
                }
              }

              Box {
                LiquidGlassIconButton(
                  onClick = { showHomeMenu = true },
                  contentDescription = "Home options",
                  tint = InkSecondary,
                  modifier = Modifier.testTag("home_options_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(21.dp)
                  )
                }
                LiquidGlassMenu(
                  expanded = showHomeMenu,
                  onDismissRequest = { showHomeMenu = false },
                  width = 256.dp
                ) {
                  item(
                    label = if (isDashboardEditMode) "Finish customization" else "Customize dashboard",
                    icon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    checked = isDashboardEditMode,
                    testTag = "home_edit_mode_btn",
                    onSelect = {
                      showHomeMenu = false
                      if (isDashboardEditMode) {
                        DashboardLayoutManager.saveLayout(context, editOrder, editVisibility)
                      }
                      isDashboardEditMode = !isDashboardEditMode
                    }
                  )
                  item(
                    label = if (showOverview) "Hide daily overview" else "Show daily overview",
                    icon = {
                      Icon(
                        imageVector = if (showOverview) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                      )
                    },
                    onSelect = {
                      showOverview = !showOverview
                      showHomeMenu = false
                    }
                  )
                  if (onOpenFocusTimer != null) {
                    item(
                      label = "Focus timer",
                      icon = { Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp)) },
                      onSelect = {
                        showHomeMenu = false
                        onOpenFocusTimer()
                      }
                    )
                  }
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }

      if (isDashboardEditMode) {
        // 1. Layout Editor Header Card
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .fluidLensedGlass(
                shape = RoundedCornerShape(OuterCornerRadius),
                borderWidth = 0.85.dp,
                isElevated = true
              )
              .padding(16.dp)
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "Dashboard layout",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 0.sp,
                  color = InkPrimary
                )
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Reorder sections and choose what appears on Home.",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 13.sp,
                  color = InkSecondary
                )
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
        }

        // 2. Sections Reordering & Visibility List
        itemsIndexed(editOrder, key = { _, s -> s.id }) { index, section ->
          val isVisible = editVisibility[section] != false
          val isFirst = index == 0
          val isLast = index == editOrder.size - 1
          val isBeingDragged = draggedSectionId == section.id
          val dragScale by animateFloatAsState(
            targetValue = if (isBeingDragged) 1.03f else 1.0f,
            animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
            label = "dragCardScale"
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .graphicsLayer {
                scaleX = dragScale
                scaleY = dragScale
              }
              .animateItem()
              .background(LocalAppColors.current.surfaceCard, RoundedCornerShape(InnerCornerRadius))
              .border(
                width = if (isBeingDragged) 1.5.dp else 1.dp,
                color = if (isBeingDragged) InkPrimary else if (isVisible) CardBorder else CardBorder.copy(alpha = 0.45f),
                shape = RoundedCornerShape(InnerCornerRadius)
              )
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              // Touch Drag Handle
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(
                    if (isBeingDragged) InkPrimary.copy(alpha = 0.14f)
                    else Color.Transparent
                  )
                  .pointerInput(editOrder) {
                    detectVerticalDragGestures(
                      onDragStart = {
                        draggedSectionId = section.id
                        dragAccumulatedY = 0f
                        com.example.util.VibrationHelper.tick(context)
                      },
                      onDragEnd = {
                        draggedSectionId = null
                        dragAccumulatedY = 0f
                      },
                      onDragCancel = {
                        draggedSectionId = null
                        dragAccumulatedY = 0f
                      },
                      onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulatedY += dragAmount
                        val thresholdPx = 48.dp.toPx()
                        val curIdx = editOrder.indexOfFirst { it.id == section.id }
                        if (curIdx != -1) {
                          if (dragAccumulatedY > thresholdPx && curIdx < editOrder.size - 1) {
                            val newOrder = editOrder.toMutableList()
                            val temp = newOrder[curIdx]
                            newOrder[curIdx] = newOrder[curIdx + 1]
                            newOrder[curIdx + 1] = temp
                            editOrder = newOrder
                            dragAccumulatedY = 0f
                            com.example.util.VibrationHelper.tick(context)
                            com.example.util.SoundManager.playSwipeNav(context)
                          } else if (dragAccumulatedY < -thresholdPx && curIdx > 0) {
                            val newOrder = editOrder.toMutableList()
                            val temp = newOrder[curIdx]
                            newOrder[curIdx] = newOrder[curIdx - 1]
                            newOrder[curIdx - 1] = temp
                            editOrder = newOrder
                            dragAccumulatedY = 0f
                            com.example.util.VibrationHelper.tick(context)
                            com.example.util.SoundManager.playSwipeNav(context)
                          }
                        }
                      }
                    )
                  },
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.DragHandle,
                  contentDescription = "Drag to reorder",
                  tint = if (isBeingDragged) InkPrimary else InkSecondary.copy(alpha = 0.6f),
                  modifier = Modifier.size(20.dp)
                )
              }

              // Up / Down Reorder Arrows
              Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (!isFirst) InkPrimary.copy(alpha = 0.08f) else Color.Transparent)
                    .clickable(enabled = !isFirst) {
                      if (!isFirst) {
                        val newOrder = editOrder.toMutableList()
                        val temp = newOrder[index]
                        newOrder[index] = newOrder[index - 1]
                        newOrder[index - 1] = temp
                        editOrder = newOrder
                        com.example.util.SoundManager.playSwipeNav(context)
                      }
                    },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Move Up",
                    tint = if (!isFirst) InkPrimary else InkSecondary.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                  )
                }

                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (!isLast) InkPrimary.copy(alpha = 0.08f) else Color.Transparent)
                    .clickable(enabled = !isLast) {
                      if (!isLast) {
                        val newOrder = editOrder.toMutableList()
                        val temp = newOrder[index]
                        newOrder[index] = newOrder[index + 1]
                        newOrder[index + 1] = temp
                        editOrder = newOrder
                        com.example.util.SoundManager.playSwipeNav(context)
                      }
                    },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Move Down",
                    tint = if (!isLast) InkPrimary else InkSecondary.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                  )
                }
              }

              // Section Info
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = section.title,
                  style = TextStyle(
                    fontFamily = StrongFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isVisible) InkPrimary else InkSecondary
                  )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = section.subtitle,
                  style = TextStyle(
                    fontFamily = StrongFontFamily,
                    fontSize = 12.sp,
                    color = InkSecondary
                  ),
                  maxLines = 1
                )
              }

              // Visibility Eye Toggle
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(
                    if (isVisible) InkPrimary.copy(alpha = 0.12f) else Color.Transparent
                  )
                  .clickable {
                    val map = editVisibility.toMutableMap()
                    map[section] = !isVisible
                    editVisibility = map
                  },
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                  contentDescription = if (isVisible) "Hide section" else "Show section",
                  tint = if (isVisible) InkPrimary else InkSecondary.copy(alpha = 0.5f),
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        // 3. Action Buttons Row (Reset / Cancel / Save)
        item {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            // Reset Button
            Box(
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .background(LocalAppColors.current.surfaceElevated, InnerCornerShape)
                .border(1.dp, CardBorder, InnerCornerShape)
                .clip(InnerCornerShape)
                .clickable {
                  editOrder = DashboardSection.DEFAULT_ORDER
                  editVisibility = DashboardSection.entries.associateWith { true }
                },
              contentAlignment = Alignment.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = null,
                  tint = InkSecondary,
                  modifier = Modifier.size(16.dp)
                )
                Text("Reset", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary))
              }
            }

            // Cancel Button
            Box(
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .background(LocalAppColors.current.surfaceElevated, InnerCornerShape)
                .border(1.dp, CardBorder, InnerCornerShape)
                .clip(InnerCornerShape)
                .clickable {
                  editOrder = sectionOrder
                  editVisibility = sectionVisibility
                  isDashboardEditMode = false
                },
              contentAlignment = Alignment.Center
            ) {
              Text("Cancel", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary))
            }

            // Save & Apply Button
            Box(
              modifier = Modifier
                .weight(1.2f)
                .height(48.dp)
                .background(LocalAppColors.current.surfaceElevated, InnerCornerShape)
                .border(1.dp, InkPrimary.copy(alpha = 0.45f), InnerCornerShape)
                .clip(InnerCornerShape)
                .clickable {
                  DashboardLayoutManager.saveLayout(context, editOrder, editVisibility)
                  isDashboardEditMode = false
                },
              contentAlignment = Alignment.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  tint = InkPrimary,
                  modifier = Modifier.size(16.dp)
                )
                Text("Save", style = TextStyle(fontFamily = StrongFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkPrimary))
              }
            }
          }
          Spacer(modifier = Modifier.height(24.dp))
        }
      } else {
        val overviewEnabled = sectionVisibility[DashboardSection.BENTO_HERO] != false ||
          sectionVisibility[DashboardSection.QUICK_METRICS] != false
        if (showOverview && overviewEnabled) {
          val completedTasksCount = todayTasks.count { it.isCompleted }
          val totalTasksCount = todayTasks.size
          val completedHabitsCount = todayHabits.count { completedHabitIds.contains(it.id) }
          val totalHabitsCount = todayHabits.size
          val totalItems = totalTasksCount + totalHabitsCount
          val completedItems = completedTasksCount + completedHabitsCount
          val progressRatio = if (totalItems > 0) completedItems.toFloat() / totalItems.toFloat() else 0f
          val progressPercent = (progressRatio * 100).toInt()

          item {
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            androidx.compose.material3.Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
              shape = RoundedCornerShape(20.dp),
              color = scheme.surfaceContainerLow,
              contentColor = scheme.onSurface,
              border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 14.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = if (totalItems > 0) "$completedItems of $totalItems completed today" else "All clear for today",
                    style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.SemiBold,
                      color = scheme.onSurface
                    )
                  )
                  if (totalItems > 0) {
                    androidx.compose.material3.Surface(
                      shape = RoundedCornerShape(percent = 50),
                      color = scheme.primaryContainer,
                      contentColor = scheme.onPrimaryContainer
                    ) {
                      Text(
                        text = "$progressPercent%",
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                          fontWeight = FontWeight.Medium,
                          fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassLinearProgress(
                  progress = progressRatio,
                  height = 8.dp
                )
              }
            }
          }
        }

        if (sectionVisibility[DashboardSection.DAILY_PLANNER] != false) {

      // ── Liquid Glass Segmented Control ──
      item {
        LiquidGlassSegmentedControl(
          items = listOf("All", "Habits", "Tasks"),
          selectedIndex = selectedTab,
          onItemSelected = { selectedTab = it },
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
      }

      // TODAY'S TASKS SECTION
      if (selectedTab == 0 || selectedTab == 2) {
        item {
          Text(
            text = "Tasks",
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = InkSecondary
            ),
            modifier = Modifier
              .sectionEntrance(delayMs = 60)
              .padding(bottom = 10.dp)
          )
        }

        if (todayTasks.isEmpty()) {
          item {
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            androidx.compose.material3.Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              shape = RoundedCornerShape(16.dp),
              color = scheme.surfaceContainerLow,
              contentColor = scheme.onSurface
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(scheme.secondaryContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = scheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Nothing due today",
                    style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.SemiBold,
                      color = scheme.onSurface
                    )
                  )
                  Text(
                    text = "All clear for today.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                      color = scheme.onSurfaceVariant
                    )
                  )
                }
                androidx.compose.material3.FilledTonalButton(onClick = onNavigateToAddTask) {
                  Text("Add")
                }
              }
            }
          }
        } else {
          // Soft-pillow rounded task cards
          itemsIndexed(todayTasks, key = { _, task -> task.id }) { index, task ->
            val subtasks = viewModel.getSubtasksForTask(task.id)
            val subtasksDone = subtasks.count { it.isCompleted }

            Box(modifier = Modifier.animateItem().padding(bottom = 10.dp)) {
              TaskItemCard(
                task = task,
                subtasksCount = subtasks.size,
                subtasksDone = subtasksDone,
                isEditMode = isDashboardEditMode,
                is24Hour = settings.timeFormat24Hour,
                onToggle = { handleTaskToggle(task) },
                onClick = { onTaskClick(task) },
                onDelete = { taskToDelete = task }
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
      }
      } // end DAILY_PLANNER



      // TODAY'S HABITS SECTION
      if (sectionVisibility[DashboardSection.HABIT_STREAKS] != false) {
      if (selectedTab == 0 || selectedTab == 1) {
        item {
          Text(
            text = "Habits",
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = InkSecondary
            ),
            modifier = Modifier
              .sectionEntrance(delayMs = 80)
              .padding(bottom = 10.dp)
          )
        }

        if (todayHabits.isEmpty()) {
          item {
            AppEmptyState(
              icon = Icons.Default.Check,
              title = "No habits scheduled today",
              subtitle = "Build daily streaks by setting up recurring habits.",
              actionText = "Add Habit",
              onAction = onNavigateToAddHabit,
              modifier = Modifier.padding(vertical = 12.dp)
            )
          }
        } else {
          itemsIndexed(todayHabits, key = { _, habit -> habit.id }) { index, habit ->
            val isCompleted = completedHabitIds.contains(habit.id)
            val currentSessions = todayHabitRecords[habit.id]?.currentValue?.toInt() ?: 0
            val streakInfo = viewModel.getHabitStreak(habit)

            Box(modifier = Modifier.animateItem().padding(bottom = 10.dp)) {
              HabitItemCard(
                habit = habit,
                isCompleted = isCompleted,
                currentSessions = currentSessions,
                streakDays = streakInfo.currentStreak,
                isEditMode = isDashboardEditMode,
                onToggle = {
                  viewModel.toggleHabitToday(habit.id)
                  com.example.util.SoundManager.playHabitTick(context)
                  com.example.util.HapticManager.sliderSnap(context)
                },
                onClick = { onHabitClick(habit) },
                onDelete = { habitToDelete = habit }
              )
            }
          }
        }
      }
      } // end HABIT_STREAKS
      if (sectionVisibility[DashboardSection.TIME_BLOCKS] != false && scheduledTasks.isNotEmpty()) {
        // TIME BLOCKS SECTION — rounded card with soft-pillow interactive blocks
        item {
          val scheme = androidx.compose.material3.MaterialTheme.colorScheme
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Time blocks",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                color = InkSecondary
              )
            )
            Text(
              text = "${scheduledTasks.size} scheduled",
              style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkSecondary)
            )
          }
          androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = scheme.surfaceContainerLow,
            contentColor = scheme.onSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              scheduledTasks.take(4).forEach { task ->
                val blockColor = task.colorTag?.let { com.example.data.model.AppColorTag.fromId(it)?.color } ?: scheme.primary
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(level = InteractionLevel.SMALL, shape = RoundedCornerShape(14.dp)) { onTaskClick(task) }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer
                  ) {
                    Text(
                      text = com.example.ui.screens.calendar.formatTimeDisplay(task.dueTime, settings.timeFormat24Hour),
                      style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                      ),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                  Box(
                    modifier = Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(blockColor)
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = task.title,
                      style = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (task.isCompleted) scheme.onSurfaceVariant else scheme.onSurface,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    if (task.notes.isNotBlank()) {
                      Text(
                        text = task.notes,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                          color = scheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(18.dp))
        }
      }
      } // end else (!isDashboardEditMode)
    }

    // Task Delete Confirmation Dialog
    taskToDelete?.let { task ->
      DeleteConfirmationDialog(
        title = "Delete Task?",
        message = "This cannot be undone. Are you sure you want to delete \"${task.title}\"?",
        onConfirm = {
          viewModel.deleteTask(task.id)
          taskToDelete = null
        },
        onDismiss = { taskToDelete = null }
      )
    }

    // Habit Delete Confirmation Dialog
    habitToDelete?.let { habit ->
      DeleteConfirmationDialog(
        title = "Delete Habit?",
        message = "This cannot be undone. Are you sure you want to delete \"${habit.name}\"?",
        onConfirm = {
          viewModel.deleteHabit(habit.id)
          habitToDelete = null
        },
        onDismiss = { habitToDelete = null }
      )
    }

    // Floating Undo Confirmation Pill
    UndoConfirmationPill(
      visible = showUndoPill,
      message = "Task completed",
      onUndo = {
        lastCompletedTaskId?.let { id ->
          viewModel.toggleTaskCompletion(id)
        }
        showUndoPill = false
      },
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 12.dp)
    )
  }
}

@Composable
fun TaskItemCard(
  task: Task,
  subtasksCount: Int,
  subtasksDone: Int,
  onToggle: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isEditMode: Boolean = false,
  is24Hour: Boolean = true,
  hideTimeInMeta: Boolean = false,
  onLongClick: (() -> Unit)? = null,
  onDelete: (() -> Unit)? = null
) {
  val scheme = androidx.compose.material3.MaterialTheme.colorScheme
  val cardShape = RoundedCornerShape(18.dp)

  androidx.compose.material3.Surface(
    modifier = modifier
      .fillMaxWidth()
      .bounceClick(
        level = InteractionLevel.SMALL,
        shape = cardShape,
        onLongClick = onLongClick,
        onClick = onClick
      )
      .testTag("task_card_${task.id}"),
    shape = cardShape,
    color = if (task.isCompleted) scheme.surfaceContainer else scheme.surfaceContainerLow,
    contentColor = scheme.onSurface,
    border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 6.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // 1. Left: Apple Circular Checkbox with spring pop
      if (!isEditMode) {
        AppleCircularCheckbox(
          checked = task.isCompleted,
          onCheckedChange = { onToggle() },
          modifier = Modifier.padding(end = 6.dp),
          contentDescription = "Complete ${task.title}"
        )
      } else {
        Spacer(modifier = Modifier.width(8.dp))
      }

      // 2. Center: Color dot + Title + Metadata + Visible Organized Notes Preview
      val taskColorTag = task.colorTag?.let { com.example.data.model.AppColorTag.fromId(it) }
      Row(
        modifier = Modifier.weight(1f).padding(end = 6.dp),
        verticalAlignment = Alignment.Top
      ) {
        if (taskColorTag != null) {
          Box(
            modifier = Modifier
              .padding(top = 6.dp, end = 10.dp)
              .size(10.dp)
              .clip(CircleShape)
              .background(taskColorTag.color)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          AnimatedStrikeText(
            text = task.title,
            struck = task.isCompleted,
            activeColor = scheme.onSurface,
            struckColor = scheme.onSurfaceVariant,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold
            )
          )

          Spacer(modifier = Modifier.height(3.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            val formattedTime = if (!hideTimeInMeta && task.dueTime.isNotBlank()) formatTimeDisplay(task.dueTime, is24Hour) else ""
            val categoryAndTime = if (formattedTime.isNotBlank()) "${task.category} • $formattedTime" else task.category
            Text(
              text = categoryAndTime,
              style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                color = scheme.onSurfaceVariant
              )
            )

            if (subtasksCount > 0) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "$subtasksDone/$subtasksCount",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Medium,
                  color = scheme.primary
                )
              )
            }

            if (task.priority == TaskPriority.HIGH) {
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .background(scheme.errorContainer, RoundedCornerShape(6.dp))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "High",
                  style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onErrorContainer
                  )
                )
              }
            }

            if (task.isShortTerm) {
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .background(scheme.secondaryContainer, RoundedCornerShape(6.dp))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "Quick",
                  style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSecondaryContainer
                  )
                )
              }
            }
          }

          if (task.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.Notes,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp).size(14.dp)
              )
              Text(
                text = task.notes,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                  color = scheme.onSurfaceVariant,
                  lineHeight = 16.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      // 3. Right: Edit Mode Actions
      if (isEditMode) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, shape = CircleShape) { onClick() },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "Edit Task",
              tint = scheme.onSurface,
              modifier = Modifier.size(16.dp)
            )
          }
          if (onDelete != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .size(40.dp)
                .background(scheme.errorContainer, CircleShape)
                .bounceClick(level = InteractionLevel.MICRO, shape = CircleShape) { onDelete() },
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete Task",
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun TaskGridCard(
  task: Task,
  subtasksCount: Int,
  subtasksDone: Int,
  onToggle: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isEditMode: Boolean = false,
  is24Hour: Boolean = true,
  onLongClick: (() -> Unit)? = null,
  onDelete: (() -> Unit)? = null
) {
  val textColor by animateColorAsState(
    targetValue = if (task.isCompleted) InkMuted else InkPrimary,
    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
    label = "gridTaskTextCol"
  )
  val cardAlpha by animateFloatAsState(
    targetValue = if (task.isCompleted) 0.70f else 1.0f,
    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
    label = "gridTaskAlpha"
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .alpha(cardAlpha)
      .animateContentSize(animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f))
      .fluidLensedGlass(
        shape = RoundedCornerShape(OuterCornerRadius),
        borderWidth = 0.85.dp
      )
      .clip(RoundedCornerShape(OuterCornerRadius))
      .clickable { onClick() }
      .testTag("task_grid_card_${task.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Text(
          text = task.category,
          style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = InkSecondary)
        )

        if (isEditMode) {
          if (onDelete != null) {
            Box(
              modifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .clickable { onDelete() },
              contentAlignment = Alignment.Center
            ) {
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .background(InkSecondary.copy(alpha = 0.15f), CircleShape)
                  .clip(CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Outlined.DeleteOutline, "Delete", tint = InkSecondary, modifier = Modifier.size(14.dp))
              }
            }
          }
        } else {
          GlassCheckbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            sizeDp = 20.dp,
            contentDescription = "Complete ${task.title}"
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      AnimatedStrikeText(
        text = task.title,
        struck = task.isCompleted,
        activeColor = InkPrimary,
        struckColor = InkSecondary,
        style = TextStyle(
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold
        ),
        maxLines = 2
      )

      if (task.dueTime.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = formatTimeDisplay(task.dueTime, is24Hour),
          style = TextStyle(fontSize = 11.sp, color = InkMuted)
        )
      }
    }
  }
}

@Composable
fun HabitGridCard(
  habit: Habit,
  isCompleted: Boolean,
  streakDays: Int,
  onToggle: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  currentSessions: Int = 0,
  isEditMode: Boolean = false,
  onDelete: (() -> Unit)? = null
) {
  val cardAlpha by animateFloatAsState(
    targetValue = if (isCompleted) 0.70f else 1.0f,
    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
    label = "gridHabitAlpha"
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .alpha(cardAlpha)
      .fluidLensedGlass(
        shape = RoundedCornerShape(OuterCornerRadius),
        borderWidth = 0.85.dp
      )
      .clip(RoundedCornerShape(OuterCornerRadius))
      .clickable { onClick() }
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        if (streakDays > 0) {
          Text(
            text = "${streakDays}d",
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkSecondary)
          )
        } else {
          Spacer(Modifier.size(1.dp))
        }

        if (isEditMode) {
          if (onDelete != null) {
            Box(
              modifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .clickable { onDelete() },
              contentAlignment = Alignment.Center
            ) {
              Box(
                modifier = Modifier
                  .size(24.dp)
                  .background(InkSecondary.copy(alpha = 0.15f), CircleShape)
                  .clip(CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Outlined.DeleteOutline, "Delete", tint = InkSecondary, modifier = Modifier.size(14.dp))
              }
            }
          }
        } else {
          if (habit.targetValue > 1f && !isCompleted) {
            // Multi-session counter pill
            Box(
              modifier = Modifier
                .height(28.dp)
                .background(InkSecondary.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { onToggle() }
                .padding(horizontal = 8.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "+$currentSessions/${habit.targetValue.toInt()}",
                style = TextStyle(
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = InkPrimary
                )
              )
            }
          } else {
            GlassCheckbox(
              checked = isCompleted,
              onCheckedChange = { onToggle() },
              sizeDp = 26.dp,
              contentDescription = "Complete ${habit.name}"
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      AnimatedStrikeText(
        text = habit.name,
        struck = isCompleted,
        activeColor = InkPrimary,
        struckColor = InkMuted,
        style = TextStyle(
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold
        ),
        maxLines = 2
      )

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = if (habit.targetValue > 1f) {
          if (isCompleted) "${habit.targetValue.toInt()}/${habit.targetValue.toInt()} done"
          else "$currentSessions/${habit.targetValue.toInt()} session"
        } else habit.category,
        style = TextStyle(fontSize = 11.sp, color = InkMuted)
      )
    }
  }
}

@Composable
fun HabitItemCard(
  habit: Habit,
  isCompleted: Boolean,
  streakDays: Int,
  onToggle: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  currentSessions: Int = 0,
  isEditMode: Boolean = false,
  onDelete: (() -> Unit)? = null
) {
  val scheme = androidx.compose.material3.MaterialTheme.colorScheme
  val cardShape = RoundedCornerShape(18.dp)

  androidx.compose.material3.Surface(
    modifier = modifier
      .fillMaxWidth()
      .bounceClick(
        level = InteractionLevel.SMALL,
        shape = cardShape,
        onClick = onClick
      )
      .testTag("habit_card_${habit.id}"),
    shape = cardShape,
    color = if (isCompleted) scheme.surfaceContainer else scheme.surfaceContainerLow,
    contentColor = scheme.onSurface,
    border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      val habitColorTag = habit.colorTag?.let { com.example.data.model.AppColorTag.fromId(it) }
      Row(
        modifier = Modifier.weight(1f).padding(end = 8.dp),
        verticalAlignment = Alignment.Top
      ) {
        if (habitColorTag != null) {
          Box(
            modifier = Modifier
              .padding(top = 6.dp, end = 12.dp)
              .size(10.dp)
              .clip(CircleShape)
              .background(habitColorTag.color)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedStrikeText(
              text = habit.name,
              struck = isCompleted,
              activeColor = scheme.onSurface,
              struckColor = scheme.onSurfaceVariant,
              style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold
              )
            )

            if (streakDays > 0) {
              Spacer(modifier = Modifier.width(8.dp))
              androidx.compose.material3.Surface(
                shape = RoundedCornerShape(8.dp),
                color = scheme.tertiaryContainer,
                contentColor = scheme.onTertiaryContainer
              ) {
                Text(
                  text = "${streakDays}d",
                  style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium
                  ),
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(3.dp))

          val subtitleText = if (habit.targetValue > 1f) {
            if (isCompleted) {
              "${habit.targetValue.toInt()}/${habit.targetValue.toInt()} sessions completed"
            } else if (currentSessions > 0) {
              "$currentSessions/${habit.targetValue.toInt()} sessions • ${(habit.targetValue.toInt() - currentSessions)} remaining"
            } else {
              "${habit.targetValue.toInt()} ${habit.targetUnit} daily"
            }
          } else {
            "${habit.category} • ${habit.frequency.displayName}"
          }

          Text(
            text = subtitleText,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
              color = scheme.onSurfaceVariant
            )
          )

          if (habit.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.Notes,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp).size(14.dp)
              )
              Text(
                text = habit.description,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                  color = scheme.onSurfaceVariant,
                  lineHeight = 16.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      if (isEditMode) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 6.dp)
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, shape = CircleShape) { onClick() },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "Edit Habit",
              tint = scheme.onSurface,
              modifier = Modifier.size(16.dp)
            )
          }
          if (onDelete != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .size(44.dp)
                .background(scheme.errorContainer, CircleShape)
                .bounceClick(level = InteractionLevel.MICRO, shape = CircleShape) { onDelete() },
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete Habit",
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      } else {
        if (habit.targetValue > 1f && !isCompleted) {
          androidx.compose.material3.Surface(
            modifier = Modifier
              .padding(end = 6.dp)
              .height(44.dp)
              .bounceClick(level = InteractionLevel.SMALL, shape = RoundedCornerShape(14.dp)) { onToggle() },
            shape = RoundedCornerShape(14.dp),
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 12.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "$currentSessions/${habit.targetValue.toInt()} Done",
                style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Medium
                )
              )
            }
          }
        } else {
          GlassCheckbox(
            checked = isCompleted,
            contentDescription = "Complete ${habit.name}",
            onCheckedChange = { onToggle() }
          )
        }
      }
    }
  }
}
