package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.AppDestination
import com.example.ui.components.FloatingLiquidGlassActionButton
import com.example.ui.components.LiquidGlassNavigationDock
import com.example.ui.components.LocalHazeState
import dev.chrisbanes.haze.HazeState

/**
 * Floating Liquid Glass Navigation Bar:
 * Wraps the interactive spring-lens sliding capsule dock with live Backdrop + Haze refraction.
 */
@Composable
fun AppNavigationBar(
    destinations: List<AppDestination>,
    selectedTab: Int,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    externalPageOffsetProvider: (() -> Float)? = null,
    externalPageOffset: Float? = null,
    onDragOffset: ((Float) -> Unit)? = null,
    onDragReleased: ((Int) -> Unit)? = null
) {
    val activeDestinations = destinations.take(4)
    if (activeDestinations.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassNavigationDock(
            destinations = activeDestinations,
            selectedTab = selectedTab.coerceIn(0, activeDestinations.lastIndex),
            onDestinationSelected = onDestinationSelected,
            hazeState = hazeState ?: LocalHazeState.current,
            externalPageOffsetProvider = externalPageOffsetProvider,
            externalPageOffset = externalPageOffset,
            onDragOffset = onDragOffset,
            onDragReleased = onDragReleased
        )
    }
}

/**
 * Floating Liquid Glass Quick-Create Action Button rendered via Backdrop optical lens.
 */
@Composable
fun AppFloatingAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOpen: Boolean = false
) {
    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(end = 18.dp, bottom = 80.dp),
        contentAlignment = Alignment.Center
    ) {
        FloatingLiquidGlassActionButton(
            isOpen = isOpen,
            onClick = onClick
        )
    }
}
