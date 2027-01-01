package com.mohit.mylocker.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Security types
const val SECURITY_BIOMETRIC = "biometric"
const val SECURITY_PIN = "pin"
const val SECURITY_NONE = "none"

@Composable
fun SecuritySetupScreen(
    onBiometricSelected: () -> Unit,
    onPinSetup: (String) -> Unit,
    onSkip: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf("choose") }
    // steps: "choose", "set_pin", "confirm_pin", "no_biometric", "skip_warning"
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }

    val biometricManager = BiometricManager.from(context)
    val hasBiometric = context.getSystemService(android.app.KeyguardManager::class.java).isDeviceSecure

    when (currentStep) {

        // Step 1 — Choose security method
        "choose" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Secure Your Locker",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Choose how you want to protect your data",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Biometric option
                SecurityOptionCard(
                    icon = {
                        Icon(
                            Icons.Filled.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = if (hasBiometric)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    title = "Biometric / Screen Lock",
                    subtitle = if (hasBiometric)
                        "Use fingerprint or face unlock"
                    else
                        "Not available — no lock set on this device",
                    enabled = hasBiometric,
                    onClick = {
                        if (hasBiometric) {
                            onBiometricSelected()
                        } else {
                            currentStep = "no_biometric"
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PIN option
                SecurityOptionCard(
                    icon = {
                        Text(
                            text = "PIN",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = "Custom 4-digit PIN",
                    subtitle = "Set a PIN specific to MyLocker",
                    enabled = true,
                    onClick = { currentStep = "set_pin" }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Skip option
                OutlinedButton(
                    onClick = { currentStep = "skip_warning" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Skip for now")
                }

                if (!hasBiometric) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "To use biometric lock, go to Settings → Security and set up a fingerprint, face, or screen lock first.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Step 2 — Set PIN
        "set_pin" -> {
            PinEntryScreen(
                title = "Set Your PIN",
                subtitle = "Enter a 4-digit PIN for MyLocker",
                currentPin = newPin,
                error = pinError,
                onDigit = { digit ->
                    if (newPin.length < 4) {
                        newPin += digit
                        if (newPin.length == 4) {
                            pinError = ""
 currentStep = "confirm_pin"
                        }
                    }
                },
                onBackspace = {
                    if (newPin.isNotEmpty()) newPin = newPin.dropLast(1)
                },
                onBack = { newPin = ""; currentStep = "choose" }
            )
        }

        // Step 3 — Confirm PIN
        "confirm_pin" -> {
            PinEntryScreen(
                title = "Confirm Your PIN",
                subtitle = "Re-enter your PIN to confirm",
                currentPin = confirmPin,
                error = pinError,
                onDigit = { digit ->
                    if (confirmPin.length < 4) {
                        confirmPin += digit
                        if (confirmPin.length == 4) {
                            if (confirmPin == newPin) {
                                onPinSetup(confirmPin)
                            } else {
                                pinError = "PINs don't match. Try again."
                                confirmPin = ""
                                newPin = ""
                                currentStep = "set_pin"
                            }
                        }
                    }
                },
                onBackspace = {
                    if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                },
                onBack = {
newPin = ""
confirmPin = ""
                    pinError = ""
                    currentStep = "set_pin"
                }
            )
        }

        // No biometric info screen
        "no_biometric" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Screen Lock Detected",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your device doesn't have a fingerprint, face unlock, or screen lock (PIN/pattern/password) set up.\n\nTo use biometric security, please set it up in:\nSettings → Security → Screen Lock",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { currentStep = "choose" },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Go Back") }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { currentStep = "set_pin" },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Use PIN Instead") }
            }
        }

        // Skip warning screen
        "skip_warning" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your Data is Unprotected",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Without a lock, anyone with access to your phone can open MyLocker and see your passwords and credentials.\n\nAre you sure you want to continue without protection?",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { currentStep = "choose" },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Set Up Security") }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSkip,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Continue Without Protection") }
            }
        }
    }
}

@Composable
fun SecurityOptionCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (enabled)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = if (enabled)
                        MaterialTheme.colorScheme.onSecondaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = if (enabled)
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}