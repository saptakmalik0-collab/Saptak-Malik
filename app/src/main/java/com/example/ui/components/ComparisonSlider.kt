package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianSurfaceBorder
import com.example.util.ImageUtils
import kotlin.math.roundToInt

@Composable
fun ComparisonSlider(
    originalBase64: String,
    resultBase64: String,
    modifier: Modifier = Modifier
) {
    val originalBmp: Bitmap? = remember(originalBase64) { ImageUtils.base64ToBitmap(originalBase64) }
    val resultBmp: Bitmap? = remember(resultBase64) { ImageUtils.base64ToBitmap(resultBase64) }

    var sliderPosition by remember { mutableFloatStateOf(0.5f) }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("comparison_slider_container")
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight

        if (originalBmp != null && resultBmp != null) {
            // Layer 1: AI Generated Result (Underneath / Right side)
            Image(
                bitmap = resultBmp.asImageBitmap(),
                contentDescription = "Trial AI virtual try-on result",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Layer 2: Original Image (Clipped to left side of slider)
            Image(
                bitmap = originalBmp.asImageBitmap(),
                contentDescription = "Original photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        clipRect(
                            left = 0f,
                            top = 0f,
                            right = size.width * sliderPosition,
                            bottom = size.height
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )

            // Draggable Divider Line & Handle
            val handleOffsetPx = (constraints.maxWidth * sliderPosition).roundToInt()

            // Vertical Divider line
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val x = size.width * sliderPosition
                        drawLine(
                            color = Color.White,
                            start = androidx.compose.ui.geometry.Offset(x, 0f),
                            end = androidx.compose.ui.geometry.Offset(x, size.height),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
            )

            // Touch Drag Handle
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = handleOffsetPx - 24.dp.roundToPx(), y = (constraints.maxHeight / 2) - 24.dp.roundToPx()) }
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(NeonViolet, CyberCyan)
                        )
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val newPos = (sliderPosition + (dragAmount.x / size.width)).coerceIn(0.05f, 0.95f)
                            sliderPosition = newPos
                        }
                    }
                    .testTag("slider_drag_handle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Drag to compare before and after",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Top Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "Original",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E1038).copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonViolet)
                ) {
                    Text(
                        text = "✨ AI Try-On",
                        color = CyberCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
