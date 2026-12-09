package com.ryda.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryda.app.ui.theme.*

data class SpotlightStep(
    val title: String,
    val description: String,
    val targetRect: Rect,
    val isTopArrow: Boolean = false
)

@Composable
fun HomeScreenSpotlightWalkthrough(
    startRideBounds: Rect,
    odometerBounds: Rect,
    garageBounds: Rect,
    headerIconsBounds: Rect,
    onFinishWalkthrough: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }

    val steps = listOf(
        SpotlightStep(
            title = "1. Start Ride & Recording",
            description = "Tap 'START RIDE' whenever you hit the road. RYDA securely records every meter in the background even with your screen off.",
            targetRect = startRideBounds,
            isTopArrow = false
        ),
        SpotlightStep(
            title = "2. Telemetry Odometer",
            description = "Track your lifetime mileage, total completed rides, top speed, and moving time at a glance.",
            targetRect = odometerBounds,
            isTopArrow = false
        ),
        SpotlightStep(
            title = "3. Digital Garage",
            description = "Tap 'Garage' or the bike selector pill to manage your motorcycles and assign your primary ride.",
            targetRect = garageBounds,
            isTopArrow = true
        ),
        SpotlightStep(
            title = "4. Help Centre & Notifications",
            description = "Tap the '?' Help icon anytime for offline FAQs, or check the notification bell for club updates.",
            targetRect = headerIconsBounds,
            isTopArrow = true
        )
    )

    val currentStep = steps[stepIndex]
    val activeRect = currentStep.targetRect

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(alpha = 0.99f)
            .clickable(enabled = false) {}
    ) {
        // Spotlight Canvas Overlay (Dimmed background + punched-out spotlight hole)
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. Draw dimmed semi-transparent background
            drawRect(color = Color.Black.copy(alpha = 0.82f))

            if (activeRect != Rect.Zero && activeRect.width > 0 && activeRect.height > 0) {
                val padding = 8.dp.toPx()
                val topLeft = Offset(activeRect.left - padding, activeRect.top - padding)
                val size = Size(activeRect.width + (padding * 2), activeRect.height + (padding * 2))

                // 2. Punch out clear spotlight hole through the overlay
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                // 3. Draw vibrant orange spotlight outline ring
                drawRoundRect(
                    color = SafetyAmber,
                    topLeft = topLeft,
                    size = size,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )

                // 4. Draw Orange Arrow pointing to the highlighted element
                val arrowHeadY = if (currentStep.isTopArrow) activeRect.bottom + padding + 12.dp.toPx() else activeRect.top - padding - 12.dp.toPx()
                val arrowBaseY = if (currentStep.isTopArrow) arrowHeadY + 24.dp.toPx() else arrowHeadY - 24.dp.toPx()
                val centerX = activeRect.center.x

                val arrowPath = Path().apply {
                    moveTo(centerX, arrowHeadY)
                    lineTo(centerX - 12.dp.toPx(), arrowBaseY)
                    lineTo(centerX + 12.dp.toPx(), arrowBaseY)
                    close()
                }
                drawPath(path = arrowPath, color = SafetyAmber)
            }
        }

        // Explanation Tooltip Card Positioned at Top or Bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(if (currentStep.isTopArrow) Alignment.BottomCenter else Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CarbonDark)
                .border(2.dp, SafetyAmber, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "WALKTHROUGH ${stepIndex + 1} OF ${steps.size}",
                        color = SafetyAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                TextButton(onClick = onFinishWalkthrough) {
                    Text("Skip", color = OnSurfaceMuted, fontSize = 12.sp)
                }
            }

            Text(
                text = currentStep.title,
                color = OnSurfacePrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = currentStep.description,
                color = OnSurfaceMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = { stepIndex-- },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceMuted),
                        border = BorderStroke(1.dp, SurfaceCard)
                    ) {
                        Text("Previous", fontSize = 13.sp)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (stepIndex < steps.size - 1) {
                            stepIndex++
                        } else {
                            onFinishWalkthrough()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (stepIndex == steps.size - 1) "Got It" else "Next",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        if (stepIndex < steps.size - 1) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}
