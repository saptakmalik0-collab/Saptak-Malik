package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceBorder

@Composable
fun PaymentQrScannerCard(
    onScanOrPaySuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_pos"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            Brush.linearGradient(listOf(NeonViolet, LuxuryGold, CyberCyan))
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("payment_qr_scanner_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF2E1A5E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonViolet)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "VIP UNLOCK",
                            color = LuxuryGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Encrypted SSL",
                        color = Color(0xFF34D399),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stylized Payment QR Scanner Matrix Canvas
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0F0A1E))
                    .border(1.dp, ObsidianSurfaceBorder, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Outer Corner Brackets
                    val bracketLen = 30f
                    val strokeW = 4f
                    val cornerColor = CyberCyan

                    // Top Left
                    drawLine(cornerColor, Offset(16f, 16f), Offset(16f + bracketLen, 16f), strokeW)
                    drawLine(cornerColor, Offset(16f, 16f), Offset(16f, 16f + bracketLen), strokeW)

                    // Top Right
                    drawLine(cornerColor, Offset(w - 16f, 16f), Offset(w - 16f - bracketLen, 16f), strokeW)
                    drawLine(cornerColor, Offset(w - 16f, 16f), Offset(w - 16f, 16f + bracketLen), strokeW)

                    // Bottom Left
                    drawLine(cornerColor, Offset(16f, h - 16f), Offset(16f + bracketLen, h - 16f), strokeW)
                    drawLine(cornerColor, Offset(16f, h - 16f), Offset(16f, h - 16f - bracketLen), strokeW)

                    // Bottom Right
                    drawLine(cornerColor, Offset(w - 16f, h - 16f), Offset(w - 16f - bracketLen, h - 16f), strokeW)
                    drawLine(cornerColor, Offset(w - 16f, h - 16f), Offset(w - 16f, h - 16f - bracketLen), strokeW)

                    // QR Matrix Squares
                    val qrColor = Color(0xFFE2E8F0)
                    val qrBoxes = listOf(
                        // Top Left Finder
                        RectData(28f, 28f, 40f, 40f),
                        RectData(36f, 36f, 24f, 24f),
                        // Top Right Finder
                        RectData(w - 68f, 28f, 40f, 40f),
                        RectData(w - 60f, 36f, 24f, 24f),
                        // Bottom Left Finder
                        RectData(28f, h - 68f, 40f, 40f),
                        RectData(36f, h - 60f, 24f, 24f),
                        // Data Pattern Blocks
                        RectData(w * 0.45f, 32f, 16f, 16f),
                        RectData(w * 0.35f, 54f, 20f, 12f),
                        RectData(w * 0.55f, 54f, 16f, 20f),
                        RectData(w * 0.35f, h * 0.45f, 28f, 28f),
                        RectData(w * 0.55f, h * 0.45f, 24f, 18f),
                        RectData(w * 0.45f, h * 0.65f, 20f, 20f),
                        RectData(w - 64f, h - 64f, 32f, 32f),
                        RectData(w - 48f, h * 0.45f, 16f, 24f)
                    )

                    qrBoxes.forEach { box ->
                        drawRoundRect(
                            color = qrColor,
                            topLeft = Offset(box.x, box.y),
                            size = Size(box.w, box.h),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    // Central Trial AI Monogram Badge
                    drawCircle(
                        color = Color(0xFF7C3AED),
                        radius = 22f,
                        center = Offset(w / 2f, h / 2f)
                    )
                    drawCircle(
                        color = LuxuryGold,
                        radius = 8f,
                        center = Offset(w / 2f, h / 2f)
                    )

                    // Animated Glowing Laser Scan Beam
                    val laserPosY = h * laserY
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, CyberCyan, ElectricPink, Color.Transparent)
                        ),
                        start = Offset(16f, laserPosY),
                        end = Offset(w - 16f, laserPosY),
                        strokeWidth = 4f
                    )
                }

                // Center Icon Overlay
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan QR to subscribe",
                    tint = CyberCyan.copy(alpha = 0.8f),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Trial AI Premium",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$2 USD / Month",
                color = LuxuryGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Point camera to scan QR or tap below for instant verification",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Unlock Button
            Button(
                onClick = onScanOrPaySuccess,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonViolet
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("unlock_premium_pay_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unlock Premium — $2/mo",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class RectData(val x: Float, val y: Float, val w: Float, val h: Float)
