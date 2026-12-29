package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.util.VibrationHelper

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
  width: Dp = 220.dp,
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

@Composable
fun LiquidGlassMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  align: GlassMenuAlign = GlassMenuAlign.End,
  width: Dp = 220.dp,
  content: @Composable LiquidGlassMenuScope.() -> Unit
) {
  if (!expanded) return

  val scopeImpl = remember { LiquidGlassMenuScopeImpl() }
  scopeImpl.items.clear()
  scopeImpl.content()
  val items = scopeImpl.items

  val context = LocalContext.current
  val density = LocalDensity.current
  val scheme = MaterialTheme.colorScheme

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
    onDismissRequest = onDismissRequest,
    properties = PopupProperties(
      focusable = true,
      dismissOnBackPress = true,
      dismissOnClickOutside = true
    )
  ) {
    Surface(
      modifier = modifier.width(width),
      shape = RoundedCornerShape(12.dp),
      color = scheme.surfaceContainerHigh,
      contentColor = scheme.onSurface,
      shadowElevation = 6.dp,
      border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp)
      ) {
        items.forEach { item ->
          val contentColor = when {
            item.disabled -> scheme.onSurface.copy(alpha = 0.38f)
            item.destructive -> scheme.error
            else -> scheme.onSurface
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .then(if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier)
              .clickable(enabled = !item.disabled) {
                VibrationHelper.tick(context)
                item.onSelect()
              }
              .padding(horizontal = 16.dp, vertical = 10.dp),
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
