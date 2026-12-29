package com.example.ui.screens.tasks

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.StrongFontFamily
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.DeleteOutline
import com.example.ui.components.InteractionLevel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReminderOption
import com.example.data.model.RepeatRule
import com.example.data.model.Subtask
import com.example.data.model.Task
import com.example.data.model.TaskCategory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.calendar.formatTimeDisplay
import com.example.data.model.TaskPriority
import com.example.ui.components.AppHeader
import com.example.ui.components.DeleteConfirmationDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassVariant
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassButtonVariant
import com.example.ui.components.GlassSwitch
import com.example.ui.components.ColorCyclePicker
import com.example.ui.components.GlassCheckbox
import com.example.ui.components.GlassInput
import com.example.ui.components.bounceClick
import com.example.ui.components.paperDotBackground
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PrimaryAccentLime
import com.example.ui.theme.PillBackgroundDark
import com.example.ui.theme.PillTextDark
import com.example.ui.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskDetailEditScreen(
  viewModel: MainViewModel,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  existingTask: Task? = null,
  initialTitle: String = "",
  initialNotes: String = "",
  initialIsShortTerm: Boolean = false
) {
  val context = LocalContext.current
  val isEditing = existingTask != null

  var title by remember(existingTask?.id) { mutableStateOf(existingTask?.title ?: initialTitle) }
  var titleError by remember(existingTask?.id) { mutableStateOf<String?>(null) }
  var notes by remember(existingTask?.id) { mutableStateOf(existingTask?.notes ?: initialNotes) }
  var isShortTerm by remember(existingTask?.id) { mutableStateOf(existingTask?.isShortTerm ?: initialIsShortTerm) }
  var colorTag by remember(existingTask?.id) { mutableStateOf(existingTask?.colorTag) }

  val defaultCategories = listOf("Work", "Personal", "Urgent!", "Study", "Shopping", "College")
  val initialIsCustom = existingTask != null && !defaultCategories.contains(existingTask.category)
  var selectedCategory by remember(existingTask?.id) { mutableStateOf(if (initialIsCustom) "Other" else (existingTask?.category ?: "Work")) }
  var customCategoryText by remember(existingTask?.id) { mutableStateOf(if (initialIsCustom) existingTask?.category ?: "" else "") }

  var priority by remember(existingTask?.id) { mutableStateOf(existingTask?.priority ?: TaskPriority.MEDIUM) }
  var repeatRule by remember(existingTask?.id) { mutableStateOf(existingTask?.repeatRule ?: RepeatRule.NONE) }

  // Initial selected date
  val initialDate = remember(existingTask?.id) {
    if (existingTask != null) {
      try { LocalDate.parse(existingTask.dueDate, DateTimeFormatter.ISO_LOCAL_DATE) } catch (e: Exception) { LocalDate.now() }
    } else {
      LocalDate.now()
    }
  }
  var selectedDate by remember(existingTask?.id) { mutableStateOf(initialDate) }
  var displayMonth by remember(existingTask?.id) { mutableStateOf(YearMonth.from(initialDate)) }

  var dueTime by remember(existingTask?.id) { mutableStateOf(existingTask?.dueTime ?: "10:00") }
  var reminderEnabled by remember(existingTask?.id) {
    mutableStateOf(existingTask?.reminderSetting != null && existingTask.reminderSetting != ReminderOption.NONE)
  }
  var reminderOption by remember(existingTask?.id) {
    mutableStateOf(if (existingTask?.reminderSetting != ReminderOption.NONE) existingTask?.reminderSetting ?: ReminderOption.MIN_15 else ReminderOption.MIN_15)
  }

  // Subtasks list
  val existingSubtasks = remember(existingTask?.id) {
    if (existingTask != null) viewModel.getSubtasksForTask(existingTask.id) else emptyList()
  }
  val subtaskList = remember(existingTask?.id) {
    mutableStateListOf<Subtask>().apply { addAll(existingSubtasks) }
  }
  var newSubtaskText by remember { mutableStateOf("") }
  var showDeleteDialog by remember { mutableStateOf(false) }

  val settings by viewModel.settings.collectAsStateWithLifecycle()
  var isSaving by remember { mutableStateOf(false) }

  val isDirty = remember(
    existingTask?.id, title, notes, isShortTerm, colorTag, selectedCategory,
    customCategoryText, priority, repeatRule, selectedDate, dueTime,
    reminderEnabled, reminderOption, subtaskList.size
  ) {
    if (existingTask == null) {
      title.isNotBlank() || notes.isNotBlank() || isShortTerm != initialIsShortTerm ||
      subtaskList.isNotEmpty() || (selectedCategory != "Work" && selectedCategory.isNotBlank()) ||
      customCategoryText.isNotBlank() || colorTag != null
    } else {
      title != existingTask.title ||
      notes != existingTask.notes ||
      isShortTerm != existingTask.isShortTerm ||
      colorTag != existingTask.colorTag ||
      (if (selectedCategory == "Other") customCategoryText.trim() else selectedCategory) != existingTask.category ||
      priority != existingTask.priority ||
      repeatRule != existingTask.repeatRule ||
      selectedDate != initialDate ||
      dueTime != (existingTask.dueTime ?: "10:00") ||
      reminderEnabled != (existingTask.reminderSetting != ReminderOption.NONE) ||
      subtaskList.toList() != existingSubtasks
    }
  }

  var showDiscardDialog by remember { mutableStateOf(false) }
  val dirtyAnimProgress = remember { Animatable(0f) }

  // Clean backstack arbitration: if dialogs are open, prioritize their dismissal
  BackHandler(enabled = showDiscardDialog || showDeleteDialog) {
    if (showDeleteDialog) showDeleteDialog = false
    else if (showDiscardDialog) showDiscardDialog = false
  }

  PredictiveBackHandler(enabled = isDirty && !showDiscardDialog && !showDeleteDialog) { progressFlow ->
    try {
      progressFlow.collect { backEvent ->
        dirtyAnimProgress.snapTo(backEvent.progress)
      }
      withContext(NonCancellable) {
        dirtyAnimProgress.animateTo(
          targetValue = 0f,
          animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
        )
      }
      showDiscardDialog = true
    } catch (_: CancellationException) {
      withContext(NonCancellable) {
        dirtyAnimProgress.animateTo(
          targetValue = 0f,
          animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
        )
      }
    }
  }

  LaunchedEffect(existingTask?.id) {
    if (existingTask != null) {
      title = existingTask.title
      titleError = null
      notes = existingTask.notes
      isShortTerm = existingTask.isShortTerm
      colorTag = existingTask.colorTag
      val isCustom = !defaultCategories.contains(existingTask.category)
      selectedCategory = if (isCustom) "Other" else existingTask.category
      customCategoryText = if (isCustom) existingTask.category else ""
      priority = existingTask.priority
      repeatRule = existingTask.repeatRule
      val parsedDate = try { LocalDate.parse(existingTask.dueDate, DateTimeFormatter.ISO_LOCAL_DATE) } catch (e: Exception) { LocalDate.now() }
      selectedDate = parsedDate
      displayMonth = YearMonth.from(parsedDate)
      dueTime = existingTask.dueTime ?: "10:00"
      reminderEnabled = existingTask.reminderSetting != ReminderOption.NONE
      reminderOption = if (existingTask.reminderSetting != ReminderOption.NONE) existingTask.reminderSetting else ReminderOption.MIN_15
      subtaskList.clear()
      subtaskList.addAll(viewModel.getSubtasksForTask(existingTask.id))
    }
  }

  val categories = listOf("Work", "Personal", "Urgent!", "Study", "Shopping", "College", "Other")

  val dirtyProgress = dirtyAnimProgress.value
  val dirtyScale = 1f - (dirtyProgress * 0.06f)
  val dirtyCorner = (dirtyProgress * 16).dp

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer {
        scaleX = dirtyScale
        scaleY = dirtyScale
        shape = RoundedCornerShape(dirtyCorner)
        clip = dirtyCorner > 0.dp
      }
      .paperDotBackground()
      .imePadding()
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 64.dp)
    ) {
      // Top Navigation Bar: AppHeader
      item {
        AppHeader(
          title = if (isEditing) "Edit Task" else "New Task",
          onBack = {
            if (isDirty) {
              showDiscardDialog = true
            } else {
              onDismiss()
            }
          },
          rightContent = {
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            LiquidGlassButton(
              variant = LiquidGlassVariant.Prominent,
              tint = scheme.primary,
              shape = RoundedCornerShape(percent = 50),
              onClick = {
                if (isSaving) return@LiquidGlassButton
                if (title.isBlank()) {
                  titleError = "Task name is required"
                  Toast.makeText(context, "Please enter a task name", Toast.LENGTH_SHORT).show()
                  return@LiquidGlassButton
                }
                titleError = null
                isSaving = true

                val finalCategory = if (selectedCategory == "Other") {
                  if (customCategoryText.isNotBlank()) customCategoryText.trim() else "Other"
                } else {
                  selectedCategory
                }

                val dueDateStr = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val finalReminder = if (reminderEnabled) reminderOption else ReminderOption.NONE
                val finalReminderMins = if (reminderEnabled) finalReminder.minutesBefore else 15

                if (existingTask != null) {
                  val updated = existingTask.copy(
                    title = title.trim(),
                    notes = notes.trim(),
                    dueDate = dueDateStr,
                    dueTime = dueTime,
                    priority = priority,
                    category = finalCategory,
                    tags = listOf(finalCategory),
                    reminderSetting = finalReminder,
                    customReminderMinutes = finalReminderMins,
                    repeatRule = repeatRule,
                    isShortTerm = isShortTerm,
                    colorTag = colorTag
                  )
                  viewModel.updateTask(updated, subtaskList.toList())
                } else {
                  viewModel.createTask(
                    title = title.trim(),
                    notes = notes.trim(),
                    dueDate = dueDateStr,
                    dueTime = dueTime,
                    priority = priority,
                    category = finalCategory,
                    tags = listOf(finalCategory),
                    reminderSetting = finalReminder,
                    customReminderMinutes = finalReminderMins,
                    repeatRule = repeatRule,
                    repeatDays = emptyList(),
                    subtaskTitles = subtaskList.map { it.title },
                    isShortTerm = isShortTerm,
                    colorTag = colorTag
                  )
                }
                onDismiss()
              },
              modifier = Modifier.testTag("task_save_btn")
            ) {
              Text(
                text = "Save",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Medium,
                  color = scheme.onPrimary
                )
              )
            }
          }
      )

      Spacer(modifier = Modifier.height(14.dp))
    }

      // TASK DETAILS (Organized rounded M3 card with labeled Notes block)
      item {
        val scheme = androidx.compose.material3.MaterialTheme.colorScheme
        Text(
          text = "Task details & notes",
          style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            color = InkSecondary
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 20.dp,
          borderWidth = 1.dp
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp)
          ) {
            Text(
              text = "Title",
              style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurfaceVariant
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlassInput(
              value = title,
              onValueChange = {
                title = it
                if (it.isNotBlank()) titleError = null
              },
              placeholder = "Task name",
              textStyle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary),
              modifier = Modifier.fillMaxWidth()
            )

            if (titleError != null) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = titleError!!,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                  color = scheme.error,
                  fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(start = 4.dp)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Notes & Details",
                style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  color = scheme.onSurfaceVariant
                )
              )
              if (notes.isNotEmpty()) {
                Text(
                  text = "Clear notes",
                  style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                  ),
                  modifier = Modifier
                    .bounceClick(level = InteractionLevel.MICRO, shape = RoundedCornerShape(8.dp)) { notes = "" }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))

            GlassInput(
              value = notes,
              onValueChange = { notes = it },
              placeholder = "Write details, context, or key steps...",
              singleLine = false,
              minLines = 3,
              textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 22.sp,
                color = scheme.onSurface
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("task_notes_input")
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Short-term Task Toggle
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .bounceClick(level = InteractionLevel.SMALL, shape = RoundedCornerShape(18.dp)) { isShortTerm = !isShortTerm },
          cornerRadius = 18.dp,
          borderWidth = 1.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Short-term Task",
                style = TextStyle(
                  fontFamily = StrongFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isShortTerm) scheme.primary else scheme.onSurface
                )
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Auto-removes upon completion • Local record only",
                style = TextStyle(fontSize = 12.sp, color = InkSecondary)
              )
            }
            GlassSwitch(
              checked = isShortTerm,
              onCheckedChange = { isShortTerm = it }
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // COLOR TAG
      item {
        Text(
          text = "Color tag",
          style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            color = InkSecondary
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        ColorCyclePicker(
          selectedTag = colorTag,
          onTagSelected = { colorTag = it }
        )

        Spacer(modifier = Modifier.height(18.dp))
      }

      // CATEGORY (FlowRow so all tags are visible & well-organized without horizontal clipping)
      item {
        val scheme = androidx.compose.material3.MaterialTheme.colorScheme
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Category",
            style = TextStyle(
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = InkSecondary
            )
          )

          androidx.compose.material3.Surface(
            shape = RoundedCornerShape(percent = 50),
            color = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer
          ) {
            Text(
              text = if (selectedCategory == "Other" && customCategoryText.isNotBlank()) customCategoryText.trim() else selectedCategory,
              style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 20.dp,
          borderWidth = 1.dp
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp)
          ) {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              categories.forEach { cat ->
                val isSelected = cat == selectedCategory
                val bg by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else scheme.surfaceContainerLowest,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "catBg"
                )
                val textCol by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillTextDark else InkPrimary,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "catText"
                )
                val borderCol by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else CardBorder,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "catBorder"
                )

                Box(
                  modifier = Modifier
                    .border(1.dp, borderCol, RoundedCornerShape(percent = 50))
                    .clip(RoundedCornerShape(percent = 50))
                    .background(bg)
                    .bounceClick(level = InteractionLevel.MICRO, shape = RoundedCornerShape(percent = 50)) { selectedCategory = cat }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
                    .testTag("cat_$cat"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = cat,
                    style = TextStyle(
                      fontSize = 14.sp,
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                      color = textCol
                    )
                  )
                }
              }
            }

            if (selectedCategory == "Other") {
              Spacer(modifier = Modifier.height(10.dp))
              GlassInput(
                value = customCategoryText,
                onValueChange = { customCategoryText = it },
                placeholder = "Specify other category name...",
                textStyle = TextStyle(fontSize = 15.sp, color = InkPrimary),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("custom_category_input")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // PRIORITY & REPEAT (stacked full-width so nothing clips)
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // Priority
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Priority",
              style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                color = InkSecondary
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              TaskPriority.entries.forEach { p ->
                val isSelected = p == priority
                val pBg by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else Color.Transparent,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "priorityBg"
                )
                val pText by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillTextDark else InkSecondary,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "priorityText"
                )
                val pBorder by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else CardBorder,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "priorityBorder"
                )
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.2.dp, pBorder, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(pBg)
                    .bounceClick { priority = p },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = p.displayName,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                      color = pText
                    )
                  )
                }
              }
            }
          }

          // Repeat Rule: None, Daily, Weekly, Monthly
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Repeat",
              style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
                color = InkSecondary
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(RepeatRule.NONE, RepeatRule.DAILY, RepeatRule.WEEKLY, RepeatRule.MONTHLY).forEach { rule ->
                val isSelected = rule == repeatRule
                val rBg by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else Color.Transparent,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "repeatBg"
                )
                val rText by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillTextDark else InkSecondary,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "repeatText"
                )
                val rBorder by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else CardBorder,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "repeatBorder"
                )
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.2.dp, rBorder, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(rBg)
                    .bounceClick { repeatRule = rule },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = rule.displayName,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                      color = rText
                    ),
                    maxLines = 1
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // DUE DATE CALENDAR & TIME PICKER (Matching screenshot 2)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Due date & time",
            style = TextStyle(
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = InkSecondary
            )
          )

          Box(
            modifier = Modifier
              .border(1.2.dp, CardBorder, RoundedCornerShape(10.dp))
              .clip(RoundedCornerShape(10.dp))
              .bounceClick {
                val parts = dueTime.split(":")
                val curH = parts.getOrNull(0)?.toIntOrNull() ?: 10
                val curM = parts.getOrNull(1)?.toIntOrNull() ?: 0
                android.app.TimePickerDialog(
                  context,
                  { _, hourOfDay, minute ->
                    dueTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
                  },
                  curH,
                  curM,
                  true
                ).show()
              }
              .padding(horizontal = 10.dp, vertical = 4.dp)
              .testTag("time_picker_button"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "${formatTimeDisplay(dueTime, settings.timeFormat24Hour)}  Edit",
              style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = AccentTerracotta
              )
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 16.dp,
          borderWidth = 0.75.dp
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp)
          ) {
            // Month Header: "January 2024", "Today", "<", ">"
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = displayMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                  style = TextStyle(
                    fontFamily = StrongFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                  )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                  modifier = Modifier
                    .border(1.2.dp, CardBorder, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .bounceClick(scaleDown = 0.92f) {
                      displayMonth = YearMonth.now()
                      selectedDate = LocalDate.now()
                    }
                    .height(32.dp)
                    .padding(horizontal = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Today",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                  )
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .border(1.2.dp, CardBorder, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .bounceClick(scaleDown = 0.90f) { displayMonth = displayMonth.minusMonths(1) },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Month",
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp)
                  )
                }

                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .border(1.2.dp, CardBorder, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .bounceClick(scaleDown = 0.90f) { displayMonth = displayMonth.plusMonths(1) },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Month",
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday Headers: SUN, MON, TUE, WED, THU, FRI, SAT
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceAround
            ) {
              listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { dayLabel ->
                Text(
                  text = dayLabel,
                  style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                  ),
                  modifier = Modifier.width(36.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Grid for displayMonth
            val firstDayOfMonth = displayMonth.atDay(1)
            val dayOfWeekOffset = firstDayOfMonth.dayOfWeek.value % 7 // Sunday = 0
            val daysInMonth = displayMonth.lengthOfMonth()
            val prevMonthDays = displayMonth.minusMonths(1).lengthOfMonth()

            val totalCells = if (dayOfWeekOffset + daysInMonth > 35) 42 else 35
            val rows = totalCells / 7

            for (r in 0 until rows) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceAround
              ) {
                for (c in 0 until 7) {
                  val cellIndex = r * 7 + c
                  val dayNum = cellIndex - dayOfWeekOffset + 1
                  val isCurrentMonth = dayNum in 1..daysInMonth
                  val cellDate = if (isCurrentMonth) {
                    displayMonth.atDay(dayNum)
                  } else if (dayNum <= 0) {
                    displayMonth.minusMonths(1).atDay(prevMonthDays + dayNum)
                  } else {
                    displayMonth.plusMonths(1).atDay(dayNum - daysInMonth)
                  }

                  val isSelected = cellDate.isEqual(selectedDate)

                  Box(
                    modifier = Modifier
                      .width(36.dp)
                      .height(48.dp)
                      .clip(CircleShape)
                      .bounceClick(scaleDown = 0.90f) {
                        selectedDate = cellDate
                        if (!isCurrentMonth) {
                          displayMonth = YearMonth.from(cellDate)
                        }
                      }
                      .then(
                        if (isSelected) {
                          Modifier
                            .border(1.8.dp, com.example.ui.theme.LocalAppColors.current.oklchPrimary, CircleShape)
                            .background(com.example.ui.theme.LocalAppColors.current.oklchPrimary.copy(alpha = 0.18f))
                        } else {
                          Modifier
                        }
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = cellDate.dayOfMonth.toString(),
                      style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (!isCurrentMonth) InkMuted else if (isSelected) AccentTerracotta else InkPrimary
                      )
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Reschedule Pills: Today, Tomorrow, Next Week
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            val todayDate = LocalDate.now()
            val tomorrowDate = todayDate.plusDays(1)
            val nextWeekDate = todayDate.plusWeeks(1)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(
                "Today" to todayDate,
                "Tomorrow" to tomorrowDate,
                "Next Week" to nextWeekDate
              ).forEach { (quickLabel, targetDate) ->
                val isQuickSelected = selectedDate == targetDate
                androidx.compose.material3.Surface(
                  modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .bounceClick(level = InteractionLevel.MICRO, shape = RoundedCornerShape(percent = 50)) {
                      selectedDate = targetDate
                      displayMonth = YearMonth.from(targetDate)
                    },
                  shape = RoundedCornerShape(percent = 50),
                  color = if (isQuickSelected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                  contentColor = if (isQuickSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                  border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isQuickSelected) scheme.primary else scheme.outlineVariant
                  )
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = quickLabel,
                      style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isQuickSelected) FontWeight.SemiBold else FontWeight.Medium
                      ),
                      maxLines = 1
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reminder row with switch + expandable timing selector
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
                .border(1.dp, scheme.outlineVariant, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = if (reminderEnabled) scheme.primary else scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                  )
                  Column {
                    Text(
                      text = "Task Reminder",
                      style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface
                      )
                    )
                    Text(
                      text = if (reminderEnabled) "${reminderOption.displayName} • ${formatTimeDisplay(dueTime, settings.timeFormat24Hour)}" else "Alerts disabled for this task",
                      style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                        color = scheme.onSurfaceVariant
                      )
                    )
                  }
                }

                GlassSwitch(
                  checked = reminderEnabled,
                  onCheckedChange = { reminderEnabled = it }
                )
              }

              AnimatedVisibility(
                visible = reminderEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
              ) {
                FlowRow(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  listOf(
                    ReminderOption.AT_DUE_TIME to "At time",
                    ReminderOption.MIN_5 to "5m early",
                    ReminderOption.MIN_15 to "15m early",
                    ReminderOption.MIN_30 to "30m early",
                    ReminderOption.HOUR_1 to "1h early"
                  ).forEach { (opt, label) ->
                    val isOptSelected = reminderOption == opt
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (isOptSelected) scheme.primary else scheme.surfaceContainerLowest)
                        .border(
                          1.dp,
                          if (isOptSelected) scheme.primary else scheme.outlineVariant,
                          RoundedCornerShape(percent = 50)
                        )
                        .bounceClick(level = InteractionLevel.MICRO, shape = RoundedCornerShape(percent = 50)) {
                          reminderOption = opt
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                      Text(
                        text = label,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                          fontWeight = if (isOptSelected) FontWeight.SemiBold else FontWeight.Medium,
                          color = if (isOptSelected) scheme.onPrimary else scheme.onSurface
                        )
                      )
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // SUBTASKS (Requirement 7)
      item {
        val completedCount = subtaskList.count { it.isCompleted }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Subtasks",
            style = TextStyle(
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.sp,
              color = InkSecondary
            )
          )

          if (subtaskList.isNotEmpty()) {
            Text(
              text = "$completedCount / ${subtaskList.size} completed",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Add subtask input field
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          GlassInput(
            value = newSubtaskText,
            onValueChange = { newSubtaskText = it },
            placeholder = "Add a subtask...",
            singleLine = true,
            modifier = Modifier.weight(1f)
          )

          androidx.compose.material3.FilledTonalButton(
            onClick = {
              if (newSubtaskText.isNotBlank()) {
                subtaskList.add(
                  Subtask(
                    id = UUID.randomUUID().toString(),
                    parentTaskId = existingTask?.id ?: "",
                    title = newSubtaskText.trim(),
                    isCompleted = false
                  )
                )
                newSubtaskText = ""
              }
            },
            modifier = Modifier.height(48.dp).testTag("add_subtask_btn")
          ) {
            Text("Add", maxLines = 1)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // List of subtasks
        subtaskList.forEachIndexed { index, subtask ->
          val subtaskAlpha by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (subtask.isCompleted) 0.55f else 1.0f,
            animationSpec = androidx.compose.animation.core.tween(150, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            label = "subtaskAlpha"
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .weight(1f)
                .alpha(subtaskAlpha)
            ) {
              GlassCheckbox(
                checked = subtask.isCompleted,
                onCheckedChange = { checked ->
                  subtaskList[index] = subtask.copy(isCompleted = checked)
                },
                sizeDp = 22.dp
              )

              Spacer(modifier = Modifier.width(8.dp))

              Text(
                text = subtask.title,
                style = TextStyle(
                  fontSize = 15.sp,
                  color = if (subtask.isCompleted) InkMuted else InkPrimary,
                  textDecoration = if (subtask.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                )
              )
            }

            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .bounceClick(scaleDown = 0.88f) { subtaskList.removeAt(index) },
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = "Remove",
                tint = InkMuted,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // DELETE BUTTON (if editing)
      if (isEditing) {
        item {
          val scheme = androidx.compose.material3.MaterialTheme.colorScheme
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .background(scheme.errorContainer, RoundedCornerShape(percent = 50))
              .clip(RoundedCornerShape(percent = 50))
              .bounceClick(level = InteractionLevel.SMALL, shape = RoundedCornerShape(percent = 50)) {
                showDeleteDialog = true
              }
              .testTag("delete_task_btn"),
            contentAlignment = Alignment.Center
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete",
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Delete Task",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Medium,
                  color = scheme.onErrorContainer
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }

    if (showDeleteDialog && existingTask != null) {
      DeleteConfirmationDialog(
        title = "Delete Task?",
        message = "This cannot be undone. Are you sure you want to delete this task?",
        onConfirm = {
          viewModel.deleteTask(existingTask.id)
          showDeleteDialog = false
          onDismiss()
        },
        onDismiss = { showDeleteDialog = false }
      )
    }

    if (showDiscardDialog) {
      Dialog(onDismissRequest = { showDiscardDialog = false }) {
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
          cornerRadius = 20.dp
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "Discard Unsaved Changes?",
              style = TextStyle(
                fontFamily = StrongFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = AccentRed
              )
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = "You have unsaved changes that will be lost if you leave now.",
              style = TextStyle(
                fontSize = 13.sp,
                color = InkSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
              )
            )
            Spacer(Modifier.height(20.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              LiquidGlassButton(
                onClick = { showDiscardDialog = false },
                shape = RoundedCornerShape(10.dp),
                variant = LiquidGlassVariant.Regular,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
              ) {
                Text(
                  text = "Keep Editing",
                  style = TextStyle(
                    fontFamily = StrongFontFamily,
                    fontSize = 14.sp,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold
                  )
                )
              }
              LiquidGlassButton(
                onClick = {
                  showDiscardDialog = false
                  onDismiss()
                },
                shape = RoundedCornerShape(10.dp),
                variant = LiquidGlassVariant.Prominent,
                tint = AccentRed,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
              ) {
                Text(
                  text = "Discard",
                  style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Medium
                  )
                )
              }
            }
          }
        }
      }
    }
  }
}
