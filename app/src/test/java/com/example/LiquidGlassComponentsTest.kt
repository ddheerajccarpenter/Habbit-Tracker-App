package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppSurface
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassLinearProgress
import com.example.ui.components.LiquidGlassTopAppBar
import com.example.ui.components.MaterialVariant
import com.example.ui.components.UndoConfirmationPill
import com.example.ui.navigation.AppFloatingAddButton
import com.example.ui.navigation.AppNavigationBar
import com.example.ui.theme.DarkColors
import com.example.ui.theme.LightColors
import com.example.ui.theme.LocalAppColors
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.max
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LiquidGlassComponentsTest {

  @get:Rule
  val rule = createComposeRule()

  private val dockDestinations = listOf(
    AppDestination.TODAY,
    AppDestination.CALENDAR,
    AppDestination.INSIGHTS,
    AppDestination.SETTINGS
  )

  @Test
  fun lightAndDarkSurfacesTopBarDockAndFabRenderAndSwitchTabs() {
    var selectedTab by mutableIntStateOf(0)
    var quickCreateClicks = 0
    var topActionClicks = 0

    rule.setContent {
      CompositionLocalProvider(LocalAppColors provides LightColors) {
        val haze = rememberHazeState()
        Box(modifier = Modifier.fillMaxSize()) {
          Column(modifier = Modifier.fillMaxSize().hazeSource(haze).padding(16.dp)) {
            LiquidGlassTopAppBar(
              title = "Today Light",
              actionIcon = Icons.Default.Search,
              actionContentDescription = "Search items",
              onActionClick = { topActionClicks++ }
            )
            AppSurface(variant = MaterialVariant.Prominent) {
              Text("Prominent Light Glass")
            }
            LiquidGlassCard {
              Column {
                Text("Momentum Card")
                LiquidGlassLinearProgress(progress = 0.65f)
              }
            }
            UndoConfirmationPill(visible = true, message = "Task done", onUndo = {})
          }
          AppFloatingAddButton(
            onClick = { quickCreateClicks++ },
            modifier = Modifier.align(Alignment.BottomEnd)
          )
          AppNavigationBar(
            destinations = dockDestinations,
            selectedTab = selectedTab,
            onDestinationSelected = { dest ->
              selectedTab = dockDestinations.indexOf(dest)
            },
            modifier = Modifier.align(Alignment.BottomCenter)
          )
        }
      }
    }

    rule.onNodeWithText("Today Light").assertIsDisplayed()
    rule.onNodeWithText("Prominent Light Glass").assertIsDisplayed()
    rule.onNodeWithText("Momentum Card").assertIsDisplayed()
    rule.onNodeWithText("Task done").assertIsDisplayed()
    rule.onNodeWithContentDescription("Search items").performClick()
    rule.onNodeWithContentDescription("Quick Create").performClick()
    rule.onNodeWithTag("nav_insights").performClick()
    rule.runOnIdle {
      assertEquals(1, topActionClicks)
      assertEquals(1, quickCreateClicks)
      assertEquals(2, selectedTab)
    }
    rule.onNodeWithTag("nav_insights").assertIsSelected()
  }

  @Test
  fun darkLiquidGlassDockAndSemanticButtonContrastPass() {
    var selectedTab by mutableIntStateOf(1)

    rule.setContent {
      CompositionLocalProvider(LocalAppColors provides DarkColors) {
        Box(modifier = Modifier.fillMaxSize()) {
          Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            LiquidGlassTopAppBar(title = "Dark Optics")
            LiquidGlassCard {
              Text("Dark Glass Panel")
            }
          }
          AppNavigationBar(
            destinations = dockDestinations,
            selectedTab = selectedTab,
            onDestinationSelected = { dest ->
              selectedTab = dockDestinations.indexOf(dest)
            },
            modifier = Modifier.align(Alignment.BottomCenter)
          )
        }
      }
    }

    rule.onNodeWithText("Dark Optics").assertIsDisplayed()
    rule.onNodeWithText("Dark Glass Panel").assertIsDisplayed()
    rule.onNodeWithTag("nav_calendar").assertIsSelected()
    rule.onNodeWithTag("nav_settings").performClick()
    rule.runOnIdle {
      assertEquals(3, selectedTab)
    }
    rule.onNodeWithTag("nav_settings").assertIsSelected()

    // Verify white text on AccentRed buttons stays accessible in both Light and Dark modes
    fun contrast(a: Color, b: Color): Float {
      val l1 = a.luminance() + 0.05f
      val l2 = b.luminance() + 0.05f
      return max(l1, l2) / min(l1, l2)
    }
    assertTrue(contrast(Color.White, DarkColors.accentRed) >= 4.5f)
    assertTrue(contrast(Color.White, LightColors.accentRed) >= 4.5f)
  }
}
