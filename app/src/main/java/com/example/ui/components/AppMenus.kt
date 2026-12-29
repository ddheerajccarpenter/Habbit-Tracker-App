package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.ui.motion.AppleMotionSpecs
import com.example.util.VibrationHelper
import kotlinx.coroutines.launch

enum class GlassMenuAlign {
  Start,
  End
}

data class LiquidGlassMenuItemData(
  val label: String,
  val icon: (@Composable () -> Unit)? = null,
  val checked: Boolean = false,
  val destructive: Boolean = false,
  val disabled: Boolean = false,
  val testTag: String? = null,
  val onSelect: () -> Unit
)

@Composable
fun LiquidGlassMenu(
  icon: @Composable () -> Unit,
  items: List<LiquidGlassMenuItemData>,
  modifier: Modifier = Modifier,
  contentDescription: String = "Options",
  align: GlassMenuAlign = GlassMenuAlign.End,
  width: Dp = 230.dp,
  buttonSize: Dp = 48.dp
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    LiquidGlassIconButton(
      onClick = { expanded = true },
      contentDescription = contentDescription,
      size = buttonSize
    ) {
      icon()
    }

    LiquidGlassMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      align = align,
      width = width
    ) {
      items.forEach { item ->
        item(
          label = item.label,
          icon = item.icon,
          checked = item.checked,
          destructive = item.destructive,
          disabled = item.disabled,
          testTag = item.testTag,
          onSelect = {
            expanded = false
            item.onSelect()
          }
        )
      }
    }
  }
}

interface LiquidGlassMenuScope {
  fun item(
    label: String,
    icon: (@Composable () -> Unit)? = null,
    checked: Boolean = false,
    destructive: Boolean = false,
    disabled: Boolean = false,
    testTag: String? = null,
    onSelect: () -> Unit
  )
}

private class LiquidGlassMenuScopeImpl : LiquidGlassMenuScope {
  val items = mutableListOf<LiquidGlassMenuItemData>()

  override fun item(
    label: String,
    icon: (@Composable () -> Unit)?,
    checked: Boolean,
    destructive: Boolean,
    disabled: Boolean,
    testTag: String?,
    onSelect: () -> Unit
  ) {
    items.add(
      LiquidGlassMenuItemData(
        label = label,
        icon = icon,
        checked = checked,
        destructive = destructive,
        disabled = disabled,
        testTag = testTag,
        onSelect = onSelect
      )
    )
  }
}

/**
 * Trigger-anchored Material 3 pull-down menu preserving the fluid bloom & fold-back spring
 * plus slide-to-select interaction (solid M3 surface, zero glass shaders).
 */
