package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.AppDestination
import com.example.ui.components.FloatingLiquidGlassActionButton
import com.example.ui.components.LiquidGlassNavigationDock

/**
 * Standard docked Material Design 3 NavigationBar wrapper.
 */
@Composable
fun AppNavigationBar(
    destinations: List<AppDestination>,
    selectedTab: Int,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    externalPageOffsetProvider: (() -> Float)? = null,
    externalPageOffset: Float? = null,
    onDragOffset: ((Float) -> Unit)? = null,
    onDragReleased: ((Int) -> Unit)? = null
) {
    val activeDestinations = destinations.take(4)
    if (activeDestinations.isEmpty()) return

    LiquidGlassNavigationDock(
        destinations = activeDestinations,
        selectedTab = selectedTab.coerceIn(0, activeDestinations.lastIndex),
        onDestinationSelected = onDestinationSelected,
        modifier = modifier,
        externalPageOffsetProvider = externalPageOffsetProvider,
        externalPageOffset = externalPageOffset,
        onDragOffset = onDragOffset,
        onDragReleased = onDragReleased
    )
}

/**
 * Standard Material Design 3 FloatingActionButton wrapper.
 */
@Composable
fun AppFloatingAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOpen: Boolean = false
) {
    FloatingLiquidGlassActionButton(
        isOpen = isOpen,
        onClick = onClick,
        modifier = modifier
    )
}
