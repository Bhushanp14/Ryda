package com.ryda.app.core.auth

import android.content.Context
import com.ryda.app.core.network.LoginRequest
import com.ryda.app.core.network.RegisterRequest
import com.ryda.app.core.network.RetrofitBuilder

sealed class AuthResult {
    data class Success(val username: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(private val context: Context) {

    companion object {
        @Volatile private var instance: AuthRepository? = null
        fun getInstance(context: Context): AuthRepository =
            instance ?: synchronized(this) {
                instance ?: AuthRepository(context.applicationContext).also { instance = it }
            }
    }

    private val dataStore = TokenDataStore.getInstance(context)
    private val api get() = RetrofitBuilder.getService(dataStore)

    suspend fun register(username: String, email: String, password: String): AuthResult {
        return try {
            val response = api.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token ?: return AuthResult.Error("Empty token")
                val canonicalUsername = body.username?.takeIf { it.isNotBlank() } ?: username
                dataStore.saveToken(token, canonicalUsername)
                com.ryda.app.data.repository.RydaRepository.getInstance(context)
                    .onAccountAuthenticated(canonicalUsername)
                AuthResult.Success(canonicalUsername)
            } else {
                val body = response.errorBody()?.string() ?: "Registration failed"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun login(username: String, password: String): AuthResult {
        return try {
            val response = api.login(LoginRequest(username, password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token ?: return AuthResult.Error("Empty token")
                val canonicalUsername = body.username?.takeIf { it.isNotBlank() } ?: username
                dataStore.saveToken(token, canonicalUsername)
                com.ryda.app.data.repository.RydaRepository.getInstance(context)
                    .onAccountAuthenticated(canonicalUsername)
                AuthResult.Success(canonicalUsername)
            } else {
                val body = response.errorBody()?.string() ?: "Login failed"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun googleAuth(idToken: String): AuthResult {
        return try {
            val response = api.googleAuth(com.ryda.app.core.network.GoogleAuthRequest(idToken))
            if (response.isSuccessful) {
                val body = response.body() ?: return AuthResult.Error("Empty response body")
                val token = body.token ?: return AuthResult.Error("Empty token")
                val username = body.username?.takeIf { it.isNotBlank() } ?: "google_user"
                dataStore.saveToken(token, username)
                com.ryda.app.data.repository.RydaRepository.getInstance(context)
                    .onAccountAuthenticated(username)
                AuthResult.Success(username)
            } else {
                val body = response.errorBody()?.string() ?: "Google authentication failed"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun requestPasswordReset(email: String): AuthResult {
        return try {
            val response = api.requestPasswordReset(mapOf("email" to email.trim()))
            if (response.isSuccessful) {
                val msg = response.body()?.get("message") ?: "Password reset link sent to your email."
                AuthResult.Success(msg)
            } else {
                val body = response.errorBody()?.string() ?: "Failed to request password reset"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun confirmPasswordReset(token: String, newPassword: String): AuthResult {
        return try {
            val response = api.confirmPasswordReset(mapOf("token" to token.trim(), "new_password" to newPassword))
            if (response.isSuccessful) {
                val msg = response.body()?.get("message") ?: "Password reset successfully."
                AuthResult.Success(msg)
            } else {
                val body = response.errorBody()?.string() ?: "Failed to reset password"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun resendVerificationEmail(email: String): AuthResult {
        return try {
            val response = api.resendVerificationEmail(mapOf("email" to email.trim()))
            if (response.isSuccessful) {
                val msg = response.body()?.get("message") ?: "Verification email sent."
                AuthResult.Success(msg)
            } else {
                val body = response.errorBody()?.string() ?: "Failed to send verification email"
                AuthResult.Error(parseError(body))
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun checkVerificationStatus(email: String = "", username: String = ""): Boolean {
        return try {
            val response = api.getVerificationStatus(email = email.trim(), username = username.trim())
            if (response.isSuccessful) {
                response.body()?.get("email_verified") ?: false
            } else false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun logout() {
        try { api.logout() } catch (_: Exception) {}
        if (com.ryda.app.core.service.LiveLocationService.liveState.value.isActive) {
            com.ryda.app.core.service.LiveLocationService.stopSharing(context)
        }
        com.ryda.app.core.sync.SyncCoordinator.getInstance(context).cancelSync()
        dataStore.clearToken()
        com.ryda.app.data.repository.RydaRepository.getInstance(context).clearUserDataOnLogout()
    }

    suspend fun deleteAccount(): Boolean {
        return try {
            val response = api.deleteAccount()
            if (com.ryda.app.core.service.LiveLocationService.liveState.value.isActive) {
                com.ryda.app.core.service.LiveLocationService.stopSharing(context)
            }
            com.ryda.app.core.sync.SyncCoordinator.getInstance(context).cancelSync()
            dataStore.clearToken()
            com.ryda.app.data.repository.RydaRepository.getInstance(context).clearUserDataOnLogout()
            response.isSuccessful
        } catch (e: Exception) {
            if (com.ryda.app.core.service.LiveLocationService.liveState.value.isActive) {
                com.ryda.app.core.service.LiveLocationService.stopSharing(context)
            }
            com.ryda.app.core.sync.SyncCoordinator.getInstance(context).cancelSync()
            dataStore.clearToken()
            com.ryda.app.data.repository.RydaRepository.getInstance(context).clearUserDataOnLogout()
            false
        }
    }

    private fun parseError(raw: String): String {
        try {
            if (raw.contains("IntegrityError") || raw.contains("UNIQUE constraint failed") || raw.contains("already exists")) {
                return "This username or email is already registered. Please sign in or use another."
            }
            if (raw.contains("ObjectDoesNotExist") || raw.contains("does not exist")) {
                return "Account not found. Please check your details."
            }
            if (raw.contains("Invalid credentials") || raw.contains("No active account found")) {
                return "Invalid username or password. Please try again."
            }
            if (raw.contains("Token is invalid") || raw.contains("expired")) {
                return "Your session has expired. Please sign in again."
            }
            if (raw.contains("Internal Server Error") || raw.contains("HTTP 500")) {
                return "Something went wrong on our end. Please try again later."
            }

            val cleaned = raw.replace(Regex("[{}\"\\\\'\\[\\]]"), " ")
                .replace("non_field_errors:", "")
                .replace("username:", "Username: ")
                .replace("email:", "Email: ")
                .replace("password:", "Password: ")
                .replace(Regex("\\s+"), " ")
                .trim()

            return if (cleaned.isNotBlank()) cleaned.take(140) else "An unexpected error occurred. Please try again."
        } catch (_: Exception) {
            return "An unexpected error occurred. Please try again."
        }
    }
}
