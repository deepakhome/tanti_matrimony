package com.example.tantimatrimony.ui.components

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val PrimaryMaroon = Color(0xFF800020)
val AccentGold = Color(0xFFD4AF37)
val SoftGoldBg = Color(0xFFFFFDF5)

@Composable
fun TantiLogo(
  modifier: Modifier = Modifier,
  size: Dp = 160.dp
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(8.dp, CircleShape)
      .clip(CircleShape)
      .background(SoftGoldBg),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height
      val center = Offset(w / 2f, h / 2f)

      // 1. Outer Crimson Border Ring
      drawCircle(
        color = PrimaryMaroon,
        radius = w * 0.47f,
        center = center,
        style = Stroke(width = 4.dp.toPx())
      )

      // 2. Inner Golden Accent Ring
      drawCircle(
        color = AccentGold,
        radius = w * 0.42f,
        center = center,
        style = Stroke(width = 1.5f.dp.toPx())
      )

      // 3. Central Minimal Interlocking Matrimony Rings & Heart Symbol
      val ringRadius = w * 0.12f
      val leftCenter = Offset(w * 0.43f, h * 0.50f)
      val rightCenter = Offset(w * 0.57f, h * 0.50f)

      // Left Ring (Crimson)
      drawCircle(
        color = PrimaryMaroon,
        radius = ringRadius,
        center = leftCenter,
        style = Stroke(width = 2.5f.dp.toPx())
      )

      // Right Ring (Gold)
      drawCircle(
        color = AccentGold,
        radius = ringRadius,
        center = rightCenter,
        style = Stroke(width = 2.5f.dp.toPx())
      )

      // Center Heart Accent above rings
      val heartPath = androidx.compose.ui.graphics.Path().apply {
        val hx = w * 0.50f
        val hy = h * 0.41f
        moveTo(hx, hy + h * 0.05f)
        cubicTo(
          hx - w * 0.07f, hy + h * 0.01f,
          hx - w * 0.07f, hy - h * 0.05f,
          hx, hy - h * 0.02f
        )
        cubicTo(
          hx + w * 0.07f, hy - h * 0.05f,
          hx + w * 0.07f, hy + h * 0.01f,
          hx, hy + h * 0.05f
        )
      }
      drawPath(heartPath, color = PrimaryMaroon)

      // Sparkle Accent at top center
      drawCircle(color = AccentGold, radius = 2.dp.toPx(), center = Offset(w * 0.50f, h * 0.30f))

      // 4. Curved Text INSIDE Logo Emblem using Native Canvas
      drawIntoCanvas { canvas ->
        val nativeCanvas = canvas.nativeCanvas

        // Top Arc Path for "TANTI SAMAJ"
        val topArcMargin = w * 0.14f
        val topArcRect = RectF(
          topArcMargin,
          topArcMargin,
          w - topArcMargin,
          h - topArcMargin
        )
        val topArcPath = Path().apply {
          addArc(topArcRect, 200f, 140f)
        }

        val topTextPaint = Paint().apply {
          color = android.graphics.Color.parseColor("#800020")
          textSize = w * 0.088f
          isAntiAlias = true
          typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
          letterSpacing = 0.15f
        }

        nativeCanvas.drawTextOnPath("TANTI SAMAJ", topArcPath, 0f, 0f, topTextPaint)

        // Bottom Arc Path for "MATRIMONY" (counter-clockwise arc so text reads right-side up)
        val bottomArcMargin = w * 0.16f
        val bottomArcRect = RectF(
          bottomArcMargin,
          bottomArcMargin,
          w - bottomArcMargin,
          h - bottomArcMargin
        )
        val bottomArcPath = Path().apply {
          addArc(bottomArcRect, 145f, -110f)
        }

        val bottomTextPaint = Paint().apply {
          color = android.graphics.Color.parseColor("#D4AF37")
          textSize = w * 0.065f
          isAntiAlias = true
          typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
          letterSpacing = 0.25f
        }

        nativeCanvas.drawTextOnPath("MATRIMONY", bottomArcPath, 0f, 0f, bottomTextPaint)
      }
    }
  }
}
