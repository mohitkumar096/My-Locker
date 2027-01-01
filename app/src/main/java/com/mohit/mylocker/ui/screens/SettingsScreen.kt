package com.mohit.mylocker.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.mohit.mylocker.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentSecurityType by viewModel.securityType.collectAsState()
    val appPin by viewModel.appPin.collectAsState()

    val biometricManager = BiometricManager.from(context)
    val hasBiometric = context.getSystemService(android.app.KeyguardManager::class.java).isDeviceSecure

    // UI states
    var showChangeSecurity by remember { mutableStateOf(false) }
    var showForgotPin by remember { mutableStateOf(false) }
    var showPinSetupFlow by remember { mutableStateOf(false) }
    var showCurrentPinVerify by remember { mutableStateOf(false) }
    var pinVerifyError by remember { mutableStateOf("") }
    var enteredCurrentPin by remember { mutableStateOf("") }
    var pinVerified by remember { mutableStateOf(false) }

    // After verifying current PIN, show setup for new PIN
    val verifyThenForgot = rememberPhoneLockCheck { showForgotPin = true }
    val verifyThenChange = rememberPhoneLockCheck { showPinSetupFlow = true }
    androidx.activity.compose.BackHandler(showPinSetupFlow || showCurrentPinVerify || showForgotPin) {
        showPinSetupFlow = false; showCurrentPinVerify = false; showForgotPin = false
    }
    if (showPinSetupFlow) {
        SecuritySetupScreen(
            onBiometricSelected = {
                viewModel.saveSecurityType(SECURITY_BIOMETRIC)
                viewModel.saveAppPin("")
                showPinSetupFlow = false
            },
            onPinSetup = { pin ->
                viewModel.saveAppPin(pin)
                viewModel.saveSecurityType(SECURITY_PIN)
                showPinSetupFlow = false
            },
            onSkip = {
                viewModel.saveSecurityType(SECURITY_NONE)
                viewModel.saveAppPin("")
                showPinSetupFlow = false
            }
        )
        return
    }

    // PIN verification before allowing change
    if (showCurrentPinVerify && !pinVerified) {
        PinEntryScreen(
            title = "Verify Current PIN",
            subtitle = "Enter your current PIN to continue",
            currentPin = enteredCurrentPin,
            error = pinVerifyError,
            onDigit = { digit ->
                if (enteredCurrentPin.length < 4) {
                    enteredCurrentPin += digit
                    if (enteredCurrentPin.length == 4) {
                        if (enteredCurrentPin == appPin) {
                            pinVerified = true
                            showCurrentPinVerify = false
                            showPinSetupFlow = true
                        } else {
                            pinVerifyError = "Wrong PIN. Try again."
                            enteredCurrentPin = ""
                        }
                    }
                }
            },
            onBackspace = {
                if (enteredCurrentPin.isNotEmpty()) {
                    enteredCurrentPin = enteredCurrentPin.dropLast(1)
                    pinVerifyError = ""
                }
            },
            onBack = {
                showCurrentPinVerify = false
                enteredCurrentPin = ""
                pinVerifyError = ""
            }
        )
        return
    }

    // Forgot PIN flow — verify with biometric or reset via warning
    if (showForgotPin) {
        ForgotPinScreen(
            hasBiometric = hasBiometric,
            onResetConfirmed = {
                viewModel.saveAppPin("")
                viewModel.saveSecurityType(SECURITY_NONE)
                showForgotPin = false
                showPinSetupFlow = true
            },
            onBack = { showForgotPin = false }
        )
        return
    }

    Scaffold(
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
//                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                        tooltip = {
                            PlainTooltip {
                                Text("Navigate up")
                            }
                        },
                        state = rememberTooltipState()
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, "Back")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Security section header
            Text(
                "Security",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // Current security status card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = when (currentSecurityType) {
                                SECURITY_BIOMETRIC -> Icons.Filled.Fingerprint
                                SECURITY_PIN -> Icons.Filled.Lock
                                else -> Icons.Filled.LockOpen
                            },
                            contentDescription = null,
                            tint = when (currentSecurityType) {
                                SECURITY_NONE -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (currentSecurityType) {
                                    SECURITY_BIOMETRIC -> "Biometric / Screen Lock"
                                    SECURITY_PIN -> "Custom PIN"
                                    else -> "No Security"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (currentSecurityType) {
                                    SECURITY_BIOMETRIC ->
                                        "Using fingerprint or device screen lock"
                                    SECURITY_PIN -> "4-digit PIN set"
                                    else -> "Your data is unprotected"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Change security button
            Button(
                onClick = {
                    when (currentSecurityType) {
                        SECURITY_PIN -> { pinVerified = false; enteredCurrentPin = ""; showCurrentPinVerify = true }
 SECURITY_BIOMETRIC -> verifyThenChange()
                        else -> showPinSetupFlow = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    Icons.Filled.Security,
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Security Method")
            }

            // Forgot PIN — only shown if PIN is set
            if (currentSecurityType == SECURITY_PIN) {
                OutlinedButton(
                    onClick = { verifyThenForgot() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        Icons.Filled.Help,
                        null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Forgot PIN?")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // App info section
            Text(
                "App Info",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsInfoRow("App Name", "MyLocker")
                    HorizontalDivider(thickness = 0.5.dp)
                    SettingsInfoRow("Version", "1.0")
                    HorizontalDivider(thickness = 0.5.dp)
                    SettingsInfoRow("Data Storage", "Local only, never uploaded")
                }
            }
        }
    }
}

@Composable
fun SettingsInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ForgotPinScreen(
    hasBiometric: Boolean,
    onResetConfirmed: () -> Unit,
    onBack: () -> Unit
) {
    var showConfirmReset by remember { mutableStateOf(false) }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            title = { Text("Reset Security?") },
            text = {
                Text(
                    "This will remove your current PIN and security lock. " +
                            "You will need to set up a new security method. " +
                            "Your data (notes, links, credentials) will NOT be deleted.",
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onResetConfirmed,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Reset & Set New PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.Help,
            null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Forgot Your PIN?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Unfortunately there is no way to recover a forgotten PIN " +
                    "since your data is stored locally for security.\n\n" +
                    "You can reset your PIN — this will remove the current " +
                    "lock and ask you to set a new one.\n\n" +
                    "Your notes, links, and credentials will remain safe.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { showConfirmReset = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) { Text("Reset PIN & Set New One") }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium
        ) { Text("Go Back") }
    }
}