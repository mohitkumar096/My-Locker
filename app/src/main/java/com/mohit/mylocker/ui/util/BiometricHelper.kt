package com.mohit.mylocker.ui.util

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.hardware.fingerprint.FingerprintManagerCompat
import androidx.fragment.app.FragmentActivity

object BiometricHelper {

    fun canAuthenticate(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE)
                as KeyguardManager

        // KeyguardManager is the most reliable check on MIUI
        val hasScreenLock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            km.isDeviceSecure
        } else {
            @Suppress("DEPRECATION")
            km.isKeyguardSecure
        }

        if (hasScreenLock) return true

        // Standard biometric check as backup
        val bm = BiometricManager.from(context)
        if (bm.canAuthenticate(BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS) return true
        if (bm.canAuthenticate(DEVICE_CREDENTIAL) ==
            BiometricManager.BIOMETRIC_SUCCESS) return true

        // Fingerprint hardware check as last resort
        val fm = FingerprintManagerCompat.from(context)
        return fm.isHardwareDetected && fm.hasEnrolledFingerprints()
    }

    fun launch(
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onFallbackToKeyguard: ((android.content.Intent) -> Unit)? = null
    ) {
        val activity = context as? FragmentActivity ?: run {
            onError("Activity not found")
            return
        }

        val km = context.getSystemService(Context.KEYGUARD_SERVICE)
                as KeyguardManager

        val bm = BiometricManager.from(context)
        val fm = FingerprintManagerCompat.from(context)

        val hasStandardBiometric = bm.canAuthenticate(BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
        val hasDeviceCredential = bm.canAuthenticate(DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
        val hasFingerprintHardware = fm.isHardwareDetected &&
                fm.hasEnrolledFingerprints()
        val hasScreenLock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            km.isDeviceSecure
        } else {
            @Suppress("DEPRECATION")
            km.isKeyguardSecure
        }

        val executor = ContextCompat.getMainExecutor(context)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(
                result: BiometricPrompt.AuthenticationResult
            ) { onSuccess() }

            override fun onAuthenticationError(
                errorCode: Int,
                errString: CharSequence
            ) {
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON ->
                        onError("Cancelled. Tap Unlock to try again.")
                    BiometricPrompt.ERROR_LOCKOUT ->
                        onError("Too many attempts. Please wait.")
                    BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL -> {
                        // MIUI fallback — try KeyguardManager directly
                        tryKeyguardFallback(
                            context, km, onFallbackToKeyguard, onError
                        )
                    }
                    else -> onError("$errString. Tap Unlock to retry.")
                }
            }

            override fun onAuthenticationFailed() {
                onError("Not recognised. Please try again.")
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)

        try {
            when {
                // API 30+ — ideal path
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("MyLocker")
                            .setSubtitle("Verify your identity")
                            .setAllowedAuthenticators(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG
                                        or DEVICE_CREDENTIAL
                            )
                            .build()
                    )
                }

                // API 28/29 with biometric available
                hasStandardBiometric || hasFingerprintHardware -> {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("MyLocker")
                            .setSubtitle("Use fingerprint to unlock")
                            .setNegativeButtonText("Use PIN/Pattern")
                            .setAllowedAuthenticators(BIOMETRIC_WEAK)
                            .build()
                    )
                }

                // API 28/29 — device credential only
                hasDeviceCredential -> {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("MyLocker")
                            .setSubtitle("Enter your screen lock")
                            .setAllowedAuthenticators(DEVICE_CREDENTIAL)
                            .build()
                    )
                }

                // MIUI / other vendors — BiometricManager broken
                // but device has screen lock → use KeyguardManager directly
                hasScreenLock -> {
                    tryKeyguardFallback(
                        context, km, onFallbackToKeyguard, onError
                    )
                }

                else -> {
                    onError(
                        "No screen lock set up on this device.\n" +
                                "Go to Settings → Security → Screen Lock."
                    )
                }
            }
        } catch (e: Exception) {
            // Any exception → try KeyguardManager as last resort
            tryKeyguardFallback(context, km, onFallbackToKeyguard, onError)
        }
    }

    private fun tryKeyguardFallback(
        context: Context,
        km: KeyguardManager,
        onFallback: ((android.content.Intent) -> Unit)?,
        onError: (String) -> Unit
    ) {
        try {
            @Suppress("DEPRECATION")
            val intent = km.createConfirmDeviceCredentialIntent(
                "MyLocker",
                "Verify your identity to continue"
            )
            if (intent != null && onFallback != null) {
                onFallback(intent)
            } else {
                onError(
                    "Could not launch screen lock.\n" +
                            "Please check Settings → Security."
                )
            }
        } catch (e: Exception) {
            onError("Authentication unavailable: ${e.message}")
        }
    }
}