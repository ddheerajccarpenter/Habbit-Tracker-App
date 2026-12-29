package com.example.ui.screens.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Habit
import com.example.data.model.Task
import com.example.ui.navigation.PredictiveBackGestureState
import com.example.ui.navigation.PredictiveBackTarget
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun SearchOverlay(
  viewModel: MainViewModel,
  onDismiss: () -> Unit,
  onTaskClick: (Task) -> Unit,
  onHabitClick: (Habit) -> Unit,
  modifier: Modifier = Modifier,
  gestureState: PredictiveBackGestureState? = null
) {
  val tasks by viewModel.tasks.collectAsStateWithLifecycle()
  val habits by viewModel.habits.collectAsStateWithLifecycle()
  val scheme = MaterialTheme.colorScheme
  val context = LocalContext.current
  val reduceMotion = remember { com.example.ui.components.isReducedMotionEnabled(context) }
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusManager = LocalFocusManager.current
  var query by remember { mutableStateOf("") }
  val dismissSearch = {
    keyboardController?.hide()
    focusManager.clearFocus()
    onDismiss()
  }
  val normalizedQuery = query.trim().lowercase(Locale.getDefault())
  val matchingTasks = remember(tasks, normalizedQuery) {
    if (normalizedQuery.isBlank()) emptyList() else tasks.filter { task ->
      task.title.contains(normalizedQuery, ignoreCase = true) ||
        task.notes.contains(normalizedQuery, ignoreCase = true) ||
        task.category.contains(normalizedQuery, ignoreCase = true) ||
        task.tags.any { it.contains(normalizedQuery, ignoreCase = true) }
    }
  }
  val matchingHabits = remember(habits, normalizedQuery) {
    if (normalizedQuery.isBlank()) emptyList() else habits.filter { habit ->
      !habit.isArchived && (
        habit.name.contains(normalizedQuery, ignoreCase = true) ||
          habit.description.contains(normalizedQuery, ignoreCase = true) ||
          habit.category.contains(normalizedQuery, ignoreCase = true)
        )
    }
  }

  val isPredictingBack = gestureState?.isPredictingBack == true && gestureState.targetKind == PredictiveBackTarget.OVERLAY
  val gestureProgress = gestureState?.animProgress?.value ?: 0f
  val scrimAlphaMultiplier = if (isPredictingBack) (1f - gestureProgress).coerceIn(0f, 1f) else 1f
  val translationYPx = with(LocalDensity.current) { (120.dp * gestureProgress).toPx() }
  val searchScale = if (isPredictingBack) (1f - gestureProgress * 0.08f).coerceIn(0.92f, 1f) else 1f
  val searchAlpha = if (isPredictingBack) (1f - gestureProgress * 1.2f).coerceIn(0f, 1f) else 1f

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
    keyboardController?.show()
  }

  Box(modifier = modifier.fillMaxSize()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.50f * scrimAlphaMultiplier))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = dismissSearch
        )
    )

    AnimatedVisibility(
      visible = true,
      modifier = Modifier
        .fillMaxSize()
        .imePadding()
        .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
        .padding(horizontal = 16.dp, vertical = 12.dp),
      enter = if (reduceMotion) fadeIn(tween(1)) else fadeIn(tween(150)) +
        slideInVertically(tween(200)) { it / 24 }
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.94f)
          .align(Alignment.TopCenter)
          .graphicsLayer {
            translationY = translationYPx
            scaleX = searchScale
            scaleY = searchScale
            alpha = searchAlpha
          }
          .testTag("search_overlay")
      ) {
        // Material 3 search bar pill
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
          shape = RoundedCornerShape(percent = 50),
          color = scheme.surfaceContainerHigh,
          contentColor = scheme.onSurface,
          shadowElevation = 4.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = scheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp)
            )
            BasicTextField(
              value = query,
              onValueChange = { query = it },
              modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .testTag("search_overlay_input"),
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
              cursorBrush = SolidColor(scheme.primary),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
              decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                  if (query.isEmpty()) {
                    Text(
                      text = "Search tasks and habits",
                      style = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurfaceVariant)
                    )
                  }
                  innerTextField()
                }
              }
            )
            IconButton(
              onClick = {
                if (query.isNotEmpty()) query = "" else dismissSearch()
              },
              modifier = Modifier.testTag("search_overlay_close_button")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = if (query.isNotEmpty()) "Clear search" else "Close search",
                tint = scheme.onSurfaceVariant
              )
            }
          }
        }

        Spacer(Modifier.height(12.dp))

        // Solid opaque Material 3 results surface
        Surface(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = scheme.surfaceContainerLow,
          contentColor = scheme.onSurface,
          shadowElevation = 2.dp
        ) {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(vertical = 8.dp)
          ) {
            if (normalizedQuery.isBlank()) {
              item {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(32.dp)
                  )
                  Spacer(Modifier.height(12.dp))
                  Text(
                    text = "Search tasks and habits",
                    style = MaterialTheme.typography.titleMedium.copy(color = scheme.onSurface)
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "Find by title, category, notes, or tags",
                    style = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurfaceVariant)
                  )
                }
              }
            } else if (matchingTasks.isEmpty() && matchingHabits.isEmpty()) {
              item {
                Text(
                  text = "No matches for \"$query\"",
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                  style = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurfaceVariant)
                )
              }
            } else {
              if (matchingTasks.isNotEmpty()) {
                item { SearchSectionLabel("Tasks") }
                itemsIndexed(matchingTasks, key = { _, t -> "search-task-${t.id}" }) { index, task ->
                  SearchResultRow(
                    icon = Icons.Outlined.CheckCircleOutline,
                    title = task.title,
                    detail = listOf(task.category, task.notes.takeIf(String::isNotBlank))
                      .filterNotNull().filter(String::isNotBlank).distinct().joinToString(" · "),
                    onClick = {
                      keyboardController?.hide()
                      focusManager.clearFocus()
                      onTaskClick(task)
                    }
                  )
                  if (index < matchingTasks.lastIndex) {
                    HorizontalDivider(
                      color = scheme.outlineVariant,
                      modifier = Modifier.padding(horizontal = 20.dp)
                    )
                  }
                }
              }
              if (matchingHabits.isNotEmpty()) {
                item { SearchSectionLabel("Habits") }
                itemsIndexed(matchingHabits, key = { _, h -> "search-habit-${h.id}" }) { index, habit ->
                  SearchResultRow(
                    icon = Icons.Outlined.Repeat,
                    title = habit.name,
                    detail = listOf(habit.category, habit.description.takeIf(String::isNotBlank))
                      .filterNotNull().filter(String::isNotBlank).distinct().joinToString(" · "),
                    onClick = {
                      keyboardController?.hide()
                      focusManager.clearFocus()
                      onHabitClick(habit)
                    }
                  )
                  if (index < matchingHabits.lastIndex) {
                    HorizontalDivider(
                      color = scheme.outlineVariant,
                      modifier = Modifier.padding(horizontal = 20.dp)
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
}

@Composable
private fun SearchSectionLabel(label: String) {
  Text(
    text = label,
    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
    style = MaterialTheme.typography.labelLarge.copy(
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.SemiBold
    )
  )
}

@Composable
private fun SearchResultRow(
  icon: ImageVector,
  title: String,
  detail: String,
  onClick: () -> Unit
) {
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(icon, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(color = scheme.onSurface),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (detail.isNotBlank()) {
        Text(
          text = detail,
          style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
      contentDescription = null,
      tint = scheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp)
    )
  }
}
