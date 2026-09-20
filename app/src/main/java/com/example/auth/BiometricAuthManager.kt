package com.example.auth

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class BiometricAuthManager(private val context: Context) {

    fun canAuthenticateWithBiometrics(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val biometricManager = context.getSystemService(android.hardware.biometrics.BiometricManager::class.java)
            biometricManager?.canAuthenticate(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS
        } else {
            false
        }
    }

    fun vibrateFeedback(success: Boolean) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (success) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator?.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 60, 50, 60), -1)
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (success) 50 else 150)
            }
        } catch (_: Exception) {
            // Safe fallback if vibrate permission is restricted
        }
    }
}
