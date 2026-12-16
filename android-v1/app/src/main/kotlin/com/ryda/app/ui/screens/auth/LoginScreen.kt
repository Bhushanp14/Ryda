package com.ryda.app.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ryda.app.R
import com.ryda.app.core.auth.AuthRepository
import com.ryda.app.core.auth.AuthResult
import com.ryda.app.ui.theme.AsphaltBlack
import com.ryda.app.ui.theme.CarbonDark
import com.ryda.app.ui.theme.CrimsonRed
import com.ryda.app.ui.theme.ElectricCyan
import com.ryda.app.ui.theme.HighVisLime
import com.ryda.app.ui.theme.SafetyAmber
import com.ryda.app.ui.theme.SurfaceCard
import com.ryda.app.ui.theme.SurfaceElevated
import com.ryda.app.ui.theme.TextPrimary
import com.ryda.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val StitchOutline = Color(0xFF2A2E38)
private val StitchMutedText = Color(0xFFA8B0C0)
private val StitchTertiaryContainer = Color(0xFF283500)
private val StitchOnTertiaryContainer = Color(0xFFDAFF6E)
private val StitchErrorContainer = Color(0xFF410002)
private val StitchOnErrorContainer = Color(0xFFFFDAD6)
private val StitchPrimaryContainer = Color(0xFF39160A)
private val StitchOnPrimaryContainer = Color(0xFFFFB59D)
private val StitchSecondaryContainer = Color(0xFF00363D)
private val StitchOnSecondaryContainer = Color(0xFF9CF0FF)

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onSkipOffline: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current

    var slideIndex by remember { mutableIntStateOf(0) }
    val slideLabels = remember { listOf("Offline GPS", "Telemetry", "Club Pack", "Share Studio") }

    var showEmailSheet by remember { mutableStateOf(false) }
    var emailSheetMode by remember { mutableStateOf("signin") } // "signin" | "create"
    var showOfflineSheet by remember { mutableStateOf(false) }
    var showForgotPasswordSheet by remember { mutableStateOf(false) }

    var emailOrUsername by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var resetEmail by remember { mutableStateOf("") }
    var resetTokenCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var resetSuccessMsg by remember { mutableStateOf<String?>(null) }

    val webClientId = "250271639287-690qh44bscfsb60damujf65jd1irm2vt.apps.googleusercontent.com"

    val googleIdOption = remember {
        GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()
    }

    val credentialRequest = remember {
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    val signInWithGoogleOption = remember {
        GetSignInWithGoogleOption.Builder(webClientId)
            .build()
    }

    val fallbackCredentialRequest = remember {
        GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()
    }

    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Auto-advancing showcase timer (4.2s, resets when user taps a dot)
    LaunchedEffect(slideIndex) {
        delay(4200)
        slideIndex = (slideIndex + 1) % 4
    }

    fun doGoogleSignIn() {
        isLoading = true
        errorMsg = null
        scope.launch {
            try {
                val result = try {
                    credentialManager.getCredential(context = context, request = credentialRequest)
                } catch (_: NoCredentialException) {
                    credentialManager.getCredential(context = context, request = fallbackCredentialRequest)
                }
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                val idToken = googleIdTokenCredential.idToken
                when (val res = authRepository.googleAuth(idToken)) {
                    is AuthResult.Success -> onLoginSuccess()
                    is AuthResult.Error -> {
                        errorMsg = res.message
                        isLoading = false
                    }
                }
            } catch (_: GetCredentialCancellationException) {
                isLoading = false
            } catch (e: Exception) {
                errorMsg = "Google Sign-In error: ${e.message}"
                isLoading = false
            }
        }
    }

    fun doEmailAuth() {
        if (emailOrUsername.isBlank() || password.isBlank()) {
            errorMsg = "Please fill in all fields"
            return
        }
        isLoading = true
        errorMsg = null
        scope.launch {
            if (emailSheetMode == "create") {
                when (val result = authRepository.register(emailOrUsername.trim(), registerEmail.trim(), password)) {
                    is AuthResult.Success -> {
                        showEmailSheet = false
                        onLoginSuccess()
                    }
                    is AuthResult.Error -> {
                        errorMsg = result.message
                        isLoading = false
                    }
                }
            } else {
                when (val result = authRepository.login(emailOrUsername.trim(), password)) {
                    is AuthResult.Success -> {
                        showEmailSheet = false
                        onLoginSuccess()
                    }
                    is AuthResult.Error -> {
                        errorMsg = result.message
                        isLoading = false
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ===================================================================
            // TOP SHOWCASE (Flexible stage, vertically centered card, zero dead gap)
            // ===================================================================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(CarbonDark)
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SafetyAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = com.ryda.app.R.drawable.ic_launcher_foreground),
                                contentDescription = "RYDA App Icon",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(1.85f)
                            )
                        }
                        Text(
                            text = "RYDA",
                            color = StitchMutedText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Surface(
                        color = SurfaceCard,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, StitchOutline)
                    ) {
                        Text(
                            text = slideLabels[slideIndex],
                            color = ElectricCyan,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Centered Slide Card Stage (natural height, never stretched with empty space)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = slideIndex,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith
                                fadeOut(animationSpec = tween(150))
                        },
                        label = "showcaseSlide"
                    ) { targetSlide ->
                        when (targetSlide) {
                            0 -> ShowCaseSlide1()
                            1 -> ShowCaseSlide2()
                            2 -> ShowCaseSlide3()
                            else -> ShowCaseSlide4()
                        }
                    }
                }

                // Animated Dot Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val isSelected = idx == slideIndex
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 24.dp else 8.dp,
                            animationSpec = tween(150),
                            label = "dotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) SafetyAmber else StitchOutline,
                            animationSpec = tween(150),
                            label = "dotColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                                .clickable { slideIndex = idx }
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = StitchOutline)

            // ===================================================================
            // BOTTOM ACTION CARD (Compact wrap-content, exact Stitch order)
            // ===================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!showEmailSheet && !showForgotPasswordSheet && errorMsg != null) {
                    Text(
                        text = errorMsg ?: "",
                        color = CrimsonRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    )
                }

                // 1. Continue with Google (Primary 56dp, rounded-lg 16dp)
                Button(
                    onClick = { doGoogleSignIn() },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SafetyAmber,
                        contentColor = AsphaltBlack
                    )
                ) {
                    if (isLoading && !showEmailSheet && !showForgotPasswordSheet) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = AsphaltBlack
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_google_logo),
                                contentDescription = null,
                                tint = AsphaltBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "CONTINUE WITH GOOGLE",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.75.sp
                            )
                        }
                    }
                }

                // 2. Sign in with email (Secondary 56dp)
                OutlinedButton(
                    onClick = {
                        emailSheetMode = "signin"
                        errorMsg = null
                        showEmailSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary
                    ),
                    border = BorderStroke(1.dp, StitchOutline)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mail,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "SIGN IN WITH EMAIL",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.75.sp
                        )
                    }
                }

                // 3. "New here? Create account"
                TextButton(
                    onClick = {
                        emailSheetMode = "create"
                        errorMsg = null
                        showEmailSheet = true
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "New here? Create account",
                        color = StitchMutedText,
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.Underline
                    )
                }

                // 4. "Continue offline" (Quietest ghost action)
                TextButton(
                    onClick = { showOfflineSheet = true },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Continue offline",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // ===================================================================
        // GUEST MODE OFFLINE EXPLAINER SHEET
        // ===================================================================
        if (showOfflineSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack.copy(alpha = 0.8f))
                    .clickable { showOfflineSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                        .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {}
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(StitchSecondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = StitchOnSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceElevated)
                                .clickable { showOfflineSheet = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Your rides stay on this phone until you sign in",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Guest mode lets you record offline GPS telemetry right away and skips garage and age setup. When you sign in later to join clubs or leaderboards, your local rides attach to your account automatically.",
                            color = StitchMutedText,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }

                    Button(
                        onClick = {
                            showOfflineSheet = false
                            onSkipOffline()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyAmber,
                            contentColor = AsphaltBlack
                        )
                    ) {
                        Text(
                            text = "CONTINUE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.75.sp
                        )
                    }
                }
            }
        }

        // ===================================================================
        // EMAIL / USERNAME SIGN-IN & CREATE ACCOUNT SHEET
        // ===================================================================
        if (showEmailSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack.copy(alpha = 0.8f))
                    .clickable { showEmailSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                        .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {}
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (emailSheetMode == "create") "Create rider account" else "Sign in with email",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceElevated)
                                .clickable { showEmailSheet = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "USERNAME",
                                color = StitchMutedText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = emailOrUsername,
                                onValueChange = { emailOrUsername = it; errorMsg = null },
                                placeholder = { Text("e.g. john_rider", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                colors = rydaAuthFieldColors()
                            )
                        }

                        if (emailSheetMode == "create") {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "EMAIL ADDRESS (OPTIONAL)",
                                    color = StitchMutedText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedTextField(
                                    value = registerEmail,
                                    onValueChange = { registerEmail = it; errorMsg = null },
                                    placeholder = { Text("rider@example.in", color = TextSecondary) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    colors = rydaAuthFieldColors()
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PASSWORD",
                                    color = StitchMutedText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (emailSheetMode == "signin") {
                                    Text(
                                        text = "Forgot password?",
                                        color = ElectricCyan,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            resetEmail = emailOrUsername
                                            errorMsg = null
                                            resetSuccessMsg = null
                                            showForgotPasswordSheet = true
                                        }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; errorMsg = null },
                                placeholder = { Text("Enter password", color = TextSecondary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); doEmailAuth() }),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = StitchMutedText
                                        )
                                    }
                                },
                                colors = rydaAuthFieldColors()
                            )
                        }
                    }

                    errorMsg?.let {
                        Text(it, color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { doEmailAuth() },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyAmber,
                            contentColor = AsphaltBlack
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = AsphaltBlack
                            )
                        } else {
                            Text(
                                text = if (emailSheetMode == "create") "CREATE ACCOUNT" else "SIGN IN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 0.75.sp
                            )
                        }
                    }
                }
            }
        }

        // ===================================================================
        // FORGOT PASSWORD / RESET SHEET
        // ===================================================================
        if (showForgotPasswordSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack.copy(alpha = 0.8f))
                    .clickable { showForgotPasswordSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                        .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {}
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reset Password",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceElevated)
                                .clickable { showForgotPasswordSheet = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it; errorMsg = null; resetSuccessMsg = null },
                        label = { Text("Registered Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = rydaAuthFieldColors()
                    )

                    Button(
                        onClick = {
                            if (resetEmail.isBlank()) {
                                errorMsg = "Please enter your registered email"
                                return@Button
                            }
                            isLoading = true
                            errorMsg = null
                            scope.launch {
                                when (val res = authRepository.requestPasswordReset(resetEmail.trim())) {
                                    is AuthResult.Success -> {
                                        resetSuccessMsg = res.username
                                        isLoading = false
                                    }
                                    is AuthResult.Error -> {
                                        errorMsg = res.message
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceElevated,
                            contentColor = SafetyAmber
                        )
                    ) {
                        Text("Send Password Reset Link", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(color = StitchOutline)

                    Text(
                        text = "ENTER RESET CODE & NEW PASSWORD",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = resetTokenCode,
                        onValueChange = { resetTokenCode = it; errorMsg = null },
                        label = { Text("Reset Code / Token") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = rydaAuthFieldColors()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it; errorMsg = null },
                        label = { Text("New Password (min 8 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        colors = rydaAuthFieldColors()
                    )

                    resetSuccessMsg?.let {
                        Text(it, color = HighVisLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    errorMsg?.let {
                        Text(it, color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (resetTokenCode.isBlank() || newPassword.length < 8) {
                                errorMsg = "Enter valid reset token code and new password (min 8 chars)"
                                return@Button
                            }
                            isLoading = true
                            errorMsg = null
                            scope.launch {
                                when (val res = authRepository.confirmPasswordReset(resetTokenCode.trim(), newPassword)) {
                                    is AuthResult.Success -> {
                                        resetSuccessMsg = res.username
                                        isLoading = false
                                        delay(1500)
                                        showForgotPasswordSheet = false
                                    }
                                    is AuthResult.Error -> {
                                        errorMsg = res.message
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyAmber,
                            contentColor = AsphaltBlack
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = AsphaltBlack
                            )
                        } else {
                            Text(
                                text = "SET NEW PASSWORD",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 0.75.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ===================================================================
// SHOWCASE SLIDE COMPONENTS (MATCHING STITCH CODE.HTML)
// ===================================================================

@Composable
private fun ShowCaseSlide1() {
    val infiniteTransition = rememberInfiniteTransition(label = "slide1")
    val routeProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "routeDraw"
    )
    val signalBarAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "signalDrop"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard)
            .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Inner Telemetry Stage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CarbonDark)
                .border(1.dp, StitchOutline, RoundedCornerShape(16.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Status row: LOGGING OFFLINE + 0 BARS animated signal bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = StitchTertiaryContainer,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(HighVisLime)
                        )
                        Text(
                            text = "LOGGING OFFLINE",
                            color = StitchOnTertiaryContainer,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = StitchErrorContainer,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(CrimsonRed.copy(alpha = signalBarAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(11.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(CrimsonRed.copy(alpha = signalBarAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(StitchOutline.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "0 BARS",
                            color = StitchOnErrorContainer,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Route Keeps Drawing Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard)
                    .border(1.dp, StitchOutline, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val start = Offset(w * 0.06f, h * 0.80f)
                    val end = Offset(w * 0.94f, h * 0.16f)
                    val fullPath = Path().apply {
                        moveTo(start.x, start.y)
                        cubicTo(w * 0.19f, h * 0.72f, w * 0.23f, h * 0.30f, w * 0.37f, h * 0.37f)
                        cubicTo(w * 0.51f, h * 0.43f, w * 0.58f, h * 0.78f, w * 0.73f, h * 0.52f)
                        cubicTo(w * 0.82f, h * 0.36f, w * 0.88f, h * 0.20f, end.x, end.y)
                    }

                    // Track under-stroke
                    drawPath(
                        path = fullPath,
                        color = StitchOutline,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Progressive animated route draw
                    val animatedPath = Path()
                    val pm = PathMeasure()
                    pm.setPath(fullPath, false)
                    val drawProgress = (routeProgress / 0.75f).coerceIn(0f, 1f)
                    pm.getSegment(0f, pm.length * drawProgress, animatedPath, true)
                    drawPath(
                        path = animatedPath,
                        color = ElectricCyan,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    drawCircle(color = HighVisLime, radius = 4.5.dp.toPx(), center = start)
                    drawCircle(color = SafetyAmber, radius = 5.5.dp.toPx(), center = end)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tamhini Ghat · No Tower",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "68.4 km",
                        color = ElectricCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom 2-column metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "MOVING TIME",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "01:14:22",
                        color = HighVisLime,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "CACHE",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Local Safe",
                        color = TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Zero signal. Zero dropped kilometres.",
                color = TextPrimary,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Built for ghats and passes where cell bars vanish.",
                color = StitchMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun ShowCaseSlide2() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard)
            .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CarbonDark)
                .border(1.dp, StitchOutline, RoundedCornerShape(16.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sahyadri Sunday Run",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Mumbai → Lonavala · 142 km",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(color = StitchPrimaryContainer, shape = CircleShape) {
                    Text(
                        text = "Verified",
                        color = StitchOnPrimaryContainer,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Text("DIST", color = StitchMutedText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("142.4", color = SafetyAmber, fontFamily = FontFamily.Monospace, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Text("ELEV", color = StitchMutedText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("+920m", color = ElectricCyan, fontFamily = FontFamily.Monospace, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Text("PACE", color = StitchMutedText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("48.9", color = TextPrimary, fontFamily = FontFamily.Monospace, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Pace & Elevation Dual-Polyline Chart
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard)
                    .border(1.dp, StitchOutline, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val speedPts = listOf(
                        0f to 0.82f, 0.12f to 0.64f, 0.26f to 0.71f, 0.42f to 0.36f,
                        0.57f to 0.46f, 0.72f to 0.21f, 0.86f to 0.39f, 1f to 0.29f
                    )
                    val speedPath = Path().apply {
                        moveTo(speedPts[0].first * w, speedPts[0].second * h)
                        for (i in 1 until speedPts.size) {
                            lineTo(speedPts[i].first * w, speedPts[i].second * h)
                        }
                    }
                    drawPath(
                        path = speedPath,
                        color = SafetyAmber,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    val elevPts = listOf(
                        0f to 0.89f, 0.15f to 0.78f, 0.33f to 0.61f, 0.50f to 0.68f,
                        0.67f to 0.43f, 0.85f to 0.50f, 1f to 0.36f
                    )
                    val elevPath = Path().apply {
                        moveTo(elevPts[0].first * w, elevPts[0].second * h)
                        for (i in 1 until elevPts.size) {
                            lineTo(elevPts[i].first * w, elevPts[i].second * h)
                        }
                    }
                    drawPath(
                        path = elevPath,
                        color = ElectricCyan,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Avg Pace · Elevation",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "02:54:10",
                        color = HighVisLime,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Telemetry built for motorcycles.",
                color = TextPrimary,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Track distance, climbs, and ghats splits—never pace-shaming.",
                color = StitchMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun ShowCaseSlide3() {
    val infiniteTransition3 = rememberInfiniteTransition(label = "slide3")
    val riderProgressA by infiniteTransition3.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "riderA"
    )
    val riderProgressB by infiniteTransition3.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "riderB"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard)
            .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CarbonDark)
                .border(1.dp, StitchOutline, RoundedCornerShape(16.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mumbai Dawn Riders",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "14 Riders · Pack Sync",
                        color = StitchMutedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(color = StitchSecondaryContainer, shape = CircleShape) {
                    Text(
                        text = "Live Pack",
                        color = StitchOnSecondaryContainer,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceCard)
                    .border(1.dp, StitchOutline, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val start = Offset(w * 0.08f, h * 0.79f)
                    val end = Offset(w * 0.92f, h * 0.19f)
                    val routePath = Path().apply {
                        moveTo(start.x, start.y)
                        cubicTo(w * 0.25f, h * 0.71f, w * 0.34f, h * 0.35f, w * 0.53f, h * 0.44f)
                        cubicTo(w * 0.69f, h * 0.50f, w * 0.79f, h * 0.25f, end.x, end.y)
                    }

                    drawPath(
                        path = routePath,
                        color = StitchOutline,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = routePath,
                        color = SafetyAmber,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val pm = PathMeasure()
                    pm.setPath(routePath, false)
                    val posA = pm.getPosition(pm.length * riderProgressA)
                    val posB = pm.getPosition(pm.length * riderProgressB)

                    drawCircle(color = ElectricCyan, radius = 6.dp.toPx(), center = posA)
                    drawCircle(color = HighVisLime, radius = 6.dp.toPx(), center = posB)
                    drawCircle(color = SafetyAmber, radius = 5.dp.toPx(), center = end)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rohan · Lead",
                        color = ElectricCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "John · +1.2 km",
                        color = HighVisLime,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Ride together without losing the pack.",
                color = TextPrimary,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Monthly club odometers, Sunday runs, and crew check-ins.",
                color = StitchMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun ShowCaseSlide4() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceCard)
            .border(1.dp, StitchOutline, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Scenic Dark Highway + Transparent PNG Overlay Sticker Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, StitchOutline, RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A2230), Color(0xFF0E1117), Color(0xFF090B10))
                    )
                )
        ) {
            // Subtle offline ghats silhouette + glowing highway perspective
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val ridge = Path().apply {
                    moveTo(0f, h * 0.62f)
                    lineTo(w * 0.24f, h * 0.44f)
                    lineTo(w * 0.48f, h * 0.56f)
                    lineTo(w * 0.76f, h * 0.36f)
                    lineTo(w, h * 0.50f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(ridge, color = Color(0xFF161A22))

                // Subtle dark overlay matching Stitch bg-dark-background/70
                drawRect(color = AsphaltBlack.copy(alpha = 0.55f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SurfaceCard,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, StitchOutline)
                    ) {
                        Text(
                            text = "Transparent PNG",
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "RYDA STUDIO",
                        color = SafetyAmber,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "142.4 km",
                            color = SafetyAmber,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sahyadri Sunday Run · 02:54:10",
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .width(64.dp)
                            .height(40.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val miniRoute = Path().apply {
                            moveTo(w * 0.06f, h * 0.85f)
                            lineTo(w * 0.28f, h * 0.55f)
                            lineTo(w * 0.47f, h * 0.65f)
                            lineTo(w * 0.69f, h * 0.25f)
                            lineTo(w * 0.94f, h * 0.15f)
                        }
                        drawPath(
                            path = miniRoute,
                            color = ElectricCyan,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Drop clean ride stickers on any photo.",
                color = TextPrimary,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Export transparent overlays straight to Stories or WhatsApp.",
                color = StitchMutedText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun rydaAuthFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = CarbonDark,
    unfocusedContainerColor = CarbonDark,
    focusedBorderColor = SafetyAmber,
    unfocusedBorderColor = StitchOutline,
    focusedLabelColor = SafetyAmber,
    unfocusedLabelColor = StitchMutedText,
    cursorColor = SafetyAmber
)
