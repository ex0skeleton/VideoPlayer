package com.ex0skeleton.vidwiz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ex0skeleton.vidwiz.ui.theme.GlassBorderDefault
import com.ex0skeleton.vidwiz.ui.theme.GlassCardFill
import com.ex0skeleton.vidwiz.ui.theme.ObsidianBlack
import com.ex0skeleton.vidwiz.ui.theme.VidWizRed

/**
 * Static obsidian backdrop with subtle upper-left ambient light and a whisper (~3% opacity)
 * of crimson ambience in the upper-right to give VidWiz its signature 5% red identity.
 */
@Composable
fun MonochromeLiquidBackdrop(modifier: Modifier = Modifier) {
  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
  ) {
    val w = size.width
    val h = size.height
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0x1CFFFFFF), Color(0x08FFFFFF), Color.Transparent),
        center = Offset(0f, 0f),
        radius = w * 0.85f,
      ),
      center = Offset(0f, 0f),
      radius = w * 0.85f,
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(VidWizRed.copy(alpha = 0.08f), VidWizRed.copy(alpha = 0.02f), Color.Transparent),
        center = Offset(w, h * 0.06f),
        radius = w * 0.65f,
      ),
      center = Offset(w, h * 0.06f),
      radius = w * 0.65f,
    )
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0x08FFFFFF), Color.Transparent),
        startY = 0f,
        endY = h * 0.42f,
      ),
    )
  }
}

/**
 * Matte frosted glass card matching RemWiz's design language.
 */
@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  shape: Shape = RoundedCornerShape(cornerRadius),
  elevation: Dp = 10.dp,
  fillColor: Color = GlassCardFill,
  borderColor: Color = GlassBorderDefault,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black,
        spotColor = Color.Black,
      )
      .clip(shape)
      .background(fillColor)
      .border(width = 1.dp, color = borderColor, shape = shape),
    content = content,
  )
}
