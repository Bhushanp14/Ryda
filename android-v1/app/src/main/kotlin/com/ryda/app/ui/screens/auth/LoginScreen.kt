package com.ryda.app.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ryda.app.core.auth.AuthRepository
import com.ryda.app.core.auth.AuthResult
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.launch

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

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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

    val credentialManager = remember(context) { CredentialManager.create(context) }

    fun doGoogleSignIn() {
        isLoading = true
        errorMsg = null
        scope.launch {
            try {
                val result = credentialManager.getCredential(context = context, request = credentialRequest)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                val idToken = googleIdTokenCredential.idToken
                when (val res = authRepository.googleAuth(idToken)) {
                    is AuthResult.Success -> onLoginSuccess()
                    is AuthResult.Error -> { errorMsg = res.message; isLoading = false }
                }
            } catch (e: GetCredentialCancellationException) {
                isLoading = false
            } catch (e: Exception) {
                errorMsg = "Google Sign-In error: ${e.message}"
                isLoading = false
            }
        }
    }

    fun doLogin() {
        if (username.isBlank() || password.isBlank()) {
            errorMsg = "Username and password are required"
            return
        }
        isLoading = true
        errorMsg = null
        scope.launch {
            when (val result = authRepository.login(username.trim(), password)) {
                is AuthResult.Success -> {
                    onLoginSuccess()
                }
                is AuthResult.Error -> { errorMsg = result.message; isLoading = false }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Logo / wordmark
            Text("RYDA", fontSize = 48.sp, fontWeight = FontWeight.Black, color = SafetyAmber)
            Text("Track every ride", fontSize = 14.sp, color = OnSurfaceMuted)

            Spacer(Modifier.height(8.dp))

            // Google Sign-In Button
            OutlinedButton(
                onClick = { doGoogleSignIn() },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceCard, contentColor = OnSurfacePrimary),
                border = BorderStroke(1.dp, SurfaceElevated)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("G", fontWeight = FontWeight.Black, fontSize = 20.sp, color = SafetyAmber)
                    Text("Sign in with Google", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfacePrimary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceCard)
                Text(" OR ", color = OnSurfaceMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceCard)
            }

            // Username
            OutlinedTextField(
                value = username,
                onValueChange = { username = it; errorMsg = null },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                colors = rydaTextFieldColors()
            )

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = null },
                label = { Text("Password") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); doLogin() }),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = OnSurfaceMuted
                        )
                    }
                },
                colors = rydaTextFieldColors()
            )

            // Error
            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            // Login button
            Button(
                onClick = { doLogin() },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AsphaltBlack)
                } else {
                    Text("Log In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            // Register link
            TextButton(onClick = onNavigateToRegister) {
                Text("New here? Create account", color = ElectricCyan)
            }

            HorizontalDivider(color = SurfaceCard, modifier = Modifier.padding(vertical = 2.dp))

            // Offline skip
            OutlinedButton(
                onClick = onSkipOffline,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceMuted),
                border = BorderStroke(1.dp, SurfaceCard)
            ) {
                Text("Continue offline (no sync)", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun rydaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = OnSurfacePrimary,
    unfocusedTextColor = OnSurfacePrimary,
    focusedBorderColor = SafetyAmber,
    unfocusedBorderColor = SurfaceCard,
    focusedLabelColor = SafetyAmber,
    unfocusedLabelColor = OnSurfaceMuted,
    cursorColor = SafetyAmber
)
