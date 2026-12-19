package com.notedpad.app.ui.lock

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal

object BiometricUnlockHelper {

    fun isAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val mgr = context.getSystemService(BiometricManager::class.java) ?: return false
            val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            } else {
                @Suppress("DEPRECATION")
                mgr.canAuthenticate()
            }
            res == BiometricManager.BIOMETRIC_SUCCESS
        } else {
            true
        }
    }

    fun authenticate(
        context: Context,
        title: String = "Unlock Note",
        subtitle: String = "Confirm your identity to view this note",
        onSuccess: () -> Unit,
        onFallbackToPasscode: () -> Unit,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onFallbackToPasscode()
            return
        }

        val executor = context.mainExecutor
        val cancellationSignal = CancellationSignal()

        val prompt = BiometricPrompt.Builder(context)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButton(
                "Use Passcode",
                executor,
            ) { _, _ ->
                onFallbackToPasscode()
            }
            .build()

        prompt.authenticate(
            cancellationSignal,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    onFallbackToPasscode()
                }
            },
        )
    }
}
