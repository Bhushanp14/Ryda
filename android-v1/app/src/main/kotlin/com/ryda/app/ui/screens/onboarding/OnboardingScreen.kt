package com.ryda.app.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryda.app.data.repository.RydaRepository
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    repository: RydaRepository,
    onOnboardingCompleted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 5

    // Onboarding form state
    var displayName by remember { mutableStateOf("John Doe") }
    var city by remember { mutableStateOf("Mumbai, MH") }
    var bio by remember { mutableStateOf("Weekend ghats & dawn highway runs") }

    // Age 18+ eligibility declaration (Mandatory, default checked in design)
    var ageConfirmed by remember { mutableStateOf(true) }

    // Motorcycle state
    var bikeBrand by remember { mutableStateOf("Yezdi") }
    var bikeModel by remember { mutableStateOf("Roadster") }
    var bikeVariant by remember { mutableStateOf("Inferno Red") }
    var bikeYear by remember { mutableStateOf("2024") }
    var bikeCc by remember { mutableStateOf("334") }
    var bikeNickname by remember { mutableStateOf("Ghats Runner") }

    // Terms & Privacy acceptance (Mandatory, default checked)
    var termsAccepted by remember { mutableStateOf(true) }

    // Marketing opt-in (Optional, default false)
    var marketingOptIn by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun handleNext() {
        when (step) {
            1 -> {
                if (displayName.isBlank()) {
                    displayName = "Ryda Rider"
                }
                step = 2
            }
            2 -> {
                if (!ageConfirmed) {
                    errorMsg = "RYDA is strictly for licensed riders aged 18 and older."
                    return
                }
                errorMsg = null
                step = 3
            }
            3 -> {
                errorMsg = null
                step = 4
            }
            4 -> {
                if (!termsAccepted) {
                    errorMsg = "You must accept the Data Privacy Notice to complete onboarding."
                    return
                }
                errorMsg = null
                isLoading = true

                scope.launch {
                    try {
                        val success = repository.submitOnboarding(
                            displayName = displayName.trim(),
                            bio = bio.trim(),
                            city = city.trim(),
                            ageConfirmed = ageConfirmed,
                            termsVersion = "1.0",
                            privacyVersion = "1.0",
                            marketingOptIn = marketingOptIn
                        )

                        if (bikeBrand.isNotBlank() && bikeModel.isNotBlank()) {
                            repository.addMotorcycle(
                                com.ryda.app.core.models.Motorcycle(
                                    brand = bikeBrand.trim(),
                                    model = bikeModel.trim(),
                                    variant = bikeVariant.trim(),
                                    year = bikeYear.toIntOrNull() ?: 2024,
                                    engineCc = bikeCc.toIntOrNull() ?: 334,
                                    nickname = bikeNickname.trim(),
                                    isPrimary = true
                                )
                            )
                        }

                        isLoading = false
                        if (success) {
                            step = 5
                        } else {
                            errorMsg = "Failed to sync onboarding with server. Please check connection."
                        }
                    } catch (e: Exception) {
                        isLoading = false
                        errorMsg = "Onboarding error: ${e.message}"
                    }
                }
            }
            5 -> {
                onOnboardingCompleted()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ===================================================================
            // TOP PROGRESS BAR + STEP INDICATOR
            // ===================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AsphaltBlack)
                    .border(1.dp, BorderSubtle)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Progress Bar
                LinearProgressIndicator(
                    progress = { step.toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = SafetyAmber,
                    trackColor = SurfaceCard
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step in 2..4) {
                        IconButton(
                            onClick = { step--; errorMsg = null },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    } else {
                        Spacer(modifier = Modifier.size(32.dp))
                    }

                    Text(
                        text = "STEP $step OF $totalSteps",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    if (step == 3) {
                        TextButton(onClick = { step = 4 }) {
                            Text("Skip", color = TextSecondary, fontSize = 12.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.size(32.dp))
                    }
                }

                // Step Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 1..totalSteps) {
                        val isCurrent = i == step
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isCurrent) SafetyAmber else CarbonDark)
                                .clickable { if (i < step) step = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$i",
                                color = if (isCurrent) AsphaltBlack else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ===================================================================
            // STEP CONTENT (Vertical Scrollable)
            // ===================================================================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (step) {
                    // STEP 1: RIDER CARD PROFILE
                    1 -> {
                        Surface(
                            color = CarbonDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("LIVE RIDER CARD • PREFILLED", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(SafetyAmber),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(displayName.take(1).uppercase(), color = AsphaltBlack, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(displayName.ifBlank { "John Doe" }, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(city.ifBlank { "Mumbai, MH" }, color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(bio.ifBlank { "Weekend ghats & dawn highway runs" }, color = TextSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        Text("Set up your rider card", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it; errorMsg = null },
                            label = { Text("Display Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = onboardingFieldColors()
                        )

                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it; errorMsg = null },
                            label = { Text("City / Region") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = onboardingFieldColors()
                        )

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it; errorMsg = null },
                            label = { Text("Bio (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = onboardingFieldColors()
                        )
                    }

                    // STEP 2: AGE CHECK (18+)
                    2 -> {
                        Surface(
                            color = CarbonDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("18+ ONLY", color = SafetyAmber, fontSize = 28.sp, fontWeight = FontWeight.Black)
                                    Text("RYDA rider policy requires riders to be 18 or older.", color = TextSecondary, fontSize = 12.sp)
                                }
                                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = SafetyAmber, modifier = Modifier.size(40.dp))
                            }
                        }

                        Text("Confirm you are 18 or older", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Checkbox(
                                    checked = ageConfirmed,
                                    onCheckedChange = { ageConfirmed = it; errorMsg = null },
                                    colors = CheckboxDefaults.colors(checkedColor = SafetyAmber, uncheckedColor = TextSecondary)
                                )
                                Text(
                                    text = "I confirm that I am 18 years of age or older, per RYDA's rider policy.",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        if (!ageConfirmed) {
                            Surface(
                                color = CrimsonRed.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CrimsonRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("RYDA is for licensed riders, 18+.", color = CrimsonRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Come back when you're ready.", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // STEP 3: DIGITAL GARAGE
                    3 -> {
                        Surface(
                            color = CarbonDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("PRIMARY MOTORCYCLE (ADD MORE LATER)", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("$bikeBrand $bikeModel", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text("$bikeVariant • $bikeYear • $bikeCc cc", color = SafetyAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        if (bikeNickname.isNotBlank()) {
                                            Text("Nickname: $bikeNickname", color = TextSecondary, fontSize = 11.sp)
                                        }
                                    }
                                    Icon(imageVector = Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null, tint = SafetyAmber, modifier = Modifier.size(36.dp))
                                }
                            }
                        }

                        Text("Add your first bike", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = bikeBrand,
                                onValueChange = { bikeBrand = it },
                                label = { Text("Brand") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = onboardingFieldColors()
                            )
                            OutlinedTextField(
                                value = bikeModel,
                                onValueChange = { bikeModel = it },
                                label = { Text("Model") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = onboardingFieldColors()
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = bikeVariant,
                                onValueChange = { bikeVariant = it },
                                label = { Text("Colour") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = onboardingFieldColors()
                            )
                            OutlinedTextField(
                                value = bikeYear,
                                onValueChange = { bikeYear = it },
                                label = { Text("Year") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = onboardingFieldColors()
                            )
                            OutlinedTextField(
                                value = bikeCc,
                                onValueChange = { bikeCc = it },
                                label = { Text("Engine CC") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = onboardingFieldColors()
                            )
                        }

                        OutlinedTextField(
                            value = bikeNickname,
                            onValueChange = { bikeNickname = it },
                            label = { Text("Nickname (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = onboardingFieldColors()
                        )
                    }

                    // STEP 4: PRIVACY & EMAIL UPDATES
                    4 -> {
                        Surface(
                            color = CarbonDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = HighVisLime, modifier = Modifier.size(16.dp))
                                    Text("PRIVATE BY DEFAULT • 500m TRIM", color = HighVisLime, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    "Every ride starts private. Home & garage start/end pins are automatically trimmed before any share.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Text("Privacy & ride updates", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                        Surface(color = SurfaceCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it; errorMsg = null }, colors = CheckboxDefaults.colors(checkedColor = SafetyAmber))
                                Column {
                                    Text("Required • Data Privacy Notice", color = SafetyAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("I agree to RYDA storing my ride GPS logs and profile under the Privacy Policy.", color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }

                        Surface(color = SurfaceCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BorderSubtle)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Checkbox(checked = marketingOptIn, onCheckedChange = { marketingOptIn = it }, colors = CheckboxDefaults.colors(checkedColor = SafetyAmber))
                                Column {
                                    Text("Optional • Email Digest", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("Send me weekend ghats weather & route notes (unticked by default).", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // STEP 5: DONE ("You're on the grid")
                    5 -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = HighVisLime, modifier = Modifier.size(40.dp))
                            Column {
                                Text("You're on the grid.", fontSize = 24.sp, fontWeight = FontWeight.Black, color = TextPrimary)
                                Text("Your rider profile and garage are ready.", fontSize = 13.sp, color = TextSecondary)
                            }
                        }

                        Surface(
                            color = CarbonDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(SafetyAmber), contentAlignment = Alignment.Center) {
                                        Text(displayName.take(1).uppercase(), color = AsphaltBlack, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                    }
                                    Column {
                                        Text(displayName.ifBlank { "Rider" }, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text("${city.ifBlank { "India" }} • 18+ Verified", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                HorizontalDivider(color = BorderSubtle)

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("GARAGE", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("$bikeBrand $bikeModel", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("DEFAULT", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("Private + Trim", color = HighVisLime, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // CTA Button
                Button(
                    onClick = { handleNext() },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AsphaltBlack)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (step) {
                                    1 -> "SAVE RIDER CARD"
                                    2 -> "CONFIRM & CONTINUE"
                                    3 -> "SAVE BIKE TO GARAGE"
                                    4 -> "FINISH SETUP"
                                    else -> "LETS RIDE"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (step < 5) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun onboardingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = SafetyAmber,
    unfocusedBorderColor = BorderSubtle,
    focusedLabelColor = SafetyAmber,
    unfocusedLabelColor = TextSecondary,
    cursorColor = SafetyAmber
)
