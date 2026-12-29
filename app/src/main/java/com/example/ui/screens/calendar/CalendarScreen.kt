package com.example.ui.screens.calendar

import com.example.ui.theme.StrongFontFamily
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import com.example.ui.components.PhysicalMotionSpecs
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Habit
import com.example.data.model.HabitCompletionRecord
import com.example.data.model.Task
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.components.InteractionLevel
import com.example.ui.components.FloatingNavContentBottomPadding
import com.example.ui.components.AppEmptyState
import com.example.ui.components.AppHeader
import com.example.ui.components.LiquidGlassSegmentedControl
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassVariant
import com.example.ui.theme.StrongFontFamily
import com.example.ui.components.bounceClick
import com.example.ui.components.heroEntrance
import com.example.ui.components.sectionEntrance
import com.example.ui.components.staggeredEntrance
import com.example.ui.components.paperDotBackground
import com.example.ui.screens.home.HabitItemCard
import com.example.ui.screens.home.TaskItemCard
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PillBackgroundDark
import com.example.ui.theme.PillTextDark
import com.example.ui.viewmodel.MainViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun CalendarScreen(
  viewModel: MainViewModel,
  onNavigateToAddTask: () -> Unit,
  onTaskClick: (Task) -> Unit,
  onHabitClick: (Habit) -> Unit,
  modifier: Modifier = Modifier,
  showHeader: Boolean = true
) {
  val tasks by viewModel.tasks.collectAsStateWithLifecycle()
  val habits by viewModel.habits.collectAsStateWithLifecycle()
  val completionRecords by viewModel.completionRecords.collectAsStateWithLifecycle()
  val selectedDate by viewModel.selectedCalendarDate.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val context = androidx.compose.ui.platform.LocalContext.current

  // 0: Month, 1: Week, 2: Day
  val initialViewMode = when (settings.calendarDefaultView.uppercase()) {
    "WEEK" -> 1
    "DAY" -> 2
    else -> 0
  }
  var calendarViewMode by remember { mutableIntStateOf(initialViewMode) }
  var displayMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }

  // Sync displayMonth when selectedDate changes outside
  LaunchedEffect(selectedDate) {
    displayMonth = YearMonth.from(selectedDate)
  }

  val selectedDateStr = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
  val isDarkMonth = com.example.ui.theme.LocalAppColors.current.isDark
  val today = LocalDate.now()
  val nowTime = LocalTime.now()

  // Filter tasks for selected date respecting user preferences
  val tasksForDate = remember(tasks, selectedDateStr, settings) {
    tasks.filter { task ->
      task.dueDate == selectedDateStr &&
        !(task.isShortTerm && task.isCompleted) &&
        (settings.showCompletedTasksInCalendar || !task.isCompleted) &&
        (settings.showOverdueInCalendar || !task.isOverdue(today, nowTime))
    }
  }

  // Habits scheduled on selected date respecting user preferences
  val habitsForDate = remember(habits, selectedDate, settings) {
    habits.filter { it.isActive && !it.isArchived && it.isScheduledOn(selectedDate) }
  }

  // Completed habits on selected date
  val completedHabitIdsOnDate = remember(completionRecords, selectedDateStr) {
    completionRecords
      .filter { it.date == selectedDateStr && it.isCompleted }
      .map { it.habitId }
      .toSet()
  }

  val visibleHabitsForDate = remember(habitsForDate, completedHabitIdsOnDate, settings) {
    if (settings.showCompletedHabitsInCalendar) {
      habitsForDate
    } else {
      habitsForDate.filter { !completedHabitIdsOnDate.contains(it.id) }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .paperDotBackground()
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = FloatingNavContentBottomPadding)
    ) {
      // Header: Unified AppHeader
      if (showHeader) {
        item {
          AppHeader(
            title = "Calendar",
            rightContent = {
              androidx.compose.material3.TextButton(
                onClick = {
                  val currentDeviceDate = LocalDate.now()
                  viewModel.setSelectedCalendarDate(currentDeviceDate)
                  displayMonth = YearMonth.from(currentDeviceDate)
                },
                modifier = Modifier.testTag("calendar_today_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.Today,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Today",
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          )

          Spacer(modifier = Modifier.height(10.dp))
        }
      }

      // View mode segmented toggle: [Month] [Week] [Day] - Canonical Liquid Glass Segmented
      item {
        LiquidGlassSegmentedControl(
          items = listOf("Month", "Week", "Day"),
          selectedIndex = calendarViewMode,
          onItemSelected = { calendarViewMode = it },
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))
      }

      // 1. CALENDAR VIEW CARD (Month, Week, or Day) with animated mode transition
      item {
        AnimatedContent(
          targetState = calendarViewMode,
          transitionSpec = {
            (fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200)))
              .togetherWith(fadeOut(tween(120)))
          },
          label = "calendarModeSwitch"
        ) { mode ->
          when (mode) {
            0 -> {
              MonthViewCard(
                displayMonth = displayMonth,
                selectedDate = selectedDate,
                tasks = tasks,
                habits = habits,
                records = completionRecords,
                startOfWeek = settings.startOfWeek,
                onMonthChange = { displayMonth = it },
                onDateSelected = { date ->
                  viewModel.setSelectedCalendarDate(date)
                  displayMonth = YearMonth.from(date)
                }
              )
            }
            1 -> {
              WeekViewCard(
                selectedDate = selectedDate,
                tasks = tasks,
                habits = habits,
                records = completionRecords,
                startOfWeek = settings.startOfWeek,
                onDateSelected = { date ->
                  viewModel.setSelectedCalendarDate(date)
                  displayMonth = YearMonth.from(date)
                }
              )
            }
            else -> {
              DayViewSelector(
                selectedDate = selectedDate,
                tasksCount = tasksForDate.size,
                habitsCount = visibleHabitsForDate.size,
                onDateSelected = { date ->
                  viewModel.setSelectedCalendarDate(date)
                  displayMonth = YearMonth.from(date)
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // 2. AGENDA / SCHEDULE FOR SELECTED DATE
      item {
        val formattedSelected = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.getDefault()))
        val isToday = selectedDate == today

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .sectionEntrance(delayMs = 60),
          horizontalArrangement = Arrangement.Start,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (isToday) "Today's agenda • $formattedSelected" else "Agenda for $formattedSelected",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
      }

      // If in DAY VIEW mode, show Chronological Hourly Agenda + Untimed Items
      if (calendarViewMode == 2) {
        val timedTasks = tasksForDate.filter { it.dueTime.isNotBlank() }
          .sortedBy { it.dueTime }
        val untimedTasks = tasksForDate.filter { it.dueTime.isBlank() }

        // Untimed Section
        if (untimedTasks.isNotEmpty()) {
          item {
            Text(
              text = "Untimed / All Day Tasks (${untimedTasks.size})",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
          }

          items(untimedTasks, key = { it.id }) { task ->
            val subtasks = viewModel.getSubtasksForTask(task.id)
            val taskIndex = untimedTasks.indexOf(task)
            Box(modifier = Modifier.animateItem().staggeredEntrance(index = taskIndex)) {
              TaskItemCard(
                task = task,
                subtasksCount = subtasks.size,
                subtasksDone = subtasks.count { it.isCompleted },
                onToggle = {
                  val willBeCompleted = !task.isCompleted
                  viewModel.toggleTaskCompletion(task.id)
                  if (willBeCompleted) {
                    com.example.util.SoundManager.playTaskComplete(context)
                    com.example.util.HapticManager.taskCompleted(context)
                  }
                },
                onClick = { onTaskClick(task) },
                modifier = Modifier.padding(vertical = 4.dp)
              )
            }
          }

          item { Spacer(modifier = Modifier.height(10.dp)) }
        }

        // Timed Section (Chronological)
        if (timedTasks.isNotEmpty()) {
          item {
            Text(
              text = "Timed Schedule (${timedTasks.size})",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
          }

          items(timedTasks, key = { it.id }) { task ->
            val subtasks = viewModel.getSubtasksForTask(task.id)
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              androidx.compose.material3.Surface(
                shape = RoundedCornerShape(10.dp),
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                modifier = Modifier.width(68.dp)
              ) {
                Text(
                  text = formatTimeDisplay(task.dueTime, settings.timeFormat24Hour),
                  maxLines = 1,
                  textAlign = TextAlign.Center,
                  style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                  ),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f).animateItem()) {
                TaskItemCard(
                  task = task,
                  subtasksCount = subtasks.size,
                  subtasksDone = subtasks.count { it.isCompleted },
                  is24Hour = settings.timeFormat24Hour,
                  hideTimeInMeta = true,
                  onToggle = {
                    val willBeCompleted = !task.isCompleted
                    viewModel.toggleTaskCompletion(task.id)
                    if (willBeCompleted) {
                      com.example.util.SoundManager.playTaskComplete(context)
                      com.example.util.HapticManager.taskCompleted(context)
                    }
                  },
                  onClick = { onTaskClick(task) }
                )
              }
            }
          }

          item { Spacer(modifier = Modifier.height(10.dp)) }
        }
      } else {
        // Standard view: Tasks for selected date
        if (tasksForDate.isNotEmpty()) {
          item {
            Text(
              text = "Tasks (${tasksForDate.size})",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
          }

          items(tasksForDate, key = { it.id }) { task ->
            val subtasks = viewModel.getSubtasksForTask(task.id)
            val taskIndex = tasksForDate.indexOf(task)
            Box(modifier = Modifier.animateItem().staggeredEntrance(index = taskIndex)) {
              TaskItemCard(
                task = task,
                subtasksCount = subtasks.size,
                subtasksDone = subtasks.count { it.isCompleted },
                onToggle = {
                  val willBeCompleted = !task.isCompleted
                  viewModel.toggleTaskCompletion(task.id)
                  if (willBeCompleted) {
                    com.example.util.SoundManager.playTaskComplete(context)
                    com.example.util.HapticManager.taskCompleted(context)
                  }
                },
                onClick = { onTaskClick(task) },
                modifier = Modifier.padding(vertical = 4.dp)
              )
            }
          }

          item { Spacer(modifier = Modifier.height(14.dp)) }
        }
      }

      // Habits for selected date
      if (visibleHabitsForDate.isNotEmpty()) {
        item {
          Text(
            text = "Scheduled Habits (${visibleHabitsForDate.size})",
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 18.sp,
              fontWeight = FontWeight.SemiBold,
              color = InkPrimary
            )
          )
          Spacer(modifier = Modifier.height(6.dp))
        }

        items(visibleHabitsForDate, key = { it.id }) { habit ->
          val isDone = completedHabitIdsOnDate.contains(habit.id)
          val streakInfo = viewModel.getHabitStreak(habit)
          val habitIndex = visibleHabitsForDate.indexOf(habit)

          Box(modifier = Modifier.animateItem().staggeredEntrance(index = habitIndex)) {
            HabitItemCard(
              habit = habit,
              isCompleted = isDone,
              streakDays = streakInfo.currentStreak,
              onToggle = {
                if (selectedDate == today) {
                  viewModel.toggleHabitToday(habit.id)
                } else {
                  viewModel.recordHabitProgress(habit.id, selectedDateStr, if (isDone) 0f else habit.targetValue)
                }
                if (!isDone) {
                  com.example.util.SoundManager.playHabitTick(context)
                }
              },
              onClick = { onHabitClick(habit) },
              modifier = Modifier.padding(vertical = 4.dp)
            )
          }
        }
      }

      if (tasksForDate.isEmpty() && visibleHabitsForDate.isEmpty()) {
        item {
          AppEmptyState(
            icon = Icons.Default.Today,
            title = "No plans for this date",
            actionText = "Add Task",
            onAction = onNavigateToAddTask
          )
        }
      }
    }
  }
}

@Composable
fun MonthViewCard(
  displayMonth: YearMonth,
  selectedDate: LocalDate,
  tasks: List<Task>,
  habits: List<Habit>,
  records: List<HabitCompletionRecord>,
  startOfWeek: String,
  onMonthChange: (YearMonth) -> Unit,
  onDateSelected: (LocalDate) -> Unit
) {
  val scheme = androidx.compose.material3.MaterialTheme.colorScheme
  val today = LocalDate.now()
  val nowTime = LocalTime.now()

  val datesWithTasks = remember(tasks) { tasks.groupBy { it.dueDate } }
  val datesWithHabitCompletions = remember(records) {
    records.filter { it.isCompleted }.groupBy { it.date }
  }

  val isStartSunday = startOfWeek.equals("SUNDAY", ignoreCase = true)
  val dayHeaders = if (isStartSunday) listOf("S", "M", "T", "W", "T", "F", "S") else listOf("M", "T", "W", "T", "F", "S", "S")
  var swipeAccumX = remember(displayMonth) { 0f }

  LiquidGlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .pointerInput(displayMonth) {
        detectHorizontalDragGestures(
          onDragStart = { swipeAccumX = 0f },
          onHorizontalDrag = { _, dragAmount -> swipeAccumX += dragAmount },
          onDragEnd = {
            if (swipeAccumX > 90f) {
              onMonthChange(displayMonth.minusMonths(1))
            } else if (swipeAccumX < -90f) {
              onMonthChange(displayMonth.plusMonths(1))
            }
            swipeAccumX = 0f
          },
          onDragCancel = { swipeAccumX = 0f }
        )
      },
    cornerRadius = 20.dp,
    borderWidth = 1.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // Clean Month Header with Month/Year title & rounded Prev/Next controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        AnimatedContent(
          targetState = displayMonth,
          transitionSpec = {
            val isForward = targetState > initialState
            if (isForward) {
              (slideInHorizontally(animationSpec = PhysicalMotionSpecs.MotionScreenEnterOffset) { it / 3 } +
                fadeIn(animationSpec = PhysicalMotionSpecs.MotionScreenEnter))
                .togetherWith(
                  slideOutHorizontally(animationSpec = PhysicalMotionSpecs.MotionScreenExitOffset) { -it / 3 } +
                    fadeOut(animationSpec = PhysicalMotionSpecs.MotionScreenExit)
                )
            } else {
              (slideInHorizontally(animationSpec = PhysicalMotionSpecs.MotionScreenEnterOffset) { -it / 3 } +
                fadeIn(animationSpec = PhysicalMotionSpecs.MotionScreenEnter))
                .togetherWith(
                  slideOutHorizontally(animationSpec = PhysicalMotionSpecs.MotionScreenExitOffset) { it / 3 } +
                    fadeOut(animationSpec = PhysicalMotionSpecs.MotionScreenExit)
                )
            }
          },
          label = "monthYearAnim",
          modifier = Modifier.weight(1f)
        ) { month ->
          Column {
            Text(
              text = month.format(DateTimeFormatter.ofPattern("MMMM", Locale.getDefault())),
              style = androidx.compose.material3.MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface
              )
            )
            Text(
              text = month.year.toString(),
              style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                color = scheme.onSurfaceVariant
              )
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .background(scheme.surfaceContainerLowest, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
                onMonthChange(displayMonth.minusMonths(1))
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.ChevronLeft,
              contentDescription = "Previous Month",
              tint = scheme.onSurface,
              modifier = Modifier.size(20.dp)
            )
          }

          Box(
            modifier = Modifier
              .size(44.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .background(scheme.surfaceContainerLowest, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
                onMonthChange(displayMonth.plusMonths(1))
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = "Next Month",
              tint = scheme.onSurface,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Day of week labels
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
      ) {
        dayHeaders.forEach { dayLabel ->
          Text(
            text = dayLabel,
            style = TextStyle(
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = scheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            ),
            modifier = Modifier.width(36.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Month day cells
      val firstDay = displayMonth.atDay(1)
      val dayOfWeekVal = firstDay.dayOfWeek.value // 1 (Mon) .. 7 (Sun)
      val offset = if (isStartSunday) dayOfWeekVal % 7 else dayOfWeekVal - 1
      val totalDays = displayMonth.lengthOfMonth()
      val prevMonthLength = displayMonth.minusMonths(1).lengthOfMonth()

      val rows = 6
      for (r in 0 until rows) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          for (c in 0 until 7) {
            val cellIndex = r * 7 + c
            val dayNum = cellIndex - offset + 1
            val isCurrent = dayNum in 1..totalDays

            val cellDate = try {
              if (isCurrent) {
                displayMonth.atDay(dayNum)
              } else if (dayNum <= 0) {
                displayMonth.minusMonths(1).atDay((prevMonthLength + dayNum).coerceIn(1, prevMonthLength))
              } else {
                val nextMonthLength = displayMonth.plusMonths(1).lengthOfMonth()
                displayMonth.plusMonths(1).atDay((dayNum - totalDays).coerceIn(1, nextMonthLength))
              }
            } catch (e: Exception) {
              LocalDate.now()
            }

            val isSelected = cellDate.isEqual(selectedDate)
            val dateKey = cellDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

            val dayTasks = datesWithTasks[dateKey].orEmpty()
            val hasTasks = dayTasks.isNotEmpty()
            val hasOverdue = dayTasks.any { it.isOverdue(today, nowTime) }
            val hasHabitDone = datesWithHabitCompletions.containsKey(dateKey)
            val isTodayCell = cellDate == today

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier
                .size(width = 44.dp, height = 48.dp)
                .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = RoundedCornerShape(14.dp)) {
                  onDateSelected(cellDate)
                }
                .testTag("calendar_day_$dateKey")
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .then(
                    when {
                      isSelected -> Modifier.background(scheme.primary, CircleShape)
                      isTodayCell -> Modifier.border(1.5.dp, scheme.primary, CircleShape)
                      else -> Modifier
                    }
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = cellDate.dayOfMonth.toString(),
                  style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected || isTodayCell) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                      isSelected -> scheme.onPrimary
                      !isCurrent -> scheme.onSurfaceVariant.copy(alpha = 0.45f)
                      isTodayCell -> scheme.primary
                      else -> scheme.onSurface
                    }
                  )
                )
              }

              Spacer(modifier = Modifier.height(3.dp))

              Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(5.dp)
              ) {
                if (hasOverdue) {
                  Box(modifier = Modifier.size(4.dp).background(scheme.error, CircleShape))
                } else if (hasTasks) {
                  Box(modifier = Modifier.size(4.dp).background(scheme.primary, CircleShape))
                }

                if (hasHabitDone) {
                  Box(modifier = Modifier.size(4.dp).background(scheme.tertiary, CircleShape))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun WeekViewCard(
  selectedDate: LocalDate,
  tasks: List<Task>,
  habits: List<Habit>,
  records: List<HabitCompletionRecord>,
  startOfWeek: String,
  onDateSelected: (LocalDate) -> Unit
) {
  val scheme = androidx.compose.material3.MaterialTheme.colorScheme
  val isStartSunday = startOfWeek.equals("SUNDAY", ignoreCase = true)
  val startDayOfWeek = if (isStartSunday) DayOfWeek.SUNDAY else DayOfWeek.MONDAY

  val weekStart = remember(selectedDate, startDayOfWeek) {
    selectedDate.with(TemporalAdjusters.previousOrSame(startDayOfWeek))
  }
  val weekDays = remember(weekStart) {
    (0..6).map { weekStart.plusDays(it.toLong()) }
  }

  val today = LocalDate.now()
  val nowTime = LocalTime.now()
  val completedDates = remember(records) { records.filter { it.isCompleted }.map { it.date }.toSet() }
  var swipeAccumX = remember(selectedDate) { 0f }

  LiquidGlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .pointerInput(selectedDate) {
        detectHorizontalDragGestures(
          onDragStart = { swipeAccumX = 0f },
          onHorizontalDrag = { _, dragAmount -> swipeAccumX += dragAmount },
          onDragEnd = {
            if (swipeAccumX > 90f) {
              onDateSelected(selectedDate.minusWeeks(1))
            } else if (swipeAccumX < -90f) {
              onDateSelected(selectedDate.plusWeeks(1))
            }
            swipeAccumX = 0f
          },
          onDragCancel = { swipeAccumX = 0f }
        )
      },
    cornerRadius = 20.dp,
    borderWidth = 1.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Weekly schedule",
            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp, color = scheme.onSurfaceVariant)
          )
          val startFormat = weekStart.format(DateTimeFormatter.ofPattern("MMM d"))
          val endFormat = weekDays.last().format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
          Text(
            text = "$startFormat – $endFormat",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = scheme.onSurface
            )
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .background(scheme.surfaceContainerLowest, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
                onDateSelected(selectedDate.minusWeeks(1))
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Week", tint = scheme.onSurface, modifier = Modifier.size(20.dp))
          }

          Box(
            modifier = Modifier
              .size(44.dp)
              .border(1.dp, scheme.outlineVariant, CircleShape)
              .background(scheme.surfaceContainerLowest, CircleShape)
              .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
                onDateSelected(selectedDate.plusWeeks(1))
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Next Week", tint = scheme.onSurface, modifier = Modifier.size(20.dp))
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Crisp rounded 7-day strip with true circles & habit/task dots
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        weekDays.forEach { date ->
          val isSelected = date == selectedDate
          val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
          val dayTasks = tasks.filter { it.dueDate == dateStr }
          val hasOverdue = dayTasks.any { it.isOverdue(today, nowTime) }
          val hasHabitDone = completedDates.contains(dateStr)
          val taskCount = dayTasks.size
          val isToday = date == today

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 2.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                if (isSelected) scheme.primaryContainer else Color.Transparent,
                RoundedCornerShape(16.dp)
              )
              .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.92f, shape = RoundedCornerShape(16.dp)) {
                onDateSelected(date)
              }
              .padding(vertical = 8.dp)
          ) {
            Text(
              text = date.format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault())).uppercase(),
              style = TextStyle(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = when {
                  isSelected -> scheme.onPrimaryContainer
                  isToday -> scheme.primary
                  else -> scheme.onSurfaceVariant
                }
              )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .then(
                  when {
                    isSelected -> Modifier.background(scheme.primary, CircleShape)
                    isToday -> Modifier.border(1.5.dp, scheme.primary, CircleShape)
                    else -> Modifier.background(scheme.surfaceContainerHigh, CircleShape)
                  }
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = date.dayOfMonth.toString(),
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Medium,
                  color = when {
                    isSelected -> scheme.onPrimary
                    isToday -> scheme.primary
                    else -> scheme.onSurface
                  }
                )
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.height(5.dp)
            ) {
              if (hasOverdue) {
                Box(modifier = Modifier.size(4.5.dp).background(scheme.error, CircleShape))
              } else if (taskCount > 0) {
                Box(modifier = Modifier.size(4.5.dp).background(scheme.primary, CircleShape))
              }
              if (hasHabitDone) {
                Box(modifier = Modifier.size(4.5.dp).background(scheme.tertiary, CircleShape))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun DayViewSelector(
  selectedDate: LocalDate,
  tasksCount: Int = 0,
  habitsCount: Int = 0,
  onDateSelected: (LocalDate) -> Unit
) {
  val scheme = androidx.compose.material3.MaterialTheme.colorScheme
  val today = LocalDate.now()
  val isToday = selectedDate == today
  var swipeAccumX = remember(selectedDate) { 0f }

  LiquidGlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .pointerInput(selectedDate) {
        detectHorizontalDragGestures(
          onDragStart = { swipeAccumX = 0f },
          onHorizontalDrag = { _, dragAmount -> swipeAccumX += dragAmount },
          onDragEnd = {
            if (swipeAccumX > 90f) {
              onDateSelected(selectedDate.minusDays(1))
            } else if (swipeAccumX < -90f) {
              onDateSelected(selectedDate.plusDays(1))
            }
            swipeAccumX = 0f
          },
          onDragCancel = { swipeAccumX = 0f }
        )
      },
    cornerRadius = 20.dp,
    borderWidth = 1.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .border(1.dp, scheme.outlineVariant, CircleShape)
          .background(scheme.surfaceContainerLowest, CircleShape)
          .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
            onDateSelected(selectedDate.minusDays(1))
          },
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Day", tint = scheme.onSurface)
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())),
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.SemiBold,
              color = scheme.onSurface
            )
          )
          if (isToday) {
            androidx.compose.material3.Surface(
              shape = RoundedCornerShape(percent = 50),
              color = scheme.primaryContainer,
              contentColor = scheme.onPrimaryContainer
            ) {
              Text(
                text = "Today",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        val tasksLabel = if (tasksCount == 1) "1 task" else "$tasksCount tasks"
        val habitsLabel = if (habitsCount == 1) "1 habit" else "$habitsCount habits"
        Text(
          text = "${selectedDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault()))} • $tasksLabel, $habitsLabel",
          style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
            color = scheme.onSurfaceVariant
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Box(
        modifier = Modifier
          .size(46.dp)
          .border(1.dp, scheme.outlineVariant, CircleShape)
          .background(scheme.surfaceContainerLowest, CircleShape)
          .bounceClick(level = InteractionLevel.MICRO, scaleDown = 0.90f, shape = CircleShape) {
            onDateSelected(selectedDate.plusDays(1))
          },
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.ChevronRight, contentDescription = "Next Day", tint = scheme.onSurface)
      }
    }
  }
}

fun formatTimeDisplay(timeStr: String, use24Hour: Boolean): String {
  return try {
    val time = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"))
    if (use24Hour) {
      time.format(DateTimeFormatter.ofPattern("HH:mm"))
    } else {
      time.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()))
    }
  } catch (e: Exception) {
    timeStr
  }
}
