package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material Design 3 indeterminate progress indicator.
 */
@Composable
fun ClassicLoadingSpinner(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
  color: Color = MaterialTheme.colorScheme.primary
) {
  CircularProgressIndicator(
    modifier = modifier.size(size),
    color = color,
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    strokeWidth = 3.dp
  )
}
