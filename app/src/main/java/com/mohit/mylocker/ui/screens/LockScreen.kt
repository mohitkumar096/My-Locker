package com.mohit.mylocker.ui.screens

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf("") }
    var isAuthenticating by remember { mutableStateOf(false) }

    // KeyguardManager is the most reliable way to detect screen lock on MIUI
    val keyguardManager = remember {
        context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    }

    // This is the MIUI-safe check — KeyguardManager never lies
    val hasScreenLock = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            keyguardManager.isDeviceSecure
        } else {
            @Suppress("DEPRECATION")
            keyguardManager.isKeyguardSecure
        }
    }

    // Standard biometric check alongside
    val biometricManager = remember { BiometricManager.from(context) }
    val hasBiometric = remember {
        biometricManager.canAuthenticate(BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    val canAuthenticate = hasScreenLock || hasBiometric

    // MIUI KeyguardManager fallback launcher
    // createConfirmDeviceCredentialIntent works on ALL Xiaomi devices
    @Suppress("DEPRECATION")
    val keyguardIntent = remember {
        keyguardManager.createConfirmDeviceCredentialIntent(
            "MyLocker",
            "Verify your identity to continue"
        )
    }

    val keyguardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isAuthenticating = false
        if (result.resultCode == Activity.RESULT_OK) {
            onUnlocked()
        } else {
            errorMessage = "Authentication cancelled. Tap Unlock to try again."
        }
    }

    fun launchAuth() {
        isAuthenticating = true
        errorMessage = ""

        // API 30+ — use BiometricPrompt with BIOMETRIC_STRONG + DEVICE_CREDENTIAL
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activity = context as? FragmentActivity
            if (activity != null) {
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            isAuthenticating = false
                            onUnlocked()
                        }
                        override fun onAuthenticationError(
                            errorCode: Int,
                            errString: CharSequence
                        ) {
                            isAuthenticating = false
                            errorMessage = when (errorCode) {
                                BiometricPrompt.ERROR_USER_CANCELED,
                                BiometricPrompt.ERROR_CANCELED,
                                BiometricPrompt.ERROR_NEGATIVE_BUTTON ->
                                    "Cancelled. Tap Unlock to try again."
                                BiometricPrompt.ERROR_LOCKOUT ->
                                    "Too many attempts. Please wait."
                                else -> "$errString. Tap Unlock to retry."
                            }
                        }
                        override fun onAuthenticationFailed() {
                            isAuthenticating = false
                            errorMessage = "Not recognised. Please try again."
                        }
                    }
                )
                try {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("MyLocker")
                            .setSubtitle("Verify your identity to continue")
                            .setAllowedAuthenticators(
                                BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                            )
                            .build()
                    )
                } catch (e: Exception) {
                    // Fallback to keyguard if BiometricPrompt fails
                    isAuthenticating = false
                    if (keyguardIntent != null) {
                        keyguardLauncher.launch(keyguardIntent)
                    } else {
                        errorMessage = "Could not launch authentication."
                        isAuthenticating = false
                    }
                }
                return
            }
        }

        // API 28/29 — MIUI and other devices
        // Step 1: try BiometricPrompt with BIOMETRIC_WEAK only (no DEVICE_CREDENTIAL)
        // Step 2: fallback to KeyguardManager if that fails
        if (hasBiometric) {
            val activity = context as? FragmentActivity
            if (activity != null) {
                val executor = ContextCompat.getMainExecutor(context)
                val prompt = BiometricPrompt(
                    activity,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(
                            result: BiometricPrompt.AuthenticationResult
                        ) {
                            isAuthenticating = false
                            onUnlocked()
                        }
                        override fun onAuthenticationError(
                            errorCode: Int,
                            errString: CharSequence
                        ) {
                            isAuthenticating = false
                            // User pressed "Use PIN" (negative button)
                            // → fall through to KeyguardManager
                            if (errorCode ==
                                BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                                errorCode ==
                                BiometricPrompt.ERROR_USER_CANCELED) {
                                if (keyguardIntent != null) {
                                    keyguardLauncher.launch(keyguardIntent)
                                } else {
                                    errorMessage = "Cancelled. Tap Unlock to retry."
                                }
                            } else {
                                errorMessage = "$errString. Tap Unlock to retry."
                            }
                        }
                        override fun onAuthenticationFailed() {
                            isAuthenticating = false
                            errorMessage = "Not recognised. Try again."
                        }
                    }
                )
                try {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("MyLocker")
                            .setSubtitle("Use fingerprint to unlock")
                            .setNegativeButtonText("Use PIN / Pattern")
                            .setAllowedAuthenticators(BIOMETRIC_WEAK)
                            .build()
                    )
                    return
                } catch (e: Exception) {
                    // BiometricPrompt threw → fall through to KeyguardManager
                }
            }
        }

        // Final fallback — KeyguardManager works on ALL Xiaomi/MIUI devices
        // even when BiometricManager reports no hardware
        isAuthenticating = false
        if (keyguardIntent != null) {
            keyguardLauncher.launch(keyguardIntent)
        } else {
            errorMessage = "No screen lock detected.\n" +
                    "Go to Settings → Security → Screen Lock."
        }
    }

    // Auto launch on screen open
    LaunchedEffect(Unit) {
        if (canAuthenticate) {
            launchAuth()
        }
    }

    // Hide bottom nav — this screen should be fullscreen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(), // replaces innerPadding from scaffold
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "MyLocker",
                fontSize = 30.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = when {
                    hasBiometric -> "Use fingerprint or face to unlock"
                    hasScreenLock -> "Use your screen PIN or pattern"
                    else -> "No screen lock detected"
                },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (errorMessage.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            if (!canAuthenticate) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No screen lock found on this device.\n\n" +
                                "Please go to Settings → Security → Screen Lock " +
                                "and set up a PIN, pattern, or fingerprint.",
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { launchAuth() },
                enabled = !isAuthenticating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isAuthenticating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Verifying...")
                } else {
                    Text(
                        text = "Unlock",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Exit App", fontSize = 16.sp)
            }
        }
    }
}