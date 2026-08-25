package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ThreeDAngle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanGlow
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianSurfaceBorder
import com.example.util.ImageUtils

enum class LightingPreset(val title: String, val color1: Color, val color2: Color) {
    STUDIO("Studio Spotlight", Color(0x44A78BFA), Color(0x00000000)),
    CYBERPUNK("Cyber Neon", Color(0x5506B6D4), Color(0x33F43F5E)),
    GOLDEN("Runway Gold", Color(0x55FBBF24), Color(0x22D97706)),
    MINIMAL("Neutral Daylight", Color(0x33FFFFFF), Color(0x00000000))
}

@Composable
fun Interactive3DViewer(
    angleImagesBase64: Map<String, String>,
    fallbackImageBase64: String,
    modifier: Modifier = Modifier
) {
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var isAutoSpinning by remember { mutableStateOf(false) }
    var currentLighting by remember { mutableStateOf(LightingPreset.STUDIO) }

    // Auto-spin animation
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val spinOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_value"
    )

    LaunchedEffect(isAutoSpinning, spinOffset) {
        if (isAutoSpinning) {
            rotationAngle = spinOffset
        }
    }

    val currentAngleEnum = ThreeDAngle.fromDegrees(rotationAngle)

    val currentBitmap: Bitmap? = remember(rotationAngle, angleImagesBase64, fallbackImageBase64) {
        val base64 = angleImagesBase64[currentAngleEnum.name] ?: fallbackImageBase64
        ImageUtils.base64ToBitmap(base64)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_3d_viewer")
    ) {
        // 3D Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF140D2B), Color(0xFF0A0517))
                    )
                )
                .border(1.dp, ObsidianSurfaceBorder, RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (!isAutoSpinning) {
                            rotationAngle = (rotationAngle - (pan.x * 0.5f)) % 360f
                            zoomScale = (zoomScale * zoom).coerceIn(0.8f, 2.2f)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        if (!isAutoSpinning) {
                            rotationAngle = (rotationAngle - (dragAmount.x * 0.8f)) % 360f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // 3D Grid Floor Perspective & Spotlight Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Ambient Lighting Halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(currentLighting.color1, currentLighting.color2, Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.4f),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width / 2f, size.height * 0.4f)
                )

                // 3D Turntable Pedestal Base
                val pedestalY = size.height * 0.88f
                val pedestalWidth = size.width * 0.75f
                val pedestalHeight = 45f

                drawOval(
                    brush = Brush.linearGradient(
                        listOf(Color(0x667C3AED), Color(0x3306B6D4))
                    ),
                    topLeft = Offset(size.width / 2f - pedestalWidth / 2f, pedestalY - pedestalHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(pedestalWidth, pedestalHeight)
                )

                // Turntable glowing rings
                drawOval(
                    color = CyberCyan.copy(alpha = 0.5f),
                    topLeft = Offset(size.width / 2f - pedestalWidth * 0.4f, pedestalY - pedestalHeight * 0.35f),
                    size = androidx.compose.ui.geometry.Size(pedestalWidth * 0.8f, pedestalHeight * 0.7f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
            }

            // Garment Model with 3D Rotation transform and Zoom
            if (currentBitmap != null) {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "3D Outfit Angle ${currentAngleEnum.title}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(zoomScale)
                        .graphicsLayer {
                            // Subtle 3D tilt
                            rotationY = ((rotationAngle % 60) - 30) * 0.15f
                        }
                )
            }

            // Top-Left Angle & Orbit Indicator Badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.RotateRight,
                            contentDescription = "3D Orbit",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${currentAngleEnum.title} (${((rotationAngle % 360 + 360) % 360).toInt()}°)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Top-Right Interactive Actions (Auto-Spin & Reset Zoom)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Auto-spin toggle
                Surface(
                    shape = CircleShape,
                    color = if (isAutoSpinning) NeonViolet else Color.Black.copy(alpha = 0.75f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isAutoSpinning) CyberCyan else Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.clickable { isAutoSpinning = !isAutoSpinning }
                ) {
                    Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isAutoSpinning) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isAutoSpinning) "Stop 3D turntable" else "Start 3D auto turntable",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Reset View
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.75f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.clickable {
                        rotationAngle = 0f
                        zoomScale = 1f
                        isAutoSpinning = false
                    }
                ) {
                    Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset 3D camera",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom Drag Tip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "👈 Drag left/right to rotate in 360° 👉",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Preset Angle Selectors
        Text(
            text = "Camera Angle Presets",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(ThreeDAngle.values()) { angle ->
                val isSelected = currentAngleEnum == angle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) NeonViolet.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) NeonViolet else ObsidianSurfaceBorder
                    ),
                    modifier = Modifier
                        .clickable {
                            isAutoSpinning = false
                            rotationAngle = angle.degrees.toFloat()
                        }
                        .testTag("angle_chip_${angle.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = angle.title,
                            color = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Lighting Atmosphere Selection
        Text(
            text = "Studio Lighting Environment",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(LightingPreset.values()) { preset ->
                val isSelected = currentLighting == preset
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color(0xFF2E1A5E) else MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) LuxuryGold else ObsidianSurfaceBorder
                    ),
                    modifier = Modifier.clickable { currentLighting = preset }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = if (isSelected) LuxuryGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = preset.title,
                            color = if (isSelected) LuxuryGold else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Zoom Slider
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ZoomOut,
                contentDescription = "Zoom out",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Slider(
                value = zoomScale,
                onValueChange = { zoomScale = it },
                valueRange = 0.8f..2.2f,
                colors = SliderDefaults.colors(
                    thumbColor = NeonViolet,
                    activeTrackColor = CyberCyan,
                    inactiveTrackColor = ObsidianSurfaceBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
            Icon(
                imageVector = Icons.Default.ZoomIn,
                contentDescription = "Zoom in",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
