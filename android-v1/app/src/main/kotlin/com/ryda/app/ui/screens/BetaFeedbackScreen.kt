package com.ryda.app.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryda.app.data.repository.RydaRepository
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun BetaFeedbackScreen(
    repository: RydaRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var feedbackType by remember { mutableStateOf("REVIEW") } // "BUG_REPORT", "SUGGESTION", "REVIEW", "GENERAL"
    var severity by remember { mutableStateOf("MEDIUM") } // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    var rating by remember { mutableIntStateOf(5) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val deviceInfo = remember {
        "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})"
    }

    val typeOptions = listOf(
        "REVIEW" to "App Review",
        "BUG_REPORT" to "Bug Report",
        "SUGGESTION" to "Feature Suggestion",
        "GENERAL" to "General"
    )

    fun submitFeedback() {
        if (title.isBlank() || description.isBlank()) {
            errorMessage = "Please enter both a title and description."
            return
        }
        isSubmitting = true
        errorMessage = null

        scope.launch {
            val success = repository.submitBetaFeedback(
                feedbackType = feedbackType,
                severity = severity,
                title = title.trim(),
                description = description.trim(),
                rating = rating,
                deviceInfo = deviceInfo
            )
            isSubmitting = false
            if (success) {
                showSuccessDialog = true
            } else {
                errorMessage = "Failed to submit feedback. Saved locally or please try again."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "BETA SUPPORT & FEEDBACK",
                    color = SafetyAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Tester Reviews & Bug Reports",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auto-Captured Device Info Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.BugReport,
                    contentDescription = null,
                    tint = SafetyAmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Auto-Captured Device Specs", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(deviceInfo, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Feedback Type Selector Chips
        Text("SELECT FEEDBACK TYPE", color = SafetyAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(typeOptions) { (key, label) ->
                val isSelected = key == feedbackType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) SafetyAmber else CarbonDark)
                        .border(1.dp, if (isSelected) SafetyAmber else BorderSubtle, RoundedCornerShape(20.dp))
                        .clickable { feedbackType = key }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) AsphaltBlack else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Star Rating (1 to 5 Stars)
        Text("YOUR RATING", color = SafetyAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..5) {
                val isFilled = i <= rating
                IconButton(
                    onClick = { rating = i },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarOutline,
                        contentDescription = "$i Stars",
                        tint = if (isFilled) SafetyAmber else TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Severity Selector (shown for Bug Reports)
        if (feedbackType == "BUG_REPORT") {
            Spacer(modifier = Modifier.height(16.dp))
            Text("BUG SEVERITY", color = SafetyAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { sev ->
                    val isSelected = sev == severity
                    val badgeColor = when (sev) {
                        "CRITICAL", "HIGH" -> CrimsonRed
                        "MEDIUM" -> SafetyAmber
                        else -> ForestGreen
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) badgeColor.copy(alpha = 0.2f) else SurfaceCard)
                            .border(1.dp, if (isSelected) badgeColor else BorderSubtle, RoundedCornerShape(8.dp))
                            .clickable { severity = sev }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(sev, color = if (isSelected) badgeColor else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; errorMessage = null },
            label = { Text("Title / Summary") },
            placeholder = { Text("e.g. Great ride tracking, GPS lock is super fast!") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Description Input
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; errorMessage = null },
            label = { Text("Detailed Review / Bug Description") },
            placeholder = { Text("Share your thoughts, suggestions or bug reproduction steps...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )

        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Submit Button
        Button(
            onClick = { submitFeedback() },
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AsphaltBlack)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SUBMIT BETA FEEDBACK", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Success Confirmation Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onBackClick()
            },
            containerColor = CarbonDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Thank You, Tester!", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    "Your feedback and device diagnostics have been successfully transmitted to the RYDA engineering team.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
