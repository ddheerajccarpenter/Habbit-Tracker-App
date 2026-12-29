package com.example

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassJellySlider
import com.example.ui.components.GlassSwitch
import com.example.ui.components.LiquidGlassMenu
import com.example.ui.components.LiquidGlassNavigationDock
import com.example.ui.motion.AnimatedStrikeText
import com.example.ui.motion.AppleMotionSpecs
import com.example.ui.motion.AppleOdometerText
import com.example.ui.motion.areaPreservingStretch
import com.example.ui.motion.nearestSlotIndex
import com.example.ui.motion.normalizeRelativeVelocity
import com.example.ui.motion.projectMomentum
import com.example.ui.motion.rubberBand
import com.example.ui.motion.rubberClamp
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class AppleMotionPhysicsTest {
  @get:Rule val compose = createComposeRule()

  @Test fun projectMomentumRespectsRestAndDirection() {
    assertEquals(120f, projectMomentum(120f, 0f), 0.001f)
    val forward = projectMomentum(100f, 1200f, decelerationRate = 0.996f)
    val backward = projectMomentum(100f, -1200f, decelerationRate = 0.996f)
    assertTrue("Forward velocity must project forward", forward > 250f)
    assertTrue("Backward velocity must project backward", backward < -50f)
    assertEquals(forward - 100f, 100f - backward, 0.01f)
  }

  @Test fun rubberBandResistsMonotonicallyAndNeverExceedsDimension() {
    val dim = 100f
    val rSmall = rubberBand(40f, dim)
    val rMed = rubberBand(120f, dim)
    val rHuge = rubberBand(10_000f, dim)
    assertTrue(rSmall in 0f..40f)
    assertTrue(rMed > rSmall)
    assertTrue(rHuge > rMed && rHuge < dim)
    assertEquals(-rSmall, rubberBand(-40f, dim), 0.001f)
    assertEquals(0f, rubberBand(50f, 0f), 0.001f)
  }

  @Test fun rubberClampPassesThroughBoundsAndResistsPastEdges() {
    assertEquals(0.45f, rubberClamp(0.45f, 0f, 1f, 0.5f), 0.0001f)
    val overMax = rubberClamp(1.6f, 0f, 1f, 0.5f)
    val underMin = rubberClamp(-0.6f, 0f, 1f, 0.5f)
    assertTrue(overMax in 1.01f..1.49f)
    assertTrue(underMin in -0.49f..-0.01f)
  }

  @Test fun appleStiffnessMatchesTwoPiOverResponseSquared() {
    val response = 0.35f
    val expected = ((2.0 * PI) / response).let { (it * it).toFloat() }
    assertEquals(expected, AppleMotionSpecs.appleStiffness(response), 0.01f)
  }

  @Test fun areaPreservingStretchMaintainsPositiveScaleAndShrinksPerpendicularAxis() {
    val (sx, sy) = areaPreservingStretch(velocity = 1400f, maxStretch = 0.22f, velocityScale = 1400f)
    assertEquals(1.22f, sx, 0.001f)
    assertEquals(1f / sqrt(1.22f), sy, 0.001f)
    assertEquals(1f, sx * sy * sy, 0.001f)
  }

  @Test fun nearestSlotIndexAndRelativeVelocityAreBounded() {
    assertEquals(0, nearestSlotIndex(-2.4f, 4))
    assertEquals(3, nearestSlotIndex(8.2f, 4))
    assertEquals(2, nearestSlotIndex(1.8f, 4))
    assertEquals(0.5f, normalizeRelativeVelocity(50f, 50f, 150f), 0.001f)
    assertEquals(0f, normalizeRelativeVelocity(50f, 100f, 100f), 0.001f)
  }

  @Test fun glassSwitchSupportsTapAndHorizontalDragGesture() {
    val checked = mutableStateOf(false)
    compose.setContent {
      MyApplicationTheme {
        GlassSwitch(
          checked = checked.value,
          onCheckedChange = { checked.value = it },
          ariaLabel = "Fluid Toggle"
        )
      }
    }
    val node = compose.onNodeWithContentDescription("Fluid Toggle")
    node.assertIsOff()
    node.performTouchInput { click() }
    node.assertIsOn()

    // Drag left across switch track to uncheck
    node.performTouchInput {
      swipe(Offset(width * 0.85f, centerY), Offset(width * 0.1f, centerY), 100)
    }
    node.assertIsOff()
  }

  @Test fun glassJellySliderUpdatesValueOnHorizontalDrag() {
    val sliderVal = mutableFloatStateOf(20f)
    compose.setContent {
      MyApplicationTheme {
        Box(Modifier.width(240.dp).padding(16.dp)) {
          GlassJellySlider(
            value = sliderVal.floatValue,
            onValueChange = { sliderVal.floatValue = it },
            valueRange = 0f..100f,
            modifier = Modifier.testTag("jelly_slider")
          )
        }
      }
    }
    compose.onNodeWithTag("jelly_slider").performTouchInput {
      swipe(Offset(width * 0.25f, height * 0.75f), Offset(width * 0.88f, height * 0.75f), 120)
    }
    compose.runOnIdle {
      assertTrue("Expected slider value > 60 after rightward drag, was ${sliderVal.floatValue}", sliderVal.floatValue > 60f)
    }
  }

  @Test fun appleOdometerAndAnimatedStrikeTextRenderActiveStates() {
    val score = mutableIntStateOf(89)
    val done = mutableStateOf(false)
    compose.setContent {
      MyApplicationTheme {
        Box(Modifier.size(300.dp, 120.dp)) {
          AppleOdometerText(
            value = score.intValue,
            suffix = "%",
            style = TextStyle(fontSize = 18.sp)
          )
          AnimatedStrikeText(
            text = "Morning Walk",
            struck = done.value,
            activeColor = Color.Black,
            struckColor = Color.Gray,
            style = TextStyle(fontSize = 16.sp)
          )
        }
      }
    }
    assertTrue(compose.onAllNodesWithText("8", substring = true).fetchSemanticsNodes().isNotEmpty())
    compose.onNodeWithText("Morning Walk").assertExists()

    compose.runOnUiThread {
      score.intValue = 90
      done.value = true
    }
    compose.waitForIdle()
    assertTrue(compose.onAllNodesWithText("9", substring = true).fetchSemanticsNodes().isNotEmpty())
    compose.onNodeWithText("Morning Walk").assertExists()
  }

  @Test fun navigationBarSwitchesDestinationOnTap() {
    val selected = mutableIntStateOf(0)
    compose.setContent {
      MyApplicationTheme {
        LiquidGlassNavigationDock(
          destinations = AppDestination.entries.take(4),
          selectedTab = selected.intValue,
          onDestinationSelected = { selected.intValue = AppDestination.entries.indexOf(it) },
          modifier = Modifier.width(340.dp).testTag("fluid_dock")
        )
      }
    }
    compose.onNodeWithContentDescription("Home").assertIsSelected()
    compose.onNodeWithContentDescription("Insights").performTouchInput { click() }
    compose.runOnIdle {
      assertEquals(2, selected.intValue)
    }
    compose.onNodeWithContentDescription("Insights").assertIsSelected()
  }

  @Test fun navigationBarSwitchesDestinationOnHoldAndSlideDrag() {
    val selected = mutableIntStateOf(0)
    compose.setContent {
      MyApplicationTheme {
        LiquidGlassNavigationDock(
          destinations = AppDestination.entries.take(4),
          selectedTab = selected.intValue,
          onDestinationSelected = { selected.intValue = AppDestination.entries.indexOf(it) },
          modifier = Modifier.width(360.dp).testTag("fluid_dock_drag")
        )
      }
    }
    compose.onNodeWithTag("fluid_dock_drag").performTouchInput {
      swipe(Offset(width * 0.12f, centerY), Offset(width * 0.88f, centerY), 240)
    }
    compose.runOnIdle {
      assertEquals(3, selected.intValue)
    }
    compose.onNodeWithContentDescription("Settings").assertIsSelected()
  }

  @Test fun liquidGlassMenuDisplaysAllItemsWithoutCollapsing() {
    val expanded = mutableStateOf(true)
    compose.setContent {
      MyApplicationTheme {
        LiquidGlassMenu(
          expanded = expanded.value,
          onDismissRequest = { expanded.value = false }
        ) {
          item(label = "Customize dashboard") {}
          item(label = "Hide daily overview") {}
          item(label = "Focus timer") {}
        }
      }
    }
    compose.waitForIdle()
    compose.onNodeWithText("Customize dashboard").assertExists()
    compose.onNodeWithText("Hide daily overview").assertExists()
    compose.onNodeWithText("Focus timer").assertExists()
  }
}
