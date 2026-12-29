package com.example.ui.screens.habits

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import com.example.ui.components.GlassJellySlider
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.AppleOdometerText
import com.example.ui.theme.StrongFontFamily
import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.ui.components.InteractionLevel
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Habit
import com.example.data.model.HabitCategory
import com.example.data.model.HabitFrequency
import com.example.ui.components.AppHeader
import com.example.ui.components.DeleteConfirmationDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassVariant
import com.example.ui.components.LiquidGlassSegmentedControl
import com.example.ui.components.GlassSegmented
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassButtonVariant
import com.example.ui.components.GlassSwitch
import com.example.ui.components.ColorCyclePicker
import com.example.ui.components.GlassInput
import com.example.ui.components.bounceClick
import com.example.ui.components.paperDotBackground
import com.example.ui.screens.calendar.HabitHistoryGrid
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PillBackgroundDark
import com.example.ui.theme.PillTextDark
import com.example.ui.viewmodel.MainViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitDetailEditScreen(
  viewModel: MainViewModel,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  existingHabit: Habit? = null
) {
  val context = LocalContext.current
  val isEditing = existingHabit != null
  val completionRecords by viewModel.completionRecords.collectAsStateWithLifecycle()

  var name by remember { mutableStateOf(existingHabit?.name ?: "") }
  var nameError by remember { mutableStateOf<String?>(null) }
  var description by remember { mutableStateOf(existingHabit?.description ?: "") }
  var colorTag by remember { mutableStateOf(existingHabit?.colorTag) }

  val defaultCategoryTags = listOf("Study", "Health", "Fitness", "Mindfulness", "Personal", "Productivity")
  val initialIsCustomHabit = existingHabit != null && !defaultCategoryTags.contains(existingHabit.category)
  var selectedCategory by remember { mutableStateOf(if (initialIsCustomHabit) "Other" else (existingHabit?.category ?: "Study")) }
  var customCategoryText by remember { mutableStateOf(if (initialIsCustomHabit) existingHabit?.category ?: "" else "") }

  var frequency by remember { mutableStateOf(existingHabit?.frequency ?: HabitFrequency.EVERY_DAY) }
  var targetValue by remember { mutableFloatStateOf(existingHabit?.targetValue ?: 1f) }
  var targetUnit by remember { mutableStateOf(existingHabit?.targetUnit ?: "session") }

  fun getDefaultTimeForSession(index: Int, total: Int): String {
    return when {
      total <= 1 -> "08:00"
      total == 2 -> if (index == 0) "09:00" else "20:00"
      total == 3 -> when (index) {
        0 -> "08:00"
        1 -> "14:00"
        else -> "20:00"
      }
      total == 4 -> when (index) {
        0 -> "08:00"
        1 -> "12:00"
        2 -> "16:00"
        else -> "20:00"
      }
      else -> {
        val hour = 8 + (index * 12 / maxOf(1, total - 1))
        String.format(java.util.Locale.getDefault(), "%02d:00", hour.coerceIn(6, 23))
      }
    }
  }

  val initialParsedTimes = remember(existingHabit) {
    val raw = existingHabit?.reminderTime?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    if (raw.isNotEmpty()) raw else listOf("08:00")
  }

  var reminderTimes by remember {
    mutableStateOf(
      List(maxOf(1, targetValue.toInt())) { idx ->
        initialParsedTimes.getOrNull(idx) ?: getDefaultTimeForSession(idx, maxOf(1, targetValue.toInt()))
      }
    )
  }

  var reminderEnabled by remember { mutableStateOf(existingHabit?.reminderEnabled ?: false) }

  var showDeleteDialog by remember { mutableStateOf(false) }
  var isSaving by remember { mutableStateOf(false) }

  val isDirty = remember(
    existingHabit?.id, name, description, colorTag, selectedCategory,
    customCategoryText, frequency, targetValue, targetUnit, reminderEnabled, reminderTimes
  ) {
    if (existingHabit == null) {
      name.isNotBlank() || description.isNotBlank() || colorTag != null ||
      (selectedCategory != "Study" && selectedCategory.isNotBlank()) ||
      customCategoryText.isNotBlank() || frequency != HabitFrequency.EVERY_DAY ||
      targetValue != 1f || targetUnit != "session" || reminderEnabled
    } else {
      name != existingHabit.name ||
      description != existingHabit.description ||
      colorTag != existingHabit.colorTag ||
      (if (selectedCategory == "Other") customCategoryText.trim() else selectedCategory) != existingHabit.category ||
      frequency != existingHabit.frequency ||
      targetValue != existingHabit.targetValue ||
      targetUnit != existingHabit.targetUnit ||
      reminderEnabled != existingHabit.reminderEnabled ||
      reminderTimes != initialParsedTimes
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

  val frequencies = listOf(
    HabitFrequency.EVERY_DAY to "Every Day",
    HabitFrequency.WEEKDAYS to "Weekdays",
    HabitFrequency.WEEKLY to "Weekly",
    HabitFrequency.CUSTOM to "Custom"
  )

  val categoryTags = listOf("Study", "Health", "Fitness", "Mindfulness", "Personal", "Productivity", "Other")

  val streakInfo = remember(existingHabit) {
    if (existingHabit != null) viewModel.getHabitStreak(existingHabit) else null
  }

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
      contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp)
    ) {
      // Top Navigation Bar: AppHeader
      item {
        AppHeader(
          title = if (isEditing) "Edit Habit" else "New Habit",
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
                if (name.isBlank()) {
                  nameError = "Habit name is required"
                  Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                  return@LiquidGlassButton
                }
                nameError = null
                isSaving = true

                val finalCategory = if (selectedCategory == "Other") {
                  if (customCategoryText.isNotBlank()) customCategoryText.trim() else "Other"
                } else {
                  selectedCategory
                }

                val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val finalReminderTime = reminderTimes.take(maxOf(1, targetValue.toInt())).joinToString(",")

                if (existingHabit != null) {
                  val updated = existingHabit.copy(
                    name = name.trim(),
                    description = description.trim(),
                    category = finalCategory,
                    frequency = frequency,
                    targetValue = targetValue,
                    targetUnit = targetUnit,
                    reminderTime = finalReminderTime,
                    reminderEnabled = reminderEnabled,
                    colorTag = colorTag
                  )
                  viewModel.updateHabit(updated)
                } else {
                  viewModel.createHabit(
                    name = name.trim(),
                    description = description.trim(),
                    category = finalCategory,
                    frequency = frequency,
                    customDays = emptyList(),
                    targetValue = targetValue,
                    targetUnit = targetUnit,
                    startDate = todayStr,
                    reminderTime = finalReminderTime,
                    reminderEnabled = reminderEnabled,
                    colorTag = colorTag
                  )
                }
                onDismiss()
              },
              modifier = Modifier.testTag("save_habit_header_btn")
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

      // HABIT DETAILS (Organized rounded card with labeled Notes block)
      item {
        val scheme = androidx.compose.material3.MaterialTheme.colorScheme
        Text(
          text = "Habit details & notes",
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
              text = "Habit Name",
              style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurfaceVariant
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlassInput(
              value = name,
              onValueChange = {
                name = it
                if (it.isNotBlank()) nameError = null
              },
              placeholder = "Habit name (e.g. Daily Reading)",
              textStyle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary),
              modifier = Modifier.fillMaxWidth()
            )

            if (nameError != null) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = nameError!!,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                  color = scheme.error,
                  fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(start = 4.dp)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Notes & Motivation",
              style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurfaceVariant
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlassInput(
              value = description,
              onValueChange = { description = it },
              placeholder = "Notes or motivation (e.g. At least 20 pages before bed)",
              singleLine = false,
              minLines = 3,
              textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 22.sp,
                color = scheme.onSurface
              ),
              modifier = Modifier.fillMaxWidth()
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

      // FREQUENCY & GOALS (Matching screenshot 7)
      item {
        Text(
          text = "Frequency & goals",
          style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            color = InkSecondary
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        val selectedFreqIndex = frequencies.indexOfFirst { it.first == frequency }.coerceAtLeast(0)
        GlassSegmented(
          options = frequencies.map { it.second },
          value = selectedFreqIndex,
          onChange = { index -> frequency = frequencies[index].first },
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))
      }

      // DAILY TARGET (Matching screenshot 7: Stepper [-] [1] [+])
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 14.dp,
          borderWidth = 0.75.dp
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Daily target",
                  style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp,
                    color = InkSecondary
                  )
                )
                Spacer(modifier = Modifier.height(2.dp))
                AppleOdometerText(
                  value = targetValue.toInt(),
                  suffix = " $targetUnit",
                  style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                  )
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Decrement button
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .border(1.2.dp, CardBorder, CircleShape)
                    .clip(CircleShape)
                    .bounceClick(scaleDown = 0.88f) {
                      if (targetValue > 1f) {
                        targetValue -= 1f
                        val count = targetValue.toInt()
                        if (reminderTimes.size > count) {
                          reminderTimes = reminderTimes.take(count)
                        }
                      }
                    }
                    .testTag("target_minus_btn"),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp)
                  )
                }

                AppleOdometerText(
                  value = targetValue.toInt(),
                  style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                )

                // Increment button
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .border(1.2.dp, CardBorder, CircleShape)
                    .clip(CircleShape)
                    .bounceClick(scaleDown = 0.88f) {
                      targetValue += 1f
                      val count = targetValue.toInt()
                      val updatedList = reminderTimes.toMutableList()
                      while (updatedList.size < count) {
                        updatedList.add(getDefaultTimeForSession(updatedList.size, count))
                      }
                      reminderTimes = updatedList
                    }
                    .testTag("target_plus_btn"),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            GlassJellySlider(
              value = targetValue.coerceIn(1f, 12f),
              valueRange = 1f..12f,
              onValueChange = { raw ->
                val snapped = raw.roundToInt().coerceIn(1, 12)
                if (snapped != targetValue.toInt()) {
                  targetValue = snapped.toFloat()
                  val updatedList = reminderTimes.toMutableList()
                  if (updatedList.size > snapped) {
                    reminderTimes = updatedList.take(snapped)
                  } else {
                    while (updatedList.size < snapped) {
                      updatedList.add(getDefaultTimeForSession(updatedList.size, snapped))
                    }
                    reminderTimes = updatedList
                  }
                }
              }
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // REMINDERS (Matching screenshot 7 with multi-session support)
      item {
        Text(
          text = "Reminders",
          style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            color = InkSecondary
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        val sessionCount = maxOf(1, targetValue.toInt())
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 14.dp,
          borderWidth = 0.75.dp
        ) {
          if (sessionCount <= 1) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              val singleTime = reminderTimes.firstOrNull() ?: "08:00"
              val scheme = androidx.compose.material3.MaterialTheme.colorScheme
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Notifications,
                  contentDescription = null,
                  tint = scheme.primary,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Daily Reminder",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                      fontWeight = FontWeight.SemiBold,
                      color = scheme.onSurface
                    )
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    modifier = Modifier.bounceClick(
                      level = InteractionLevel.MICRO,
                      shape = RoundedCornerShape(percent = 50)
                    ) {
                      val parts = singleTime.split(":")
                      val curH = parts.getOrNull(0)?.toIntOrNull() ?: 8
                      val curM = parts.getOrNull(1)?.toIntOrNull() ?: 0
                      android.app.TimePickerDialog(
                        context,
                        { _, h, m ->
                          val formatted = String.format(java.util.Locale.getDefault(), "%02d:%02d", h, m)
                          reminderTimes = listOf(formatted)
                        },
                        curH,
                        curM,
                        true
                      ).show()
                    }
                  ) {
                    Text(
                      text = "Every day at $singleTime  •  Edit",
                      style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold
                      ),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                  }
                }
              }

              GlassSwitch(
                checked = reminderEnabled,
                onCheckedChange = { reminderEnabled = it },
                modifier = Modifier.testTag("habit_reminder_switch")
              )
            }
          } else {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(24.dp)
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Daily Reminders ($sessionCount sessions)",
                      style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    )
                    Text(
                      text = if (reminderEnabled) "Different reminder set for each session" else "Reminders disabled",
                      style = TextStyle(
                        fontSize = 12.sp,
                        color = if (reminderEnabled) com.example.ui.theme.LocalAppColors.current.oklchPrimary else InkSecondary,
                        fontWeight = FontWeight.Medium
                      )
                    )
                  }
                }

                GlassSwitch(
                  checked = reminderEnabled,
                  onCheckedChange = { reminderEnabled = it },
                  modifier = Modifier.testTag("habit_reminder_switch")
                )
              }

              AnimatedVisibility(
                visible = reminderEnabled,
                enter = expandVertically(animationSpec = spring(dampingRatio = 0.92f, stiffness = 360f)) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring(dampingRatio = 1.0f, stiffness = 400f)) + fadeOut()
              ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                for (sessionIdx in 0 until sessionCount) {
                  val sessionTime = reminderTimes.getOrNull(sessionIdx) ?: getDefaultTimeForSession(sessionIdx, sessionCount)
                  if (sessionIdx > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                  }
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .background(CardBorder.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                      .border(1.dp, CardBorder.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                      .clip(RoundedCornerShape(10.dp))
                      .bounceClick {
                        val parts = sessionTime.split(":")
                        val curH = parts.getOrNull(0)?.toIntOrNull() ?: 8
                        val curM = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        android.app.TimePickerDialog(
                          context,
                          { _, h, m ->
                            val formatted = String.format(java.util.Locale.getDefault(), "%02d:%02d", h, m)
                            val updatedList = reminderTimes.toMutableList()
                            while (updatedList.size <= sessionIdx) {
                              updatedList.add(getDefaultTimeForSession(updatedList.size, sessionCount))
                            }
                            updatedList[sessionIdx] = formatted
                            reminderTimes = updatedList
                          },
                          curH,
                          curM,
                          true
                        ).show()
                      }
                      .padding(horizontal = 12.dp, vertical = 10.dp)
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text(
                          text = "Session ${sessionIdx + 1} Reminder",
                          style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                        )
                        Text(
                          text = "Every day at $sessionTime  Edit",
                          style = TextStyle(fontSize = 12.sp, color = com.example.ui.theme.LocalAppColors.current.oklchPrimary, fontWeight = FontWeight.Medium)
                        )
                      }

                      Box(
                        modifier = Modifier
                          .background(PillBackgroundDark, RoundedCornerShape(8.dp))
                          .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                      ) {
                        Text(
                          text = sessionTime,
                          style = TextStyle(fontSize = 13.sp, color = PillTextDark, fontWeight = FontWeight.Medium)
                        )
                      }
                    }
                  }
                }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // CATEGORY TAGS (FlowRow inside rounded card so tags never clip)
      item {
        val scheme = androidx.compose.material3.MaterialTheme.colorScheme
        Text(
          text = "Category tags",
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
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              categoryTags.forEach { cat ->
                val isSelected = cat == selectedCategory
                val bg by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else scheme.surfaceContainerLowest,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "habitTagBg"
                )
                val textCol by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillTextDark else InkPrimary,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "habitTagText"
                )
                val borderCol by androidx.compose.animation.animateColorAsState(
                  targetValue = if (isSelected) PillBackgroundDark else CardBorder,
                  animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                  label = "habitTagBorder"
                )

                Box(
                  modifier = Modifier
                    .border(1.dp, borderCol, RoundedCornerShape(percent = 50))
                    .clip(RoundedCornerShape(percent = 50))
                    .background(bg)
                    .bounceClick(level = InteractionLevel.MICRO, shape = RoundedCornerShape(percent = 50)) { selectedCategory = cat }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
                    .testTag("habit_tag_$cat"),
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
                placeholder = "Specify other habit category...",
                textStyle = TextStyle(fontSize = 15.sp, color = InkPrimary),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("custom_habit_category_input")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }

      // Historical Stats Card (if editing)
      if (streakInfo != null) {
        item {
          LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 14.dp,
            borderWidth = 0.75.dp
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
            ) {
              Text(
                text = "Habit stats",
                style = TextStyle(
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 0.sp,
                  color = InkSecondary
                )
              )
              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "${streakInfo.currentStreak}d", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                  Text(text = "Current Streak", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "${streakInfo.longestStreak}d", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                  Text(text = "Best Streak", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "${streakInfo.totalCompletions}", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                  Text(text = "Total Done", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  val ratePct = (streakInfo.completionRate * 100).toInt()
                  Text(text = "$ratePct%", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary))
                  Text(text = "Success Rate", style = TextStyle(fontSize = 11.sp, color = InkSecondary))
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
        }

        if (existingHabit != null) {
          item {
            HabitHistoryGrid(
              habit = existingHabit,
              records = completionRecords,
              modifier = Modifier.padding(bottom = 20.dp)
            )
          }
        }
      }

      // SAVE HABIT BUTTON — Apple Liquid Glass Button
      item {
        GlassButton(
          variant = GlassButtonVariant.FILLED,
          onClick = {
            if (isSaving) return@GlassButton
            if (name.isBlank()) {
              nameError = "Habit name is required"
              Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
              return@GlassButton
            }
            nameError = null
            isSaving = true

            val finalCategory = if (selectedCategory == "Other") {
              if (customCategoryText.isNotBlank()) customCategoryText.trim() else "Other"
            } else {
              selectedCategory
            }

            val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val finalReminderTime = reminderTimes.take(maxOf(1, targetValue.toInt())).joinToString(",")

            if (existingHabit != null) {
              val updated = existingHabit.copy(
                name = name.trim(),
                description = description.trim(),
                category = finalCategory,
                frequency = frequency,
                targetValue = targetValue,
                targetUnit = targetUnit,
                reminderTime = finalReminderTime,
                reminderEnabled = reminderEnabled,
                colorTag = colorTag
              )
              viewModel.updateHabit(updated)
            } else {
              viewModel.createHabit(
                name = name.trim(),
                description = description.trim(),
                category = finalCategory,
                frequency = frequency,
                customDays = emptyList(),
                targetValue = targetValue,
                targetUnit = targetUnit,
                startDate = todayStr,
                reminderTime = finalReminderTime,
                reminderEnabled = reminderEnabled,
                colorTag = colorTag
              )
            }
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("save_habit_btn")
        ) {
          Text(
            text = "Save Habit",
            style = TextStyle(
              fontFamily = StrongFontFamily,
              fontSize = 16.sp,
              fontWeight = FontWeight.Medium,
              color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
            )
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
      }

      // Delete Habit Button (if editing)
      if (isEditing) {
        item {
          GlassButton(
            onClick = { showDeleteDialog = true },
            variant = GlassButtonVariant.TINTED,
            destructive = true,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("delete_habit_btn")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete",
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Delete Habit",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Medium,
                  color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }

    if (showDeleteDialog && existingHabit != null) {
      DeleteConfirmationDialog(
        title = "Delete Habit?",
        message = "This cannot be undone. Are you sure you want to delete this habit?",
        onConfirm = {
          viewModel.deleteHabit(existingHabit.id)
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