@Composable
fun LiquidGlassMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  align: GlassMenuAlign = GlassMenuAlign.End,
  width: Dp = 230.dp,
  content: @Composable LiquidGlassMenuScope.() -> Unit
) {
  val scopeImpl = remember { LiquidGlassMenuScopeImpl() }
  scopeImpl.items.clear()
  scopeImpl.content()
  val items = scopeImpl.items

  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme
  val reduceMotion = remember { isReducedMotionEnabled(context) }
  val coroutineScope = rememberCoroutineScope()

  var isMounted by remember { mutableStateOf(false) }
  val animProgress = remember { Animatable(0f) }

  LaunchedEffect(expanded, reduceMotion) {
    if (expanded) {
      isMounted = true
      if (reduceMotion) {
        animProgress.snapTo(1f)
      } else {
        animProgress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.74f, stiffness = 380f)
        )
      }
    } else if (isMounted) {
      if (reduceMotion) {
        animProgress.snapTo(0f)
      } else {
        animProgress.animateTo(
          targetValue = 0f,
          animationSpec = spring(dampingRatio = 0.66f, stiffness = 480f)
        )
      }
      isMounted = false
    }
  }

  if (isMounted || animProgress.value > 0.01f) {
    val positionProvider = remember(align, density) {
      object : PopupPositionProvider {
        override fun calculatePosition(
          anchorBounds: IntRect,
          windowSize: IntSize,
          layoutDirection: LayoutDirection,
          popupContentSize: IntSize
        ): IntOffset {
          val marginPx = (8 * density.density).toInt()
          val x = if (align == GlassMenuAlign.End) {
            (anchorBounds.right - popupContentSize.width).coerceIn(
              marginPx,
              (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
            )
          } else {
            anchorBounds.left.coerceIn(
              marginPx,
              (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
            )
          }
          val spaceBelow = windowSize.height - anchorBounds.bottom
          val y = if (spaceBelow >= popupContentSize.height + marginPx) {
            anchorBounds.bottom + (4 * density.density).toInt()
          } else {
            (anchorBounds.top - popupContentSize.height - (4 * density.density).toInt()).coerceAtLeast(marginPx)
          }
          return IntOffset(x, y)
        }
      }
    }

    Popup(
      popupPositionProvider = positionProvider,
      onDismissRequest = {
        coroutineScope.launch {
          if (!reduceMotion) animProgress.animateTo(0f, AppleMotionSpecs.MenuReveal)
          onDismissRequest()
        }
      },
      properties = PopupProperties(
        focusable = true,
        dismissOnBackPress = true,
        dismissOnClickOutside = true
      )
    ) {
      val progress = animProgress.value
      val transformOrigin = if (align == GlassMenuAlign.End) TransformOrigin(1f, 0f) else TransformOrigin(0f, 0f)
      val scale = 0.42f + 0.58f * progress
      val alpha = (progress / 0.22f).coerceIn(0f, 1f)
      val menuShape = RoundedCornerShape(18.dp)

      var hoveredIndex by remember { mutableIntStateOf(-1) }
      var lastHapticIndex by remember { mutableIntStateOf(-1) }
      val itemHeightPx = with(density) { 48.dp.toPx() }
      val topPadPx = with(density) { 6.dp.toPx() }

      Surface(
        modifier = modifier
          .width(width)
          .graphicsLayer {
            this.scaleX = scale
            this.scaleY = scale
            this.alpha = alpha
            this.transformOrigin = transformOrigin
          }
          .pointerInput(items.size, isMounted) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val calcIndex = ((down.position.y - topPadPx) / itemHeightPx).toInt().coerceIn(-1, items.size - 1)
              hoveredIndex = calcIndex
              if (calcIndex in items.indices && !items[calcIndex].disabled && calcIndex != lastHapticIndex) {
                lastHapticIndex = calcIndex
                VibrationHelper.tick(context)
              }
              do {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                  val finalIndex = ((change.position.y - topPadPx) / itemHeightPx).toInt()
                  if (finalIndex in items.indices && !items[finalIndex].disabled) {
                    val selItem = items[finalIndex]
                    VibrationHelper.tick(context)
                    coroutineScope.launch {
                      if (!reduceMotion) animProgress.animateTo(0f, AppleMotionSpecs.MenuReveal)
                      selItem.onSelect()
                    }
                  }
                  break
                } else {
                  val curIndex = ((change.position.y - topPadPx) / itemHeightPx).toInt()
                  if (curIndex != hoveredIndex) {
                    hoveredIndex = curIndex
                    if (curIndex in items.indices && !items[curIndex].disabled && curIndex != lastHapticIndex) {
                      lastHapticIndex = curIndex
                      VibrationHelper.tick(context)
                    }
                  }
                }
              } while (event.changes.any { it.pressed })

              hoveredIndex = -1
              lastHapticIndex = -1
            }
          },
        shape = menuShape,
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shadowElevation = (10 * progress).dp,
        border = BorderStroke(1.dp, scheme.outlineVariant)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          items.forEachIndexed { index, item ->
            val isHovered = hoveredIndex == index
            val itemShape = RoundedCornerShape(12.dp)
            val contentColor = when {
              item.disabled -> scheme.onSurface.copy(alpha = 0.38f)
              item.destructive -> scheme.error
              item.checked -> scheme.primary
              else -> scheme.onSurface
            }
            val itemBg = if (isHovered && !item.disabled) {
              scheme.primary.copy(alpha = 0.12f)
            } else {
              Color.Transparent
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier)
                .clip(itemShape)
                .background(itemBg, itemShape)
                .bounceClick(level = InteractionLevel.MICRO, shape = itemShape, enabled = !item.disabled) {
                  VibrationHelper.tick(context)
                  coroutineScope.launch {
                    if (!reduceMotion) animProgress.animateTo(0f, AppleMotionSpecs.MenuReveal)
                    item.onSelect()
                  }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                if (item.icon != null) {
                  Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                    item.icon.invoke()
                  }
                }
                Text(
                  text = item.label,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (item.checked) FontWeight.SemiBold else FontWeight.Normal,
                    color = contentColor
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              if (item.checked) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Selected",
                  tint = if (item.destructive) scheme.error else scheme.primary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
