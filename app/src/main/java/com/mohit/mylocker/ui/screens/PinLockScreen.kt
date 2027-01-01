package com.mohit.mylocker.ui.screens

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberPhoneLockCheck(onVerified: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) onVerified()
    }
    return {
        @Suppress("DEPRECATION")
        val intent = context.getSystemService(KeyguardManager::class.java)
            .createConfirmDeviceCredentialIntent("MyLocker", "Verify it is you")
        if (intent != null) launcher.launch(intent)
        else Toast.makeText(context, "Set a phone screen lock first", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun PinLockScreen(savedPin: String, onUnlocked: () -> Unit, onExit: () -> Unit, onForgot: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pin_lock", Context.MODE_PRIVATE) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val forgot = rememberPhoneLockCheck(onForgot)
    Box(Modifier.fillMaxSize()) {
        PinEntryScreen(
            title = "Enter PIN",
            subtitle = "Enter your MyLocker PIN",
            currentPin = pin,
            error = error,
            onDigit = digit@{ d ->
                val now = System.currentTimeMillis()
                val wait = (prefs.getLong("until", 0L) - now + 999) / 1000
                if (wait > 0) { error = "Locked. Try again in $wait s"; return@digit }
                if (pin.length < 4) pin += d
                if (pin.length == 4) {
                    if (pin == savedPin) {
                        prefs.edit().clear().apply()
                        onUnlocked()
                    } else {
                        val fails = prefs.getInt("fails", 0) + 1
                        prefs.edit().putInt("fails", fails)
                            .putLong("until", if (fails >= 5) now + 30_000 else 0L).apply()
                        error = if (fails >= 5) "Too many attempts. Wait 30 s" else "Wrong PIN"
                        pin = ""
                    }
                }
            },
            onBackspace = { pin = pin.dropLast(1); error = "" },
            onBack = onExit
        )
        TextButton(onClick = forgot, modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
            Text("Forgot PIN?")
        }
    }
}
